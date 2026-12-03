package com.fs.twitchminichat

import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Store 2 of `docs/design-pcg-dex-readings.md`: per profile, the last accepted reading of each
 * category outside Spawnable. Each reading replaces only the categories it read.
 */
class PcgPokedexCategorySnapshotStoreTest {

    @Test
    fun aReadingIsStoredAsNormalizedKeysPerCategory() {
        val preferences = InMemorySharedPreferences()

        val stored = PcgPokedexCategorySnapshotStore.saveReading(
            preferences,
            PROFILE_A,
            mapOf(
                MainDexCategory.STARTERS to listOf("Bulbasaur", "Mr. Mime", " "),
                MainDexCategory.LEGENDARIES to emptyList()
            ),
            readAtMs = 7L
        )

        val expected = mapOf(
            MainDexCategory.STARTERS to PcgPokedexCategoryReading(setOf("bulbasaur", "mr mime"), 7L),
            MainDexCategory.LEGENDARIES to PcgPokedexCategoryReading(emptySet(), 7L)
        )
        assertEquals(expected, stored)
        assertEquals(expected, PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A))
    }

    @Test
    fun aReadingReplacesOnlyTheCategoriesItRead() {
        val preferences = InMemorySharedPreferences()
        PcgPokedexCategorySnapshotStore.saveReading(
            preferences,
            PROFILE_A,
            mapOf(
                MainDexCategory.STARTERS to listOf("Bulbasaur"),
                MainDexCategory.LEGENDARIES to listOf("Mewtwo")
            ),
            readAtMs = 1L
        )

        PcgPokedexCategorySnapshotStore.saveReading(
            preferences,
            PROFILE_A,
            mapOf(MainDexCategory.STARTERS to listOf("Charmander")),
            readAtMs = 2L
        )

        assertEquals(
            mapOf(
                MainDexCategory.STARTERS to PcgPokedexCategoryReading(setOf("charmander"), 2L),
                MainDexCategory.LEGENDARIES to PcgPokedexCategoryReading(setOf("mewtwo"), 1L)
            ),
            PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A)
        )
    }

    @Test
    fun profilesAreKeptApart() {
        val preferences = InMemorySharedPreferences()
        PcgPokedexCategorySnapshotStore.saveReading(
            preferences, PROFILE_A, mapOf(MainDexCategory.STARTERS to listOf("Bulbasaur")), 1L
        )

        assertEquals(emptyMap<MainDexCategory, PcgPokedexCategoryReading>(), PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_B))

        PcgPokedexCategorySnapshotStore.clearProfile(preferences, PROFILE_B)
        assertEquals(1, PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A).size)
        PcgPokedexCategorySnapshotStore.clearProfile(preferences, PROFILE_A)
        assertTrue(PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A).isEmpty())
        assertTrue(preferences.keys.isEmpty())
    }

    /** Spawnable is store 1's: this store refuses it rather than holding a second copy. */
    @Test
    fun spawnableABlankProfileAndNothingReadStoreNothing() {
        val preferences = InMemorySharedPreferences()

        assertNull(
            PcgPokedexCategorySnapshotStore.saveReading(
                preferences, PROFILE_A, mapOf(MainDexCategory.SPAWNABLE to listOf("Pikachu")), 1L
            )
        )
        assertNull(
            PcgPokedexCategorySnapshotStore.saveReading(
                preferences, "  ", mapOf(MainDexCategory.STARTERS to listOf("Bulbasaur")), 1L
            )
        )
        assertNull(PcgPokedexCategorySnapshotStore.saveReading(preferences, PROFILE_A, emptyMap(), 1L))
        assertTrue(preferences.keys.isEmpty())
    }

    @Test
    fun anUnknownSchemaOrDamagedValueReadsAsNoReading() {
        val preferences = InMemorySharedPreferences()
        PcgPokedexCategorySnapshotStore.saveReading(
            preferences, PROFILE_A, mapOf(MainDexCategory.STARTERS to listOf("Bulbasaur")), 1L
        )
        val key = preferences.keys.single()
        val raw = preferences.getString(key, null)!!

        preferences.edit().putString(key, raw.replace("\"schemaVersion\":1", "\"schemaVersion\":2")).apply()
        assertTrue(PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A).isEmpty())

        preferences.edit().putString(key, "{not json").apply()
        assertTrue(PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A).isEmpty())

        preferences.edit().putString(key, raw.replace("\"missingNameKeys\"", "\"other\"")).apply()
        assertTrue(PcgPokedexCategorySnapshotStore.load(preferences, PROFILE_A).isEmpty())
    }

    /** Store 2 is its own file, never store 1's or store 3's. */
    @Test
    fun usesItsOwnPreferencesFile() {
        assertEquals("pcg_pokedex_category_snapshots", PcgPokedexCategorySnapshotStore.PREFERENCES_NAME)
        assertTrue(readProductionSource("PcgPokedexSnapshotStore.kt").contains("PREFERENCES_NAME = \"pcg_pokedex_snapshots\""))
        assertFalse(PcgPokedexCategorySnapshotStore.PREFERENCES_NAME == PcgAltDexSnapshotStore.PREFERENCES_NAME)
    }

    @Test
    fun removingAProfileClearsItsCategoryReadings() {
        val clearing = readProductionSource("AccountProfileRemovalController.kt")
            .substringAfter("private fun clearKnownLocalProfileData(")

        assertTrue(clearing.contains("PcgPokedexCategorySnapshotStore.clearProfile(context, profileId)"))
    }

    /** The keep-accounts reset deletes every preferences file it does not keep by name. */
    @Test
    fun theKeepAccountsResetDeletesTheCategoryFile() {
        val kept = LocalDataCleaner.keepAccountsExclusions(setOf(AccountRepository.LEGACY_PREFERENCES_NAME))

        assertFalse(PcgPokedexCategorySnapshotStore.PREFERENCES_NAME in kept)
    }

    @Test
    fun theStoreWritesOnlyItsPreferencesFile() {
        val store = readProductionSource("PcgPokedexCategorySnapshotStore.kt")

        assertTrue(store.contains(".getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)"))
        listOf("filesDir", "openFileOutput", "File(", "getDatabasePath", "cacheDir").forEach { other ->
            assertFalse(other, store.contains(other))
        }
    }

    private fun readProductionSource(fileName: String): String {
        val path = BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/java/com/fs/twitchminichat")
            .resolve(fileName)
        return String(Files.readAllBytes(path), Charsets.UTF_8)
    }

    private companion object {
        const val PROFILE_A = "profile-a"
        const val PROFILE_B = "profile-b"
    }
}
