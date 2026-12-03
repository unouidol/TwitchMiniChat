package com.fs.twitchminichat

import com.fs.twitchminichat.pcg.catalog.PcgPokemonNameNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

/**
 * The panel's Dex line for starters and legendaries, from reading 2's store
 * ([PcgPokedexCategorySnapshotStore]) beside the Spawnable reading.
 *
 * A category's reading lists every missing species of that category, so a species of a
 * category read is REGISTERED when no reading lists it, and MISSING when any reading does.
 * A category not read leaves its species UNKNOWN, as before reading 2. Repeat Ball keeps
 * following REGISTERED alone.
 */
class QuickCatchCategoryReadingsPanelTest {

    private val index = BundledPcgCatalogFixture.speciesIndex

    @Test
    fun starterAbsentFromAStartersReadingIsRegisteredWithRepeatBall() {
        listOf("Piplup", "Bulbasaur", "His Typhlosion", "Venusaur (Clone)").forEach { name ->
            val starter = spawn(name)
            val context = resolve(starter, spawnable = setOf("pikachu"), starters = setOf("chikorita"))

            assertEquals(name, REGISTERED, context.dexEntryStatus)
            assertEquals(name, true, context.isAlreadyCaught)
            assertEquals(name, 75, repeatBallScore(starter, context))
        }
    }

    @Test
    fun legendaryAbsentFromALegendariesReadingIsRegisteredWithRepeatBall() {
        listOf("Mewtwo", "Fire Arceus", "Basculegion (F)").forEach { name ->
            val legendary = spawn(name)
            val context = resolve(legendary, spawnable = null, legendaries = setOf("zapdos"))

            assertEquals(name, REGISTERED, context.dexEntryStatus)
            assertEquals(name, 75, repeatBallScore(legendary, context))
        }
    }

    @Test
    fun speciesListedByItsCategorysReadingIsMissingWithoutRepeatBall() {
        val piplup = spawn("Piplup")
        val starterContext = resolve(piplup, spawnable = null, starters = setOf("piplup"))
        assertEquals(MISSING, starterContext.dexEntryStatus)
        assertEquals(false, starterContext.isAlreadyCaught)
        assertEquals(0, repeatBallScore(piplup, starterContext))

        // Any form of the species: the main dex holds one entry per species.
        assertEquals(
            MISSING,
            resolve(spawn("Fire Arceus"), spawnable = null, legendaries = setOf("arceus"))
                .dexEntryStatus
        )
    }

    @Test
    fun aCategoryNotReadLeavesItsSpeciesUnknown() {
        // Starters read: legendaries and Spawnable species stay unknown without their readings.
        val startersOnly = mapOf(MainDexCategory.STARTERS to setOf("chikorita"))
        listOf("Mewtwo", "Cacnea").forEach { name ->
            val context = resolveWith(spawn(name), spawnable = null, categories = startersOnly)
            assertEquals(name, UNKNOWN, context.dexEntryStatus)
            assertNull(name, context.isAlreadyCaught)
        }

        // Legendaries read: a starter stays unknown.
        assertEquals(
            UNKNOWN,
            resolve(spawn("Piplup"), spawnable = setOf("pikachu"), legendaries = setOf("zapdos"))
                .dexEntryStatus
        )
    }

    @Test
    fun spawnableReadingStillDecidesSpawnableSpeciesAlone() {
        val cacnea = spawn("Cacnea")
        assertEquals(
            REGISTERED,
            resolve(cacnea, spawnable = setOf("pikachu"), starters = setOf("piplup")).dexEntryStatus
        )
        assertEquals(
            MISSING,
            resolve(cacnea, spawnable = setOf("cacnea"), starters = setOf("piplup")).dexEntryStatus
        )
    }

    /** A key in any stored reading is missing, whichever store holds it. */
    @Test
    fun aMissingKeyCountsFromEitherStore() {
        assertEquals(
            MISSING,
            resolve(spawn("Piplup"), spawnable = setOf("piplup"), starters = setOf("chikorita"))
                .dexEntryStatus
        )
    }

    /**
     * Every entry name of the PCG main-Pokédex page, as a spawn, with all three categories
     * read: REGISTERED when no reading lists its species, MISSING when its category's reading
     * lists its own key.
     */
    @Test
    fun everyMainDexPageNameIsDecidedWithAllThreeReadings() {
        val failures = mutableListOf<String>()

        CapturedPcgMainDexCategories.entriesByCategory.forEach { (category, pageEntries) ->
            pageEntries.forEach { pageEntry ->
                val pageSpawn = spawn(pageEntry.name)
                val ownKey = PcgPokemonNameNormalizer.normalize(pageEntry.name)

                fun check(label: String, own: Boolean, expected: QuickCatchDexEntryStatus) {
                    val listed = if (own) setOf(ownKey) else emptySet()
                    val readings = mapOf(
                        MainDexCategory.STARTERS to
                            if (category == MainDexCategory.STARTERS) listed else emptySet(),
                        MainDexCategory.LEGENDARIES to
                            if (category == MainDexCategory.LEGENDARIES) listed else emptySet()
                    )
                    val spawnable = if (category == MainDexCategory.SPAWNABLE) listed else emptySet()
                    val actual = resolveWith(pageSpawn, spawnable, readings).dexEntryStatus
                    if (actual != expected) failures += "${pageEntry.name} $label: $actual"
                }

                check("absent", own = false, expected = REGISTERED)
                check("own key", own = true, expected = MISSING)
            }
        }

        assertEquals(emptyList<String>(), failures)
    }

