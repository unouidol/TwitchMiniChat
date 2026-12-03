package com.fs.twitchminichat.welcome

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * When the main screen owes a version check, on an injected clock. Owing a check is then
 * put through [WelcomePolicy.isCheckDue], which still allows one request a day.
 */
class UpdateCheckGateTest {

    private var now = 1_800_000_000_000L
    private val gate = UpdateCheckGate { now }
    private val hour = WelcomePolicy.BACKGROUND_RECHECK_MS
    private val day = WelcomePolicy.CHECK_INTERVAL_MS

    /** Owed and claimed, then put through the daily limit, as MainActivity does. */
    private fun checkGoesOut(lastCheckEpochMs: Long?, termsAccepted: Boolean = true): Boolean {
        val trigger = gate.claim() ?: return false
        assertTrue(trigger in CheckTrigger.values())
        return WelcomePolicy.isCheckDue(true, termsAccepted, lastCheckEpochMs, now)
    }

    @Test
    fun threshold_isOneHour() {
        assertEquals(60L * 60L * 1000L, hour)
    }

    @Test
    fun anOrdinaryStart_owesACheck_once() {
        gate.onCreated(openedToAnAccount = false)
        assertEquals(CheckTrigger.START, gate.claim())
        assertNull(gate.claim())
    }

    /** The case 5.6.x missed: a start from a tapped alert skipped the check. */
    @Test
    fun aStartFromANotification_owesACheck() {
        gate.onCreated(openedToAnAccount = true)
        assertEquals(CheckTrigger.OPENED_TO_AN_ACCOUNT, gate.claim())
    }

    @Test
    fun aStartFromANotification_checks_whenTheLastCheckIsADayOld() {
        gate.onCreated(openedToAnAccount = true)
        assertTrue(checkGoesOut(lastCheckEpochMs = now - day))
    }

    @Test
    fun aStartFromANotification_stillChecksAtMostOnceADay() {
        gate.onCreated(openedToAnAccount = true)
        assertFalse(checkGoesOut(lastCheckEpochMs = now - day + 1))
    }

    @Test
    fun aNotificationTappedWhileRunning_owesACheck() {
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        gate.onOpenedToAnAccount()
        assertEquals(CheckTrigger.OPENED_TO_AN_ACCOUNT, gate.claim())
    }

    @Test
    fun aReturnAfterAnHourOrMore_owesACheck() {
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        gate.onStopped()
        now += hour
        gate.onStarted()
        assertEquals(CheckTrigger.RETURN_FROM_BACKGROUND, gate.claim())
    }

    @Test
    fun aReturnAfterLessThanAnHour_owesNothing() {
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        gate.onStopped()
        now += hour - 1
        gate.onStarted()
        assertNull(gate.claim())
    }

    @Test
    fun aLongReturn_checks_whenTheLastCheckIsADayOld() {
        val lastCheck = now
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        gate.onStopped()
        now += day + hour
        gate.onStarted()
        assertTrue(checkGoesOut(lastCheckEpochMs = lastCheck))
    }

    /** The away time is measured once: a second start without a stop owes nothing. */
    @Test
    fun aStartWithoutAStopBefore_owesNothing() {
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        now += 5 * hour
        gate.onStarted()
        assertNull(gate.claim())

        gate.onStopped()
        now += hour
        gate.onStarted()
        assertEquals(CheckTrigger.RETURN_FROM_BACKGROUND, gate.claim())
        now += hour
        gate.onStarted()
        assertNull(gate.claim())
    }

    /** A clock set back during the time away counts as long, as in isCheckDue. */
    @Test
    fun aClockSetBackWhileAway_owesACheck() {
        gate.onCreated(openedToAnAccount = false)
        gate.claim()
        gate.onStopped()
        now -= 1
        gate.onStarted()
        assertEquals(CheckTrigger.RETURN_FROM_BACKGROUND, gate.claim())
    }

    /** A check owed by the start keeps its reason when a long return comes before the claim. */
    @Test
    fun anUnclaimedCheck_keepsItsReason() {
        gate.onCreated(openedToAnAccount = true)
        gate.onStopped()
        now += 2 * hour
        gate.onStarted()
        assertEquals(CheckTrigger.OPENED_TO_AN_ACCOUNT, gate.claim())
        assertNull(gate.claim())
    }

    /**
     * Before the terms are accepted the activity does not claim, so the check stays owed;
     * and a claim made anyway does not let a request out.
     */
    @Test
    fun noCheck_beforeTheTermsAreAccepted() {
        gate.onCreated(openedToAnAccount = true)
        assertFalse(checkGoesOut(lastCheckEpochMs = null, termsAccepted = false))
    }
}
