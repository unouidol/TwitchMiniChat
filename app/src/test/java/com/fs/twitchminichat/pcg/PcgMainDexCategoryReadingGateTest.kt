package com.fs.twitchminichat.pcg

import com.fs.twitchminichat.BundledPcgCatalogFixture
import com.fs.twitchminichat.CapturedPcgMainDexCategories
import com.fs.twitchminichat.MainDexCategory
import com.fs.twitchminichat.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The acceptance checks of reading 2, "Update Pokédex" on Starters and/or Legendaries, one
 * failing condition at a time.
 *
 * The pages are built from the 2026-11-23 capture of the PCG main dex
 * ([CapturedPcgMainDexCategories]): every starter listed with 🎊 and every legendary with 🔒,
 * as the page marks them, with "Obtained" off. Each test changes one value. A condition only
 * the user can change is refused at once; one the page may still be rendering waits, and its
 * reason is what the tap reports if its window ends first.
 */
class PcgMainDexCategoryReadingGateTest {

    private val starters = CapturedPcgMainDexCategories.entriesByCategory.getValue(MainDexCategory.STARTERS)
    private val legendaries = CapturedPcgMainDexCategories.entriesByCategory.getValue(MainDexCategory.LEGENDARIES)

    @Test
    fun theWholeCapturedPageIsAcceptedWithBothCategories() {
        val entries = starters.map(::starterEntry) + legendaries.map(::legendaryEntry)

        val decision = evaluateBoth(entries)

        assertTrue(decision is PcgMainDexCategoryGateDecision.Accept)
        val accepted = decision as PcgMainDexCategoryGateDecision.Accept
        assertEquals(setOf(MainDexCategory.STARTERS, MainDexCategory.LEGENDARIES), accepted.missingByCategory.keys)
        assertEquals(starters.map { it.name }, accepted.missingByCategory.getValue(MainDexCategory.STARTERS))
        assertEquals(legendaries.map { it.name }, accepted.missingByCategory.getValue(MainDexCategory.LEGENDARIES))
        assertEquals(203, accepted.missingCount)
    }

    @Test
    fun startersAloneAreAccepted() {
        val entries = starters.map(::starterEntry)
        val filters = filters(starters = true, legendaries = false)

        val decision = evaluate(read(PREVIOUS, entries, filters), read(LATEST, entries, filters))

        val accepted = decision as PcgMainDexCategoryGateDecision.Accept
        assertEquals(setOf(MainDexCategory.STARTERS), accepted.missingByCategory.keys)
        assertEquals(81, accepted.missingCount)
    }

    @Test
    fun legendariesAloneAreAccepted() {
        val entries = legendaries.map(::legendaryEntry)
        val filters = filters(starters = false, legendaries = true)

        val decision = evaluate(read(PREVIOUS, entries, filters), read(LATEST, entries, filters))

        val accepted = decision as PcgMainDexCategoryGateDecision.Accept
        assertEquals(setOf(MainDexCategory.LEGENDARIES), accepted.missingByCategory.keys)
        assertEquals(122, accepted.missingCount)
    }

    /** Both filtered, one category fully obtained: it is read as read, with nothing missing. */
    @Test
    fun aCategoryWithNothingMissingIsReadAsEmpty() {
        val entries = listOf(legendaryEntry(legendaries.first()))

        val accepted = evaluateBoth(entries) as PcgMainDexCategoryGateDecision.Accept

        assertEquals(emptyList<String>(), accepted.missingByCategory.getValue(MainDexCategory.STARTERS))
        assertEquals(listOf("Articuno"), accepted.missingByCategory.getValue(MainDexCategory.LEGENDARIES))
    }

    /** Owner's decision D7: an empty list is never accepted, after the window. */
    @Test
    fun anEmptyListWaitsAndIsThenRefused() {
        assertWait(PcgMainDexCategoryRejection.EMPTY_LIST, evaluateBoth(emptyList()))
        assertEquals(R.string.pcg_pokedex_categories_empty_list, PcgMainDexCategoryRejection.EMPTY_LIST.messageRes)
        assertFalse(PcgMainDexCategoryRejection.EMPTY_LIST.settledByTheUser)
    }

