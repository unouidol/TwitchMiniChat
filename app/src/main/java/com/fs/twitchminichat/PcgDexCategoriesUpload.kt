package com.fs.twitchminichat

import org.json.JSONArray
import org.json.JSONObject

/**
 * One accepted Starters and/or Legendaries reading, as `/upload_dex_categories` receives it
 * (reading 2 of `docs/design-pcg-dex-readings.md`, owner's decision D3 of 2026-12-03).
 *
 * @property missingByCategory for each category read, the names of its missing species as the
 * page shows them without 🎊 or 🔒. An empty list says the category was read with nothing
 * missing. Never [MainDexCategory.SPAWNABLE]: that list goes to `/upload_dex_list`.
 * @property readAtMs wall-clock time of the reading, sent as each category's `read_at`.
 */
internal data class PcgDexCategoriesUpload(
    val profileId: String,
    val profileLabel: String,
    val readAtMs: Long,
    val missingByCategory: Map<MainDexCategory, List<String>>
)

/** What the server did with one categories upload. */
internal sealed interface PcgDexCategoriesUploadResult {

    /** 2xx: the server stored the categories sent. */
    data object Stored : PcgDexCategoriesUploadResult

    /**
     * No answer, or any other status. A 404 is one: a server without the route stores
     * nothing, and the reading stays on this phone only.
     */
    data object Failed : PcgDexCategoriesUploadResult

    /**
     * Not sent: the profile is blank, no category could be sent, or there is no usable
     * backend session. Never sent with the legacy key instead, which the route refuses.
     */
    data object NotSent : PcgDexCategoriesUploadResult
}

/**
 * The `/upload_dex_categories` client: Bearer session only, one request per call, no retry and
 * no queue. Called once after each accepted reading 2, off the main thread.
 *
 * It goes through [BackendJsonTransport], so Logcat shows `upload_dex_categories
 * responseCode=<n>` under `FCM_REGISTER`. Its own lines hold counts and results, never a name,
 * a label or a profile identifier.
 */
internal class PcgDexCategoriesUploader(
    private val urlString: String,
    private val sessions: BackendSessionReader,
    private val transport: BackendJsonTransport,
    private val log: OwedWorkLog
) {

    /** Sends [upload] once, blocking. */
    fun send(upload: PcgDexCategoriesUpload): PcgDexCategoriesUploadResult {
        val profileId = AccountProfileIdResolver.normalize(upload.profileId)
        if (profileId.isBlank()) {
            log.warn("$LOG_LABEL skipped: blank profileId")
            return PcgDexCategoriesUploadResult.NotSent
        }

        val categories = categoriesOf(upload)
        if (categories.length() == 0) {
            log.warn("$LOG_LABEL skipped: no category to send")
            return PcgDexCategoriesUploadResult.NotSent
        }

        val authorizationHeader =
            when (val decision = BackendAuthHeaderProvider(sessions).resolve(profileId)) {
                is BackendSessionAuthDecision.Bearer -> decision.authorizationHeader

                BackendSessionAuthDecision.Missing -> {
                    log.warn("$LOG_LABEL skipped: backend session missing")
                    return PcgDexCategoriesUploadResult.NotSent
                }

                BackendSessionAuthDecision.Unavailable -> {
                    // An untrusted local session is never downgraded to the legacy key.
                    log.warn("$LOG_LABEL skipped: backend session unavailable")
                    return PcgDexCategoriesUploadResult.NotSent
                }
            }

        val payload = JSONObject()
            .put("profile_id", profileId)
            .put("profile_label", upload.profileLabel)
            .put("categories", categories)

        val result = classify(
            transport.post(
                urlString = urlString,
                payload = payload,
                logLabel = LOG_LABEL,
                authorizationHeader = authorizationHeader
            )
        )

        val resultName = when (result) {
            PcgDexCategoriesUploadResult.Stored -> "stored"
            PcgDexCategoriesUploadResult.Failed -> "failed"
            PcgDexCategoriesUploadResult.NotSent -> "not_sent"
        }
        log.debug(
            "$LOG_LABEL result=$resultName " +
                "starters=${upload.missingByCategory[MainDexCategory.STARTERS]?.size ?: "-"} " +
                "legendaries=${upload.missingByCategory[MainDexCategory.LEGENDARIES]?.size ?: "-"}"
        )
        return result
    }

    companion object {

        /** The request's name in Logcat, after the transport's `responseCode` line too. */
        const val LOG_LABEL = "upload_dex_categories"

        /** The server's key for each category this route accepts. */
        private val CATEGORY_KEYS = mapOf(
            MainDexCategory.STARTERS to "starters",
            MainDexCategory.LEGENDARIES to "legendaries"
        )

        /**
         * The `categories` object: one entry per category read, each with its `read_at` and its
         * names exactly as [upload] holds them. A Spawnable entry is never sent.
         */
        fun categoriesOf(upload: PcgDexCategoriesUpload): JSONObject {
            val readAt = PcgAltDexAlertUploader.formatReadAt(upload.readAtMs)
            val categories = JSONObject()
            CATEGORY_KEYS.forEach { (category, key) ->
                val names = upload.missingByCategory[category] ?: return@forEach
                val missing = JSONArray()
                names.forEach { name -> missing.put(name) }
                categories.put(key, JSONObject().put("read_at", readAt).put("missing", missing))
            }
            return categories
        }

        /** Only a 2xx stores: every other answer, a 404 included, is a failure. */
        fun classify(result: PostJsonResult?): PcgDexCategoriesUploadResult {
            return if (result != null && result.responseCode in 200..299) {
                PcgDexCategoriesUploadResult.Stored
            } else {
                PcgDexCategoriesUploadResult.Failed
            }
        }
    }
}
