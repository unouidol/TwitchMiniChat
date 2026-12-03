package com.fs.twitchminichat.pcg

import androidx.annotation.StringRes
import com.fs.twitchminichat.MainDexCategory
import com.fs.twitchminichat.MainDexSpeciesIndex
import com.fs.twitchminichat.R
import com.fs.twitchminichat.pcg.catalog.PcgPokemonNameNormalizer

/**
 * Why an "Update Pokédex" tap on Starters or Legendaries took no reading, each with its message.
 *
 * @property settledByTheUser true when only the user can change it (a filter, the search box,
 * the dex shown, the tab): the tap is refused at once. False when the page may still be
 * rendering: the tap waits for the page until its window ends, and then reports this.
 */
enum class PcgMainDexCategoryRejection(
    @param:StringRes @get:StringRes val messageRes: Int,
    val settledByTheUser: Boolean
) {
    /** The scout does not confirm the Pokédex tab. */
    WRONG_TAB(R.string.pcg_pokedex_wrong_tab, settledByTheUser = true),

    /** The dex label does not read "Main Dex" shown inactive: the alt dex, or no label. */
    NOT_MAIN_DEX(R.string.pcg_pokedex_categories_not_main_dex, settledByTheUser = true),

    /**
     * Not reading 2's filters: Spawnable on, neither Starters nor Legendaries on, or a filter
     * this reading does not know on. The message is reading 1's, which names both readings.
     */
    NOT_CATEGORY_FILTERS(R.string.pcg_pokedex_spawnable_only_required, settledByTheUser = true),

    /** The live "Obtained" checkbox is checked. */
    OBTAINED_ON(R.string.pcg_pokedex_categories_obtained_on, settledByTheUser = true),

    /** The search box holds text, so the list may show only part of the missing species. */
    SEARCH_ACTIVE(R.string.pcg_pokedex_categories_search_active, settledByTheUser = true),

    /**
     * The list is empty. It cannot be told from a page not yet loaded, so it is refused and
     * nothing is stored, as for the alt dex (owner's decision D7, 2026-12-03). The tap waits
     * for its window first, since a page still loading may yet list its entries.
     */
    EMPTY_LIST(R.string.pcg_pokedex_categories_empty_list, settledByTheUser = false),

    /** The counter's obtained number is not 0. */
    COUNTER_OBTAINED_NOT_ZERO(R.string.pcg_pokedex_categories_not_ready, settledByTheUser = false),

    /** The number of entries differs from the counter's shown number. */
    COUNT_MISMATCH(R.string.pcg_pokedex_categories_not_ready, settledByTheUser = false),

    /** An entry's sprite is not grayscale, so the list shows a species as obtained. */
    NOT_ALL_GRAYSCALE(R.string.pcg_pokedex_categories_not_ready, settledByTheUser = false),

    /**
     * A filter checkbox missing, no counter, no entries sent, an entry without a national number
     * or a species, a species of a category not filtered, a 🎊 or 🔒 that does not match its
     * species' category, a species twice, or no species index.
     */
    PAGE_UNREADABLE(R.string.pcg_pokedex_categories_unreadable, settledByTheUser = false),

    /** Two reads one second apart differed. */
    UNSTABLE(R.string.pcg_pokedex_categories_not_ready, settledByTheUser = false),

    /** No fresh read of the page, or no second one to compare it with, in time. */
    NO_READ(R.string.pcg_pokedex_categories_not_ready, settledByTheUser = false)
}

/** What [PcgMainDexCategoryReadingGate] decided for the latest reads. */
internal sealed interface PcgMainDexCategoryGateDecision {

    /**
     * Every check held.
     *
     * @property missingByCategory for each category filtered, the names of its missing species
     * as the page shows them without 🎊 or 🔒, in page order; an empty list for a category
     * whose species are all obtained. The keys are exactly the categories read.
     */
    data class Accept(
        val missingByCategory: Map<MainDexCategory, List<String>>
    ) : PcgMainDexCategoryGateDecision {
        val missingCount: Int
            get() = missingByCategory.values.sumOf(List<String>::size)
    }

    /** Refused now, with [reason]'s message. */
    data class Reject(val reason: PcgMainDexCategoryRejection) : PcgMainDexCategoryGateDecision

    /** Not yet decidable; [reason] is reported if the tap's window ends first. */
    data class Wait(val reason: PcgMainDexCategoryRejection) : PcgMainDexCategoryGateDecision
}