    @Test
    fun thePageIsRecognisedOnlyWithSpawnableOffAndAStarterOrLegendaryFilterOn() {
        val entries = listOf(starterEntry(starters.first()))

        assertTrue(PcgMainDexCategoryReadingGate.isCategoryPage(read(LATEST, entries)))
        assertTrue(
            PcgMainDexCategoryReadingGate.isCategoryPage(
                read(LATEST, entries, filters(starters = false, legendaries = true, obtained = true))
            )
        )
        assertFalse(
            PcgMainDexCategoryReadingGate.isCategoryPage(read(LATEST, entries, filters(spawnable = true)))
        )
        assertFalse(
            PcgMainDexCategoryReadingGate.isCategoryPage(
                read(LATEST, entries, filters(starters = false, legendaries = false))
            )
        )
        assertFalse(
            PcgMainDexCategoryReadingGate.isCategoryPage(
                read(LATEST, entries).copy(dexLabel = "Alt Dex", dexLabelActive = true)
            )
        )
        assertFalse(
            PcgMainDexCategoryReadingGate.isCategoryPage(
                read(LATEST, entries, filters().filterNot { it.name == "Spawnable" })
            )
        )
    }

    @Test
    fun whatOnlyTheUserCanChangeIsRefusedAtOnce() {
        val entries = listOf(starterEntry(starters.first()))
        fun refusedWith(expected: PcgMainDexCategoryRejection, change: (PcgDexPageRead) -> PcgDexPageRead) {
            assertReject(expected, evaluate(change(read(PREVIOUS, entries)), change(read(LATEST, entries))))
        }

        refusedWith(PcgMainDexCategoryRejection.NOT_MAIN_DEX) { it.copy(dexLabel = "Alt Dex", dexLabelActive = true) }
        refusedWith(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS) { it.copy(filters = filters(spawnable = true)) }
        refusedWith(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS) {
            it.copy(filters = filters(starters = false, legendaries = false))
        }
        refusedWith(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS) {
            it.copy(filters = filters() + PcgDexPageRead.Filter("Shiny", hasCheckbox = true, checked = true))
        }
        refusedWith(PcgMainDexCategoryRejection.OBTAINED_ON) { it.copy(filters = filters(obtained = true)) }
        refusedWith(PcgMainDexCategoryRejection.SEARCH_ACTIVE) { it.copy(searchEmpty = false) }
    }

    /** A filter this reading does not know is harmless while it is off. */
    @Test
    fun anUnknownFilterOffIsIgnored() {
        val entries = listOf(starterEntry(starters.first()))
        val withExtra = filters() + PcgDexPageRead.Filter("Shiny", hasCheckbox = true, checked = false)

        val decision = evaluate(read(PREVIOUS, entries, withExtra), read(LATEST, entries, withExtra))

        assertTrue(decision is PcgMainDexCategoryGateDecision.Accept)
    }

    @Test
    fun aPageStillRenderingWaits() {
        val entries = listOf(starterEntry(starters[0]), starterEntry(starters[1]))
        fun waitsWith(expected: PcgMainDexCategoryRejection, change: (PcgDexPageRead) -> PcgDexPageRead) {
            assertWait(expected, evaluate(change(read(PREVIOUS, entries)), change(read(LATEST, entries))))
        }

        waitsWith(PcgMainDexCategoryRejection.COUNTER_OBTAINED_NOT_ZERO) { it.copy(counterText = "1 / 2") }
        waitsWith(PcgMainDexCategoryRejection.PAGE_UNREADABLE) { it.copy(counterText = "") }
        waitsWith(PcgMainDexCategoryRejection.COUNT_MISMATCH) { it.copy(counterText = "0 / 3") }
        waitsWith(PcgMainDexCategoryRejection.COUNT_MISMATCH) { it.copy(entryCount = 3) }
        waitsWith(PcgMainDexCategoryRejection.NOT_ALL_GRAYSCALE) {
            it.copy(entries = it.entries!!.mapIndexed { i, e -> if (i == 1) e.copy(grayscale = false) else e })
        }
        waitsWith(PcgMainDexCategoryRejection.PAGE_UNREADABLE) { it.copy(entries = null) }
        waitsWith(PcgMainDexCategoryRejection.PAGE_UNREADABLE) {
            it.copy(filters = filters().filterNot { filter -> filter.name == "Obtained" })
        }
        waitsWith(PcgMainDexCategoryRejection.PAGE_UNREADABLE) {
            it.copy(filters = filters().map { filter ->
                if (filter.name == "Legendaries") filter.copy(hasCheckbox = false) else filter
            })
        }
    }

