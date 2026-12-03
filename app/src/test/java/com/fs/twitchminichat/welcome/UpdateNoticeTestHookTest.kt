package com.fs.twitchminichat.welcome

import com.fs.twitchminichat.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The update notice's test hook exists in devDebug and nowhere else: its BuildConfig flag
 * and its receiver class. This runs in every variant whose unit tests run, the two debug
 * ones in continuous integration. The release variants are covered by the merged-manifest
 * check, `checkUpdateNoticeTestHook`, which continuous integration also runs.
 */
class UpdateNoticeTestHookTest {

    private val isDevDebug = BuildConfig.FLAVOR == "dev" && BuildConfig.BUILD_TYPE == "debug"

    @Test
    fun theFlag_isOnInDevDebugOnly() {
        assertEquals(isDevDebug, BuildConfig.UPDATE_NOTICE_TEST_HOOK)
    }

    @Test
    fun theReceiver_isCompiledIntoDevDebugOnly() {
        val present = runCatching {
            Class.forName("com.fs.twitchminichat.welcome.DebugUpdateNoticeReceiver")
        }.isSuccess
        assertEquals(isDevDebug, present)
    }

    /** Dev never checks the network, test hook or not. */
    @Test
    fun noDevBuild_checks() {
        if (BuildConfig.FLAVOR == "dev") {
            assertEquals(false, BuildConfig.UPDATE_NOTICE_ENABLED)
        }
    }
}