/**
 * The acceptance checks of reading 2, "Update Pokédex" on Starters and/or Legendaries
 * (`docs/design-pcg-dex-readings.md`).
 *
 * Every check must hold on the latest read:
 *
 * - the dex label reads "Main Dex", not active;
 * - the live checkboxes: "Spawnable" off, "Starters" or "Legendaries" or both on, "Obtained"
 *   off, and no other filter on;
 * - the search box, when the page has one, is empty;
 * - the counter reads "obtained / shown", and its obtained number is 0;
 * - the count of entries equals the counter's shown number;
 * - every entry is grayscale, with a national number from 1 to 1025;
 * - every entry's name, without its 🎊 or 🔒, is a species of a category filtered, and its
 *   marker is its category's: 🎊 for a starter, 🔒 for a legendary; no species twice;
 * - the list is not empty;
 *
 * and the read before it, at least a second earlier by the page's clock and at most three,
 * read exactly the same page. The pairing rules are [PcgAltDexReadingGate]'s. The Pokédex tab
 * itself is confirmed by the scout, which the caller checks first.
 *
 * The checks only read; nothing here sends a chat command or changes the page.
 */
internal object PcgMainDexCategoryReadingGate {

    private const val SPAWNABLE = "spawnable"
    private const val STARTERS = "starters"
    private const val LEGENDARIES = "legendaries"
    private const val OBTAINED = "obtained"

    private const val CONFETTI = "🎊"
    private const val LOCK = "🔒"
    private const val VARIATION_SELECTOR = "\uFE0F"

    private const val MAX_NATIONAL_NUMBER = 1_025

    /**
     * Whether [read] shows reading 2's page: the main dex, "Spawnable" off, and "Starters" or
     * "Legendaries" on. Reading 1 needs "Spawnable" on, so no page is both readings' page.
     * "Update Pokédex" takes reading 2 on such a page; [evaluate] then checks everything else.
     */
    fun isCategoryPage(read: PcgDexPageRead): Boolean {
        if (!read.isMainDex) return false
        val spawnable = read.filter(SPAWNABLE) ?: return false
        if (!spawnable.hasCheckbox || spawnable.checked) return false
        return read.filter(STARTERS)?.checked == true || read.filter(LEGENDARIES)?.checked == true
    }

    /** Decides on [latest] and the read before it, [previous], at [nowMs] (elapsed realtime). */
    fun evaluate(
        latest: PcgDexPageRead?,
        previous: PcgDexPageRead?,
        nowMs: Long,
        speciesIndex: MainDexSpeciesIndex?
    ): PcgMainDexCategoryGateDecision {
        if (latest == null || !isFresh(latest, nowMs)) {
            return PcgMainDexCategoryGateDecision.Wait(PcgMainDexCategoryRejection.NO_READ)
        }

        val missing = when (val single = checkOne(latest, speciesIndex)) {
            is SingleRead.Refused -> return if (single.reason.settledByTheUser) {
                PcgMainDexCategoryGateDecision.Reject(single.reason)
            } else {
                PcgMainDexCategoryGateDecision.Wait(single.reason)
            }

            is SingleRead.Passed -> single.missingByCategory
        }

        if (previous == null || !isFresh(previous, nowMs)) {
            return PcgMainDexCategoryGateDecision.Wait(PcgMainDexCategoryRejection.NO_READ)
        }

        val spacingMs = latest.readAtPageMs - previous.readAtPageMs
        if (
            spacingMs !in
            PcgAltDexReadingGate.PAIR_MIN_SPACING_MS..PcgAltDexReadingGate.PAIR_MAX_SPACING_MS
        ) {
            return PcgMainDexCategoryGateDecision.Wait(PcgMainDexCategoryRejection.NO_READ)
        }

        if (!latest.showsTheSamePageAs(previous)) {
            return PcgMainDexCategoryGateDecision.Wait(PcgMainDexCategoryRejection.UNSTABLE)
        }

        return PcgMainDexCategoryGateDecision.Accept(missing)
    }

    private sealed interface SingleRead {
        data class Passed(val missingByCategory: Map<MainDexCategory, List<String>>) : SingleRead
        data class Refused(val reason: PcgMainDexCategoryRejection) : SingleRead
    }