    @Test
    fun anEntryThatIsNotAMarkedSpeciesOfACategoryFilteredWaits() {
        val good = starterEntry(starters.first())
        fun waitsOn(bad: PcgDexPageRead.Entry, filters: List<PcgDexPageRead.Filter> = filters()) {
            val entries = listOf(good, bad)
            assertWait(
                PcgMainDexCategoryRejection.PAGE_UNREADABLE,
                evaluate(read(PREVIOUS, entries, filters), read(LATEST, entries, filters))
            )
        }

        // A starter marked as a legendary, and a legendary marked as a starter.
        waitsOn(entry("🔒Charmander", 4))
        waitsOn(entry("🎊Mewtwo", 150))
        // No marker at all: a Spawnable species, or a starter without its 🎊.
        waitsOn(entry("Pikachu", 25))
        waitsOn(entry("Charmander", 4))
        // A legendary, correctly marked, while only Starters is filtered.
        waitsOn(entry("🔒Mewtwo", 150), filters(starters = true, legendaries = false))
        // A name that is no species, an empty name, a number outside the main dex.
        waitsOn(entry("🎊MissingNo", 4))
        waitsOn(entry("🎊", 4))
        waitsOn(entry("🎊Charmander", 0))
        waitsOn(entry("🎊Charmander", 1_026))
        // The same species twice.
        waitsOn(good)
    }

    @Test
    fun noSpeciesIndexWaitsAsUnreadable() {
        val entries = listOf(starterEntry(starters.first()))

        assertWait(
            PcgMainDexCategoryRejection.PAGE_UNREADABLE,
            PcgMainDexCategoryReadingGate.evaluate(read(LATEST, entries), read(PREVIOUS, entries), NOW, null)
        )
    }

    @Test
    fun theReadPairFollowsTheAltDexRules() {
        val entries = listOf(starterEntry(starters.first()))

        assertWait(PcgMainDexCategoryRejection.NO_READ, evaluate(null, null))
        assertWait(PcgMainDexCategoryRejection.NO_READ, evaluate(null, read(LATEST, entries)))
        assertWait(
            PcgMainDexCategoryRejection.NO_READ,
            PcgMainDexCategoryReadingGate.evaluate(
                read(LATEST, entries), read(PREVIOUS, entries),
                LATEST_RECEIVED + PcgAltDexReadingGate.READ_MAX_AGE_MS + 1, BundledPcgCatalogFixture.speciesIndex
            )
        )
        assertWait(
            PcgMainDexCategoryRejection.NO_READ,
            evaluate(
                read(PREVIOUS, entries).copy(receivedAtMs = NOW - PcgAltDexReadingGate.READ_MAX_AGE_MS - 1),
                read(LATEST, entries)
            )
        )
        assertWait(
            PcgMainDexCategoryRejection.NO_READ,
            evaluate(
                read(PREVIOUS, entries).copy(readAtPageMs = LATEST.pageMs - PcgAltDexReadingGate.PAIR_MIN_SPACING_MS + 1),
                read(LATEST, entries)
            )
        )
        assertWait(
            PcgMainDexCategoryRejection.NO_READ,
            evaluate(
                read(PREVIOUS, entries).copy(readAtPageMs = LATEST.pageMs - PcgAltDexReadingGate.PAIR_MAX_SPACING_MS - 1),
                read(LATEST, entries)
            )
        )
        val other = listOf(starterEntry(starters[1]))
        assertWait(PcgMainDexCategoryRejection.UNSTABLE, evaluate(read(PREVIOUS, other), read(LATEST, entries)))
    }

