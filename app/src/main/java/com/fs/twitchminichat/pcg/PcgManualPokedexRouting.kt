package com.fs.twitchminichat.pcg

/**
 * What content.js's latest fresh Pokédex state says, as far as [PcgManualPokedexRouting]
 * needs it. Its freshness is checked where it is stored, as for today's Spawnable path.
 *
 * @property needsSpawnableOnlyHint content.js's state refuses a Spawnable reading because
 * Spawnable is off or another filter is on: today's `pcg_pokedex_spawnable_only_required`.
 */
internal data class PcgContentPokedexView(
    val onPokedexTab: Boolean,
    val validForMissingDexUpload: Boolean,
    val needsSpawnableOnlyHint: Boolean
)

/** Which reading one "Update Pokédex" tap takes. */
internal enum class PcgManualPokedexRoute {
    /** Today's path: reading 1, Spawnable only, with today's checks and messages. */
    SPAWNABLE_READING,

    /** Reading 2: Starters and/or Legendaries, checked by [PcgMainDexCategoryReadingGate]. */
    CATEGORY_READING
}

/**
 * Decides between reading 2 and today's Spawnable path for "Update Pokédex".
 *
 * Every missing-dex alert depends on today's path, so reading 2 is taken only on positive
 * evidence: a fresh pcg_dex_reader.js read of the main dex with Spawnable off and Starters
 * or Legendaries on, while content.js does not disagree. Anything else, including no read,
 * a stale one, the alt dex, or Spawnable on with another filter, keeps today's path, which
 * gives today's message for that state.
 *
 * Pure: [GeckoSessionManager] passes the latest states and acts on the answer.
 */
internal object PcgManualPokedexRouting {

    /**
     * The route of a new tap, made at [nowMs] (elapsed realtime) on a confirmed Pokédex tab.
     *
     * content.js does not disagree when it has no fresh state, or when its fresh state is on
     * the Pokédex tab and not valid for a Spawnable reading.
     */
    fun forTap(
        contentState: PcgContentPokedexView?,
        latestDexRead: PcgDexPageRead?,
        nowMs: Long
    ): PcgManualPokedexRoute {
        val contentDoesNotDisagree = contentState == null ||
            (contentState.onPokedexTab && !contentState.validForMissingDexUpload)
        return if (contentDoesNotDisagree && showsCategoryPage(latestDexRead, nowMs)) {
            PcgManualPokedexRoute.CATEGORY_READING
        } else {
            PcgManualPokedexRoute.SPAWNABLE_READING
        }
    }

    /**
     * The route of a tap already waiting as reading 1 when content.js reports
     * [contentState]: it is handed to reading 2 only when content.js refuses a Spawnable
     * reading and the reader's fresh read shows reading 2's page. That happens when the tap
     * came before either script had reported, for example right after a return to the app.
     */
    fun forWaitingTap(
        contentState: PcgContentPokedexView,
        latestDexRead: PcgDexPageRead?,
        nowMs: Long
    ): PcgManualPokedexRoute {
        return if (
            contentState.needsSpawnableOnlyHint && showsCategoryPage(latestDexRead, nowMs)
        ) {
            PcgManualPokedexRoute.CATEGORY_READING
        } else {
            PcgManualPokedexRoute.SPAWNABLE_READING
        }
    }

    /**
     * Whether [read] is fresh at [nowMs], at most [PcgAltDexReadingGate.READ_MAX_AGE_MS] old
     * as reading 3's reads, and shows reading 2's page.
     */
    private fun showsCategoryPage(read: PcgDexPageRead?, nowMs: Long): Boolean {
        if (read == null) return false
        if (nowMs - read.receivedAtMs !in 0L..PcgAltDexReadingGate.READ_MAX_AGE_MS) return false
        return PcgMainDexCategoryReadingGate.isCategoryPage(read)
    }
}
