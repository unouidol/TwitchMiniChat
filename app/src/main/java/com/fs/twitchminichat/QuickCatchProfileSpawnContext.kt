package com.fs.twitchminichat

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import com.fs.twitchminichat.pcg.PcgAltDexKnownForms
import com.fs.twitchminichat.pcg.catalog.PcgPokemonNameNormalizer
import com.fs.twitchminichat.pcg.mostwanted.PcgMostWantedStore

/** Profile-owned Pokédex knowledge available for the current global spawn. */
enum class QuickCatchDexEntryStatus {
    REGISTERED,
    MISSING,
    UNKNOWN
}

/**
 * Alt-dex status of the spawn's exact form, from the profile's accepted "Update Alt Dex"
 * readings (`PcgAltDexSnapshotStore`).
 */
enum class QuickCatchAltDexFormStatus(@param:StringRes @get:StringRes val labelRes: Int) {
    /** The form is among the readings' obtained forms. */
    OBTAINED(R.string.quick_catch_form_obtained),

    /** The form is among the last reading's forms not obtained. */
    NOT_OBTAINED(R.string.quick_catch_form_not_obtained),

    /** A known form with no reading yet, or one no reading has settled. */
    UNKNOWN(R.string.quick_catch_form_unknown)
}

/**
 * Profile-scoped facts used to decorate and rank one global spawn.
 *
 * @property altDexFormStatus null when the spawn's exact name is not a known alt-dex form, so
 * the panel shows no Form line; base forms such as "Vivillon (Meadow)" are main-dex entries.
 * It never affects the Repeat Ball rule, which follows [dexEntryStatus] alone.
 */
data class QuickCatchProfileSpawnContext(
    val dexEntryStatus: QuickCatchDexEntryStatus,
    val isMostWanted: Boolean?,
    val altDexFormStatus: QuickCatchAltDexFormStatus? = null
) {
    /** Repeat Ball is recommended only from an affirmative registered-entry fact. */
    val isAlreadyCaught: Boolean?
        get() = when (dexEntryStatus) {
            QuickCatchDexEntryStatus.REGISTERED -> true
            QuickCatchDexEntryStatus.MISSING -> false
            QuickCatchDexEntryStatus.UNKNOWN -> null
        }
}

/** Pure matching policy shared by the Android provider and local unit tests. */
object QuickCatchProfileSpawnContextResolver {

    /**
     * Resolves the active profile's facts for one spawn.
     *
     * @param speciesIndex main-Pokédex species of the bundled catalog; null when the catalog
     * could not provide them, which leaves the Pokédex fact unknown.
     * @param onUnresolvedMissingKey receives each stored missing key that has no species.
     * Such a key matches only a spawn whose name keys to that same text, as in tmc-backend.
     * @param categoryReadings the profile's Starters and Legendaries readings
     * ([PcgPokedexCategorySnapshotStore]); empty when none was taken.
     */
    internal fun resolve(
        spawn: SpawnSnapshot?,
        pokedexSnapshot: PcgPokedexSnapshot?,
        mostWantedNames: Set<String>?,
        speciesIndex: MainDexSpeciesIndex?,
        onUnresolvedMissingKey: (String) -> Unit = {},
        altDexSnapshot: PcgAltDexSnapshot? = null,
        knownAltDexFormKeys: Set<String>? = null,
        categoryReadings: Map<MainDexCategory, PcgPokedexCategoryReading> = emptyMap()
    ): QuickCatchProfileSpawnContext {
        if (spawn == null) {
            return QuickCatchProfileSpawnContext(
                dexEntryStatus = QuickCatchDexEntryStatus.UNKNOWN,
                isMostWanted = null
            )
        }

        val dexEntryStatus = mainDexEntryStatus(
            spawn = spawn,
            pokedexSnapshot = pokedexSnapshot,
            categoryReadings = categoryReadings,
            speciesIndex = speciesIndex,
            onUnresolvedMissingKey = onUnresolvedMissingKey
        )

        // Most Wanted names one exact form, so it keeps matching the full form name.
        val spawnNameKeys = spawnNameKeys(spawn)
        val isMostWanted = mostWantedNames?.let { selectedNames ->
            val selectedNameKeys = selectedNames
                .asSequence()
                .map(PcgPokemonNameNormalizer::normalize)
                .filter(String::isNotEmpty)
                .toSet()
            spawnNameKeys.any(selectedNameKeys::contains)
        }

        return QuickCatchProfileSpawnContext(
            dexEntryStatus = dexEntryStatus,
            isMostWanted = isMostWanted,
            altDexFormStatus = altDexFormStatus(
                spawn = spawn,
                altDexSnapshot = altDexSnapshot,
                knownAltDexFormKeys = knownAltDexFormKeys
            )
        )
    }