    /** A refusal the user must act on is never a wait, and the reverse. */
    @Test
    fun eachRejectionKnowsWhoCanSettleIt() {
        val byUser = PcgMainDexCategoryRejection.values().filter { it.settledByTheUser }.toSet()

        assertEquals(
            setOf(
                PcgMainDexCategoryRejection.WRONG_TAB,
                PcgMainDexCategoryRejection.NOT_MAIN_DEX,
                PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS,
                PcgMainDexCategoryRejection.OBTAINED_ON,
                PcgMainDexCategoryRejection.SEARCH_ACTIVE
            ),
            byUser
        )
        assertEquals(R.string.pcg_pokedex_wrong_tab, PcgMainDexCategoryRejection.WRONG_TAB.messageRes)
        assertEquals(
            R.string.pcg_pokedex_spawnable_only_required,
            PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS.messageRes
        )
    }

    @Test
    fun theMarkerIsRemovedWithItsSpacingAndVariationSelector() {
        assertEquals(MainDexCategory.STARTERS to "Bulbasaur", PcgMainDexCategoryReadingGate.splitMarker("🎊Bulbasaur"))
        assertEquals(MainDexCategory.STARTERS to "Bulbasaur", PcgMainDexCategoryReadingGate.splitMarker(" 🎊  Bulbasaur "))
        assertEquals(MainDexCategory.LEGENDARIES to "Ho-Oh", PcgMainDexCategoryReadingGate.splitMarker("🔒\uFE0F Ho-Oh"))
        assertNull(PcgMainDexCategoryReadingGate.splitMarker("Bulbasaur"))
        assertNull(PcgMainDexCategoryReadingGate.splitMarker("🔒"))
        assertNull(PcgMainDexCategoryReadingGate.splitMarker("🎊🔒Mew"))
    }

    private fun evaluateBoth(entries: List<PcgDexPageRead.Entry>) =
        evaluate(read(PREVIOUS, entries), read(LATEST, entries))

    private fun evaluate(previous: PcgDexPageRead?, latest: PcgDexPageRead?) =
        PcgMainDexCategoryReadingGate.evaluate(latest, previous, NOW, BundledPcgCatalogFixture.speciesIndex)

    private fun assertReject(expected: PcgMainDexCategoryRejection, decision: PcgMainDexCategoryGateDecision) {
        assertEquals(PcgMainDexCategoryGateDecision.Reject(expected), decision)
        assertTrue(expected.settledByTheUser)
    }

    private fun assertWait(expected: PcgMainDexCategoryRejection, decision: PcgMainDexCategoryGateDecision) {
        assertEquals(PcgMainDexCategoryGateDecision.Wait(expected), decision)
        assertFalse(expected.settledByTheUser)
    }

    private fun starterEntry(entry: CapturedPcgMainDexCategories.Entry) = entry("🎊" + entry.name, entry.number)

    private fun legendaryEntry(entry: CapturedPcgMainDexCategories.Entry) = entry("🔒" + entry.name, entry.number)

    private fun entry(name: String, number: Int) = PcgDexPageRead.Entry(name = name, number = number, grayscale = true)

    private fun filters(
        spawnable: Boolean = false,
        starters: Boolean = true,
        legendaries: Boolean = true,
        obtained: Boolean = false
    ) = listOf(
        PcgDexPageRead.Filter("Spawnable", hasCheckbox = true, checked = spawnable),
        PcgDexPageRead.Filter("Starters", hasCheckbox = true, checked = starters),
        PcgDexPageRead.Filter("Legendaries", hasCheckbox = true, checked = legendaries),
        PcgDexPageRead.Filter("Obtained", hasCheckbox = true, checked = obtained)
    )

    private fun read(
        clock: Clock,
        entries: List<PcgDexPageRead.Entry>,
        filters: List<PcgDexPageRead.Filter> = filters()
    ) = PcgDexPageRead(
        dexLabelFound = true,
        dexLabel = "Main Dex",
        dexLabelActive = false,
        filters = filters,
        searchFound = true,
        searchEmpty = true,
        counterText = "0 / ${entries.size}",
        entryCount = entries.size,
        entries = entries,
        readAtPageMs = clock.pageMs,
        receivedAtMs = clock.receivedMs
    )

    private data class Clock(val pageMs: Long, val receivedMs: Long)

    private companion object {
        const val NOW = 100_000L
        const val LATEST_RECEIVED = NOW - 100L
        val LATEST = Clock(pageMs = 1_700_000_001_000L, receivedMs = LATEST_RECEIVED)
        val PREVIOUS = Clock(pageMs = 1_700_000_000_000L, receivedMs = NOW - 1_100L)
    }
}