    @Test
    fun noReadingAtAllKeepsEverySpeciesUnknown() {
        listOf("Piplup", "Mewtwo", "Cacnea").forEach { name ->
            assertEquals(name, UNKNOWN, resolveWith(spawn(name), null, emptyMap()).dexEntryStatus)
        }
    }

    @Test
    fun withoutTheSpeciesIndexCategoryReadingsDecideNothing() {
        val context = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn("Piplup"),
            pokedexSnapshot = null,
            mostWantedNames = emptySet(),
            speciesIndex = null,
            categoryReadings = readings(mapOf(MainDexCategory.STARTERS to setOf("chikorita")))
        )
        assertEquals(UNKNOWN, context.dexEntryStatus)
    }

    /** Spawnable is store 1's alone: store 2 refuses it, and the panel never reads it there. */
    @Test
    fun aSpawnableEntryInTheCategoryReadingsNeverRegistersSpawnableSpecies() {
        val context = resolveWith(
            spawn("Cacnea"),
            spawnable = null,
            categories = mapOf(MainDexCategory.SPAWNABLE to setOf("pikachu"))
        )
        assertEquals(UNKNOWN, context.dexEntryStatus)
    }

    /**
     * The provider needs a Context, so its wiring is pinned in its source: it loads store 2,
     * loads the species index when only store 2 holds a reading, and passes store 2 on.
     */
    @Test
    fun theProviderLoadsTheCategoryReadingsAndTheIndexForThem() {
        val source = readProductionSource("QuickCatchProfileSpawnContext.kt")
        val provider = source.substring(source.indexOf("object QuickCatchProfileSpawnContextProvider"))

        assertTrue(provider.contains("PcgPokedexCategorySnapshotStore.load("))
        assertTrue(
            provider.contains(
                "val speciesIndex = if (pokedexSnapshot == null && categoryReadings.isEmpty()) {"
            )
        )
        assertTrue(provider.contains("categoryReadings = categoryReadings"))
    }

    private fun readProductionSource(fileName: String): String {
        val path = BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/java/com/fs/twitchminichat")
            .resolve(fileName)
        return String(Files.readAllBytes(path), Charsets.UTF_8)
    }

    private fun resolve(
        spawn: SpawnSnapshot,
        spawnable: Set<String>?,
        starters: Set<String>? = null,
        legendaries: Set<String>? = null
    ): QuickCatchProfileSpawnContext {
        val categories = buildMap {
            starters?.let { put(MainDexCategory.STARTERS, it) }
            legendaries?.let { put(MainDexCategory.LEGENDARIES, it) }
        }
        return resolveWith(spawn, spawnable, categories)
    }

    private fun resolveWith(
        spawn: SpawnSnapshot,
        spawnable: Set<String>?,
        categories: Map<MainDexCategory, Set<String>>
    ): QuickCatchProfileSpawnContext {
        return QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn,
            pokedexSnapshot = spawnable?.let {
                PcgPokedexSnapshot(missingNameKeys = it, updatedAtMs = 1_000L)
            },
            mostWantedNames = emptySet(),
            speciesIndex = index,
            categoryReadings = readings(categories)
        )
    }

    private fun readings(
        categories: Map<MainDexCategory, Set<String>>
    ): Map<MainDexCategory, PcgPokedexCategoryReading> {
        return categories.mapValues { (_, missing) ->
            PcgPokedexCategoryReading(missingNameKeys = missing, readAtMs = 2_000L)
        }
    }

    private fun repeatBallScore(
        spawn: SpawnSnapshot,
        context: QuickCatchProfileSpawnContext
    ): Int {
        return CatchBallRecommender.recommend(
            presets = CatchBallCatalog.createSmartCandidatePresets(),
            spawn = spawn,
            buddy = null,
            isAlreadyCaught = context.isAlreadyCaught
        ).single { recommendation -> recommendation.preset.ballId == "repeat_ball" }.score
    }

    private fun spawn(name: String): SpawnSnapshot = BundledPcgCatalogFixture.spawn(name)

    private companion object {
        val REGISTERED = QuickCatchDexEntryStatus.REGISTERED
        val MISSING = QuickCatchDexEntryStatus.MISSING
        val UNKNOWN = QuickCatchDexEntryStatus.UNKNOWN
    }
}
