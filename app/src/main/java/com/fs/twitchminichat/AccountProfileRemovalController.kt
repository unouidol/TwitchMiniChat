package com.fs.twitchminichat

import android.content.Context
import android.util.Log
import com.fs.twitchminichat.pcg.mostwanted.PcgMostWantedStore

/**
 * Handles removal of one saved login account and the local data tied to its PCG profile.
 *
 * This controller intentionally lives outside LoginFragment so the login screen does
 * not become responsible for knowing every profile-scoped store and backend cleanup
 * detail.
 */
object AccountProfileRemovalController {

    /** Logcat tag for account-removal diagnostics without sensitive credentials. */
    private const val TAG = "ACCOUNT_REMOVE"

    /** Result delivered after the local account has been removed. */
    data class Result(
        val removedAccount: Boolean,
        val profileId: String
    )

    /**
     * Removes one account from this device and deletes local data for the same profile.
     *
     * Local deletion remains immediate from the user's point of view, and backend failure
     * never prevents it.
     *
     * The backend session is now retained until the notification-disable request has been
     * **acknowledged**, not merely attempted. Removing it right after the attempt - which
     * is what this did - left `BackendAuthHeaderProvider` resolving `Missing`, so a failed
     * disable could never be retried by anything: the profile stayed in that device's
     * `profile_ids` on the server for good, still receiving alerts that nothing on this
     * phone could switch off. The device credential is untouched by an account removal, so
     * it is already there; the session is the part that had to stop being thrown away.
     *
     * A failure leaves the disable owed, hands it to [OwedServerOperationWorker] and calls
     * [onAlertDisableOwed] so the user is told, rather than being left to discover it from
     * alerts that keep arriving.
     */
    fun removeAccountFromDevice(
        context: Context,
        account: AccountConfig,
        onAlertDisableOwed: () -> Unit = {},
        onComplete: (Result) -> Unit
    ) {
        val appContext = context.applicationContext
        val profileId = AccountProfileIdResolver.resolve(account)

        Log.d(
            TAG,
            "removeAccountFromDevice requested"
        )

        if (profileId.isNotBlank()) {
            /*
             * Disable and clear every known local profile preference before the
             * account disappears from the visible list.
             */
            PcgSpawnAlertModeStore.setMode(
                context = appContext,
                profileId = profileId,
                mode = PcgSpawnAlertMode.NONE
            )
            PcgEventSpawnAlertStore.setEnabled(
                context = appContext,
                profileId = profileId,
                enabled = false
            )

            clearKnownLocalProfileData(
                context = appContext,
                profileId = profileId
            )
        } else {
            Log.w(TAG, "Profile id is blank; removing account without profile-scoped cleanup")
        }

        /*
         * Under lock L with a claim on the profile's disable, when there is a profile: see
         * AccountRemovalDisableAnswer.removeAccount.
         */
        val removal = if (profileId.isNotBlank()) {
            AccountRemovalDisableAnswer.removeAccount(
                coordinator = OwedWorkCoordinator.PROCESS,
                profileId = profileId
            ) {
                AccountRepository(appContext).removeById(account.id) != null
            }
        } else {
            null
        }
        val removedAccount = removal?.removedAccount
            ?: (AccountRepository(appContext).removeById(account.id) != null)
        TwitchEmoteCatalogStore(appContext).clearAccount(account.id)
        TwitchEmoteRecentStore(appContext).clearAccount(account.id)
        TwitchIrcSessionMetadataStore.remove(account.id)

        Log.d(
            TAG,
            "local removal finished removedAccount=$removedAccount"
        )

        onComplete(
            Result(
                removedAccount = removedAccount,
                profileId = profileId
            )
        )

        if (removal == null) {
            BackendSessionStore(appContext).removeProfile(profileId)
            return
        }

        /*
         * Keep the backend session until this request has selected and used its
         * authentication mode. Removing it earlier would force a migrated account
         * into the temporary legacy-key branch.
         */
        FcmRegistrationUploader.setProfileSpawnAlertMode(
            context = appContext,
            profileId = profileId,
            selection = PcgProfileAlertSelection.DISABLED
        ) { backendOk ->
            /*
             * Session removal on success, the owed record on failure: see
             * AccountRemovalDisableAnswer, which explains why the session is kept, and
             * when a success keeps it too.
             */
            val disableOwed = AccountRemovalDisableAnswer.apply(
                coordinator = OwedWorkCoordinator.PROCESS,
                ticket = removal.ticket,
                backendOk = backendOk,
                accounts = AccountRepository(appContext),
                sessions = BackendSessionStore(appContext),
                owedRecords = { OwedServerOperationStore.preferences(appContext) },
                enqueueOwedWork = { OwedServerOperationWorker.enqueue(appContext) },
                requestRegistration = { removedProfileId ->
                    FcmRegistrationUploader.requestProfileRegistration(appContext, removedProfileId)
                },
                log = AndroidOwedWorkLog(TAG)
            )

            if (disableOwed) {
                onAlertDisableOwed()
            }
        }
    }

    /**
     * Clears local stores that are confirmed to be profile-scoped.
     */
    private fun clearKnownLocalProfileData(
        context: Context,
        profileId: String
    ) {
        InventoryBallStore.clearProfile(context, profileId)
        PcgPokedexSnapshotStore.clearProfile(context, profileId)
        PcgPokedexCategorySnapshotStore.clearProfile(context, profileId)
        PcgAltDexSnapshotStore.clearProfile(context, profileId)
        CatchPresetStore.clearProfile(context, profileId)
        BuddyInfoStore.clearProfile(context, profileId)
        PcgSpawnAlertModeStore.clearProfile(context, profileId)
        PcgEventSpawnAlertStore.clearProfile(context, profileId)
        PcgAltDexFormAlertStore.clearProfile(context, profileId)
        PushSettingsStore.clearProfile(context, profileId)
        PcgMostWantedStore(context).clearProfile(profileId)
    }
}
