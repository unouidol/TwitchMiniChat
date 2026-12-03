package com.fs.twitchminichat.pcg

import com.fs.twitchminichat.BundledPcgCatalogFixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

/**
 * The choice "Update Pokédex" makes between reading 2 and today's Spawnable path, on which
 * every missing-dex alert depends. Reading 2 needs positive evidence; anything else keeps
 * today's path, and with it today's checks and messages.
 */
class PcgManualPokedexRoutingTest {

    // --- A new tap -----------------------------------------------------------------------

    @Test
    fun spawnableOnlyKeepsTodaysPath() {
        val read = mainDex(spawnable = true, starters = false, legendaries = false)
        assertEquals(SPAWNABLE, tap(VALID_SPAWNABLE, read))
        assertEquals(SPAWNABLE, tap(null, read))
    }

    @Test
    fun startersOrLegendariesWithSpawnableOffTakeReadingTwo() {
        listOf(
            "starters" to mainDex(starters = true, legendaries = false),
            "legendaries" to mainDex(starters = false, legendaries = true),
            "both" to mainDex(starters = true, legendaries = true)
        ).forEach { (label, read) ->
            assertEquals(label, CATEGORY, tap(NEEDS_SPAWNABLE_ONLY_HINT, read))
            assertEquals(label, CATEGORY, tap(null, read))
        }
    }

    /** Reading 2's own gate then refuses with its own message, here "turn off Obtained". */
    @Test
    fun obtainedOnTheCategoryPageStillTakesReadingTwo() {
        assertEquals(CATEGORY, tap(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(starters = true, obtained = true)))
    }

    /** Today's path then refuses with today's `pcg_pokedex_spawnable_only_required`. */
    @Test
    fun spawnablePlusAnotherFilterKeepsTodaysPath() {
        listOf(
            mainDex(spawnable = true, starters = true, legendaries = false),
            mainDex(spawnable = true, starters = false, legendaries = true),
            mainDex(spawnable = true, starters = true, legendaries = true)
        ).forEach { read ->
            assertEquals(SPAWNABLE, tap(NEEDS_SPAWNABLE_ONLY_HINT, read))
            assertEquals(SPAWNABLE, tap(null, read))
        }
    }

    @Test
    fun spawnableOffWithNoCategoryKeepsTodaysPath() {
        assertEquals(SPAWNABLE, tap(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(starters = false, legendaries = false)))
    }

    @Test
    fun noFreshReadKeepsTodaysPath() {
        val categoryPage = mainDex(starters = true)
        assertEquals(SPAWNABLE, tap(NEEDS_SPAWNABLE_ONLY_HINT, null))
        assertEquals(SPAWNABLE, tap(null, null))

        // Stale: one millisecond past the reads' age limit.
        val stale = categoryPage.copy(receivedAtMs = NOW - PcgAltDexReadingGate.READ_MAX_AGE_MS - 1)
        assertEquals(SPAWNABLE, tap(NEEDS_SPAWNABLE_ONLY_HINT, stale))
        assertEquals(SPAWNABLE, tap(null, stale))

        // From the future, as after a clock problem: never trusted.
        assertEquals(SPAWNABLE, tap(null, categoryPage.copy(receivedAtMs = NOW + 1)))

        // At the limit it still counts.
        val oldest = categoryPage.copy(receivedAtMs = NOW - PcgAltDexReadingGate.READ_MAX_AGE_MS)
        assertEquals(CATEGORY, tap(null, oldest))
    }

    @Test
    fun altDexShownNeverTakesReadingTwo() {
        val altDex = mainDex(starters = true).copy(dexLabel = "Alt Dex", dexLabelActive = true)
        assertEquals(SPAWNABLE, tap(NEEDS_SPAWNABLE_ONLY_HINT, altDex))
        assertEquals(SPAWNABLE, tap(null, altDex))
    }

    @Test
    fun anUnreadableSpawnableFilterKeepsTodaysPath() {
        val noSpawnable = mainDex(starters = true).let { read ->
            read.copy(filters = read.filters.filterNot { it.name == "Spawnable" })
        }
        assertEquals(SPAWNABLE, tap(null, noSpawnable))

        val noCheckbox = mainDex(starters = true).let { read ->
            read.copy(filters = read.filters.map {
                if (it.name == "Spawnable") it.copy(hasCheckbox = false) else it
            })
        }
        assertEquals(SPAWNABLE, tap(null, noCheckbox))
    }

    @Test
    fun contentJsDisagreeingKeepsTodaysPath() {
        val categoryPage = mainDex(starters = true)
        assertEquals(SPAWNABLE, tap(VALID_SPAWNABLE, categoryPage))
        assertEquals(SPAWNABLE, tap(OFF_POKEDEX_TAB, categoryPage))
    }

