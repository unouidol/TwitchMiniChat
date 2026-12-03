package com.fs.twitchminichat.pcg

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.annotation.StringRes
import com.fs.twitchminichat.AndroidOwedWorkLog
import com.fs.twitchminichat.BackendSessionStore
import com.fs.twitchminichat.CrashReporting
import com.fs.twitchminichat.DiagnosticError
import com.fs.twitchminichat.FcmRegistrationUploader
import com.fs.twitchminichat.HttpBackendJsonTransport
import com.fs.twitchminichat.InventoryBallItem
import com.fs.twitchminichat.InventoryBallStore
import com.fs.twitchminichat.MainDexCategory
import com.fs.twitchminichat.PcgAltDexAfterReadingDecision
import com.fs.twitchminichat.PcgAltDexAlertSync
import com.fs.twitchminichat.PcgAltDexAlertUpload
import com.fs.twitchminichat.PcgAltDexForm
import com.fs.twitchminichat.PcgAltDexSnapshotStore
import com.fs.twitchminichat.PcgDexCategoriesUpload
import com.fs.twitchminichat.PcgDexCategoriesUploadResult
import com.fs.twitchminichat.PcgDexCategoriesUploader
import com.fs.twitchminichat.PcgPokedexCategorySnapshotStore
import com.fs.twitchminichat.PcgPokedexSnapshotStore
import com.fs.twitchminichat.PcgProfileAlertSelectionStore
import com.fs.twitchminichat.PokemonTypeDex
import com.fs.twitchminichat.R
import org.json.JSONArray
import org.json.JSONObject
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebExtension
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread


@Suppress("unused")
object GeckoSessionManager {

    @Volatile
    private var runtime: GeckoRuntime? = null

    @Volatile
    private var lastInventoryLoadedToastAt: Long = 0L

    private val sessions = ConcurrentHashMap<String, GeckoSession>()

    private const val PCG_EXT_ID = "pcg-probe@example.com"
    private const val PCG_NATIVE_APP = "pcgprobe"

    /**
     * The bundled probe extension never started for this session.
     *
     * Nothing is extracted afterwards: inventory and Pokedex reads produce no data at
     * all, and the user is told nothing.
     */
    private const val MARKER_EXTENSION_INSTALL_FAILED = "pcg_extension_install_failed"

    /** The user asked to refresh the PCG surface and the reload never happened. */
    private const val MARKER_EXTENSION_REFRESH_FAILED = "pcg_extension_refresh_failed"

    private const val TYPE_PCG_INVENTORY_WRONG_TAB = "pcg_inventory_wrong_tab"
    private const val TYPE_PCG_POKEDEX_WRONG_TAB = "pcg_pokedex_wrong_tab"

    private const val TYPE_PCG_TAB_STATE = "pcg_tab_state"

    /** Sent once a second by pcg_dex_reader.js while the Pokédex markup exists. */
    private const val TYPE_PCG_DEX_PAGE_READ = "pcg_dex_page_read"

    private val lastPcgPokedexStates =
        ConcurrentHashMap<String, PcgPokedexState>()

    /**
     * The latest read of the Pokédex page by pcg_dex_reader.js, and the read before it.
     *
     * RAM only. The latest says which dex the page shows, for the buttons; the two together
     * are what an "Update Alt Dex" tap is checked against. Nothing is stored from them until
     * that tap's checks all hold.
     */
    private val lastDexPageReads =
        ConcurrentHashMap<String, DexPageReads>()

    /** One "Update Alt Dex" tap per session, waiting at most its window for the page. */
    private val pendingManualAltDexRequests =
        ConcurrentHashMap<String, PendingAltDexRequest>()

    /**
     * One "Update Pokédex" tap per session taking reading 2, Starters and/or Legendaries,
     * waiting at most its window for the page. Kept apart from [pendingManualPokedexRequests],
     * so that content.js's states, which reject a Spawnable reading on this page, never end it.
     */
    private val pendingManualCategoryRequests =
        ConcurrentHashMap<String, PendingCategoryRequest>()

    /**
     * How long a manual PCG update request waits for a fresh probe snapshot before
     * showing the tab-specific instruction toast.
     *
     * This must be long enough for the Pokédex probe, because it waits for the DOM
     * to settle and may scroll the list before sending a valid snapshot.
     */
    private const val MANUAL_PCG_UPDATE_TIMEOUT_MS = 6_000L

    /**
     * Maximum age for PCG tab visibility state reported by the content script.
     *
     * Cached Inventory/Pokédex snapshots are accepted only when this recent tab
     * state confirms that the user is currently looking at the matching tab.
     */
    private const val PCG_TAB_STATE_MAX_AGE_MS = 5_000L

    /**
     * Maximum age for the passive Pokédex filter/tab state reported by the content script.
     *
     * This state is used to decide whether a manual Pokédex update can proceed or
     * should show a filter/tab hint to the user.
     */
    private const val PCG_POKEDEX_STATE_MAX_AGE_MS = 3_000L


    /**
     * Maximum age for a passive DOM snapshot that can be accepted immediately
     * after the user presses one of the manual PCG registration buttons.
     *
     * This value should stay short because passive snapshots are continuously
     * refreshed while the correct PCG tab is active. We do not want to preserve
     * old Pokédex/Inventory data for minutes; we only want the latest fresh
     * candidate from the currently visible PCG surface.
     */
    private const val RECENT_PASSIVE_SNAPSHOT_MAX_AGE_MS = 5_000L

    /**
     * Initial grace period before enabling the manual Inventory button after the
     * PCG screen starts listening for tab state.
     *
     * PCG opens on Inventory, but the WebExtension still needs a short boot/settle
     * window before it can confirm the tab and cache a fresh Inventory candidate.
     */
    private const val INVENTORY_BUTTON_STARTUP_COOLDOWN_MS = 5_000L

    private const val PCG_SESSION_KEEP_ALIVE_MS = 15*60*1_000L

    /**
     * Tiny grace window for accepting a passive snapshot that was captured just
     * before the user pressed a manual update button.
     *
     * This avoids ignoring a valid probe read that happened milliseconds before the
     * tap, while still preventing old tab snapshots from being reused later.
     */
    private const val JUST_CAPTURED_SNAPSHOT_MAX_AGE_MS = 1_500L

    /**
     * Minimum delay before showing a manual PCG update result toast.
     *
     * This keeps the UI feeling consistent: after the user taps Register Pokédex or
     * Register Inventory, the button/progress feedback has time to communicate that
     * a check is in progress before a toast appears.
     */
    private const val MANUAL_PCG_RESULT_TOAST_MIN_DELAY_MS = 4_000L

    private val mainHandler = Handler(Looper.getMainLooper())

    private val pendingManualInventoryRequests =
        ConcurrentHashMap<String, Long>()

    private val pendingManualPokedexRequests =
        ConcurrentHashMap<String, Long>()

    private val lastInventorySnapshots =
        ConcurrentHashMap<String, CachedInventorySnapshot>()

    private val lastPokedexSnapshots =
        ConcurrentHashMap<String, CachedPokedexSnapshot>()

    /**
     * Prevents duplicate manual Pokédex uploads/toasts caused by multiple valid
     * probe snapshots arriving very close together.
     */
    private const val MANUAL_POKEDEX_UPLOAD_DEDUP_MS = 1_500L

    private val recentManualPokedexUploadKeys =
        ConcurrentHashMap<String, Long>()

    private val lastPcgTabStates =
        ConcurrentHashMap<String, CachedPcgTabState>()

    private val pendingPcgDestroyRunnables =
        ConcurrentHashMap<String, Runnable>()

    private val loadedPcgUrls =
        ConcurrentHashMap<String, String>()

    private val manualUpdateButtonStateListeners =
        ConcurrentHashMap<String, (PcgManualUpdateButtonState) -> Unit>()

    private val inventoryButtonCooldownUntilMs =
        ConcurrentHashMap<String, Long>()

    private val manualUpdateButtonStateExpiryRunnables =
        ConcurrentHashMap<String, Runnable>()

    /**
     * Last valid inventory snapshot seen passively by the PCG probe.
     *
     * Android only saves this snapshot after the user explicitly presses
     * Register inventory.
     */
    private data class CachedInventorySnapshot(
        val profileId: String,
        val profileLabel: String,
        val balls: List<InventoryBallItem>,
        val capturedAtMs: Long
    )

    /**
     * Last valid Pokédex snapshot seen passively by the PCG probe.
     *
     * Android only persists and uploads this snapshot after the user explicitly
     * presses Register Pokédex.
     */
    private data class CachedPokedexSnapshot(
        val profileId: String,
        val profileLabel: String,
        val wantedPokemon: List<String>,
        val capturedAtMs: Long
    )

    /**
     * UI-facing state for the manual PCG update buttons.
     *
     * The buttons are only an affordance: the real safety checks still happen inside
     * requestManualInventoryUpdate(...) and requestManualPokedexUpdate(...).
     */
    data class PcgManualUpdateButtonState(
        val inventoryEnabled: Boolean,
        val pokedexEnabled: Boolean,
        /** "Update Alt Dex": only on the confirmed Pokédex tab, while it shows the alt dex. */
        val altDexEnabled: Boolean,
        val inventoryCoolingDown: Boolean,
        val activeTab: String?,
        val reason: String
    )

    /**
     * The latest Pokédex page read and the one before it, with the profile of the session
     * that received them.
     */
    private data class DexPageReads(
        val latest: PcgDexPageRead,
        val previous: PcgDexPageRead?,
        val profileId: String,
        /** The session's label, sent with an alt-dex upload as `profile_label`. */
        val profileLabel: String
    )

    /**
     * One "Update Alt Dex" tap still waiting for the page.
     *
     * @property lastWaitReason what the latest check was waiting on, reported if the tap's
     * window ends first.
     */
    private data class PendingAltDexRequest(
        val requestedAtMs: Long,
        val lastWaitReason: PcgAltDexRejection
    )

    /**
     * One "Update Pokédex" tap on Starters and/or Legendaries still waiting for the page.
     *
     * @property lastWaitReason what the latest check was waiting on, reported if the tap's
     * window ends first.
     */
    private data class PendingCategoryRequest(
        val requestedAtMs: Long,
        val lastWaitReason: PcgMainDexCategoryRejection
    )

    /**
     * Last known PCG tab state reported by the WebExtension.
     *
     * activeTab is preferred over raw DOM visibility because PCG can keep inactive
     * tab content mounted in the DOM. Visibility remains as a fallback/debug signal.
     */
    private data class CachedPcgTabState(
        val activeTab: String,
        val pokedexVisible: Boolean,
        val inventoryVisible: Boolean,
        val anyLoadedSurface: Boolean,
        val capturedAtMs: Long
    ) {
        val hasKnownActiveTab: Boolean
            get() = activeTab.isNotBlank() && activeTab != "unknown"

        val isInventoryConfirmedActive: Boolean
            get() = activeTab == "inventory"

        val isPokedexConfirmedActive: Boolean
            get() = activeTab == "pokedex"

        val isInventoryActive: Boolean
            get() {
                /*
                 * Prefer activeTab when PCG reports it clearly.
                 *
                 * Inventory DOM can remain mounted while another tab is selected, so
                 * inventoryVisible is only a fallback when activeTab is unknown.
                 */
                return if (hasKnownActiveTab) {
                    activeTab == "inventory"
                } else {
                    inventoryVisible
                }
            }

        val isPokedexActive: Boolean
            get() {
                /*
                 * Prefer activeTab when PCG reports it clearly.
                 *
                 * Pokédex DOM can remain mounted while another tab is selected, so
                 * pokedexVisible is only a fallback when activeTab is unknown.
                 */
                return if (hasKnownActiveTab) {
                    activeTab == "pokedex"
                } else {
                    pokedexVisible
                }
            }

        val shouldInvalidateInventorySnapshot: Boolean
            get() = hasKnownActiveTab && activeTab != "inventory"

        val shouldInvalidatePokedexSnapshot: Boolean
            get() = hasKnownActiveTab && activeTab != "pokedex"
    }