    /**
     * Alt-dex status of the spawn's exact form, or null when it is not a known form.
     *
     * A form is known when it is in [knownAltDexFormKeys], the bundled list, or in
     * [altDexSnapshot]. The spawn is matched by its exact name, the catalog's name first and
     * then the name chat gave, never by species: the alt dex holds one entry per form.
     *
     * - OBTAINED when the form is among the snapshot's obtained forms;
     * - NOT_OBTAINED when it is among the last reading's forms not obtained;
     * - UNKNOWN for a known form in neither, including every form before the first reading.
     */
    private fun altDexFormStatus(
        spawn: SpawnSnapshot,
        altDexSnapshot: PcgAltDexSnapshot?,
        knownAltDexFormKeys: Set<String>?
    ): QuickCatchAltDexFormStatus? {
        val obtainedKeys = altDexSnapshot?.obtainedKeys().orEmpty()
        val missingKeys = altDexSnapshot?.missingKeys().orEmpty()
        val knownKeys = knownAltDexFormKeys.orEmpty() + obtainedKeys + missingKeys
        if (knownKeys.isEmpty()) return null

        val formKey = sequenceOf(spawn.displayName, spawn.rawName)
            .map(PcgPokemonNameNormalizer::normalize)
            .filter(String::isNotEmpty)
            .firstOrNull(knownKeys::contains)
            ?: return null

        return when (formKey) {
            in obtainedKeys -> QuickCatchAltDexFormStatus.OBTAINED
            in missingKeys -> QuickCatchAltDexFormStatus.NOT_OBTAINED
            else -> QuickCatchAltDexFormStatus.UNKNOWN
        }
    }

    /**
     * Main-Pokédex status of the spawn's species.
     *
     * The main Pokédex holds one entry per species and catching any form registers it, so
     * the spawn is compared by species with the stored missing entries. The spawn's key is
     * [MainDexSpeciesIndex.mainDexKey] of the name chat gave ([SpawnSnapshot.rawName]), the
     * key tmc-backend's missing-Dex alert computes for that name, so that panel and alert
     * agree by construction:
     *
     * - MISSING when that key is among the keys of the missing entries of every reading
     *   stored: the Spawnable reading ([pokedexSnapshot]) and the Starters and Legendaries
     *   readings ([categoryReadings]); the species of each stored key, or, for a stored key
     *   without one, the key itself;
     * - REGISTERED when it is not MISSING and the key is a species whose category was read:
     *   a Spawnable species with a Spawnable reading stored, a starter with a Starters
     *   reading, a legendary with a Legendaries reading;
     * - UNKNOWN in every other case: no reading, no species index, a name that keys to no
     *   species, or a species whose category has no reading.
     *
     * A name the catalog lacks counts like any form of its species: "Deerling (Spring)",
     * PCG's renamed base form, is REGISTERED when the capture does not list Deerling, since
     * any form registers the species' one entry. [SpawnSnapshot.dexKey] never decides here:
     * it may come from a legacy Smart Catch alias ("meowth-alola") that tmc-backend does not
     * know, and it serves the tier and the Smart presets only.
     */
    private fun mainDexEntryStatus(
        spawn: SpawnSnapshot,
        pokedexSnapshot: PcgPokedexSnapshot?,
        categoryReadings: Map<MainDexCategory, PcgPokedexCategoryReading>,
        speciesIndex: MainDexSpeciesIndex?,
        onUnresolvedMissingKey: (String) -> Unit
    ): QuickCatchDexEntryStatus {
        if (speciesIndex == null || (pokedexSnapshot == null && categoryReadings.isEmpty())) {
            return QuickCatchDexEntryStatus.UNKNOWN
        }

        val spawnKey = speciesIndex.mainDexKey(spawn.rawName)
        val spawnSpecies = spawnKey?.let(speciesIndex::speciesOfMainDexKey)

        // Spawnable is store 1's; Starters and Legendaries are store 2's, each when read.
        val readCategories = buildSet {
            if (pokedexSnapshot != null) add(MainDexCategory.SPAWNABLE)
            addAll(categoryReadings.keys - MainDexCategory.SPAWNABLE)
        }
        val storedMissingKeys = pokedexSnapshot?.missingNameKeys.orEmpty() +
            categoryReadings.values.flatMap(PcgPokedexCategoryReading::missingNameKeys)

        val missingKeys = storedMissingKeys.mapNotNullTo(HashSet()) { storedKey ->
            val key = PcgPokemonNameNormalizer.normalize(storedKey)
            if (key.isEmpty()) {
                null
            } else {
                speciesIndex.speciesOf(key)?.key
                    ?: key.also { onUnresolvedMissingKey(storedKey) }
            }
        }

        val isMissing = spawnKey != null && spawnKey in missingKeys
        val isRegistered = !isMissing &&
            spawnSpecies != null &&
            spawnSpecies.category in readCategories

        return when {
            isMissing -> QuickCatchDexEntryStatus.MISSING
            isRegistered -> QuickCatchDexEntryStatus.REGISTERED
            else -> QuickCatchDexEntryStatus.UNKNOWN
        }
    }

