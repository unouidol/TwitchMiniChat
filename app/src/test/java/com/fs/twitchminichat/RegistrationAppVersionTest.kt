package com.fs.twitchminichat

import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Each `register_fcm` request carries the installed app version, so that the TMC Control
 * Center can show which build every phone runs, and the bundled privacy policy says so.
 *
 * tmc-backend at `53fe1b4` ignores both keys (`PushEndpointService.register_fcm` reads only the
 * device, token and profile fields); a later backend change stores them on the device record.
 */
class RegistrationAppVersionTest {

    @Test
    fun theRegistrationCarriesTheInstalledVersionNameAndCode() {
        val payload = FcmRegistrationUploader.registrationPayload(
            deviceId = "device",
            deviceName = "Maker Model",
            token = "token",
            profileId = "profile"
        )

        assertEquals(BuildConfig.VERSION_NAME, payload.getString("app_version_name"))
        assertEquals(BuildConfig.VERSION_CODE, payload.getInt("app_version_code"))
        // A number, never its text: the server takes the code as an integer.
        assertTrue(payload.get("app_version_code") is Int)
        assertTrue(payload.get("app_version_name") is String)
    }

    /** Nothing else in the payload changes: the four fields it had, and the two new ones. */
    @Test
    fun theRegistrationKeepsItsOtherFieldsAndAddsNoMore() {
        val payload = FcmRegistrationUploader.registrationPayload(
            deviceId = "device",
            deviceName = "Maker Model",
            token = "token",
            profileId = "profile",
            appVersionName = "5.7.0-dev",
            appVersionCode = 11
        )

        assertEquals(
            setOf(
                "device_id", "device_name", "fcm_token", "profile_id",
                "app_version_name", "app_version_code"
            ),
            payload.keys().asSequence().toSet()
        )
        assertEquals("device", payload.getString("device_id"))
        assertEquals("Maker Model", payload.getString("device_name"))
        assertEquals("token", payload.getString("fcm_token"))
        assertEquals("profile", payload.getString("profile_id"))
        assertEquals("5.7.0-dev", payload.getString("app_version_name"))
        assertEquals(11, payload.getInt("app_version_code"))
    }

    /** The request the app sends is built by [FcmRegistrationUploader.registrationPayload]. */
    @Test
    fun theRegisterRequestIsBuiltByTheTestedPayload() {
        val signature = "private fun uploadTokenBlocking("
        assertTrue("missing: $signature", uploader.contains(signature))
        val body = uploader.substringAfter(signature).substringBefore("\n    }\n")

        assertTrue(body.contains("val payload = registrationPayload("))
        assertTrue(body.contains("payload = payload,"))
        assertTrue(body.contains("logLabel = \"register_fcm\""))
        assertFalse(body.contains("JSONObject()"))
    }

    @Test
    fun thePrivacyPolicySaysARegistrationCarriesTheAppVersion() {
        val privacy = policy("privacy.html")

        assertTrue(
            privacy.contains(
                "Each registration also carries the phone's manufacturer and model name, as " +
                    "Android reports them, and the version of TMC installed on it."
            )
        )
        // Dated 2026-11-30 by this change, then 2026-12-03 by reading 2's disclosure (D5).
        assertTrue(privacy.contains("Last updated: 2026-12-03"))
    }

    private val uploader: String by lazy {
        val path = BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/java/com/fs/twitchminichat/FcmRegistrationUploader.kt")
        String(Files.readAllBytes(path), Charsets.UTF_8).replace("\r\n", "\n")
    }

    private fun policy(name: String): String {
        val path = BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/assets/policies/$name")
        return String(Files.readAllBytes(path), Charsets.UTF_8)
            .replace("\r\n", "\n")
            .replace(Regex("""\s*\n\s*"""), " ")
    }
}