    private fun checkOne(read: PcgDexPageRead, speciesIndex: MainDexSpeciesIndex?): SingleRead {
        if (!read.isMainDex) return refused(PcgMainDexCategoryRejection.NOT_MAIN_DEX)

        val spawnable = read.checkbox(SPAWNABLE)
            ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        val starters = read.checkbox(STARTERS)
            ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        val legendaries = read.checkbox(LEGENDARIES)
            ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        val obtained = read.checkbox(OBTAINED)
            ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)

        if (spawnable.checked) return refused(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS)
        if (read.filters.any { filter -> filter.checked && filter.key() !in KNOWN_FILTER_KEYS }) {
            return refused(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS)
        }
        val categories = buildSet {
            if (starters.checked) add(MainDexCategory.STARTERS)
            if (legendaries.checked) add(MainDexCategory.LEGENDARIES)
        }
        if (categories.isEmpty()) return refused(PcgMainDexCategoryRejection.NOT_CATEGORY_FILTERS)
        if (obtained.checked) return refused(PcgMainDexCategoryRejection.OBTAINED_ON)

        if (read.searchFound && !read.searchEmpty) {
            return refused(PcgMainDexCategoryRejection.SEARCH_ACTIVE)
        }

        val counter = read.counter ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        if (counter.obtained != 0) {
            return refused(PcgMainDexCategoryRejection.COUNTER_OBTAINED_NOT_ZERO)
        }

        val entries = read.entries ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        if (entries.size != counter.shown || entries.size != read.entryCount) {
            return refused(PcgMainDexCategoryRejection.COUNT_MISMATCH)
        }
        if (entries.any { entry -> !entry.grayscale }) {
            return refused(PcgMainDexCategoryRejection.NOT_ALL_GRAYSCALE)
        }
        if (entries.isEmpty()) return refused(PcgMainDexCategoryRejection.EMPTY_LIST)

        val index = speciesIndex ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
        val missing = categories.associateWithTo(LinkedHashMap()) { mutableListOf<String>() }
        val seenSpecies = HashSet<String>()

        for (entry in entries) {
            if (entry.number !in 1..MAX_NATIONAL_NUMBER) {
                return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
            }
            val (marker, name) = splitMarker(entry.name)
                ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
            val species = index.speciesOf(name)
                ?: return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
            if (species.category != marker || species.category !in categories) {
                return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
            }
            if (!seenSpecies.add(species.key)) {
                return refused(PcgMainDexCategoryRejection.PAGE_UNREADABLE)
            }
            missing.getValue(species.category).add(name)
        }

        return SingleRead.Passed(missing)
    }

    /**
     * The category a page name's marker stands for, and the name without it; null when the
     * name has neither marker or nothing after it. Every starter's name starts with 🎊 and every
     * legendary's with 🔒 (observed on 2026-11-23, in both capture rounds).
     */
    internal fun splitMarker(pageName: String): Pair<MainDexCategory, String>? {
        val trimmed = pageName.trim()
        val category = when {
            trimmed.startsWith(CONFETTI) -> MainDexCategory.STARTERS
            trimmed.startsWith(LOCK) -> MainDexCategory.LEGENDARIES
            else -> return null
        }
        val name = trimmed
            .removePrefix(if (category == MainDexCategory.STARTERS) CONFETTI else LOCK)
            .removePrefix(VARIATION_SELECTOR)
            .trim()
        if (name.isEmpty() || name.contains(CONFETTI) || name.contains(LOCK)) return null
        return category to name
    }

    private fun refused(reason: PcgMainDexCategoryRejection) = SingleRead.Refused(reason)

    private fun isFresh(read: PcgDexPageRead, nowMs: Long): Boolean {
        return nowMs - read.receivedAtMs in 0L..PcgAltDexReadingGate.READ_MAX_AGE_MS
    }

    private fun PcgDexPageRead.Filter.key(): String = PcgPokemonNameNormalizer.normalize(name)

    private fun PcgDexPageRead.filter(key: String): PcgDexPageRead.Filter? {
        return filters.firstOrNull { filter -> filter.key() == key }
    }

    /** The filter named [key] when it has a checkbox; null when it is absent or has none. */
    private fun PcgDexPageRead.checkbox(key: String): PcgDexPageRead.Filter? {
        return filter(key)?.takeIf(PcgDexPageRead.Filter::hasCheckbox)
    }

    private val KNOWN_FILTER_KEYS = setOf(SPAWNABLE, STARTERS, LEGENDARIES, OBTAINED)
}
