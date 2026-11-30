package com.fs.twitchminichat

import java.security.MessageDigest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Holds the app's spawn species resolution to tmc-backend's, name by name.
 *
 * `src/test/resources/main_dex_species_cases_v1.json` maps each name to the key that
 * tmc-backend's `fcm_sender.main_dex_key` returned for it, at the commit the file records,
 * run in a temporary copy of that commit. The missing-Dex alert decides with that key, so the
 * Smart Catch panel must reach the same species for the same name, or the two would contradict
 * each other on one spawn.
 *
 * When a case fails, do not edit the expected value: run the backend again on the name and
 * find out which side changed. A disagreement is a question for both repositories.
 */
class MainDexSpeciesCasesTest {

    private val index = BundledPcgCatalogFixture.speciesIndex
    private val speciesKeys = index.species.mapTo(HashSet(), MainDexSpecies::key)

    @Test
    fun casesRecordTheBackendCommitAndTheSpeciesTableTheAppCarries() {
        val backend = fixture.getJSONObject("backend")

        assertEquals("unouidol/tmc-backend", backend.getString("repository"))
        assertEquals("53fe1b4f7a800b2e0a07f67de7c4b7266240abb4", backend.getString("commit"))
        assertEquals("fcm_sender.main_dex_key", backend.getString("function"))
        // The backend ran with the species table the app's own copy holds, blob for blob.
        assertEquals(backend.getString("speciesTableBlob"), gitBlobOf(BACKEND_TABLE_RESOURCE))
        assertEquals(3_223, cases.size)
        assertEquals(4, cases.values.count { key -> key == null })
    }

    @Test
    fun everyNameKeysAsTheBackendKeysIt() {
        val mismatches = cases.mapNotNull { (name, expected) ->
            val actual = index.mainDexKey(name)
            if (actual == expected) null else "${quoted(name)}: backend $expected, app $actual"
        }

        assertEquals(emptyList<String>(), mismatches)
    }

    /**
     * The panel's species is the species of that key, and none when the backend's key is no
     * species: the fallback keys of names outside the table stay keys of their own.
     */
    @Test
    fun everyKeyIsASpeciesExactlyWhenTheBackendsIs() {
        val mismatches = cases.mapNotNull { (name, expected) ->
            val expectedSpecies = expected?.takeIf(speciesKeys::contains)
            val actual = index.speciesOfSpawnName(name)?.key
            if (actual == expectedSpecies) null else "${quoted(name)}: backend $expectedSpecies, app $actual"
        }

        assertEquals(emptyList<String>(), mismatches)
    }

    @Test
    fun theReportedAndTheUnknownNamesAreAmongTheCases() {
        assertEquals("deerling", cases.getValue("Deerling (Spring)"))
        assertEquals("sawsbuck", cases.getValue("Sawsbuck (Spring)"))
        assertEquals("deerling", index.mainDexKey("Deerling (Spring)"))
        assertEquals("sawsbuck", index.mainDexKey("Sawsbuck (Spring)"))
        // A name outside the table keys as itself, as in the backend, so a stored key of the
        // same text matches it.
        assertEquals("missingno", cases.getValue("MissingNo"))
        assertEquals("missingno", cases.getValue("MissingNo (Spring)"))
        assertEquals("missingno", index.mainDexKey("MissingNo (Spring)"))
        assertEquals(null, index.speciesOfSpawnName("MissingNo"))
    }

    private fun quoted(name: String): String {
        return JSONObject.quote(name)
    }

    /** Git's blob name of a resource, with the checkout's CRLF line ends undone. */
    private fun gitBlobOf(resource: String): String {
        val bytes = String(readResource(resource), Charsets.UTF_8)
            .replace("\r\n", "\n")
            .toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-1")
        digest.update("blob ${bytes.size}\u0000".toByteArray(Charsets.US_ASCII))
        digest.update(bytes)
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    private companion object {
        const val CASES_RESOURCE = "main_dex_species_cases_v1.json"
        const val BACKEND_TABLE_RESOURCE = "main_dex_species/main_dex_species_table_v1.json"

        fun readResource(resource: String): ByteArray {
            val stream = requireNotNull(
                MainDexSpeciesCasesTest::class.java.classLoader?.getResourceAsStream(resource)
            ) { "Missing test resource $resource" }
            return stream.use { input -> input.readBytes() }
        }

        val fixture: JSONObject by lazy {
            JSONObject(String(readResource(CASES_RESOURCE), Charsets.UTF_8))
        }

        /** Name to the backend's key; null where the backend's key was empty. */
        val cases: Map<String, String?> by lazy {
            val json = fixture.getJSONObject("cases")
            json.keys().asSequence().associateWith { name ->
                if (json.isNull(name)) null else json.getString(name)
            }
        }
    }
}
