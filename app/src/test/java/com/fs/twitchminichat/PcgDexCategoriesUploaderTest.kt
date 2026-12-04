package com.fs.twitchminichat

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

/**
 * Characterizes the `/upload_dex_categories` client (reading 2, owner's decision D3 of
 * 2026-12-03) against tmc-backend#15's contract: `profile_id`, `profile_label` and a
 * `categories` object holding `starters` and/or `legendaries`, each `{read_at, missing}`.
 */
class PcgDexCategoriesUploaderTest {

    private class RecordingTransport(
        private val answer: PostJsonResult?
    ) : BackendJsonTransport {

        val payloads = mutableListOf<JSONObject>()
        val headers = mutableListOf<String>()
        val urls = mutableListOf<String>()

        override fun post(
            urlString: String,
            payload: JSONObject,
            logLabel: String,
            authorizationHeader: String
        ): PostJsonResult? {
            assertEquals("upload_dex_categories", logLabel)
            urls += urlString
            payloads += payload
            headers += authorizationHeader
            return answer
        }
    }

    private val log = RecordingOwedWorkLog()

    private fun uploader(
        transport: BackendJsonTransport,
        lookup: BackendSessionLookup = BackendSessionLookup.Present("session-a")
    ) = PcgDexCategoriesUploader(
        urlString = "https://backend.invalid/upload_dex_categories",
        sessions = { lookup },
        transport = transport,
        log = log
    )

    private val both = PcgDexCategoriesUpload(
        profileId = " Profile-A ",
        profileLabel = "label-a",
        readAtMs = 1_795_421_560_123L,
        missingByCategory = mapOf(
            MainDexCategory.STARTERS to listOf("Piplup", "His Typhlosion"),
            MainDexCategory.LEGENDARIES to listOf("Mewtwo")
        )
    )

    @Test
    fun payloadHoldsTheThreeFieldsAndEachCategoryRead() {
        val transport = RecordingTransport(PostJsonResult(200, """{"ok":true}"""))

        assertEquals(PcgDexCategoriesUploadResult.Stored, uploader(transport).send(both))

        val payload = transport.payloads.single()
        assertEquals(
            setOf("profile_id", "profile_label", "categories"),
            payload.keys().asSequence().toSet()
        )
        assertEquals("profile-a", payload.getString("profile_id"))
        assertEquals("label-a", payload.getString("profile_label"))

        val categories = payload.getJSONObject("categories")
        assertEquals(setOf("starters", "legendaries"), categories.keys().asSequence().toSet())
        listOf("starters" to listOf("Piplup", "His Typhlosion"), "legendaries" to listOf("Mewtwo"))
            .forEach { (key, names) ->
                val category = categories.getJSONObject(key)
                assertEquals(setOf("read_at", "missing"), category.keys().asSequence().toSet())
                assertEquals("2026-11-23T08:12:40Z", category.getString("read_at"))
                val missing = category.getJSONArray("missing")
                assertEquals(names, List(missing.length()) { missing.getString(it) })
            }
        assertEquals(listOf("https://backend.invalid/upload_dex_categories"), transport.urls)
    }

    /** A reading of one category sends that one only: the server keeps the other as it was. */
    @Test
    fun oneCategoryReadSendsOnlyThatCategory() {
        val transport = RecordingTransport(PostJsonResult(200, "{}"))

        uploader(transport).send(
            both.copy(missingByCategory = mapOf(MainDexCategory.LEGENDARIES to listOf("Mewtwo")))
        )

        val categories = transport.payloads.single().getJSONObject("categories")
        assertEquals(setOf("legendaries"), categories.keys().asSequence().toSet())
    }

    /** A category read with nothing missing is sent as an empty list: the server stores it. */
    @Test
    fun aCategoryWithNothingMissingIsSentEmpty() {
        val transport = RecordingTransport(PostJsonResult(200, "{}"))

        uploader(transport).send(
            both.copy(
                missingByCategory = mapOf(
                    MainDexCategory.STARTERS to emptyList(),
                    MainDexCategory.LEGENDARIES to listOf("Mewtwo")
                )
            )
        )

        val starters = transport.payloads.single().getJSONObject("categories")
            .getJSONObject("starters")
        assertEquals(0, starters.getJSONArray("missing").length())
    }

    /** Spawnable belongs to `/upload_dex_list`: it is never sent here, even if handed in. */
    @Test
    fun spawnableIsNeverSent() {
        val transport = RecordingTransport(PostJsonResult(200, "{}"))

        uploader(transport).send(
            both.copy(
                missingByCategory = both.missingByCategory +
                    (MainDexCategory.SPAWNABLE to listOf("Pikachu"))
            )
        )
        val categories = transport.payloads.single().getJSONObject("categories")
        assertFalse(categories.has("spawnable"))
        assertFalse(transport.payloads.single().toString().contains("Pikachu"))

        val onlySpawnable = RecordingTransport(PostJsonResult(200, "{}"))
        val result = uploader(onlySpawnable).send(
            both.copy(missingByCategory = mapOf(MainDexCategory.SPAWNABLE to listOf("Pikachu")))
        )
        assertEquals(PcgDexCategoriesUploadResult.NotSent, result)
        assertTrue(onlySpawnable.payloads.isEmpty())
    }