    /**
     * Last known passive Pokédex state reported by the WebExtension.
     *
     * The content script does not change PCG filters any more. This state only tells
     * Android whether the user is currently on the Pokédex with the Spawnable-only
     * filter state required for a valid missing-Dex snapshot.
     */
    private data class PcgPokedexState(
        val onPokedexTab: Boolean,
        val spawnable: Boolean,
        val obtained: Boolean,
        val activeNonSpawnableFilters: List<String>,
        val validForMissingDexUpload: Boolean,
        val reason: String?,
        val capturedAtMs: Long
    ) {
        val needsSpawnableOnlyHint: Boolean
            get() {
                return onPokedexTab &&
                        !validForMissingDexUpload &&
                        (
                                reason == "spawnable_filter_off" ||
                                        reason == "spawnable_only_required" ||
                                        activeNonSpawnableFilters.isNotEmpty()
                                )
            }

        /** This state as [PcgManualPokedexRouting] reads it. */
        val routingView: PcgContentPokedexView
            get() = PcgContentPokedexView(
                onPokedexTab = onPokedexTab,
                validForMissingDexUpload = validForMissingDexUpload,
                needsSpawnableOnlyHint = needsSpawnableOnlyHint
            )

        companion object {
            /**
             * Parses the passive Pokédex state emitted by the content script.
             */
            fun fromPayload(
                payload: JSONObject,
                capturedAtMs: Long
            ): PcgPokedexState {
                val filters = payload.optJSONObject("filters")
                val activeFiltersJson = filters?.optJSONArray("activeNonSpawnableFilters")

                val activeFilters = ArrayList<String>()
                if (activeFiltersJson != null) {
                    for (i in 0 until activeFiltersJson.length()) {
                        val value = activeFiltersJson.optString(i).trim()
                        if (value.isNotEmpty()) {
                            activeFilters.add(value)
                        }
                    }
                }

                val rawReason = payload.optString("reason", "").trim()
                val reason = rawReason.takeIf { it.isNotBlank() && it != "null" }

                return PcgPokedexState(
                    onPokedexTab = payload.optBoolean("onPokedexTab", false),
                    spawnable = filters?.optBoolean("spawnable", false) == true,
                    obtained = filters?.optBoolean("obtained", false) == true,
                    activeNonSpawnableFilters = activeFilters,
                    validForMissingDexUpload = payload.optBoolean("validForMissingDexUpload", false),
                    reason = reason,
                    capturedAtMs = capturedAtMs
                )
            }
        }
    }

    /**
     * Returns true when the same manual Pokédex payload was already uploaded very
     * recently.
     *
     * The PCG probe can emit multiple valid snapshots during DOM mutations. Without
     * this guard, FcmRegistrationUploader.uploadDexList(...) can run twice and show
     * the same "Dex list synced..." toast twice.
     */
    private fun shouldSkipDuplicateManualPokedexUpload(
        sessionKey: String,
        snapshot: CachedPokedexSnapshot
    ): Boolean {
        val now = SystemClock.elapsedRealtime()

        val namesSignature = snapshot.wantedPokemon
            .joinToString(separator = "\u001F")
            .hashCode()

        val key = "$sessionKey|${snapshot.profileId}|${snapshot.wantedPokemon.size}|$namesSignature"

        val previousAtMs = recentManualPokedexUploadKeys[key]
        if (previousAtMs != null && now - previousAtMs <= MANUAL_POKEDEX_UPLOAD_DEDUP_MS) {
            Log.d(
                "PCG_PROBE",
                "skip duplicate manual pokedex upload count=${snapshot.wantedPokemon.size}"
            )
            return true
        }

        recentManualPokedexUploadKeys[key] = now

        for ((oldKey, oldAtMs) in recentManualPokedexUploadKeys.entries) {
            if (now - oldAtMs > MANUAL_POKEDEX_UPLOAD_DEDUP_MS * 3) {
                recentManualPokedexUploadKeys.remove(oldKey, oldAtMs)
            }
        }

        return false
    }

