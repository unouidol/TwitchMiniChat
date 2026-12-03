package com.fs.twitchminichat.welcome

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * devDebug only: stores a fake latest release, as if a version check had found it.
 *
 * The tag and body go through [WelcomeCoordinator.recordRelease], the path a real check's
 * answer takes: the same tag validation, the same reduction of the body's marked section to
 * plain text, the same write. Listeners on the preference file then raise or lower the dot
 * mid-session, as after a real check. Nothing goes on the network.
 *
 * Extras: `tag`, the release tag such as `v5.7.1`; `body`, optional, the release notes as
 * GitHub would return them. Sending the installed version's tag simulates an update: the
 * dot goes away. From a computer:
 *
 * ```
 * adb shell "am broadcast -a com.fs.twitchminichat.dev.DEBUG_SET_LATEST_RELEASE
 *   -n com.fs.twitchminichat.dev/com.fs.twitchminichat.welcome.DebugUpdateNoticeReceiver
 *   --es tag v5.7.1 --es body '<!-- tmc:whats-new -->Text<!-- /tmc:whats-new -->'"
 *
 * (one line in practice; split here to fit).
 * ```
 *
 * The broadcast's result code is [Activity.RESULT_OK] when something was stored and
 * [Activity.RESULT_CANCELED] when not, which `am broadcast` prints. The log names only
 * whether a tag and a "What's new" were stored, never their text.
 */
class DebugUpdateNoticeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION) {
            Log.d(TAG, "debug release ignored: unexpected action")
            return
        }

        val tag = intent.getStringExtra(EXTRA_TAG)
        val stored = tag?.let {
            WelcomeCoordinator.recordRelease(
                context,
                FetchedRelease(tag = it, notes = intent.getStringExtra(EXTRA_BODY))
            )
        }

        Log.d(
            TAG,
            "debug release stored=${stored != null} whatsNew=${stored?.whatsNew != null} " +
                "whatsNewChars=${stored?.whatsNew?.length ?: 0}"
        )
        // Only an ordered broadcast carries a result; am broadcast sends one.
        if (isOrderedBroadcast) {
            resultCode = if (stored != null) Activity.RESULT_OK else Activity.RESULT_CANCELED
        }
    }

    private companion object {
        const val TAG = "TMC_WELCOME"
        const val ACTION = "com.fs.twitchminichat.dev.DEBUG_SET_LATEST_RELEASE"
        const val EXTRA_TAG = "tag"
        const val EXTRA_BODY = "body"
    }
}
