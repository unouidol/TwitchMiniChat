package com.fs.twitchminichat

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.fs.twitchminichat.pcg.catalog.PcgPokemonNameNormalizer
import org.json.JSONArray
import org.json.JSONObject

/**
 * One category's last accepted reading: the species missing from the main Pokédex among the
 * Pokémon Community Game (PCG) page's "Starters" or "Legendaries".
 *
 * @property missingNameKeys normalized names of the species listed as missing, as
 * [PcgPokedexSnapshot.missingNameKeys] holds Spawnable's; empty when every species of the
 * category was obtained.
 * @property readAtMs the wall-clock time the reading was accepted.
 */
internal data class PcgPokedexCategoryReading(
    val missingNameKeys: Set<String>,
    val readAtMs: Long
)

/**
 * Store 2 of `docs/design-pcg-dex-readings.md`: per profile, the last accepted reading of each
 * category outside "Spawnable", taken by "Update Pokédex" on Starters and/or Legendaries.
 *
 * A reading replaces only the categories it read: a Starters reading leaves the Legendaries
 * reading as it was. It is never merged with [PcgPokedexSnapshotStore], which holds the
 * Spawnable reading and is not written by this one. Nothing here expires with time.
 *
 * It is cleared when its profile is removed ([AccountProfileRemovalController]), and by every
 * local-data reset, which deletes every preferences file it does not explicitly keep
 * ([LocalDataCleaner]).
 */
internal object PcgPokedexCategorySnapshotStore {

    /** The store's preferences file. Not kept by any reset (see [LocalDataCleaner]). */
    const val PREFERENCES_NAME = "pcg_pokedex_category_snapshots"

    private const val SNAPSHOT_KEY_PREFIX = "main_dex_categories"
    private const val SCHEMA_VERSION = 1

    /** The categories this store holds; Spawnable's reading is [PcgPokedexSnapshotStore]'s. */
    val CATEGORIES: Set<MainDexCategory> = setOf(MainDexCategory.STARTERS, MainDexCategory.LEGENDARIES)

    /**
     * Replaces the readings of the categories in [missingByCategory] for [profileId] and keeps
     * the other one. Returns every reading now stored, or null when the profile identifier is
     * blank, or the map is empty or names [MainDexCategory.SPAWNABLE], and nothing was stored.
     */
    fun saveReading(
        context: Context,
        profileId: String,
        missingByCategory: Map<MainDexCategory, List<String>>,
        readAtMs: Long = System.currentTimeMillis()
    ): Map<MainDexCategory, PcgPokedexCategoryReading>? {
        return saveReading(preferences(context), profileId, missingByCategory, readAtMs)
    }

    /** Every stored reading of [profileId]; empty when there is none or it is unreadable. */
    fun load(
        context: Context,
        profileId: String
    ): Map<MainDexCategory, PcgPokedexCategoryReading> {
        return load(preferences(context), profileId)
    }

    /** Deletes only the readings owned by one profile. */
    fun clearProfile(
        context: Context,
        profileId: String
    ) {
        clearProfile(preferences(context), profileId)
    }

    internal fun saveReading(
        preferences: SharedPreferences,
        profileId: String,
        missingByCategory: Map<MainDexCategory, List<String>>,
        readAtMs: Long
    ): Map<MainDexCategory, PcgPokedexCategoryReading>? {
        val storageKey = storageKey(profileId) ?: return null
        if (missingByCategory.isEmpty() || !CATEGORIES.containsAll(missingByCategory.keys)) {
            return null
        }

        val readings = LinkedHashMap(load(preferences, profileId))
        missingByCategory.forEach { (category, names) ->
            readings[category] = PcgPokedexCategoryReading(
                missingNameKeys = names
                    .asSequence()
                    .map(PcgPokemonNameNormalizer::normalize)
                    .filter(String::isNotEmpty)
                    .toCollection(linkedSetOf()),
                readAtMs = readAtMs.coerceAtLeast(0L)
            )
        }

        val categories = JSONObject()
        CATEGORIES.forEach { category ->
            val reading = readings[category] ?: return@forEach
            categories.put(
                category.name,
                JSONObject()
                    .put("readAtMs", reading.readAtMs)
                    .put("missingNameKeys", JSONArray(reading.missingNameKeys.toList()))
            )
        }

        preferences.edit {
            putString(
                storageKey,
                JSONObject()
                    .put("schemaVersion", SCHEMA_VERSION)
                    .put("categories", categories)
                    .toString()
            )
        }
        return readings.toMap()
    }

    internal fun load(
        preferences: SharedPreferences,
        profileId: String
    ): Map<MainDexCategory, PcgPokedexCategoryReading> {
        val storageKey = storageKey(profileId) ?: return emptyMap()
        val raw = preferences.getString(storageKey, null) ?: return emptyMap()

        return runCatching {
            val payload = JSONObject(raw)
            if (payload.optInt("schemaVersion", -1) != SCHEMA_VERSION) {
                return@runCatching emptyMap()
            }
            val categories = payload.optJSONObject("categories") ?: return@runCatching emptyMap()

            buildMap {
                CATEGORIES.forEach { category ->
                    val item = categories.optJSONObject(category.name) ?: return@forEach
                    // A category without its list is unreadable, so it reads as never read.
                    val names = item.optJSONArray("missingNameKeys") ?: return@forEach
                    put(
                        category,
                        PcgPokedexCategoryReading(
                            missingNameKeys = buildSet {
                                for (index in 0 until names.length()) {
                                    PcgPokemonNameNormalizer.normalize(names.optString(index))
                                        .takeIf(String::isNotEmpty)
                                        ?.let(::add)
                                }
                            },
                            readAtMs = item.optLong("readAtMs", 0L).coerceAtLeast(0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    internal fun clearProfile(
        preferences: SharedPreferences,
        profileId: String
    ) {
        val storageKey = storageKey(profileId) ?: return
        preferences.edit {
            remove(storageKey)
        }
    }

    private fun preferences(context: Context): SharedPreferences {
        return context.applicationContext
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    }

    private fun storageKey(profileId: String): String? {
        return ProfileScopedPreferenceKey.create(
            prefix = SNAPSHOT_KEY_PREFIX,
            profileId = profileId
        )
    }
}