    // --- A tap already waiting as reading 1 -------------------------------------------------

    @Test
    fun aWaitingTapIsHandedToReadingTwoOnlyOnTheCategoryPage() {
        assertEquals(CATEGORY, waiting(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(starters = true)))
        assertEquals(CATEGORY, waiting(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(starters = false, legendaries = true)))

        assertEquals(SPAWNABLE, waiting(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(spawnable = true, starters = true)))
        assertEquals(SPAWNABLE, waiting(NEEDS_SPAWNABLE_ONLY_HINT, null))
        assertEquals(
            SPAWNABLE,
            waiting(
                NEEDS_SPAWNABLE_ONLY_HINT,
                mainDex(starters = true).copy(receivedAtMs = NOW - PcgAltDexReadingGate.READ_MAX_AGE_MS - 1)
            )
        )
        assertEquals(
            SPAWNABLE,
            waiting(NEEDS_SPAWNABLE_ONLY_HINT, mainDex(starters = true).copy(dexLabel = "Alt Dex", dexLabelActive = true))
        )
    }

    @Test
    fun aWaitingTapThatContentJsDoesNotRefuseStaysOnTodaysPath() {
        val categoryPage = mainDex(starters = true)
        assertEquals(SPAWNABLE, waiting(VALID_SPAWNABLE, categoryPage))
        assertEquals(SPAWNABLE, waiting(OFF_POKEDEX_TAB, categoryPage))
    }

    // --- GeckoSessionManager leaves the choice to the routing ------------------------------

    @Test
    fun geckoSessionManagerDecidesOnlyThroughTheRouting() {
        val source = readProductionSource("pcg/GeckoSessionManager.kt")

        assertEquals(1, Regex("""PcgManualPokedexRouting\.forTap\(""").findAll(source).count())
        assertEquals(1, Regex("""PcgManualPokedexRouting\.forWaitingTap\(""").findAll(source).count())
        assertTrue(source.contains("if (route == PcgManualPokedexRoute.CATEGORY_READING) {"))
        assertTrue(source.contains(") == PcgManualPokedexRoute.CATEGORY_READING -> {"))
        assertFalse(source.contains("isCategoryPage("))
    }

    private fun tap(content: PcgContentPokedexView?, read: PcgDexPageRead?) =
        PcgManualPokedexRouting.forTap(contentState = content, latestDexRead = read, nowMs = NOW)

    private fun waiting(content: PcgContentPokedexView, read: PcgDexPageRead?) =
        PcgManualPokedexRouting.forWaitingTap(contentState = content, latestDexRead = read, nowMs = NOW)

    private fun mainDex(
        spawnable: Boolean = false,
        starters: Boolean = true,
        legendaries: Boolean = false,
        obtained: Boolean = false
    ) = PcgDexPageRead(
        dexLabelFound = true,
        dexLabel = "Main Dex",
        dexLabelActive = false,
        filters = listOf(
            PcgDexPageRead.Filter("Spawnable", hasCheckbox = true, checked = spawnable),
            PcgDexPageRead.Filter("Starters", hasCheckbox = true, checked = starters),
            PcgDexPageRead.Filter("Legendaries", hasCheckbox = true, checked = legendaries),
            PcgDexPageRead.Filter("Obtained", hasCheckbox = true, checked = obtained)
        ),
        searchFound = true,
        searchEmpty = true,
        counterText = "0 / 3",
        entryCount = 3,
        entries = null,
        readAtPageMs = 1_700_000_000_000L,
        receivedAtMs = NOW - 100L
    )

    private fun readProductionSource(fileName: String): String {
        val path = BundledPcgCatalogFixture.findAppModuleDirectory()
            .resolve("src/main/java/com/fs/twitchminichat")
            .resolve(fileName)
        return String(Files.readAllBytes(path), Charsets.UTF_8)
    }

    private companion object {
        const val NOW = 100_000L
        val SPAWNABLE = PcgManualPokedexRoute.SPAWNABLE_READING
        val CATEGORY = PcgManualPokedexRoute.CATEGORY_READING

        val VALID_SPAWNABLE = PcgContentPokedexView(
            onPokedexTab = true,
            validForMissingDexUpload = true,
            needsSpawnableOnlyHint = false
        )
        val NEEDS_SPAWNABLE_ONLY_HINT = PcgContentPokedexView(
            onPokedexTab = true,
            validForMissingDexUpload = false,
            needsSpawnableOnlyHint = true
        )
        val OFF_POKEDEX_TAB = PcgContentPokedexView(
            onPokedexTab = false,
            validForMissingDexUpload = false,
            needsSpawnableOnlyHint = false
        )
    }
}