    @Test
    fun aBearerSessionIsTheOnlyAuthorization() {
        val transport = RecordingTransport(PostJsonResult(200, "{}"))

        uploader(transport).send(both)

        assertEquals(listOf("Bearer session-a"), transport.headers)
    }

    @Test
    fun noSessionOrAnUnusableOneSendsNothing() {
        listOf(
            BackendSessionLookup.Missing,
            BackendSessionLookup.Unavailable,
            BackendSessionLookup.Present("  ")
        ).forEach { lookup ->
            val transport = RecordingTransport(PostJsonResult(200, "{}"))

            val result = uploader(transport, lookup).send(both)

            assertEquals(lookup.toString(), PcgDexCategoriesUploadResult.NotSent, result)
            assertTrue(lookup.toString(), transport.payloads.isEmpty())
        }
    }

    @Test
    fun aBlankProfileOrNoCategorySendsNothing() {
        val transport = RecordingTransport(PostJsonResult(200, "{}"))

        assertEquals(
            PcgDexCategoriesUploadResult.NotSent,
            uploader(transport).send(both.copy(profileId = "  "))
        )
        assertEquals(
            PcgDexCategoriesUploadResult.NotSent,
            uploader(transport).send(both.copy(missingByCategory = emptyMap()))
        )
        assertTrue(transport.payloads.isEmpty())
    }

    /**
     * Only a 2xx stores. A 404, from a server without the route (tmc-backend before #15), is
     * a failure like any other answer, and so is no answer.
     */
    @Test
    fun answersAreClassified() {
        assertEquals(
            PcgDexCategoriesUploadResult.Stored,
            PcgDexCategoriesUploader.classify(PostJsonResult(200, """{"ok":true,"counts":{}}"""))
        )
        assertEquals(
            PcgDexCategoriesUploadResult.Stored,
            PcgDexCategoriesUploader.classify(PostJsonResult(204, ""))
        )
        listOf(
            null,
            PostJsonResult(404, "Not Found"),
            PostJsonResult(400, """{"ok":false,"error":"unknown_category"}"""),
            PostJsonResult(401, """{"ok":false,"error":"invalid_backend_session"}"""),
            PostJsonResult(403, """{"ok":false,"error":"profile_mismatch"}"""),
            PostJsonResult(500, ""),
            PostJsonResult(302, "")
        ).forEach { answer ->
            assertEquals(
                answer.toString(),
                PcgDexCategoriesUploadResult.Failed,
                PcgDexCategoriesUploader.classify(answer)
            )
        }
    }

    /** A refusal is sent once and answered once: the client neither retries nor loops. */
    @Test
    fun oneCallSendsOneRequestEvenWhenRefused() {
        val transport = RecordingTransport(PostJsonResult(404, "Not Found"))

        assertEquals(PcgDexCategoriesUploadResult.Failed, uploader(transport).send(both))
        assertEquals(1, transport.payloads.size)
    }

    /** Its own log lines hold counts and results, never a name, a label or a profile. */
    @Test
    fun logLinesHoldNoNameLabelOrProfile() {
        uploader(RecordingTransport(PostJsonResult(200, "{}"))).send(both)
        uploader(RecordingTransport(null), BackendSessionLookup.Missing).send(both)

        val lines = log.lines.joinToString("\n")
        assertTrue(lines, lines.contains("upload_dex_categories result=stored starters=2 legendaries=1"))
        (both.missingByCategory.values.flatten() + listOf("label-a", "profile-a")).forEach { secret ->
            assertTrue(secret, secret.lowercase() !in lines.lowercase())
        }
    }

    /** Both flavors take the URL from defaultConfig, as the other upload URLs. */
    @Test
    fun theUrlIsDeclaredOnceForBothFlavors() {
        val gradle = String(
            Files.readAllBytes(BundledPcgCatalogFixture.findAppModuleDirectory().resolve("build.gradle.kts")),
            Charsets.UTF_8
        )
        val line = "resValue(\"string\", \"dex_categories_upload_url\", " +
            "\"https://api.ircminichat.party/upload_dex_categories\")"
        assertEquals(1, gradle.split(line).size - 1)
        val defaultConfig = gradle.substring(gradle.indexOf("defaultConfig {"), gradle.indexOf("buildFeatures {"))
        assertTrue(defaultConfig.contains(line))
    }
}