    /**
     * Invalidates an older Pokédex snapshot when Inventory has been read after it.
     *
     * A successful Inventory read is the strongest practical signal that the current
     * PCG surface is no longer the Pokédex surface that produced the older snapshot.
     */
    private fun invalidateOlderPokedexSnapshot(
        sessionKey: String,
        newerCapturedAtMs: Long
    ) {
        val oldSnapshot = lastPokedexSnapshots[sessionKey] ?: return

        if (oldSnapshot.capturedAtMs <= newerCapturedAtMs) {
            val removed = lastPokedexSnapshots.remove(sessionKey, oldSnapshot)

            if (removed) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated older pokedex snapshot after inventory extract success " +
                            "ageDeltaMs=${newerCapturedAtMs - oldSnapshot.capturedAtMs}"
                )
            }
        }
    }

    /**
     * Invalidates an older Inventory snapshot when Pokédex has been read after it.
     *
     * This mirrors the Inventory-to-Pokédex invalidation, so both manual update
     * buttons use the same cache ownership rule.
     */
    private fun invalidateOlderInventorySnapshot(
        sessionKey: String,
        newerCapturedAtMs: Long
    ) {
        val oldSnapshot = lastInventorySnapshots[sessionKey] ?: return

        if (oldSnapshot.capturedAtMs <= newerCapturedAtMs) {
            val removed = lastInventorySnapshots.remove(sessionKey, oldSnapshot)

            if (removed) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated older inventory snapshot after pokedex extract success " +
                            "ageDeltaMs=${newerCapturedAtMs - oldSnapshot.capturedAtMs}"
                )
            }
        }
    }

    private fun messageToJsonObject(message: Any?): JSONObject? {
        return when (message) {
            null -> null
            is JSONObject -> message
            is String -> runCatching { JSONObject(message) }.getOrNull()
            else -> runCatching { JSONObject(message.toString()) }.getOrNull()
        }
    }

    /**
     * Registers or clears the UI listener that receives manual update button state.
     *
     * Registering a listener starts a short Inventory-only cooldown. This prevents
     * the user from pressing Register Inventory before the probe has had time to
     * boot, settle the DOM, confirm the Inventory tab, and cache a first candidate.
     */
    fun setManualUpdateButtonStateListener(
        accountId: String,
        listener: ((PcgManualUpdateButtonState) -> Unit)?
    ) {
        val sessionKey = pcgSessionKey(accountId)

        if (listener == null) {
            manualUpdateButtonStateListeners.remove(sessionKey)
            inventoryButtonCooldownUntilMs.remove(sessionKey)

            manualUpdateButtonStateExpiryRunnables.remove(sessionKey)?.let { runnable ->
                mainHandler.removeCallbacks(runnable)
            }
            return
        }

        manualUpdateButtonStateListeners[sessionKey] = listener

        val cooldownUntilMs = SystemClock.elapsedRealtime() + INVENTORY_BUTTON_STARTUP_COOLDOWN_MS
        inventoryButtonCooldownUntilMs[sessionKey] = cooldownUntilMs

        notifyManualUpdateButtonStateChanged(sessionKey)

        mainHandler.postDelayed(
            {
                notifyManualUpdateButtonStateChanged(sessionKey)
            },
            INVENTORY_BUTTON_STARTUP_COOLDOWN_MS + 50L
        )
    }

    /**
     * Builds the current enabled/disabled state for the manual PCG buttons.
     *
     * This intentionally does not use snapshot freshness as a fallback. The tab
     * state is the source of truth for where the user is; snapshots only decide
     * whether a confirmed manual update can complete immediately.
     */
    /**
     * Builds the current enabled/disabled state for the manual PCG buttons.
     *
     * This intentionally does not use snapshot freshness as a fallback. The tab
     * state is the source of truth for where the user is; snapshots only decide
     * whether a confirmed manual update can complete immediately.
     */
    private fun buildManualUpdateButtonState(
        sessionKey: String
    ): PcgManualUpdateButtonState {
        val nowMs = SystemClock.elapsedRealtime()
        val tabState = getFreshPcgTabState(sessionKey = sessionKey)

        val cooldownUntilMs = inventoryButtonCooldownUntilMs[sessionKey] ?: 0L
        val inventoryCoolingDown = nowMs < cooldownUntilMs

        /*
         * Use strict activeTab checks for the buttons.
         *
         * Do not use isInventoryActive/isPokedexActive here because those properties
         * can fall back to DOM visibility. For the UI buttons, "visible somewhere in
         * the DOM" is not enough: the selected tab must be explicitly Inventory or
         * Pokédex.
         */
        val inventoryTabConfirmed = tabState?.isInventoryConfirmedActive == true
        val pokedexTabConfirmed = tabState?.isPokedexConfirmedActive == true

        /*
         * The scout reports "pokedex" in both dexes, so which dex is shown comes from
         * pcg_dex_reader.js alone. Without a fresh read from it - the script missing, failing
         * or not yet started - "Update Pokédex" is enabled exactly as before, and "Update
         * Alt Dex" stays disabled.
         */
        val altDexShown = pokedexTabConfirmed &&
                getFreshDexPageRead(sessionKey)?.isAltDex == true

        return PcgManualUpdateButtonState(
            inventoryEnabled = inventoryTabConfirmed && !inventoryCoolingDown,
            pokedexEnabled = pokedexTabConfirmed && !altDexShown,
            altDexEnabled = altDexShown,
            inventoryCoolingDown = inventoryCoolingDown,
            activeTab = tabState?.activeTab,
            reason = when {
                inventoryCoolingDown && inventoryTabConfirmed -> "inventory_startup_cooldown"
                inventoryTabConfirmed -> "inventory_active"
                altDexShown -> "pokedex_alt_dex_active"
                pokedexTabConfirmed -> "pokedex_active"
                tabState == null -> "no_fresh_tab_state"
                tabState.activeTab == "other" -> "other_pcg_tab"
                tabState.activeTab == "unknown" -> "unknown_pcg_tab"
                else -> "unsupported_pcg_tab_${tabState.activeTab}"
            }
        )
    }

    /**
     * Sends the latest manual update button state to the visible PCG Activity.
     */
    private fun notifyManualUpdateButtonStateChanged(sessionKey: String) {
        val listener = manualUpdateButtonStateListeners[sessionKey] ?: return
        val state = buildManualUpdateButtonState(sessionKey)

        mainHandler.post {
            listener(state)
        }
    }

    /**
     * Schedules a UI refresh right after the current tab-state freshness window
     * expires.
     *
     * Without this, the Activity may keep showing the last enabled button even after
     * getFreshPcgTabState(...) would already return null.
     */
    private fun scheduleManualUpdateButtonStateExpiry(sessionKey: String) {
        manualUpdateButtonStateExpiryRunnables.remove(sessionKey)?.let { oldRunnable ->
            mainHandler.removeCallbacks(oldRunnable)
        }

        val runnable = Runnable {
            manualUpdateButtonStateExpiryRunnables.remove(sessionKey)
            notifyManualUpdateButtonStateChanged(sessionKey)
        }

        manualUpdateButtonStateExpiryRunnables[sessionKey] = runnable
        mainHandler.postDelayed(runnable, PCG_TAB_STATE_MAX_AGE_MS + 50L)
    }

    /**
     * Shows a short app toast on the main thread.
     *
     * Use this only for immediate lightweight confirmations. Manual PCG update
     * result messages should use showManualUpdateResultToastOnMain(...) instead,
     * because those toasts are intentionally delayed to match the checking UI.
     */
    private fun showToastOnMain(
        appContext: Context,
        @StringRes messageRes: Int
    ) {
        mainHandler.post {
            Toast.makeText(
                appContext,
                appContext.getString(messageRes),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Shows a manual update result toast no earlier than a fixed delay from the
     * original button press.
     *
     * Manual PCG update messages are always long to give the user enough time to
     * read tab/filter instructions after the checking UI finishes.
     */
    private fun showManualUpdateResultToastOnMain(
        appContext: Context,
        requestedAtMs: Long,
        @StringRes messageRes: Int,
        debugLabel: String
    ) {
        val elapsedMs = SystemClock.elapsedRealtime() - requestedAtMs
        val delayMs = (MANUAL_PCG_RESULT_TOAST_MIN_DELAY_MS - elapsedMs).coerceAtLeast(0L)

        Log.d(
            "PCG_PROBE",
            "schedule manual $debugLabel result toast messageRes=$messageRes " +
                    "elapsedMs=$elapsedMs delayMs=$delayMs"
        )

        mainHandler.postDelayed(
            {
                Toast.makeText(
                    appContext,
                    appContext.getString(messageRes),
                    Toast.LENGTH_LONG
                ).show()
            },
            delayMs
        )
    }

    /**
     * [showManualUpdateResultToastOnMain] for a message already formatted, with the same
     * delay from the button press.
     */
    private fun showManualUpdateResultTextToastOnMain(
        appContext: Context,
        requestedAtMs: Long,
        text: String,
        debugLabel: String
    ) {
        val elapsedMs = SystemClock.elapsedRealtime() - requestedAtMs
        val delayMs = (MANUAL_PCG_RESULT_TOAST_MIN_DELAY_MS - elapsedMs).coerceAtLeast(0L)

        Log.d(
            "PCG_PROBE",
            "schedule manual $debugLabel result toast elapsedMs=$elapsedMs delayMs=$delayMs"
        )

        mainHandler.postDelayed(
            {
                Toast.makeText(appContext, text, Toast.LENGTH_LONG).show()
            },
            delayMs
        )
    }

    private fun pcgSessionKey(accountId: String): String {
        return "pcg:$accountId"
    }

    /**
     * Checks whether a passive PCG DOM snapshot is recent enough to be promoted to
     * a user-confirmed manual registration.
     *
     * Passive snapshots are only RAM candidates. They become real Inventory/Dex app
     * data only when the user presses one of the manual Register buttons while the
     * matching PCG tab is confirmed active.
     */
    private fun isRecentPassiveSnapshot(
        capturedAtMs: Long
    ): Boolean {
        val ageMs = SystemClock.elapsedRealtime() - capturedAtMs
        val fresh = ageMs in 0L..RECENT_PASSIVE_SNAPSHOT_MAX_AGE_MS

        Log.d(
            "PCG_PROBE",
            "recent passive snapshot check ageMs=$ageMs " +
                    "maxAgeMs=$RECENT_PASSIVE_SNAPSHOT_MAX_AGE_MS fresh=$fresh"
        )

        return fresh
    }

    private fun getFreshPcgTabState(
        sessionKey: String,
    ): CachedPcgTabState? {
        val state = lastPcgTabStates[sessionKey] ?: return null
        val ageMs = SystemClock.elapsedRealtime() - state.capturedAtMs
        val fresh = ageMs in 0L..PCG_TAB_STATE_MAX_AGE_MS

        Log.d(
            "PCG_PROBE",
            "tab state check ageMs=$ageMs maxAgeMs=$PCG_TAB_STATE_MAX_AGE_MS fresh=$fresh " +
                    "knownActiveTab=${state.hasKnownActiveTab} " +
                    "pokedexVisible=${state.pokedexVisible} " +
                    "inventoryVisible=${state.inventoryVisible} " +
                    "anyLoadedSurface=${state.anyLoadedSurface}"
        )

        return if (fresh) state else null
    }

    /**
     * Returns the latest fresh passive Pokédex state for the current PCG session.
     */
    private fun getFreshPcgPokedexState(
        sessionKey: String,
    ): PcgPokedexState? {
        val state = lastPcgPokedexStates[sessionKey] ?: return null
        val ageMs = SystemClock.elapsedRealtime() - state.capturedAtMs
        val fresh = ageMs in 0L..PCG_POKEDEX_STATE_MAX_AGE_MS

        Log.d(
            "PCG_PROBE",
            "pokedex state check ageMs=$ageMs fresh=$fresh " +
                    "onPokedexTab=${state.onPokedexTab} " +
                    "spawnable=${state.spawnable} obtained=${state.obtained} " +
                    "otherFilterCount=${state.activeNonSpawnableFilters.size} " +
                    "valid=${state.validForMissingDexUpload}"
        )

        return if (fresh) state else null
    }

    /** The latest Pokédex page read, while it is still the page's current state. */
    private fun getFreshDexPageRead(sessionKey: String): PcgDexPageRead? {
        val latest = lastDexPageReads[sessionKey]?.latest ?: return null
        val ageMs = SystemClock.elapsedRealtime() - latest.receivedAtMs
        return latest.takeIf { ageMs in 0L..PcgAltDexReadingGate.READ_MAX_AGE_MS }
    }

    private fun dexShownLabel(read: PcgDexPageRead?): String {
        return when {
            read == null -> "none"
            read.isAltDex -> "alt_dex"
            read.isMainDex -> "main_dex"
            else -> "unknown_dex"
        }
    }

    /**
     * Keeps the latest two Pokédex page reads, and lets a waiting "Update Alt Dex" tap check
     * them.
     *
     * A read is never stored or sent anywhere by itself: only an accepted tap stores what the
     * page showed, and uploads it only as [saveManualAltDexReading] describes.
     */
    private fun handleDexPageRead(
        appContext: Context,
        accountId: String,
        profileId: String,
        profileLabel: String,
        payload: JSONObject
    ) {
        val sessionKey = pcgSessionKey(accountId)
        val read = PcgDexPageRead.fromPayload(
            payload = payload,
            receivedAtMs = SystemClock.elapsedRealtime()
        )

        val before = lastDexPageReads[sessionKey]
        lastDexPageReads[sessionKey] = DexPageReads(
            latest = read,
            previous = before?.latest,
            profileId = profileId,
            profileLabel = profileLabel
        )

        // Logged when the dex shown changes, not once a second.
        val shownBefore = dexShownLabel(before?.latest)
        val shownNow = dexShownLabel(read)
        if (shownBefore != shownNow) {
            Log.d(
                "PCG_PROBE",
                "dex page read shows=$shownNow previously=$shownBefore " +
                        "entryCount=${read.entryCount} entriesIncluded=${read.entries != null}"
            )
            notifyManualUpdateButtonStateChanged(sessionKey)
        }

        completeOrRejectPendingManualAltDexUpdate(
            appContext = appContext,
            sessionKey = sessionKey
        )

        completeOrRejectPendingManualCategoryReading(
            appContext = appContext,
            sessionKey = sessionKey
        )
    }

    /**
     * Starts reading 2 for one "Update Pokédex" tap made at [requestedAtMs]: it waits at most
     * [MANUAL_PCG_UPDATE_TIMEOUT_MS] for the page, then is accepted or refused once.
     */
    private fun armManualCategoryReading(
        appContext: Context,
        sessionKey: String,
        requestedAtMs: Long
    ) {
        pendingManualCategoryRequests[sessionKey] = PendingCategoryRequest(
            requestedAtMs = requestedAtMs,
            lastWaitReason = PcgMainDexCategoryRejection.NO_READ
        )

        Log.d(
            "PCG_PROBE",
            "manual pokedex categories reading armed timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
        )

        mainHandler.postDelayed({
            val pending = pendingManualCategoryRequests[sessionKey]
                ?.takeIf { it.requestedAtMs == requestedAtMs }
                ?: return@postDelayed

            if (pendingManualCategoryRequests.remove(sessionKey, pending)) {
                Log.d(
                    "PCG_PROBE",
                    "manual pokedex categories reading timed out " +
                            "reason=${pending.lastWaitReason.name} " +
                            "timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
                )

                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = requestedAtMs,
                    messageRes = pending.lastWaitReason.messageRes,
                    debugLabel = "pokedex_categories_timeout"
                )
            }
        }, MANUAL_PCG_UPDATE_TIMEOUT_MS)

        completeOrRejectPendingManualCategoryReading(
            appContext = appContext,
            sessionKey = sessionKey
        )
    }

    /**
     * Checks a waiting reading-2 tap against the latest page reads
     * ([PcgMainDexCategoryReadingGate]).
     *
     * It accepts at most one reading per tap, and the tap ends when it is accepted or
     * refused. It never changes the page, sends anything to PCG or chat, or retries a tap.
     */
    private fun completeOrRejectPendingManualCategoryReading(
        appContext: Context,
        sessionKey: String
    ) {
        val pending = pendingManualCategoryRequests[sessionKey] ?: return

        val tabState = getFreshPcgTabState(sessionKey = sessionKey)
        if (tabState != null && tabState.hasKnownActiveTab && !tabState.isPokedexConfirmedActive) {
            if (pendingManualCategoryRequests.remove(sessionKey, pending)) {
                Log.d(
                    "PCG_PROBE",
                    "manual pokedex categories rejected " +
                            "reason=${PcgMainDexCategoryRejection.WRONG_TAB.name}"
                )
                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = pending.requestedAtMs,
                    messageRes = PcgMainDexCategoryRejection.WRONG_TAB.messageRes,
                    debugLabel = "pokedex_categories_wrong_tab_from_tab_state"
                )
            }
            return
        }

        if (tabState?.isPokedexConfirmedActive != true) {
            // The tab is not known yet; the window keeps the tap alive until it is.
            return
        }

        val reads = lastDexPageReads[sessionKey]
        val speciesIndex = runCatching {
            PokemonTypeDex.mainDexSpeciesIndex(appContext)
        }.getOrNull()

        when (
            val decision = PcgMainDexCategoryReadingGate.evaluate(
                latest = reads?.latest,
                previous = reads?.previous,
                nowMs = SystemClock.elapsedRealtime(),
                speciesIndex = speciesIndex
            )
        ) {
            is PcgMainDexCategoryGateDecision.Accept -> {
                if (reads != null && pendingManualCategoryRequests.remove(sessionKey, pending)) {
                    saveManualCategoryReading(
                        appContext = appContext,
                        profileId = reads.profileId,
                        profileLabel = reads.profileLabel,
                        decision = decision,
                        requestedAtMs = pending.requestedAtMs
                    )
                }
            }

            is PcgMainDexCategoryGateDecision.Reject -> {
                if (pendingManualCategoryRequests.remove(sessionKey, pending)) {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex categories rejected reason=${decision.reason.name}"
                    )
                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = pending.requestedAtMs,
                        messageRes = decision.reason.messageRes,
                        debugLabel = "pokedex_categories_${decision.reason.name.lowercase()}"
                    )
                }
            }

            is PcgMainDexCategoryGateDecision.Wait -> {
                if (decision.reason != pending.lastWaitReason) {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex categories still pending reason=${decision.reason.name}"
                    )
                }
                pendingManualCategoryRequests.replace(
                    sessionKey,
                    pending,
                    pending.copy(lastWaitReason = decision.reason)
                )
            }
        }
    }

    /**
     * Stores one accepted reading 2 for [profileId] on this phone, replacing only the
     * categories it read ([PcgPokedexCategorySnapshotStore]), then sends it once to
     * `/upload_dex_categories` ([PcgDexCategoriesUploader]) and shows one message with the
     * result. Store 1, the Spawnable reading, is not written, and `/upload_dex_list` is not
     * called. A failed upload is reported, never retried or queued.
     */
    private fun saveManualCategoryReading(
        appContext: Context,
        profileId: String,
        profileLabel: String,
        decision: PcgMainDexCategoryGateDecision.Accept,
        requestedAtMs: Long
    ) {
        val readAtMs = System.currentTimeMillis()
        val stored = PcgPokedexCategorySnapshotStore.saveReading(
            context = appContext,
            profileId = profileId,
            missingByCategory = decision.missingByCategory,
            readAtMs = readAtMs
        )

        if (stored == null) {
            Log.w("PCG_PROBE", "manual pokedex categories reading not stored because the profile is blank")
            showManualUpdateResultToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                messageRes = PcgMainDexCategoryRejection.PAGE_UNREADABLE.messageRes,
                debugLabel = "pokedex_categories_no_profile"
            )
            return
        }

        val read = decision.missingByCategory
        Log.d(
            "PCG_PROBE",
            "manual pokedex categories reading accepted " +
                    "starters=${read[MainDexCategory.STARTERS]?.size ?: "-"} " +
                    "legendaries=${read[MainDexCategory.LEGENDARIES]?.size ?: "-"}"
        )

        val categoriesLabel = appContext.getString(
            when {
                MainDexCategory.STARTERS in read && MainDexCategory.LEGENDARIES in read ->
                    R.string.pcg_pokedex_category_both
                MainDexCategory.STARTERS in read -> R.string.pcg_pokedex_category_starters
                else -> R.string.pcg_pokedex_category_legendaries
            }
        )

        val upload = PcgDexCategoriesUpload(
            profileId = profileId,
            profileLabel = profileLabel,
            readAtMs = readAtMs,
            missingByCategory = read
        )
        val uploader = PcgDexCategoriesUploader(
            urlString = appContext.getString(R.string.dex_categories_upload_url),
            sessions = BackendSessionStore(appContext),
            transport = HttpBackendJsonTransport,
            log = AndroidOwedWorkLog("FCM_REGISTER")
        )
        thread(start = true, name = "dex-categories-upload") {
            val result = uploader.send(upload)
            val messageRes = if (result == PcgDexCategoriesUploadResult.Stored) {
                R.string.pcg_pokedex_categories_updated_and_sent
            } else {
                R.string.pcg_pokedex_categories_upload_failed
            }
            showManualUpdateResultTextToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                text = appContext.getString(messageRes, categoriesLabel, decision.missingCount),
                debugLabel = when (result) {
                    PcgDexCategoriesUploadResult.Stored -> "pokedex_categories_upload_stored"
                    PcgDexCategoriesUploadResult.Failed -> "pokedex_categories_upload_failed"
                    PcgDexCategoriesUploadResult.NotSent -> "pokedex_categories_upload_not_sent"
                }
            )
        }
    }

    /**
     * Checks a waiting "Update Alt Dex" tap against the latest page reads.
     *
     * It accepts at most one reading per tap, and the tap ends when it is accepted or
     * refused. It never changes the page, sends anything to PCG or chat, or retries a tap.
     */
    private fun completeOrRejectPendingManualAltDexUpdate(
        appContext: Context,
        sessionKey: String
    ) {
        val pending = pendingManualAltDexRequests[sessionKey] ?: return

        val tabState = getFreshPcgTabState(sessionKey = sessionKey)
        if (tabState != null && tabState.hasKnownActiveTab && !tabState.isPokedexConfirmedActive) {
            if (pendingManualAltDexRequests.remove(sessionKey, pending)) {
                Log.d("PCG_PROBE", "manual alt dex rejected reason=${PcgAltDexRejection.WRONG_TAB.name}")
                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = pending.requestedAtMs,
                    messageRes = PcgAltDexRejection.WRONG_TAB.messageRes,
                    debugLabel = "alt_dex_wrong_tab_from_tab_state"
                )
            }
            return
        }

        if (tabState?.isPokedexConfirmedActive != true) {
            // The tab is not known yet; the window keeps the tap alive until it is.
            return
        }

        val reads = lastDexPageReads[sessionKey]
        when (
            val decision = PcgAltDexReadingGate.evaluate(
                latest = reads?.latest,
                previous = reads?.previous,
                nowMs = SystemClock.elapsedRealtime()
            )
        ) {
            is PcgAltDexGateDecision.Accept -> {
                if (reads != null && pendingManualAltDexRequests.remove(sessionKey, pending)) {
                    saveManualAltDexReading(
                        appContext = appContext,
                        profileId = reads.profileId,
                        profileLabel = reads.profileLabel,
                        forms = decision.forms,
                        requestedAtMs = pending.requestedAtMs
                    )
                }
            }

            is PcgAltDexGateDecision.Reject -> {
                if (pendingManualAltDexRequests.remove(sessionKey, pending)) {
                    Log.d("PCG_PROBE", "manual alt dex rejected reason=${decision.reason.name}")
                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = pending.requestedAtMs,
                        messageRes = decision.reason.messageRes,
                        debugLabel = "alt_dex_${decision.reason.name.lowercase()}"
                    )
                }
            }

            is PcgAltDexGateDecision.Wait -> {
                if (decision.reason != pending.lastWaitReason) {
                    Log.d("PCG_PROBE", "manual alt dex still pending reason=${decision.reason.name}")
                }
                pendingManualAltDexRequests.replace(
                    sessionKey,
                    pending,
                    pending.copy(lastWaitReason = decision.reason)
                )
            }
        }
    }

    /**
     * Stores one accepted alt-dex reading for [profileId], then uploads its missing forms when
     * Missing Alt Dex form alerts are on for the profile and confirmed by the backend
     * (`docs/design-alt-dex-alert.md`, *a* and *f*).
     *
     * With the category off nothing leaves the phone and the toast is today's. With it on but
     * not confirmed - after a 409 `alt_dex_alerts_off`, say - nothing is sent and the user is
     * sent to the bell menu, whose OK sends the selection and then the upload. One reading sends
     * at most one upload, never retried and never queued.
     */
    private fun saveManualAltDexReading(
        appContext: Context,
        profileId: String,
        profileLabel: String,
        forms: List<PcgAltDexForm>,
        requestedAtMs: Long
    ) {
        val knownForms = runCatching {
            PcgAltDexKnownForms.load(appContext)
        }.getOrElse { error ->
            // Without the bundled list, forms never listed stay "?" rather than "obtained".
            Log.w(
                "PCG_PROBE",
                "bundled alt dex forms unreadable errorType=${DiagnosticError.typeOf(error)}"
            )
            emptyList()
        }

        val snapshot = PcgAltDexSnapshotStore.saveReading(
            context = appContext,
            profileId = profileId,
            knownForms = knownForms,
            listed = forms
        )

        if (snapshot == null) {
            Log.w("PCG_PROBE", "manual alt dex reading not stored because the profile is blank")
            showManualUpdateResultToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                messageRes = PcgAltDexRejection.PAGE_UNREADABLE.messageRes,
                debugLabel = "alt_dex_no_profile"
            )
            return
        }

        val bundledKeys = knownForms.mapTo(HashSet(), PcgAltDexForm::key)
        val obtainedKeys = snapshot.obtainedKeys()
        Log.d(
            "PCG_PROBE",
            "manual alt dex reading accepted listed=${forms.size} " +
                    "obtained=${snapshot.obtained.size} bundled=${knownForms.size} " +
                    "listedNotBundled=${forms.count { it.key !in bundledKeys }} " +
                    "obtainedListedAgain=${forms.count { it.key in obtainedKeys }}"
        )

        val altDexAlerts = PcgAltDexAlertSync.forContext(appContext)
        when (altDexAlerts.decideAfterReading(profileId)) {
            PcgAltDexAfterReadingDecision.CATEGORY_OFF ->
                showManualUpdateResultTextToastOnMain(
                    appContext = appContext,
                    requestedAtMs = requestedAtMs,
                    text = appContext.getString(R.string.pcg_alt_dex_updated, forms.size),
                    debugLabel = "alt_dex_accepted"
                )

            PcgAltDexAfterReadingDecision.NOT_CONFIRMED -> {
                Log.d("PCG_PROBE", "alt dex upload skipped: alerts not confirmed by the server")
                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = requestedAtMs,
                    messageRes = PcgAltDexAlertSync.notConfirmedMessage,
                    debugLabel = "alt_dex_alerts_not_confirmed"
                )
            }

            PcgAltDexAfterReadingDecision.UPLOAD -> {
                val upload = PcgAltDexAlertUpload.of(profileId, profileLabel, snapshot)
                thread(start = true, name = "alt-dex-upload") {
                    val outcome = altDexAlerts.uploadAfterReading(upload)
                    val messageRes = PcgAltDexAlertSync.messageFor(outcome)
                        ?: R.string.pcg_alt_dex_updated
                    showManualUpdateResultTextToastOnMain(
                        appContext = appContext,
                        requestedAtMs = requestedAtMs,
                        text = appContext.getString(messageRes, forms.size),
                        debugLabel = "alt_dex_upload_${outcome.name.lowercase()}"
                    )
                }
            }
        }
    }

    /**
     * Stores the latest passive Pokédex state and completes/rejects pending manual
     * Pokédex updates when the state is clear enough.
     */
    private fun handlePcgPokedexState(
        appContext: Context,
        accountId: String,
        payload: JSONObject
    ) {
        val sessionKey = pcgSessionKey(accountId)
        val state = PcgPokedexState.fromPayload(
            payload = payload,
            capturedAtMs = SystemClock.elapsedRealtime()
        )

        lastPcgPokedexStates[sessionKey] = state


        if (!state.validForMissingDexUpload) {
            /*
             * The user may be on Pokédex, but the visible filter state is not valid
             * for the missing-dex upload. Drop the cached Pokédex candidate so a
             * previously valid Spawnable-only snapshot cannot be reused after the
             * visible filters changed.
             */
            val removedSnapshot = lastPokedexSnapshots.remove(sessionKey)

            if (removedSnapshot != null) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated cached pokedex snapshot because passive state is not uploadable " +
                            "onPokedexTab=${state.onPokedexTab} spawnable=${state.spawnable} " +
                            "otherFilterCount=${state.activeNonSpawnableFilters.size}"
                )
            }
        }

        Log.d(
            "PCG_PROBE",
            "pokedex state updated valid=${state.validForMissingDexUpload} " +
                    "onPokedexTab=${state.onPokedexTab} " +
                    "spawnable=${state.spawnable} " +
                    "obtained=${state.obtained} " +
                    "otherFilterCount=${state.activeNonSpawnableFilters.size}"
        )

        completeOrRejectPendingManualPokedexUpdateFromState(
            appContext = appContext,
            sessionKey = sessionKey,
            state = state
        )
    }

    /**
     * Handles a pending manual Register Pokédex request using the passive filter state.
     *
     * If the user is on the wrong tab, Android shows the existing wrong-tab message.
     * If the user is on Pokédex but filters are not Spawnable-only, Android shows a
     * filter-specific hint. If the state is valid, Android waits for a fresh snapshot
     * or consumes an already cached one.
     */
    private fun completeOrRejectPendingManualPokedexUpdateFromState(
        appContext: Context,
        sessionKey: String,
        state: PcgPokedexState
    ) {
        if (!pendingManualPokedexRequests.containsKey(sessionKey)) {
            return
        }

        when {
            !state.onPokedexTab -> {
                val removedAtMs = pendingManualPokedexRequests.remove(sessionKey)
                if (removedAtMs != null) {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex rejected because passive state says tab is not Pokédex"
                    )

                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = removedAtMs,
                        messageRes = R.string.pcg_pokedex_wrong_tab,
                        debugLabel = "pokedex_wrong_tab_from_state"
                    )
                }
            }

            PcgManualPokedexRouting.forWaitingTap(
                contentState = state.routingView,
                latestDexRead = lastDexPageReads[sessionKey]?.latest,
                nowMs = SystemClock.elapsedRealtime()
            ) == PcgManualPokedexRoute.CATEGORY_READING -> {
                // Hand the same tap to reading 2 instead of refusing it (forWaitingTap).
                val removedAtMs = pendingManualPokedexRequests.remove(sessionKey)
                if (removedAtMs != null) {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex handed to the Starters/Legendaries reading"
                    )
                    armManualCategoryReading(
                        appContext = appContext,
                        sessionKey = sessionKey,
                        requestedAtMs = removedAtMs
                    )
                }
            }

            state.needsSpawnableOnlyHint -> {
                val removedAtMs = pendingManualPokedexRequests.remove(sessionKey)
                if (removedAtMs != null) {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex rejected because Spawnable-only filter is required " +
                                "otherFilterCount=${state.activeNonSpawnableFilters.size}"
                    )

                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = removedAtMs,
                        messageRes = R.string.pcg_pokedex_spawnable_only_required,
                        debugLabel = "pokedex_spawnable_only_required_from_state"
                    )
                }
            }

            state.validForMissingDexUpload -> {
                val snapshot = lastPokedexSnapshots[sessionKey]

                if (
                    snapshot != null &&
                    isRecentPassiveSnapshot(
                        capturedAtMs = snapshot.capturedAtMs
                    ) &&
                    consumeManualUpdateRequest(
                        sessionKey = sessionKey,
                        pendingRequests = pendingManualPokedexRequests,
                        debugLabel = "pokedex"
                    )
                ) {
                    uploadManualPokedexSnapshot(
                        appContext = appContext,
                        sessionKey = sessionKey,
                        snapshot = snapshot
                    )
                } else {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex still pending; valid state received but no fresh snapshot yet"
                    )
                }
            }

            else -> {
                Log.d(
                    "PCG_PROBE",
                    "manual pokedex still pending; passive state not decisive yet"
                )
            }
        }
    }

    /**
     * Verifies that a successful Pokédex payload was captured with the Spawnable-only
     * filter state required for missing-Dex upload.
     */
    private fun isPokedexPayloadSpawnableOnly(payload: JSONObject): Boolean {
        if (!payload.optBoolean("validForMissingDexUpload", false)) {
            return false
        }

        val filters = payload.optJSONObject("filters") ?: return false
        val spawnable = filters.optBoolean("spawnable", false)
        val obtained = filters.optBoolean("obtained", true)
        val activeNonSpawnableFilters = filters.optJSONArray("activeNonSpawnableFilters")

        val hasOtherFilters =
            activeNonSpawnableFilters != null && activeNonSpawnableFilters.length() > 0

        return spawnable && !obtained && !hasOtherFilters
    }

    private fun handlePcgTabState(
        appContext: Context,
        accountId: String,
        payload: JSONObject
    ) {
        val sessionKey = pcgSessionKey(accountId)

        val state = CachedPcgTabState(
            activeTab = payload.optString("activeTab", "unknown"),
            pokedexVisible = payload.optBoolean("pokedexVisible", false),
            inventoryVisible = payload.optBoolean("inventoryVisible", false),
            anyLoadedSurface = payload.optBoolean("anyLoadedSurface", false),
            capturedAtMs = SystemClock.elapsedRealtime()
        )

        lastPcgTabStates[sessionKey] = state

        invalidateCachedSnapshotsForHiddenTabs(
            sessionKey = sessionKey,
            state = state
        )

        Log.d(
            "PCG_PROBE",
            "tab state updated knownActiveTab=${state.hasKnownActiveTab} " +
                    "pokedexVisible=${state.pokedexVisible} " +
                    "inventoryVisible=${state.inventoryVisible} " +
                    "anyLoadedSurface=${state.anyLoadedSurface}"
        )

        completeOrRejectPendingManualUpdatesFromTabState(
            appContext = appContext,
            sessionKey = sessionKey,
            state = state
        )
        completeOrRejectPendingManualAltDexUpdate(
            appContext = appContext,
            sessionKey = sessionKey
        )
        notifyManualUpdateButtonStateChanged(sessionKey)
        scheduleManualUpdateButtonStateExpiry(sessionKey)
    }

    /**
     * Records a confirmed PCG tab state from a strong surface-specific signal.
     *
     * This is used when a probe has direct evidence of the active PCG surface:
     * - Inventory is confirmed when the Inventory ball grid is successfully read.
     * - Pokédex is confirmed when the Pokédex probe reports that the Pokédex tab is active.
     *
     * Keeping this centralized prevents passive snapshots from becoming the UI
     * source of truth directly. Snapshots remain data candidates; this method only
     * records "where we are" inside PCG.
     */
    private fun recordConfirmedPcgTabState(
        appContext: Context,
        sessionKey: String,
        activeTab: String,
        source: String
    ) {
        val state = CachedPcgTabState(
            activeTab = activeTab,
            pokedexVisible = activeTab == "pokedex",
            inventoryVisible = activeTab == "inventory",
            anyLoadedSurface = true,
            capturedAtMs = SystemClock.elapsedRealtime()
        )

        val previousState = lastPcgTabStates[sessionKey]
        lastPcgTabStates[sessionKey] = state

        invalidateCachedSnapshotsForHiddenTabs(
            sessionKey = sessionKey,
            state = state
        )

        Log.d(
            "PCG_PROBE",
            "confirmed PCG tab state from $source " +
                    "activeTabChanged=${previousState?.activeTab != state.activeTab} " +
                    "knownActiveTab=${state.hasKnownActiveTab} " +
                    "inventoryVisible=${state.inventoryVisible} " +
                    "pokedexVisible=${state.pokedexVisible}"
        )

        completeOrRejectPendingManualUpdatesFromTabState(
            appContext = appContext,
            sessionKey = sessionKey,
            state = state
        )

        notifyManualUpdateButtonStateChanged(sessionKey)
        scheduleManualUpdateButtonStateExpiry(sessionKey)
    }

    /**
    *Invalidates cached passive snapshots when the active PCG surface changes.
    *
    * A snapshot belongs to the tab that produced it. If the user moves to another
    * known tab, that snapshot must not be reused for a later manual update.
    *
    * Passive snapshots are only RAM candidates. They become real app data only
    * when the user presses one of the manual Register buttons.
    */
    private fun invalidateCachedSnapshotsForHiddenTabs(
        sessionKey: String,
        state: CachedPcgTabState
    ) {
        if (!state.anyLoadedSurface) {
            /*
             * No usable PCG surface is currently loaded or visible. Both candidates
             * are stale by definition and must not survive this state.
             */
            val removedInventory = lastInventorySnapshots.remove(sessionKey)
            val removedPokedex = lastPokedexSnapshots.remove(sessionKey)

            if (removedInventory != null || removedPokedex != null) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated all cached PCG snapshots because no PCG surface is loaded"
                )
            }

            return
        }

        if (!state.hasKnownActiveTab) {
            /*
             * PCG is loaded, but the active tab cannot be identified yet. Keep the
             * current candidates instead of deleting them aggressively.
             *
             * They are still protected by the short freshness check before any
             * manual Register action can reuse them.
             */
            Log.d(
                "PCG_PROBE",
                "skip snapshot invalidation because active tab is unknown " +
                        "inventoryVisible=${state.inventoryVisible} " +
                        "pokedexVisible=${state.pokedexVisible}"
            )
            return
        }

        if (state.shouldInvalidateInventorySnapshot) {
            val removed = lastInventorySnapshots.remove(sessionKey)

            if (removed != null) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated cached inventory snapshot because another tab is active"
                )
            }
        }

        if (state.shouldInvalidatePokedexSnapshot) {
            val removed = lastPokedexSnapshots.remove(sessionKey)

            if (removed != null) {
                Log.d(
                    "PCG_PROBE",
                    "invalidated cached pokedex snapshot because another tab is active"
                )
            }
        }
    }

    private fun completeOrRejectPendingManualUpdatesFromTabState(
        appContext: Context,
        sessionKey: String,
        state: CachedPcgTabState
    ) {
        if (state.activeTab == "unknown" && !state.anyLoadedSurface) {
            return
        }

        if (pendingManualInventoryRequests.containsKey(sessionKey)) {
            when {
                state.isInventoryActive -> {
                    val snapshot = lastInventorySnapshots[sessionKey]

                    if (
                        snapshot != null &&
                        isRecentPassiveSnapshot(
                            capturedAtMs = snapshot.capturedAtMs
                        ) &&
                        consumeManualUpdateRequest(
                            sessionKey = sessionKey,
                            pendingRequests = pendingManualInventoryRequests,
                            debugLabel = "inventory"
                        )
                    ) {
                        saveManualInventorySnapshot(
                            appContext = appContext,
                            snapshot = snapshot
                        )
                    }
                }

                state.activeTab == "pokedex" -> {
                    val removedAtMs = pendingManualInventoryRequests.remove(sessionKey)
                    if (removedAtMs != null) {
                        Log.d(
                            "PCG_PROBE",
                            "manual inventory rejected because active tab is Pokédex"
                        )

                        showManualUpdateResultToastOnMain(
                            appContext = appContext,
                            requestedAtMs = removedAtMs,
                            messageRes = R.string.pcg_inventory_wrong_tab,
                            debugLabel = "inventory_wrong_tab_from_tab_state"
                        )
                    }
                }

                else -> {
                    Log.d(
                        "PCG_PROBE",
                        "manual inventory still pending because active tab is unknown"
                    )
                }
            }
        }

        if (pendingManualPokedexRequests.containsKey(sessionKey)) {
            when {
                state.isPokedexActive -> {
                    val snapshot = lastPokedexSnapshots[sessionKey]

                    if (
                        snapshot != null &&
                        isRecentPassiveSnapshot(
                            capturedAtMs = snapshot.capturedAtMs
                        ) &&
                        consumeManualUpdateRequest(
                            sessionKey = sessionKey,
                            pendingRequests = pendingManualPokedexRequests,
                            debugLabel = "pokedex"
                        )
                    ) {
                        uploadManualPokedexSnapshot(
                            appContext = appContext,
                            sessionKey = sessionKey,
                            snapshot = snapshot
                        )
                    }
                }

                state.activeTab == "inventory" -> {
                    val removedAtMs = pendingManualPokedexRequests.remove(sessionKey)
                    if (removedAtMs != null) {
                        Log.d(
                            "PCG_PROBE",
                            "manual pokedex rejected because active tab is Inventory"
                        )

                        showManualUpdateResultToastOnMain(
                            appContext = appContext,
                            requestedAtMs = removedAtMs,
                            messageRes = R.string.pcg_pokedex_wrong_tab,
                            debugLabel = "pokedex_wrong_tab_from_tab_state"
                        )
                    }
                }

                else -> {
                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex still pending because active tab is unknown"
                    )
                }
            }
        }
    }

    private fun consumeManualUpdateRequest(
        sessionKey: String,
        pendingRequests: ConcurrentHashMap<String, Long>,
        debugLabel: String
    ): Boolean {
        val requestedAtMs = pendingRequests[sessionKey] ?: return false
        val ageMs = SystemClock.elapsedRealtime() - requestedAtMs

        if (ageMs > MANUAL_PCG_UPDATE_TIMEOUT_MS) {
            pendingRequests.remove(sessionKey, requestedAtMs)

            Log.d(
                "PCG_PROBE",
                "ignore expired manual $debugLabel snapshot ageMs=$ageMs"
            )

            return false
        }

        pendingRequests.remove(sessionKey, requestedAtMs)

        Log.d(
            "PCG_PROBE",
            "manual $debugLabel snapshot accepted ageMs=$ageMs"
        )

        return true
    }

    private fun handleManualWrongTabMessage(
        appContext: Context,
        accountId: String,
        pendingRequests: ConcurrentHashMap<String, Long>,
        @StringRes messageRes: Int,
        debugLabel: String
    ) {
        val sessionKey = pcgSessionKey(accountId)
        val requestedAtMs = pendingRequests.remove(sessionKey)

        if (requestedAtMs == null) {
            Log.d(
                "PCG_PROBE",
                "ignore $debugLabel wrong-tab message because no manual request is pending"
            )
            return
        }

        val ageMs = SystemClock.elapsedRealtime() - requestedAtMs

        Log.d(
            "PCG_PROBE",
            "manual $debugLabel wrong-tab message accepted ageMs=$ageMs"
        )

        showManualUpdateResultToastOnMain(
            appContext = appContext,
            requestedAtMs = requestedAtMs,
            messageRes = messageRes,
            debugLabel = debugLabel
        )
    }

    private fun normalizeExtractedPokemonName(raw: String?): String {
        return raw
            ?.replace("🔒", "")
            ?.trim()
            .orEmpty()
    }

    private fun jsonArrayToWantedPokemonList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()

        val out = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val cleaned = normalizeExtractedPokemonName(arr.optString(i, null))
            if (cleaned.isNotBlank()) {
                out.add(cleaned)
            }
        }

        return out.distinct()
    }

    private fun rawArrayLockedCount(arr: JSONArray?): Int {
        if (arr == null) return 0

        var count = 0
        for (i in 0 until arr.length()) {
            val value = arr.optString(i, "")
            if (value.contains("🔒")) {
                count++
            }
        }

        return count
    }

    private fun shouldRejectAsClearlyBrokenSnapshot(
        rawNames: JSONArray?,
        wantedPokemon: List<String>
    ): Boolean {
        if (wantedPokemon.isEmpty()) {
            return true
        }

        if (rawArrayLockedCount(rawNames) > 0) {
            return true
        }

        return false
    }

    private fun handleMissingSpawnableExtract(
        appContext: Context,
        accountId: String,
        profileId: String,
        profileLabel: String,
        payload: JSONObject
    ) {
        val ok = payload.optBoolean("ok", false)
        val sessionKey = pcgSessionKey(accountId)
        if (!ok) {
            lastPokedexSnapshots.remove(sessionKey)

            Log.w(
                "PCG_PROBE",
                "pokedex extract failed; cached pokedex snapshot invalidated"
            )
            return
        }

        if (!isPokedexPayloadSpawnableOnly(payload)) {
            lastPokedexSnapshots.remove(sessionKey)

            Log.w(
                "PCG_PROBE",
                "reject pokedex snapshot because it was not captured with Spawnable-only filters"
            )

            return
        }

        val rawNames = when {
            payload.has("wantedPokemon") -> payload.optJSONArray("wantedPokemon")
            payload.has("names") -> payload.optJSONArray("names")
            else -> null
        }

        val wantedPokemon = jsonArrayToWantedPokemonList(rawNames)
        val payloadCount = payload.optInt("count", -1)
        val lockedCount = rawArrayLockedCount(rawNames)

        Log.d(
            "PCG_PROBE",
            "pokedex extract success wantedCount=${wantedPokemon.size} " +
                    "payloadCount=$payloadCount lockedCount=$lockedCount"
        )

        if (shouldRejectAsClearlyBrokenSnapshot(rawNames, wantedPokemon)) {
            Log.w(
                "PCG_PROBE",
                "reject suspicious pokedex snapshot wantedCount=${wantedPokemon.size} " +
                        "payloadCount=$payloadCount lockedCount=$lockedCount"
            )
            return
        }



        val snapshot = CachedPokedexSnapshot(
            profileId = profileId,
            profileLabel = profileLabel,
            wantedPokemon = wantedPokemon,
            capturedAtMs = SystemClock.elapsedRealtime()
        )

        lastPokedexSnapshots[sessionKey] = snapshot

        if (!consumeManualUpdateRequest(
                sessionKey = sessionKey,
                pendingRequests = pendingManualPokedexRequests,
                debugLabel = "pokedex"
            )
        ) {
            Log.d(
                "PCG_PROBE",
                "pokedex snapshot cached but not uploaded because no manual request is pending " +
                        "count=${wantedPokemon.size}"
            )
            return
        }

        uploadManualPokedexSnapshot(
            appContext = appContext,
            sessionKey = sessionKey,
            snapshot = snapshot
        )
    }

    private fun handleInventoryBallExtract(
        appContext: Context,
        accountId: String,
        profileId: String,
        profileLabel: String,
        payload: JSONObject
    ) {
        val sessionKey = pcgSessionKey(accountId)

        val tabState = getFreshPcgTabState(
            sessionKey = sessionKey,
        )

        if (tabState != null && tabState.hasKnownActiveTab && !tabState.isInventoryActive) {
            /*
             * A late Inventory extract can arrive after the user has already moved
             * to another PCG tab. Do not let that late message refresh the Inventory
             * candidate, otherwise the manual Register button could reuse data from
             * a surface that is no longer visible.
             */
            lastInventorySnapshots.remove(sessionKey)

            Log.d(
                "PCG_PROBE",
                "inventory extract ignored because active tab is not Inventory"
            )

            return
        }

        val ok = payload.optBoolean("ok", false)

        if (!ok) {
            /*
             * The Inventory surface is either known to be active or the active tab
             * is not known yet. In both cases, a failed extract should not leave an
             * old Inventory candidate available for immediate manual reuse.
             */
            lastInventorySnapshots.remove(sessionKey)

            Log.w(
                "PCG_PROBE",
                "inventory extract failed; cached inventory snapshot invalidated"
            )
            return
        }

        val balls = jsonArrayToInventoryBallList(payload.optJSONArray("balls"))
        if (balls.isEmpty()) {
            /*
             * Empty Inventory reads are not valid candidates. If the Inventory tab
             * is confirmed active, drop the previous candidate too: the latest DOM
             * read did not produce usable inventory data.
             */
            if (tabState?.isInventoryActive == true) {
                lastInventorySnapshots.remove(sessionKey)
            }

            Log.w(
                "PCG_PROBE",
                "inventory extract returned no usable items"
            )
            return
        }

        /*
         * Do not update the UI tab state from an Inventory extract.
         *
         * Extracts are data candidates; the manual update buttons are controlled only
         * by the explicit pcg_tab_state DOM signal so they can turn off immediately
         * when the selected PCG tab changes.
         */

        /*
         * A successful Inventory extraction is strong evidence that the current PCG
         * surface is Inventory. This updates the shared tab-state source of truth.
         *
         * Snapshot invalidation for the opposite tab is handled centrally by
         * recordConfirmedPcgTabState(...), through invalidateCachedSnapshotsForHiddenTabs(...).
         */



        val snapshot = CachedInventorySnapshot(
            profileId = profileId,
            profileLabel = profileLabel,
            balls = balls,
            capturedAtMs = SystemClock.elapsedRealtime()
        )

        /*
         * This is still only a passive candidate. It becomes real saved Inventory
         * data only if the user has pressed Register Inventory, either just before
         * this snapshot arrived or while this snapshot is still recent.
         */
        lastInventorySnapshots[sessionKey] = snapshot

        if (!consumeManualUpdateRequest(
                sessionKey = sessionKey,
                pendingRequests = pendingManualInventoryRequests,
                debugLabel = "inventory"
            )
        ) {
            Log.d(
                "PCG_PROBE",
                "inventory snapshot cached but not saved because no manual request is pending " +
                        "itemTypeCount=${balls.size}"
            )
            return
        }

        saveManualInventorySnapshot(
            appContext = appContext,
            snapshot = snapshot
        )

        Log.d(
            "PCG_PROBE",
            "inventory extract success itemTypeCount=${balls.size}"
        )
    }

    private fun jsonArrayToInventoryBallList(arr: JSONArray?): List<InventoryBallItem> {
        if (arr == null) return emptyList()

        val out = ArrayList<InventoryBallItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue

            val ballId = obj.optString("ballId").trim()
            val name = obj.optString("name").trim()
            val count = obj.optInt("count", -1)

            if (ballId.isBlank() || name.isBlank() || count < 0) continue

            out.add(
                InventoryBallItem(
                    ballId = ballId,
                    name = name,
                    count = count
                )
            )
        }

        return out
    }

    private fun installPcgProbeExtension(
        appContext: Context,
        runtime: GeckoRuntime,
        session: GeckoSession,
        profileId: String,
        profileLabel: String,
        accountId: String
    ) {
        runtime.webExtensionController
            .ensureBuiltIn("resource://android/assets/pcg_probe/", PCG_EXT_ID)
            .accept(
                { ext ->
                    val extension = ext ?: run {
                        Log.e("PCG_PROBE", "Extension install returned null")
                        CrashReporting.recordFailure(
                            "$MARKER_EXTENSION_INSTALL_FAILED reason=null_extension"
                        )
                        return@accept
                    }

                    Log.d("PCG_PROBE", "Extension ready")

                    Handler(Looper.getMainLooper()).post {
                        session.webExtensionController.setMessageDelegate(
                            extension,
                            object : WebExtension.MessageDelegate {
                                override fun onMessage(
                                    nativeApp: String,
                                    message: Any,
                                    sender: WebExtension.MessageSender
                                ): GeckoResult<Any>? {
                                    try {
                                        val json = messageToJsonObject(message) ?: run {
                                            Log.w(
                                                "PCG_PROBE",
                                                "Unable to parse WebExtension message"
                                            )
                                            return null
                                        }

                                        Log.d("PCG_PROBE", "WebExtension message parsed")

                                        if (nativeApp != PCG_NATIVE_APP) {
                                            Log.d(
                                                "PCG_PROBE",
                                                "ignored: native application mismatch"
                                            )
                                            return null
                                        }

                                        if (sender.environmentType != WebExtension.MessageSender.ENV_TYPE_CONTENT_SCRIPT) {
                                            Log.d(
                                                "PCG_PROBE",
                                                "ignored: sender is not content script"
                                            )
                                            return null
                                        }

                                        val type = json.optString("type")
                                        val payload = json.optJSONObject("payload") ?: JSONObject()

                                        when (type) {
                                            "pcg_probe_boot_debug" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "probe boot diagnostic received"
                                                )
                                            }

                                            "pcg_content_absolute_boot" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "content probe boot received"
                                                )
                                            }

                                            "pcg_inventory_absolute_boot" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "inventory probe boot received"
                                                )
                                            }

                                            "pcg_probe_boot" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "probe boot hasFrame=${payload.optJSONObject("frame") != null}"
                                                )
                                            }

                                            "pcg_probe_found_pokedex" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "pokedex found filterCount=${payload.optJSONArray("filterTexts")?.length() ?: 0}"
                                                )
                                            }

                                            "pcg_probe_filters_applied" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "filters applied spawnable=${payload.optBoolean("spawnableState")} obtained=${payload.optBoolean("obtainedState")}"
                                                )
                                            }

                                            "pcg_pokedex_state" -> {
                                                handlePcgPokedexState(
                                                    appContext = appContext,
                                                    accountId = accountId,
                                                    payload = payload
                                                )
                                            }

                                            "pcg_probe_progress" -> {
                                                Log.d(
                                                    "PCG_PROBE",
                                                    "progress " +
                                                            "step=${payload.optInt("step", -1)} " +
                                                            "collected=${payload.optInt("collected", -1)} " +
                                                            "scrollTop=${payload.optInt("scrollTop", -1)}/" +
                                                            payload.optInt("scrollHeight", -1)
                                                )
                                            }

                                            TYPE_PCG_TAB_STATE -> {
                                                handlePcgTabState(
                                                    appContext = appContext,
                                                    accountId = accountId,
                                                    payload = payload
                                                )
                                            }

                                            TYPE_PCG_DEX_PAGE_READ -> {
                                                handleDexPageRead(
                                                    appContext = appContext,
                                                    accountId = accountId,
                                                    profileId = profileId,
                                                    profileLabel = profileLabel,
                                                    payload = payload
                                                )
                                            }

                                            TYPE_PCG_INVENTORY_WRONG_TAB -> {
                                                Log.d("PCG_PROBE", "ignored JavaScript inventory wrong-tab signal")
                                            }

                                            TYPE_PCG_POKEDEX_WRONG_TAB -> {
                                                Log.d("PCG_PROBE", "ignored JavaScript pokedex wrong-tab signal")
                                            }

                                            "pcg_missing_spawnable_extract" -> {
                                                handleMissingSpawnableExtract(
                                                    appContext = appContext,
                                                    accountId = accountId,
                                                    profileId = profileId,
                                                    profileLabel = profileLabel,
                                                    payload = payload
                                                )
                                            }

                                            "pcg_inventory_ball_extract" -> {
                                                handleInventoryBallExtract(
                                                    appContext = appContext,
                                                    accountId = accountId,
                                                    profileId = profileId,
                                                    profileLabel = profileLabel,
                                                    payload = payload
                                                )
                                            }

                                            else -> {
                                                Log.d("PCG_PROBE", "ignored unsupported WebExtension message type")
                                            }
                                        }
                                    } catch (t: Throwable) {
                                        Log.e(
                                            "PCG_PROBE",
                                            "WebExtension message handling failed " +
                                                    "errorType=${DiagnosticError.typeOf(t)}"
                                        )
                                    }

                                    return null
                                }
                            },
                            PCG_NATIVE_APP
                        )
                    }
                },
                { error ->
                    Log.e(
                        "PCG_PROBE",
                        "Extension install failed errorType=${DiagnosticError.typeOf(error)}"
                    )
                    CrashReporting.recordFailure(
                        "$MARKER_EXTENSION_INSTALL_FAILED reason=install_error",
                        error
                    )
                }
            )

    }

    private fun getRuntime(appContext: Context): GeckoRuntime {
        val existing = runtime
        if (existing != null) return existing

        synchronized(this) {
            val again = runtime
            if (again != null) return again

            val contentBlocking = ContentBlocking.Settings.Builder()
                .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_ALL)
                .build()

            val settings = GeckoRuntimeSettings.Builder()
                .contentBlocking(contentBlocking)
                .build()

            settings.cookieBehaviorOptInPartitioning = false
            settings.cookieBehaviorOptInPartitioningPBM = false

            val rt = GeckoRuntime.create(appContext.applicationContext, settings)
            runtime = rt
            return rt
        }
    }

    private fun buildContextId(storageAccountId: String): String {
        return "acc_$storageAccountId"
    }

    fun getOrCreateSession(
        context: Context,
        sessionKey: String,
        storageAccountId: String
    ): GeckoSession {
        sessions[sessionKey]?.let { return it }

        val appContext = context.applicationContext
        val rt = getRuntime(appContext)

        val settings = GeckoSessionSettings.Builder()
            .usePrivateMode(false)
            .contextId(buildContextId(storageAccountId))
            .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
            .build()

        val session = GeckoSession(settings)
        session.open(rt)

        sessions[sessionKey] = session
        return session
    }

    fun requestManualInventoryUpdate(
        context: Context,
        accountId: String
    ): Boolean {
        val sessionKey = pcgSessionKey(accountId)

        if (!sessions.containsKey(sessionKey)) {
            Log.w(
                "PCG_PROBE",
                "manual inventory registration ignored, PCG session not ready"
            )
            return false
        }

        val appContext = context.applicationContext
        val requestedAtMs = SystemClock.elapsedRealtime()

        val tabState = getFreshPcgTabState(
            sessionKey = sessionKey,
        )

        if (tabState?.isInventoryActive != true) {
            lastInventorySnapshots.remove(sessionKey)

            Log.d(
                "PCG_PROBE",
                "manual inventory rejected because Inventory tab is not confirmed active " +
                        "knownActiveTab=${tabState?.hasKnownActiveTab == true} " +
                        "inventoryVisible=${tabState?.inventoryVisible} " +
                        "pokedexVisible=${tabState?.pokedexVisible}"
            )

            showManualUpdateResultToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                messageRes = R.string.pcg_inventory_wrong_tab,
                debugLabel = "inventory_not_confirmed_active"
            )

            return true
        }

        val cachedSnapshot = lastInventorySnapshots[sessionKey]

        if (
            cachedSnapshot != null &&
            isRecentPassiveSnapshot(
                capturedAtMs = cachedSnapshot.capturedAtMs
            )
        ) {
            Log.d(
                "PCG_PROBE",
                "manual inventory registration completed from recent passive Inventory snapshot"
            )

            saveManualInventorySnapshot(
                appContext = appContext,
                snapshot = cachedSnapshot
            )

            return true
        }

        if (cachedSnapshot != null) {
            lastInventorySnapshots.remove(sessionKey)

            Log.d(
                "PCG_PROBE",
                "stale inventory passive snapshot dropped before arming manual registration"
            )
        }

        pendingManualInventoryRequests[sessionKey] = requestedAtMs

        Log.d(
            "PCG_PROBE",
            "manual inventory registration armed; waiting for next valid recent inventory snapshot " +
                    "timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
        )

        scheduleManualUpdateTimeout(
            appContext = appContext,
            sessionKey = sessionKey,
            requestedAtMs = requestedAtMs,
            pendingRequests = pendingManualInventoryRequests,
            timeoutMessageRes = R.string.pcg_inventory_read_timeout,
            debugLabel = "inventory"
        )

        return true
    }

    /**
     * Takes one Pokédex reading for one user tap of "Update Pokédex".
     *
     * - **Reading 1**, the main dex with Spawnable alone: content.js's snapshot is stored and
     *   uploaded, exactly as before.
     * - **Reading 2**, the main dex with Spawnable off and Starters and/or Legendaries on: the
     *   tap is checked against pcg_dex_reader.js's reads ([PcgMainDexCategoryReadingGate]) and,
     *   once accepted, stored on this phone ([PcgPokedexCategorySnapshotStore]).
     *
     * One tap takes at most one reading, and never sends anything to chat or PCG.
     */
    fun requestManualPokedexUpdate(
        context: Context,
        accountId: String
    ): Boolean {
        val sessionKey = pcgSessionKey(accountId)

        if (!sessions.containsKey(sessionKey)) {
            Log.w(
                "PCG_PROBE",
                "manual pokedex registration ignored, PCG session not ready"
            )
            return false
        }

        val appContext = context.applicationContext
        val requestedAtMs = SystemClock.elapsedRealtime()

        val tabState = getFreshPcgTabState(
            sessionKey = sessionKey,
        )

        if (tabState?.isPokedexActive != true) {
            /*
             * Manual Pokédex registration requires a confirmed active Pokédex tab.
             * We do not use a fresh snapshot as a substitute for tab ownership:
             * snapshots are data candidates, while tab state is the source of truth
             * for where the user currently is inside PCG.
             */
            lastPokedexSnapshots.remove(sessionKey)

            Log.d(
                "PCG_PROBE",
                "manual pokedex rejected because Pokédex tab is not confirmed active " +
                        "knownActiveTab=${tabState?.hasKnownActiveTab == true} " +
                        "pokedexVisible=${tabState?.pokedexVisible} " +
                        "inventoryVisible=${tabState?.inventoryVisible}"
            )

            showManualUpdateResultToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                messageRes = R.string.pcg_pokedex_wrong_tab,
                debugLabel = "pokedex_not_confirmed_active"
            )

            return true
        }

        val pokedexState = getFreshPcgPokedexState(
            sessionKey = sessionKey,
        )

        // Reading 2 or today's path: decided by PcgManualPokedexRouting alone.
        val route = PcgManualPokedexRouting.forTap(
            contentState = pokedexState?.routingView,
            latestDexRead = lastDexPageReads[sessionKey]?.latest,
            nowMs = SystemClock.elapsedRealtime()
        )
        if (route == PcgManualPokedexRoute.CATEGORY_READING) {
            armManualCategoryReading(
                appContext = appContext,
                sessionKey = sessionKey,
                requestedAtMs = requestedAtMs
            )
            return true
        }

        if (pokedexState != null) {
            when {
                !pokedexState.onPokedexTab -> {
                    /*
                     * The general PCG tab state says Pokédex is active, but the
                     * Pokédex-specific probe does not agree. Treat this as unsafe
                     * and refuse to reuse any cached Pokédex candidate.
                     */
                    lastPokedexSnapshots.remove(sessionKey)

                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex rejected because Pokédex probe does not confirm the tab"
                    )

                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = requestedAtMs,
                        messageRes = R.string.pcg_pokedex_wrong_tab,
                        debugLabel = "pokedex_probe_not_confirmed_active"
                    )

                    return true
                }

                pokedexState.needsSpawnableOnlyHint -> {
                    /*
                     * The user is on Pokédex, but the visible filter state is not the
                     * safe Spawnable-only state required for the missing-dex upload.
                     */
                    lastPokedexSnapshots.remove(sessionKey)

                    Log.d(
                        "PCG_PROBE",
                        "manual pokedex rejected because Spawnable-only filter is required " +
                                "otherFilterCount=${pokedexState.activeNonSpawnableFilters.size}"
                    )

                    showManualUpdateResultToastOnMain(
                        appContext = appContext,
                        requestedAtMs = requestedAtMs,
                        messageRes = R.string.pcg_pokedex_spawnable_only_required,
                        debugLabel = "pokedex_spawnable_only_required_immediate"
                    )

                    return true
                }

                pokedexState.validForMissingDexUpload -> {
                    val cachedSnapshot = lastPokedexSnapshots[sessionKey]

                    if (
                        cachedSnapshot != null &&
                        isRecentPassiveSnapshot(
                            capturedAtMs = cachedSnapshot.capturedAtMs
                        )
                    ) {
                        Log.d(
                            "PCG_PROBE",
                            "manual pokedex registration completed from recent passive Spawnable-only snapshot"
                        )

                        uploadManualPokedexSnapshot(
                            appContext = appContext,
                            sessionKey = sessionKey,
                            snapshot = cachedSnapshot
                        )

                        return true
                    }

                    if (cachedSnapshot != null) {
                        /*
                         * The tab and filters are valid, but the snapshot is too old.
                         * Drop it and wait for the next valid Pokédex extraction.
                         */
                        lastPokedexSnapshots.remove(sessionKey)

                        Log.d(
                            "PCG_PROBE",
                            "stale pokedex passive snapshot dropped before arming manual registration"
                        )
                    }
                }
            }
        } else {
            /*
             * The active tab is confirmed as Pokédex, but we do not yet have a fresh
             * Pokédex-specific state. It is safe to arm a short manual window because
             * we are not guessing the tab: lastPcgTabStates already confirmed it.
             */
            Log.d(
                "PCG_PROBE",
                "manual pokedex registration has confirmed Pokédex tab but no fresh Pokédex state yet"
            )
        }

        /*
         * The Pokédex tab is confirmed, but no recent valid Spawnable-only snapshot
         * is available. Keep the user action alive briefly and let the next valid
         * Pokédex extract complete the manual registration.
         */
        pendingManualPokedexRequests[sessionKey] = requestedAtMs

        Log.d(
            "PCG_PROBE",
            "manual pokedex registration armed; waiting for next valid recent Spawnable-only pokedex snapshot " +
                    "timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
        )

        scheduleManualUpdateTimeout(
            appContext = appContext,
            sessionKey = sessionKey,
            requestedAtMs = requestedAtMs,
            pendingRequests = pendingManualPokedexRequests,
            timeoutMessageRes = R.string.pcg_pokedex_read_timeout,
            debugLabel = "pokedex"
        )

        return true
    }

    /**
     * Takes reading 3, "Update Alt Dex", for one user tap.
     *
     * The tap is checked against pcg_dex_reader.js's latest reads of the page
     * ([PcgAltDexReadingGate]). It is accepted at once when they already pass, refused at
     * once when only the user can fix the page, and otherwise waits at most
     * [MANUAL_PCG_UPDATE_TIMEOUT_MS] for the page to settle. One tap takes at most one
     * reading and stores it on this phone. It sends nothing to chat or PCG, and sends the
     * server the reading's missing forms only while Missing Alt Dex form alerts are on and
     * confirmed for the profile (see [saveManualAltDexReading]).
     */
    fun requestManualAltDexUpdate(
        context: Context,
        accountId: String
    ): Boolean {
        val sessionKey = pcgSessionKey(accountId)

        if (!sessions.containsKey(sessionKey)) {
            Log.w(
                "PCG_PROBE",
                "manual alt dex reading ignored, PCG session not ready"
            )
            return false
        }

        val appContext = context.applicationContext
        val requestedAtMs = SystemClock.elapsedRealtime()

        val tabState = getFreshPcgTabState(sessionKey = sessionKey)
        if (tabState?.isPokedexConfirmedActive != true) {
            Log.d(
                "PCG_PROBE",
                "manual alt dex rejected because Pokédex tab is not confirmed active " +
                        "knownActiveTab=${tabState?.hasKnownActiveTab == true}"
            )
            showManualUpdateResultToastOnMain(
                appContext = appContext,
                requestedAtMs = requestedAtMs,
                messageRes = PcgAltDexRejection.WRONG_TAB.messageRes,
                debugLabel = "alt_dex_not_confirmed_active"
            )
            return true
        }

        pendingManualAltDexRequests[sessionKey] = PendingAltDexRequest(
            requestedAtMs = requestedAtMs,
            lastWaitReason = PcgAltDexRejection.NO_READ
        )

        Log.d(
            "PCG_PROBE",
            "manual alt dex reading armed timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
        )

        scheduleManualAltDexTimeout(
            appContext = appContext,
            sessionKey = sessionKey,
            requestedAtMs = requestedAtMs
        )

        completeOrRejectPendingManualAltDexUpdate(
            appContext = appContext,
            sessionKey = sessionKey
        )

        return true
    }

    /** Ends a waiting "Update Alt Dex" tap with what it was last waiting on. */
    private fun scheduleManualAltDexTimeout(
        appContext: Context,
        sessionKey: String,
        requestedAtMs: Long
    ) {
        mainHandler.postDelayed({
            val pending = pendingManualAltDexRequests[sessionKey]
                ?.takeIf { it.requestedAtMs == requestedAtMs }
                ?: return@postDelayed

            if (pendingManualAltDexRequests.remove(sessionKey, pending)) {
                Log.d(
                    "PCG_PROBE",
                    "manual alt dex reading timed out reason=${pending.lastWaitReason.name} " +
                            "timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
                )

                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = requestedAtMs,
                    messageRes = pending.lastWaitReason.messageRes,
                    debugLabel = "alt_dex_timeout"
                )
            }
        }, MANUAL_PCG_UPDATE_TIMEOUT_MS)
    }

    /**
     * Reloads the active PCG Gecko session for the selected account.
     *
     * This is intentionally user-triggered: the app refreshes the PCG surface only
     * when the user taps the visible Refresh PCG button. Inventory and Pokédex reads
     * remain separate manual actions.
     */
    fun refreshPcgExtension(accountId: String): Boolean {
        assertMainThread()

        val sessionKey = pcgSessionKey(accountId)
        val session = sessions[sessionKey]

        if (session == null) {
            Log.w(
                "PCG_PROBE",
                "PCG refresh ignored, session not ready"
            )
            return false
        }

        invalidatePcgProbeStateForSession(sessionKey)

        return try {
            /*
             * GeckoSession.reload() refreshes the currently loaded PCG extension page.
             * We intentionally keep loadedPcgUrls unchanged, because this is a page
             * refresh, not a navigation to a different PCG URL.
             */
            session.reload()

            Log.d(
                "PCG_PROBE",
                "PCG extension refresh requested"
            )

            true
        } catch (t: Throwable) {
            Log.e(
                "PCG_PROBE",
                "PCG extension refresh failed errorType=${DiagnosticError.typeOf(t)}"
            )
            CrashReporting.recordFailure(MARKER_EXTENSION_REFRESH_FAILED, t)
            false
        }
    }

    /**
     * Clears cached probe state for one PCG session.
     *
     * A page refresh invalidates the DOM surface that produced previous snapshots.
     * Keeping old snapshots around would let a later manual update accidentally
     * accept stale pre-refresh data.
     */
    private fun invalidatePcgProbeStateForSession(sessionKey: String) {
        lastInventorySnapshots.remove(sessionKey)
        lastPokedexSnapshots.remove(sessionKey)

        pendingManualInventoryRequests.remove(sessionKey)
        pendingManualPokedexRequests.remove(sessionKey)

        lastPcgTabStates.remove(sessionKey)
        lastPcgPokedexStates.remove(sessionKey)

        lastDexPageReads.remove(sessionKey)
        pendingManualAltDexRequests.remove(sessionKey)
        pendingManualCategoryRequests.remove(sessionKey)

        /*
         * recentManualPokedexUploadKeys is keyed as:
         * "$sessionKey|profileId|count|signature"
         *
         * So it cannot be cleared with remove(sessionKey). Remove all entries that
         * belong to this PCG session.
         */
        val dedupPrefix = "$sessionKey|"
        for (key in recentManualPokedexUploadKeys.keys) {
            if (key.startsWith(dedupPrefix)) {
                recentManualPokedexUploadKeys.remove(key)
            }
        }

        Log.d(
            "PCG_PROBE",
            "cleared cached PCG probe state"
        )

        notifyManualUpdateButtonStateChanged(sessionKey)
    }

    /**
     * Completes a manual PCG update request with a tab-specific timeout message.
     *
     * The timeout is a safety net for cases where the WebExtension cannot produce
     * a fresh tab-state message, for example while the PCG iframe is still loading
     * or the DOM does not match the known Inventory/Pokédex selectors.
     */
    private fun scheduleManualUpdateTimeout(
        appContext: Context,
        sessionKey: String,
        requestedAtMs: Long,
        pendingRequests: ConcurrentHashMap<String, Long>,
        @StringRes timeoutMessageRes: Int,
        debugLabel: String
    ) {
        mainHandler.postDelayed({
            val stillPendingAtMs = pendingRequests[sessionKey]

            if (stillPendingAtMs == requestedAtMs) {
                pendingRequests.remove(sessionKey, requestedAtMs)

                Log.d(
                    "PCG_PROBE",
                    "manual $debugLabel registration timed out " +
                            "timeoutMs=$MANUAL_PCG_UPDATE_TIMEOUT_MS"
                )

                showManualUpdateResultToastOnMain(
                    appContext = appContext,
                    requestedAtMs = requestedAtMs,
                    messageRes = timeoutMessageRes,
                    debugLabel = "${debugLabel}_timeout"
                )
            }
        }, MANUAL_PCG_UPDATE_TIMEOUT_MS)
    }

    private fun saveManualInventorySnapshot(
        appContext: Context,
        snapshot: CachedInventorySnapshot
    ) {
        InventoryBallStore.saveRealSnapshot(
            context = appContext,
            profileId = snapshot.profileId,
            balls = snapshot.balls
        )

        val now = SystemClock.elapsedRealtime()
        if (now - lastInventoryLoadedToastAt > 5000L) {
            lastInventoryLoadedToastAt = now
            showToastOnMain(
                appContext = appContext,
                messageRes = R.string.pcg_inventory_updated
            )
        }

        Log.d(
            "PCG_PROBE",
            "manual inventory extract success itemTypeCount=${snapshot.balls.size}"
        )
    }

    private fun uploadManualPokedexSnapshot(
        appContext: Context,
        sessionKey: String,
        snapshot: CachedPokedexSnapshot
    ) {
        if (shouldSkipDuplicateManualPokedexUpload(sessionKey, snapshot)) {
            return
        }

        PcgPokedexSnapshotStore.saveMissingEntries(
            context = appContext,
            profileId = snapshot.profileId,
            missingNames = snapshot.wantedPokemon
        )
        Log.d(
            "PCG_PROBE",
            "manual pokedex upload accepted count=${snapshot.wantedPokemon.size}"
        )

        val deliveryRequired = PcgProfileAlertSelectionStore.read(
            appContext,
            snapshot.profileId
        ).requiresFirebaseDelivery

        if (deliveryRequired) {
            val prefs = appContext.getSharedPreferences("fcm_registration", Context.MODE_PRIVATE)
            val token = prefs.getString("latest_fcm_token", null)

            if (!token.isNullOrBlank()) {
                FcmRegistrationUploader.uploadToken(appContext, token, snapshot.profileId)
                Log.d("PCG_PROBE", "Firebase Cloud Messaging token registration started")
            } else {
                Log.w("PCG_PROBE", "No cached Firebase Cloud Messaging token available")
            }
        } else {
            Log.d(
                "PCG_PROBE",
                "No active alert category; skip Firebase Cloud Messaging registration"
            )
        }

        FcmRegistrationUploader.uploadDexList(
            context = appContext,
            profileId = snapshot.profileId,
            profileLabel = snapshot.profileLabel,
            wantedPokemon = snapshot.wantedPokemon
        )
    }

    fun getOrCreateAccountSession(context: Context, accountId: String): GeckoSession {
        return getOrCreateSession(
            context = context,
            sessionKey = "account:$accountId",
            storageAccountId = accountId
        )
    }

    fun getOrCreatePcgSession(
        context: Context,
        profileId: String,
        profileLabel: String,
        accountId: String
    ): GeckoSession {
        val session = getOrCreateSession(
            context = context,
            sessionKey = pcgSessionKey(accountId),
            storageAccountId = accountId
        )

        val appContext = context.applicationContext
        val rt = getRuntime(appContext)

        Handler(Looper.getMainLooper()).post {
            installPcgProbeExtension(
                appContext = appContext,
                runtime = rt,
                session = session,
                profileId = profileId,
                profileLabel = profileLabel,
                accountId = accountId
            )
        }

        return session
    }

    fun getOrCreateStreamSession(context: Context, accountId: String): GeckoSession {
        return getOrCreateSession(
            context = context,
            sessionKey = "stream:$accountId",
            storageAccountId = accountId
        )
    }

    fun destroy(sessionKey: String) {
        sessions.remove(sessionKey)?.let { session ->
            try {
                session.close()
            } catch (_: Throwable) {
            }
        }
    }

    fun destroyPcgSession(accountId: String) {
        val sessionKey = pcgSessionKey(accountId)

        cancelScheduledPcgDestroy(accountId)
        loadedPcgUrls.remove(sessionKey)
        destroy(sessionKey)
    }

    fun destroyStreamSession(accountId: String) {
        destroy("stream:$accountId")
    }

    fun destroyAccountSession(accountId: String) {
        destroy("account:$accountId")
    }

    fun clearAllWebData(
        context: Context,
        onComplete: (Boolean, String) -> Unit
    ) {
        val appContext = context.applicationContext

        Handler(Looper.getMainLooper()).post {
            try {
                val sessionsToClose = sessions.values.toList()
                Log.d(
                    "GECKO_CLEAR",
                    "start existingRuntime=${runtime != null} sessionsToClose=${sessionsToClose.size}"
                )

                for (session in sessionsToClose) {
                    runCatching {
                        session.setActive(false)
                    }
                    runCatching {
                        session.close()
                    }
                }

                sessions.clear()

                for (runnable in pendingPcgDestroyRunnables.values) {
                    mainHandler.removeCallbacks(runnable)
                }

                pendingPcgDestroyRunnables.clear()
                loadedPcgUrls.clear()

                val rt = getRuntime(appContext)

                rt.storageController
                    .clearData(StorageController.ClearFlags.ALL)
                    .accept(
                        {
                            Log.d("GECKO_CLEAR", "clearData(ALL) completed")
                            onComplete(true, "Gecko web data cleared")
                        },
                        { error ->
                            Log.e(
                                "GECKO_CLEAR",
                                "clearData(ALL) failed " +
                                        "errorType=${DiagnosticError.typeOf(error)}"
                            )
                            onComplete(false, error?.message ?: "Gecko clear failed")
                        }
                    )
            } catch (t: Throwable) {
                Log.e(
                    "GECKO_CLEAR",
                    "unexpected error during Gecko clear " +
                            "errorType=${DiagnosticError.typeOf(t)}"
                )
                onComplete(false, t.message ?: "Unexpected Gecko clear error")
            }
        }
    }

    private fun assertMainThread() {
        check(Looper.myLooper() == Looper.getMainLooper()) {
            "GeckoSessionManager PCG session calls must run on the main thread"
        }
    }

    fun attachPcgSessionToView(
        context: Context,
        geckoView: GeckoView,
        profileId: String,
        profileLabel: String,
        accountId: String
    ): GeckoSession {
        assertMainThread()

        cancelScheduledPcgDestroy(accountId)

        val session = getOrCreatePcgSession(
            context = context,
            profileId = profileId,
            profileLabel = profileLabel,
            accountId = accountId
        )

        if (geckoView.session !== session) {
            if (geckoView.session != null) {
                runCatching {
                    geckoView.releaseSession()
                }.onFailure { t ->
                    Log.w(
                        "PCG_PROBE",
                        "release previous GeckoView session failed " +
                                "errorType=${DiagnosticError.typeOf(t)}"
                    )
                }
            }

            geckoView.setSession(session)
        }

        runCatching {
            session.setActive(true)
        }

        runCatching {
            session.setFocused(true)
        }

        runCatching {
            session.setPriorityHint(GeckoSession.PRIORITY_HIGH)
        }

        return session
    }

    fun detachPcgSessionFromView(
        geckoView: GeckoView,
        accountId: String
    ) {
        assertMainThread()

        val sessionKey = pcgSessionKey(accountId)
        val session = sessions[sessionKey] ?: return

        if (geckoView.session === session) {
            runCatching {
                geckoView.releaseSession()
            }.onFailure { t ->
                Log.w(
                    "PCG_PROBE",
                    "release PCG GeckoView session failed " +
                            "errorType=${DiagnosticError.typeOf(t)}"
                )
            }
        }

        runCatching {
            session.setFocused(false)
        }

        runCatching {
            session.setPriorityHint(GeckoSession.PRIORITY_DEFAULT)
        }

        schedulePcgDestroyAfterIdle(accountId)
    }

    fun loadPcgUriIfNeeded(
        accountId: String,
        session: GeckoSession,
        url: String
    ) {
        assertMainThread()

        val sessionKey = pcgSessionKey(accountId)
        val previousUrl = loadedPcgUrls[sessionKey]

        if (previousUrl == url) {
            Log.d("PCG_PROBE", "skip PCG reload, requested page is already loaded")
            return
        }

        loadedPcgUrls[sessionKey] = url
        session.loadUri(url)

        Log.d("PCG_PROBE", "load PCG page")
    }

    fun isPcgUriAlreadyLoaded(
        accountId: String,
        url: String
    ): Boolean {
        val sessionKey = pcgSessionKey(accountId)
        return loadedPcgUrls[sessionKey] == url
    }

    private fun schedulePcgDestroyAfterIdle(accountId: String) {
        val sessionKey = pcgSessionKey(accountId)

        cancelScheduledPcgDestroy(accountId)

        val runnable = Runnable {
            pendingPcgDestroyRunnables.remove(sessionKey)

            val session = sessions.remove(sessionKey) ?: return@Runnable

            loadedPcgUrls.remove(sessionKey)

            runCatching {
                session.setFocused(false)
            }

            runCatching {
                session.setActive(false)
            }

            runCatching {
                session.close()
            }.onFailure { t ->
                Log.w(
                    "PCG_PROBE",
                    "idle PCG session close failed " +
                            "errorType=${DiagnosticError.typeOf(t)}"
                )
            }

            Log.d("PCG_PROBE", "idle PCG session closed")
        }

        pendingPcgDestroyRunnables[sessionKey] = runnable
        mainHandler.postDelayed(runnable, PCG_SESSION_KEEP_ALIVE_MS)

        Log.d("PCG_PROBE", "scheduled PCG session idle close")
    }

    private fun cancelScheduledPcgDestroy(accountId: String) {
        val sessionKey = pcgSessionKey(accountId)

        val oldRunnable = pendingPcgDestroyRunnables.remove(sessionKey)
        if (oldRunnable != null) {
            mainHandler.removeCallbacks(oldRunnable)
            Log.d("PCG_PROBE", "cancelled PCG session idle close")
        }
    }
}
