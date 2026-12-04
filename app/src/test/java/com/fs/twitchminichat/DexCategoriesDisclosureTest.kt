package com.fs.twitchminichat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

/**
 * Reading 2's disclosure and wiring (owner's decision D5 of 2026-12-03): the bundled privacy
 * policy says that Update Pokédex sends the missing Pokémon of the categories the user filtered
 * the Pokédex to, and the app sends them once per accepted reading, only to
 * `/upload_dex_categories`.
 *
 * The bundled copy is what users read in the gate and in Safety & Privacy. The web copy lives in
 * another repository and is not checked here.
 */
class DexCategoriesDisclosureTest {

    @Test
    fun privacySaysTheCategoriesAreSentAndWhen() {
        val privacy = policy("privacy.html")

        assertTrue(
            privacy.contains(
                "When you tap Update Pokédex, the list of Pokémon missing from your Pokédex, in " +
                    "the categories you filtered it to (Spawnable, Starters, Legendaries), is sent " +
                    "to the TwitchMiniChat server, with your account's identifier and Twitch " +
                    "username, and, for Starters and Legendaries, the time it was read, so that the " +
                    "server can send the spawn alerts you choose."
            )
        )
        assertFalse(privacy.contains("the list of spawnable Pokémon missing from your Pokédex"))
    }

    /**
     * Terms version 5 raises the gate once more, so the gate names what is new (owner's decision
     * of 2026-12-04), as versions 3 and 4 did with their own line.
     */
    @Test
    fun theTermsGateNamesTheCategoriesSent() {
        val module = BundledPcgCatalogFixture.findAppModuleDirectory()
        val gate = read(module.resolve("src/main/res/layout/dialog_terms_gate.xml"))
        val strings = read(module.resolve("src/main/res/values/strings.xml"))

        assertTrue(gate.contains("android:text=\"@string/terms_gate_dex_categories\""))
        assertTrue(
            strings.contains(
                "<string name=\"terms_gate_dex_categories\">If you press Update Pokédex with the " +
                    "Starters or Legendaries filter, TMC also sends the TwitchMiniChat server the " +
                    "Starters or Legendaries missing from your Pokédex, so it can alert you when " +
                    "one spawns.</string>"
            )
        )
        // After the Alt Dex line, like each earlier raise after the one before it.
        assertTrue(
            gate.indexOf("@string/terms_gate_alt_dex") <
                gate.indexOf("@string/terms_gate_dex_categories")
        )
    }

    /** Store 2's list reaches the server only after an accepted reading, once, off the main thread. */
    @Test
    fun anAcceptedReadingIsSentOnceAndOnlyToTheCategoriesRoute() {
        val body = functionBody(
            readSource("pcg/GeckoSessionManager.kt"),
            "private fun saveManualCategoryReading("
        )

        assertEquals(1, Regex("""uploader\.send\(""").findAll(body).count())
        assertTrue(body.contains("thread(start = true, name = \"dex-categories-upload\")"))
        assertTrue(body.contains("R.string.dex_categories_upload_url"))
        assertTrue(body.contains("transport = HttpBackendJsonTransport"))
        assertFalse(body.contains("uploadDexList"))
        assertFalse(body.contains("dex_upload_url"))
        // Store 2 first, then the upload: a failed send leaves the reading on this phone.
        assertTrue(
            body.indexOf("PcgPokedexCategorySnapshotStore.saveReading(") <
                body.indexOf("uploader.send(")
        )
        // One message per tap, chosen by the result.
        assertEquals(1, Regex("""showManualUpdateResultTextToastOnMain\(""").findAll(body).count())
        assertTrue(body.contains("R.string.pcg_pokedex_categories_updated_and_sent"))
        assertTrue(body.contains("R.string.pcg_pokedex_categories_upload_failed"))
    }

    private fun functionBody(source: String, signature: String): String {
        val start = source.indexOf(signature)
        assertTrue(signature, start >= 0)
        val next = source.indexOf("\n    private fun ", start + signature.length)
            .takeIf { it >= 0 } ?: source.length
        return source.substring(start, next)
    }

    private fun readSource(fileName: String): String = read(
        BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/java/com/fs/twitchminichat")
            .resolve(fileName)
    )

    private fun policy(name: String): String = read(
        BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/assets/policies/$name")
    )

    private fun read(path: java.nio.file.Path): String =
        String(Files.readAllBytes(path), Charsets.UTF_8).replace("\r\n", "\n")
}