    private fun spawnNameKeys(spawn: SpawnSnapshot): Set<String> {
        return sequenceOf(
            spawn.rawName,
            spawn.displayName,
            spawn.dexKey.orEmpty()
        )
            .map(PcgPokemonNameNormalizer::normalize)
            .filter(String::isNotEmpty)
            .toSet()
    }
}

/**
 * Reports a stored Pokédex key that has no catalog species, once per key.
 *
 * The report never carries the key: a profile's Pokédex entries stay out of the logs, like
 * every other profile datum. The keys already reported are held in memory only, and at most
 * [maxReportedKeys] of them, which also bounds the number of reports.
 */
internal class UnresolvedMainDexKeyReporter(
    private val maxReportedKeys: Int,
    private val sink: (String) -> Unit
) {

    private val reportedKeys = HashSet<String>()

    /** Sends one report the first time [key] is seen, until [maxReportedKeys] is reached. */
    fun report(key: String) {
        val reportedCount = synchronized(reportedKeys) {
            if (reportedKeys.size < maxReportedKeys && reportedKeys.add(key)) {
                reportedKeys.size
            } else {
                null
            }
        } ?: return

        sink(
            "[MAIN_DEX] stored Pokedex key has no catalog species and matches only its own " +
                "name distinctKeys=$reportedCount"
        )
    }
}

/** Loads only the active profile's Pokédex and Most Wanted state. */
object QuickCatchProfileSpawnContextProvider {

    private const val LOG_TAG = "SMART_CATCH_DEX"
    private const val MAX_REPORTED_UNRESOLVED_KEYS = 64

    private val unresolvedKeyReporter = UnresolvedMainDexKeyReporter(
        maxReportedKeys = MAX_REPORTED_UNRESOLVED_KEYS,
        sink = { report -> Log.w(LOG_TAG, report) }
    )

    fun load(
        context: Context,
        profileId: String?,
        spawn: SpawnSnapshot?
    ): QuickCatchProfileSpawnContext {
        val canonicalProfileId = profileId
            ?.let(AccountProfileIdResolver::normalize)
            .orEmpty()
        if (canonicalProfileId.isBlank()) {
            return QuickCatchProfileSpawnContextResolver.resolve(
                spawn = spawn,
                pokedexSnapshot = null,
                mostWantedNames = null,
                speciesIndex = null
            )
        }

        val pokedexSnapshot = PcgPokedexSnapshotStore.load(
            context = context,
            profileId = canonicalProfileId
        )
        val categoryReadings = PcgPokedexCategorySnapshotStore.load(
            context = context,
            profileId = canonicalProfileId
        )
        val mostWantedNames = runCatching {
            PcgMostWantedStore(context)
                .getSelectedDisplayNamesSnapshot(canonicalProfileId)
        }.getOrNull()
        val speciesIndex = if (pokedexSnapshot == null && categoryReadings.isEmpty()) {
            null
        } else {
            loadSpeciesIndex { PokemonTypeDex.mainDexSpeciesIndex(context) }
        }
        val altDexSnapshot = if (spawn == null) {
            null
        } else {
            PcgAltDexSnapshotStore.load(context = context, profileId = canonicalProfileId)
        }
        val knownAltDexFormKeys = if (spawn == null) {
            null
        } else {
            loadKnownAltDexFormKeys { PcgAltDexKnownForms.load(context) }
        }

        return QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn,
            pokedexSnapshot = pokedexSnapshot,
            mostWantedNames = mostWantedNames,
            speciesIndex = speciesIndex,
            onUnresolvedMissingKey = unresolvedKeyReporter::report,
            altDexSnapshot = altDexSnapshot,
            knownAltDexFormKeys = knownAltDexFormKeys,
            categoryReadings = categoryReadings
        )
    }

    /** A bundled list that cannot be read leaves only the stored forms known. */
    internal fun loadKnownAltDexFormKeys(load: () -> List<PcgAltDexForm>): Set<String>? {
        return runCatching(load).getOrNull()?.mapTo(HashSet(), PcgAltDexForm::key)
    }

    /** A catalog that cannot be read leaves the Pokédex fact unknown, never registered. */
    internal fun loadSpeciesIndex(load: () -> MainDexSpeciesIndex?): MainDexSpeciesIndex? {
        return runCatching(load).getOrNull()
    }
}
