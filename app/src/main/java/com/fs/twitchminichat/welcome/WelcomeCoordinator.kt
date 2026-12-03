package com.fs.twitchminichat.welcome

import android.content.Context
import android.util.Log
import androidx.fragment.app.FragmentActivity
import com.fs.twitchminichat.BuildConfig
import com.fs.twitchminichat.SafetyPrivacyActivity
import com.fs.twitchminichat.TermsPrefs
import kotlin.concurrent.thread

/**
 * Connects [WelcomePolicy] to the screens, the preference file and the network.
 *
 * Every decision is made by the policy. This object reads the state, writes back what the
 * policy says to record, shows a page, and starts the version check.
 */
object WelcomeCoordinator {

    private const val TAG = "TMC_WELCOME"

    /**
     * Whether this build shows what a check found: the start page's notice, the menu page's
     * notice, and the dot on Safety & Privacy.
     *
     * Stable shows it. Dev never does, except the `devDebug` variant, whose test hook sets
     * a fake release from adb so the dot can be tested on a phone. Neither dev variant ever
     * checks: [startCheckIfDue] reads [BuildConfig.UPDATE_NOTICE_ENABLED] alone.
     */
    private val showsUpdateNotice: Boolean
        get() = BuildConfig.UPDATE_NOTICE_ENABLED || BuildConfig.UPDATE_NOTICE_TEST_HOOK

    /**
     * The welcome decision of one start, run once the terms are accepted.
     *
     * The order matters:
     * 1. **Decide from what is stored.** A check started now can only affect a later start,
     *    so an answer arriving mid-session never raises the page. It may raise the dot,
     *    which interrupts nothing.
     * 2. **Record before showing.** The page counts as seen once it is shown.
     *
     * The version check is not started here. The main screen claims it from its
     * [UpdateCheckGate] and calls [startCheckIfDue], also for the starts that skip this
     * decision because they opened a chat.
     */
    fun runStartDecision(activity: FragmentActivity) {
        val prefs = WelcomePrefs(activity)
        val state = prefs.read()

        val page = WelcomePolicy.decideAtStart(
            state = state,
            installedVersionCode = BuildConfig.VERSION_CODE,
            installedVersionName = BuildConfig.VERSION_NAME,
            updateNoticeEnabled = showsUpdateNotice
        )
        prefs.recordStart(WelcomePolicy.recordAfterStart(state, page, BuildConfig.VERSION_CODE))
        Log.d(TAG, "start decision=${page?.situation ?: "none"}")

        if (page != null) {
            WelcomeDialogFragment.show(activity.supportFragmentManager, page)
        }
    }

    /** Opens the page from Safety & Privacy. It records nothing, and dismisses nothing. */
    fun showFromMenu(activity: FragmentActivity) {
        val page = WelcomePolicy.pageForMenu(
            state = WelcomePrefs(activity).read(),
            installedVersionName = BuildConfig.VERSION_NAME,
            updateNoticeEnabled = showsUpdateNotice
        )
        WelcomeDialogFragment.show(activity.supportFragmentManager, page)
    }

    /** The dot on Safety & Privacy as the stored state has it now, or `null` for none. */
    fun currentUpdateDot(context: Context): UpdateDot? = WelcomePolicy.updateDot(
        state = WelcomePrefs(context).read(),
        installedVersionName = BuildConfig.VERSION_NAME,
        updateNoticeEnabled = showsUpdateNotice
    )

    /**
     * A tap on Safety & Privacy: the update window while the dot is shown, Safety & Privacy
     * otherwise. The window offers Safety & Privacy itself, so it stays one tap further.
     */
    fun onSafetyPrivacyTapped(activity: FragmentActivity) {
        val dot = currentUpdateDot(activity)
        if (dot == null) {
            SafetyPrivacyActivity.start(activity)
        } else {
            UpdateAvailableDialogFragment.show(activity.supportFragmentManager, dot)
        }
    }

    /**
     * Starts the version check if it is due. Dev builds never check
     * ([WelcomePolicy.isCheckDue]), and no build checks before the current terms are
     * accepted.
     *
     * The attempt is recorded before the request goes out, so a failure also waits a day.
     * That is what "at most once a day" means: an offline phone does not ask again at
     * every start.
     *
     * A check that is still in flight when a reset erases the file writes its tag
     * afterwards. That is accepted knowingly, as `LocalDataCleaner` accepts the alert
     * audio watcher's lines: the tag is a fact about GitHub, not about the user, and the
     * file it lands in still reads as a first launch.
     *
     * @param trigger what made the caller ask, for the log only.
     */
    fun startCheckIfDue(context: Context, trigger: CheckTrigger) {
        val appContext = context.applicationContext
        val prefs = WelcomePrefs(appContext)
        val now = System.currentTimeMillis()
        val due = WelcomePolicy.isCheckDue(
            updateNoticeEnabled = BuildConfig.UPDATE_NOTICE_ENABLED,
            termsAccepted = TermsPrefs.hasAcceptedCurrentVersion(appContext),
            lastCheckEpochMs = prefs.read().lastCheckEpochMs,
            nowEpochMs = now
        )
        Log.d(TAG, "check trigger=$trigger due=$due")
        if (!due) return

        prefs.recordCheckAttempt(now)

        thread(name = "tmc-update-check") {
            recordRelease(appContext, LatestReleaseClient.fetchLatestRelease())
        }
    }

    /**
     * Stores what a check found, if anything is storable. The dot and the update window
     * follow by themselves: they listen to the preference file.
     *
     * Also the entry point of the `devDebug` test hook, so that a fake release goes through
     * the same reduction to plain text and the same write as a real one.
     *
     * @return what was stored, or `null` when nothing was.
     */
    fun recordRelease(context: Context, fetched: FetchedRelease?): StoredRelease? {
        val stored = WelcomePolicy.storableRelease(fetched) ?: return null
        WelcomePrefs(context).recordLatestRelease(stored)
        return stored
    }
}
