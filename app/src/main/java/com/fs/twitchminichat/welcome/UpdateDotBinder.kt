package com.fs.twitchminichat.welcome

import android.animation.ValueAnimator
import android.content.SharedPreferences
import android.view.View
import androidx.core.view.isVisible
import com.fs.twitchminichat.R

/**
 * Shows or hides the update dot next to one Safety & Privacy control, and keeps the
 * control's screen-reader description in step with it.
 *
 * While started it listens to the welcome preference file, so a check that answers
 * mid-session raises the dot at once: a dot interrupts nothing, unlike the start page.
 *
 * The dot plays at most one short animation per newer version and per process, on the
 * first control to show it, and none when the system's animations are off.
 *
 * @param anchor the Safety & Privacy control.
 * @param dot the dot's view, drawn over [anchor].
 * @param baseDescription what [anchor] is described as without a dot, or `null` when its
 *     own text describes it.
 */
class UpdateDotBinder(
    private val anchor: View,
    private val dot: View,
    private val baseDescription: CharSequence?
) {

    private val prefs = WelcomePrefs(anchor.context)

    // Held here because the preference file keeps only a weak reference to it.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> refresh() }

    /** Starts listening and draws the current state. */
    fun start() {
        prefs.registerListener(listener)
        refresh()
    }

    /** Stops listening. The dot stays as last drawn until the next [start]. */
    fun stop() {
        prefs.unregisterListener(listener)
    }

    private fun refresh() {
        val update = WelcomeCoordinator.currentUpdateDot(anchor.context)

        if (update == null) {
            dot.animate().cancel()
            dot.scaleX = 1f
            dot.scaleY = 1f
            dot.isVisible = false
            anchor.contentDescription = baseDescription
            return
        }

        anchor.contentDescription = anchor.context.getString(
            R.string.safety_privacy_update_available_description,
            update.version
        )
        if (dot.isVisible) return

        dot.isVisible = true
        if (animatedVersion != update.version) {
            // Claimed even when animations are off: the first appearance is then still.
            animatedVersion = update.version
            if (ValueAnimator.areAnimatorsEnabled()) playAppearance()
        }
    }

    private fun playAppearance() {
        dot.scaleX = 0f
        dot.scaleY = 0f
        dot.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(APPEAR_DURATION_MS)
            .start()
    }

    private companion object {
        const val APPEAR_DURATION_MS = 250L

        /** The version whose dot has already appeared once in this process. */
        var animatedVersion: String? = null
    }
}
