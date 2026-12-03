package com.fs.twitchminichat.welcome

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The update dot on Safety & Privacy, what a check stores for it, and the check's terms
 * guard. Installed here: 5.7.0, the release before the one that adds the dot.
 */
class UpdateDotPolicyTest {

    private val installed = "5.7.0"

    private fun dot(state: WelcomeState, name: String = installed, enabled: Boolean = true) =
        WelcomePolicy.updateDot(state, name, enabled)

    @Test
    fun newerRelease_showsTheDot_withItsVersion() {
        assertEquals(
            UpdateDot(version = "5.7.1", whatsNew = null),
            dot(WelcomeState(latestReleaseTag = "v5.7.1"))
        )
        assertEquals("5.10.0", dot(WelcomeState(latestReleaseTag = "v5.10.0"))?.version)
    }

    @Test
    fun sameOrOlderRelease_showsNoDot() {
        assertNull(dot(WelcomeState(latestReleaseTag = "v5.7.0")))
        assertNull(dot(WelcomeState(latestReleaseTag = "v5.6.1")))
        assertNull(dot(WelcomeState()))
    }

    @Test
    fun unreadableTagOrVersion_showsNoDot() {
        assertNull(dot(WelcomeState(latestReleaseTag = "v5.7.1-rc1")))
        assertNull(dot(WelcomeState(latestReleaseTag = "v5.7.1"), name = "five"))
    }

    @Test
    fun noticeDisabled_showsNoDot() {
        assertNull(dot(WelcomeState(latestReleaseTag = "v9.0.0"), enabled = false))
    }

    /** The dev flavour's suffix is ignored, so the devDebug test hook compares like stable. */
    @Test
    fun devVersionName_comparesByItsNumbers() {
        assertEquals("5.7.1", dot(WelcomeState(latestReleaseTag = "v5.7.1"), name = "5.7.0-dev")?.version)
        assertNull(dot(WelcomeState(latestReleaseTag = "v5.7.0"), name = "5.7.0-dev"))
    }

    @Test
    fun theDot_carriesTheStoredWhatsNew() {
        val state = WelcomeState(latestReleaseTag = "v5.7.1", latestWhatsNew = "A dot on Safety & Privacy.")
        assertEquals("A dot on Safety & Privacy.", dot(state)?.whatsNew)
    }

    /**
     * Closing the window records nothing, and the start page's "shown" record does not
     * touch the dot either: a tag already dismissed on the start page still has its dot.
     */
    @Test
    fun theDot_survivesTheNoticeBeingShownAndClosed() {
        val known = WelcomeState(lastSeenVersionCode = 11, latestReleaseTag = "v5.7.1")
        val page = WelcomePolicy.decideAtStart(known, 11, installed, true)
        assertEquals(WelcomeSituation.UPDATE_AVAILABLE, page?.situation)

        val record = WelcomePolicy.recordAfterStart(known, page, 11)
        val afterShown = known.copy(dismissedReleaseTag = record.dismissedReleaseTag)
        assertEquals("v5.7.1", afterShown.dismissedReleaseTag)

        assertNull(WelcomePolicy.decideAtStart(afterShown, 11, installed, true))
        assertEquals("5.7.1", dot(afterShown)?.version)
        // And again on the next tap: nothing in between changed the state.
        assertEquals("5.7.1", dot(afterShown)?.version)
    }

    /** Installing the release is enough: no flag to clear. */
    @Test
    fun theDot_disappearsOnceTheReleaseIsInstalled() {
        val state = WelcomeState(
            latestReleaseTag = "v5.7.1",
            dismissedReleaseTag = "v5.7.1",
            latestWhatsNew = "Text"
        )
        assertEquals("5.7.1", dot(state, name = "5.7.0")?.version)
        assertNull(dot(state, name = "5.7.1"))
        assertNull(dot(state, name = "5.8.0"))
    }

    @Test
    fun aCheck_storesTheTagWithItsWhatsNew_asPlainText() {
        val notes = "Intro\n${ReleaseWhatsNew.OPEN_MARKER}\n**Bold** <i>news</i>\n${ReleaseWhatsNew.CLOSE_MARKER}"
        assertEquals(
            StoredRelease(tag = "v5.7.1", whatsNew = "Bold news"),
            WelcomePolicy.storableRelease(FetchedRelease("v5.7.1", notes))
        )
    }

    /** Stored as null, so the write removes a previous release's text. */
    @Test
    fun aCheck_withoutTheMarker_storesTheTagAndNoWhatsNew() {
        assertEquals(
            StoredRelease(tag = "v5.7.1", whatsNew = null),
            WelcomePolicy.storableRelease(FetchedRelease("v5.7.1", "## What's new\n\nNo marker."))
        )
    }

    @Test
    fun noCheck_beforeTheTermsAreAccepted() {
        val now = 1_800_000_000_000L
        assertFalse(WelcomePolicy.isCheckDue(true, termsAccepted = false, lastCheckEpochMs = null, nowEpochMs = now))
        assertFalse(
            WelcomePolicy.isCheckDue(
                true,
                termsAccepted = false,
                lastCheckEpochMs = now - 2 * WelcomePolicy.CHECK_INTERVAL_MS,
                nowEpochMs = now
            )
        )
        assertTrue(WelcomePolicy.isCheckDue(true, termsAccepted = true, lastCheckEpochMs = null, nowEpochMs = now))
    }
}
