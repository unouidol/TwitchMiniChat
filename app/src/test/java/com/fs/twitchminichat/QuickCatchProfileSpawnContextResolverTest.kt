package com.fs.twitchminichat

import com.fs.twitchminichat.pcg.catalog.PcgPokemonNameNormalizer
import com.fs.twitchminichat.pcg.catalog.PcgPokemonTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies that profile collection facts never leak into the global spawn snapshot, and
 * that the main-Pokédex fact is judged by species against the bundled catalog.
 *
 * The Cacnea tests now pass the catalog's species index: without one the resolver reports
 * UNKNOWN, because REGISTERED needs the catalog to say that a Spawnable-only capture covers
 * the species. Their expectations are unchanged.
 */
class QuickCatchProfileSpawnContextResolverTest {

    private val index = BundledPcgCatalogFixture.speciesIndex

    @Test
    fun registeredDexEntryEnablesRepeatBallFact() {
        val context = resolve(spawn("Cacnea"), missing = setOf("pikachu"))

        assertEquals(QuickCatchDexEntryStatus.REGISTERED, context.dexEntryStatus)
        assertEquals(true, context.isAlreadyCaught)
        assertFalse(context.isMostWanted ?: true)
    }

    @Test
    fun missingDexEntryDisablesRepeatBallFact() {
        val context = resolve(spawn("Flabébé (Red)"), missing = setOf("flabebe red"))

        assertEquals(QuickCatchDexEntryStatus.MISSING, context.dexEntryStatus)
        assertEquals(false, context.isAlreadyCaught)
    }

    @Test
    fun absentPokedexSnapshotKeepsDexFactUnknown() {
        val context = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn("Cacnea"),
            pokedexSnapshot = null,
            mostWantedNames = emptySet(),
            speciesIndex = index
        )

        assertEquals(QuickCatchDexEntryStatus.UNKNOWN, context.dexEntryStatus)
        assertNull(context.isAlreadyCaught)
    }

    @Test
    fun sameGlobalSpawnUsesIndependentProfilePokedexSnapshots() {
        val globalSpawn = spawn("Cacnea")
        val missingForProfileA = resolve(globalSpawn, missing = setOf("cacnea"))
        val registeredForProfileB = resolve(globalSpawn, missing = emptySet())

        assertEquals(QuickCatchDexEntryStatus.MISSING, missingForProfileA.dexEntryStatus)
        assertEquals(QuickCatchDexEntryStatus.REGISTERED, registeredForProfileB.dexEntryStatus)
    }

    @Test
    fun unresolvedCatalogSpawnNeverInventsRegisteredDexEntry() {
        val unresolvedSpawn = spawn("Unmapped Form")

        assertNull(unresolvedSpawn.dexKey)
        assertEquals(UNKNOWN, status(unresolvedSpawn, missing = emptySet()))
    }

    @Test
    fun mostWantedMembershipUsesOnlyProvidedProfileSelection() {
        val selectedContext = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn("Cacnea"),
            pokedexSnapshot = null,
            mostWantedNames = setOf("Cacnea"),
            speciesIndex = index
        )
        val otherProfileContext = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn("Cacnea"),
            pokedexSnapshot = null,
            mostWantedNames = setOf("Pikachu"),
            speciesIndex = index
        )

        assertTrue(selectedContext.isMostWanted == true)
        assertFalse(otherProfileContext.isMostWanted ?: true)
    }

    @Test
    fun femaleFormMatchesItsSpeciesEntry() {
        assertEquals(MISSING, status(spawn("Meowstic (F)"), missing = setOf("meowstic")))
        assertEquals(REGISTERED, status(spawn("Meowstic (F)"), missing = emptySet()))
    }

    @Test
    fun vivillonPatternsMatchTheMeadowEntry() {
        listOf("Vivillon (Jungle)", "Vivillon (Fancy)", "Vivillon").forEach { name ->
            assertEquals(name, MISSING, status(spawn(name), missing = setOf("vivillon meadow")))
        }
        listOf("Vivillon (Jungle)", "Vivillon (Fancy)").forEach { name ->
            assertEquals(name, REGISTERED, status(spawn(name), missing = emptySet()))
        }
    }

    @Test
    fun officialFormsMatchTheirSpeciesEntry() {
        assertEquals(MISSING, status(spawn("Deerling (Autumn)"), missing = setOf("deerling spring")))
        assertEquals(MISSING, status(spawn("Rotom (Fan)"), missing = setOf("rotom")))
        assertEquals(MISSING, status(spawn("Flabébé (Blue)"), missing = setOf("flabebe red")))
    }

    @Test
    fun unownLettersMatchTheUnownEntry() {
        assertEquals(MISSING, status(spawn("Unown (Q)"), missing = setOf("unown a")))
        assertEquals(REGISTERED, status(spawn("Unown (Q)"), missing = emptySet()))
    }

    @Test
    fun regionalFormsMatchTheirSpeciesAndNotALookAlike() {
        assertEquals(MISSING, status(spawn("His Growlithe"), missing = setOf("growlithe")))
        assertEquals(MISSING, status(spawn("Gal Mr. Mime"), missing = setOf("mr mime")))
        assertEquals(REGISTERED, status(spawn("Mr. Rime"), missing = setOf("mr mime")))
        assertEquals(MISSING, status(spawn("Pal Tauros (Blaze)"), missing = setOf("tauros")))
    }

    /**
     * The prompt's expectation was "MISSING if Arceus is normally spawnable in the catalog,
     * else UNKNOWN". The catalog marks Arceus not normally spawnable, yet the result is
     * MISSING: an entry listed as missing is direct evidence, while coverage only decides
     * what the absence of an entry means. The rule's first line, the whole-catalog table
     * below and tmc-backend's alert all say MISSING here.
     */
    @Test
    fun arceusTypeFollowsTheArceusEntry() {
        assertFalse(index.speciesOf("Arceus")!!.coveredBySpawnableSnapshot)
        assertEquals(MISSING, status(spawn("Fire Arceus"), missing = setOf("arceus")))
        assertEquals(UNKNOWN, status(spawn("Fire Arceus"), missing = emptySet()))
    }

    @Test
    fun pcgSinAndCloneFormsMatchTheirSpecies() {
        assertEquals(MISSING, status(spawn("Sin Alo Marowak"), missing = setOf("marowak")))
        assertEquals(REGISTERED, status(spawn("Sin Alo Marowak"), missing = emptySet()))
        assertEquals(MISSING, status(spawn("Venusaur (Clone)"), missing = setOf("venusaur")))
        // Venusaur is a starter, which a Spawnable-only capture never lists.
        assertEquals(UNKNOWN, status(spawn("Venusaur (Clone)"), missing = emptySet()))
    }

    /**
     * PCG lists the 81 starters under "Starters", never under "Spawnable", so today's
     * Spawnable-only reading cannot show one missing. Its absence from the capture proves
     * nothing: UNKNOWN, and no Repeat Ball bonus. Until this rule, the panel said Registered.
     */
    @Test
    fun starterAbsentFromTheCaptureIsUnknownWithoutRepeatBall() {
        listOf("Piplup", "Bulbasaur", "His Typhlosion", "Venusaur (Clone)").forEach { name ->
            val starter = spawn(name)
            val context = resolve(starter, missing = setOf("pikachu"))

            assertEquals(name, UNKNOWN, context.dexEntryStatus)
            assertNull(name, context.isAlreadyCaught)
            assertEquals(name, 0, repeatBallScore(starter, context))
        }
        // A starter in the missing set is still direct evidence.
        assertEquals(MISSING, status(spawn("Piplup"), missing = setOf("piplup")))
    }

    /**
     * The 122 legendaries are a category of their own too, and a capture never lists them.
     *
     * "Basculegion (F)" is the catalog's one normally spawnable name of a legendary species: the
     * page lists Basculegion under Legendaries, as "Basculegion (M)". It is judged by its species.
     */
    @Test
    fun legendaryAbsentFromTheCaptureIsUnknownWithoutRepeatBall() {
        listOf("Mewtwo", "Fire Arceus", "Basculegion (F)").forEach { name ->
            val legendary = spawn(name)
            val context = resolve(legendary, missing = setOf("pikachu"))

            assertEquals(name, UNKNOWN, context.dexEntryStatus)
            assertNull(name, context.isAlreadyCaught)
            assertEquals(name, 0, repeatBallScore(legendary, context))
        }
    }

    @Test
    fun spawnableSpeciesAbsentFromTheCaptureIsRegisteredWithRepeatBall() {
        val cacnea = spawn("Cacnea")
        val context = resolve(cacnea, missing = setOf("pikachu"))

        assertEquals(REGISTERED, context.dexEntryStatus)
        assertEquals(true, context.isAlreadyCaught)
        assertEquals(75, repeatBallScore(cacnea, context))
    }

    @Test
    fun megaFormMatchesItsSpecies() {
        assertEquals(MISSING, status(spawn("Mega Medicham"), missing = setOf("medicham")))
    }

    @Test
    fun porygonAndPorygonZStayTwoSpecies() {
        assertEquals(REGISTERED, status(spawn("Porygon"), missing = setOf("porygon z")))
        assertEquals(REGISTERED, status(spawn("Porygon-Z"), missing = setOf("porygon")))
        assertEquals(MISSING, status(spawn("Porygon-Z"), missing = setOf("porygon z")))
    }

    @Test
    fun speciesNotNormallySpawnableStaysUnknownUnlessListedMissing() {
        assertFalse(index.speciesOf("Mewtwo")!!.coveredBySpawnableSnapshot)
        assertEquals(UNKNOWN, status(spawn("Mewtwo"), missing = setOf("pikachu")))
        assertEquals(MISSING, status(spawn("Mewtwo"), missing = setOf("mewtwo")))
    }

    /**
     * A name that resolves to no species is never REGISTERED, whatever the capture says, and is
     * MISSING only when a stored key equals its own key, which tmc-backend's `main_dex_key`
     * makes of the name without its form markers ("MissingNo (Spring)" to "missingno").
     *
     * Until the renamed-base-form rule this test was `nameUnknownToTheCatalogIsNeverRegistered`.
     * It expected UNKNOWN for "MissingNo" with "missingno" stored, since a stored key without a
     * species matched nothing, while the backend alerted; and UNKNOWN for "Vivillon (Meadow)"
     * with nothing missing, since a spawn the catalog did not know could never be REGISTERED.
     */
    @Test
    fun nameWithoutASpeciesIsNeverRegisteredAndMatchesOnlyItsOwnKey() {
        mapOf(
            "MissingNo" to "missingno",
            "MissingNo (Spring)" to "missingno",
            "Deerlings (Spring)" to "deerlings",
            "Spring Deerling" to "spring deerling",
            "Unmapped Form" to "unmapped form",
            "Mega MissingNo X" to "missingno x"
        ).forEach { (name, ownKey) ->
            val unknownSpawn = spawn(name)

            assertNull(name, unknownSpawn.dexKey)
            assertEquals(name, ownKey, index.mainDexKey(name))
            assertEquals(name, UNKNOWN, status(unknownSpawn, missing = emptySet()))
            assertEquals(name, UNKNOWN, status(unknownSpawn, missing = setOf("pikachu")))
            assertEquals(name, MISSING, status(unknownSpawn, missing = setOf(ownKey, "pikachu")))
        }
        assertEquals(UNKNOWN, status(spawn("Mega MissingNo X"), missing = setOf("missingno")))
        // A form the catalog lacks still reaches its species when it is missing.
        assertEquals(MISSING, status(spawn("Vivillon (Meadow)"), missing = setOf("vivillon")))
    }

    /**
     * The Pokédex status comes from the name chat gave alone. [SpawnSnapshot.dexKey] may come
     * from a legacy Smart Catch alias that tmc-backend does not know, so it serves the tier and
     * the Smart presets only.
     */
    @Test
    fun dexStatusIgnoresTheDexKey() {
        // A legacy spelling: the metadata resolves it to Alo Meowth, the backend to no species.
        val legacy = spawnWithMetadata("meowth-alola")

        assertEquals("alo meowth", legacy.dexKey)
        assertEquals(null, index.speciesOfSpawnName("meowth-alola"))
        assertEquals(UNKNOWN, status(legacy, missing = setOf("pikachu")))
        assertEquals(UNKNOWN, status(legacy, missing = setOf("meowth")))
        assertEquals(UNKNOWN, status(legacy, missing = setOf("alo meowth")))

        // A dexKey of another species changes nothing: the name decides.
        val misfiled = spawn("Cacnea").copy(dexKey = "pikachu")
        assertEquals(REGISTERED, status(misfiled, missing = setOf("pikachu")))
        assertEquals(MISSING, status(misfiled, missing = setOf("cacnea")))
        // Nor does the display name.
        val renamed = spawn("Cacnea").copy(displayName = "Pikachu")
        assertEquals(REGISTERED, status(renamed, missing = setOf("pikachu")))
    }

    /**
     * The report: "Deerling (Spring)", PCG's name for Deerling's base form since PCG renamed
     * it, showed "Dex entry: Unknown" to a user who has Deerling registered. The catalog
     * names that form "Deerling", so the spawn is no catalog name here ([spawn] leaves the
     * Smart Catch metadata out); its species, Deerling, is what the main Pokédex registers.
     */
    @Test
    fun renamedBaseFormIsRegisteredWhenTheCaptureDoesNotListItsSpecies() {
        listOf("Deerling (Spring)", "Sawsbuck (Spring)").forEach { name ->
            val renamed = spawn(name)
            val context = resolve(renamed, missing = setOf("pikachu", "vivillon meadow"))

            assertNull(name, renamed.dexKey)
            assertEquals(name, REGISTERED, context.dexEntryStatus)
            assertEquals(name, true, context.isAlreadyCaught)
            assertEquals(name, REGISTERED, status(renamed, missing = emptySet()))
        }
        // Deerling missing never makes Sawsbuck missing.
        assertEquals(REGISTERED, status(spawn("Sawsbuck (Spring)"), missing = setOf("deerling spring")))
    }

    /** The same spawn is still MISSING while the capture lists its species, by any form. */
    @Test
    fun renamedBaseFormIsMissingWhenTheCaptureListsItsSpecies() {
        // The capture stores the page's "Deerling (Spring)" as the key "deerling spring".
        listOf(
            setOf("deerling spring"),
            setOf("deerling"),
            setOf("deerling autumn", "pikachu")
        ).forEach { missing ->
            listOf(spawn("Deerling (Spring)"), spawnWithMetadata("Deerling (Spring)")).forEach { deerling ->
                val context = resolve(deerling, missing)

                assertEquals("$missing", MISSING, context.dexEntryStatus)
                assertEquals("$missing", false, context.isAlreadyCaught)
            }
        }
        assertEquals(MISSING, status(spawn("Sawsbuck (Spring)"), missing = setOf("sawsbuck spring")))
        assertEquals(MISSING, status(spawn("Sawsbuck (Spring)"), missing = setOf("sawsbuck")))
    }

    @Test
    fun renamedBaseFormIsUnknownWithoutACapture() {
        listOf(spawn("Deerling (Spring)"), spawnWithMetadata("Deerling (Spring)")).forEach { deerling ->
            listOf(index, null).forEach { speciesIndex ->
                val context = QuickCatchProfileSpawnContextResolver.resolve(
                    spawn = deerling,
                    pokedexSnapshot = null,
                    mostWantedNames = emptySet(),
                    speciesIndex = speciesIndex
                )

                assertEquals(UNKNOWN, context.dexEntryStatus)
                assertNull(context.isAlreadyCaught)
            }
        }
    }

    /**
     * As the app resolves them, with the Smart Catch metadata, the 13 base-form names of the
     * 2026-11-23 main-dex page that are no catalog name are their species' ordinary entry:
     * its tier, types and statistics, so the Smart presets rank "Deerling (Spring)" as they
     * rank "Deerling". The panel's title stays the name chat gave. The other forms keep their
     * own entries.
     */
    @Test
    fun renamedBaseFormsHaveTheBaseEntrysTierSmartPresetsAndTheirOwnTitle() {
        val expected = listOf(
            Triple("Deerling (Spring)", "Deerling", PcgPokemonTier.C),
            Triple("Sawsbuck (Spring)", "Sawsbuck", PcgPokemonTier.B),
            Triple("Vivillon (Meadow)", "Vivillon", PcgPokemonTier.B),
            Triple("Burmy (Plant)", "Burmy", PcgPokemonTier.C),
            Triple("Cherrim (Overcast)", "Cherrim", PcgPokemonTier.B),
            Triple("Shellos (West)", "Shellos", PcgPokemonTier.C),
            Triple("Gastrodon (West)", "Gastrodon", PcgPokemonTier.B),
            Triple("Flabébé (Red)", "Flabébé", PcgPokemonTier.C),
            Triple("Floette (Red)", "Floette", PcgPokemonTier.B),
            Triple("Florges (Red)", "Florges", PcgPokemonTier.A),
            Triple("Furfrou (Natural)", "Furfrou", PcgPokemonTier.B),
            Triple("Minior (Meteor)", "Minior", PcgPokemonTier.B),
            Triple("Alcremie (Vanilla)", "Alcremie", PcgPokemonTier.A)
        )
        val pageNames = CapturedPcgMainDexCategories.entriesByCategory.values.flatten().map { it.name }
        expected.forEach { (name, _, _) ->
            // Spelled exactly as the page shows it, and no catalog name.
            assertTrue(name, name in pageNames)
            assertNull(name, BundledPcgCatalogFixture.typeDex.find(name))
        }

        expected.forEach { (name, baseName, tier) ->
            val renamed = spawnWithMetadata(name)
            val base = spawnWithMetadata(baseName)

            assertEquals(name, base.dexKey, renamed.dexKey)
            assertEquals(name, tier, renamed.tier)
            assertEquals(name, base.copy(rawName = name), renamed)
            assertEquals(
                name,
                recommendations(base, isAlreadyCaught = true),
                recommendations(renamed, isAlreadyCaught = true)
            )
            assertEquals(name, REGISTERED, status(renamed, missing = setOf("pikachu")))
            assertEquals(name, name, QuickCatchSpawnHeaderFormatter.titleOf(renamed))
            assertEquals(name, baseName, renamed.displayName)
        }
        listOf("Summer", "Autumn", "Winter").forEach { season ->
            assertEquals("Deerling ($season)", spawnWithMetadata("Deerling ($season)").displayName)
            assertEquals("Sawsbuck ($season)", spawnWithMetadata("Sawsbuck ($season)").displayName)
        }
        assertEquals("Vivillon (Fancy)", spawnWithMetadata("Vivillon (Fancy)").displayName)
    }

    /**
     * Every name of the 2026-11-23 main-dex page has a known tier as the app resolves it, and
     * the entry it resolves to is of the page name's own species. A page name that PCG renames
     * later, and that no catalog name or alias covers, fails here instead of reaching users as
     * "Tier unknown".
     */
    @Test
    fun everyMainDexPageNameHasAKnownTierFromItsOwnSpecies() {
        val failures = CapturedPcgMainDexCategories.entriesByCategory.values.flatten().mapNotNull { page ->
            val pageSpawn = spawnWithMetadata(page.name)
            val entrySpecies = pageSpawn.dexKey?.let(index::speciesOfCatalogName)
            val nameSpecies = index.speciesOfSpawnName(page.name)
            when {
                pageSpawn.tier == null -> "${page.name}: no tier"
                nameSpecies == null -> "${page.name}: no species"
                entrySpecies != nameSpecies -> "${page.name}: entry of ${entrySpecies?.name}"
                else -> null
            }
        }

        assertEquals(emptyList<String>(), failures)
        assertEquals(1_025, CapturedPcgMainDexCategories.entriesByCategory.values.sumOf { it.size })
    }

    /** The panel's title is the name chat gave, whatever entry it resolved to. */
    @Test
    fun panelTitleIsTheNameChatGave() {
        assertEquals("Cacnea", QuickCatchSpawnHeaderFormatter.titleOf(spawnWithMetadata("Cacnea")))
        assertEquals("meowth-alola", QuickCatchSpawnHeaderFormatter.titleOf(spawnWithMetadata("meowth-alola")))
        assertEquals("MissingNo", QuickCatchSpawnHeaderFormatter.titleOf(spawnWithMetadata("MissingNo")))
        // Only a blank chat name falls back to the display name.
        val blank = spawnWithMetadata("Cacnea").copy(rawName = "  ")
        assertEquals("Cacnea", QuickCatchSpawnHeaderFormatter.titleOf(blank))
    }

    /**
     * Names not seen in PCG: they stand for a later rename, or a form the catalog lacks. Each
     * is judged by its species' coverage, like a catalog name of that species.
     */
    @Test
    fun aFormTheCatalogLacksIsJudgedByItsSpeciesCoverage() {
        // A starter and a legendary: a Spawnable-only capture never lists them.
        assertEquals(UNKNOWN, status(spawn("Piplup (Spring)"), missing = setOf("pikachu")))
        assertEquals(MISSING, status(spawn("Piplup (Spring)"), missing = setOf("piplup")))
        assertEquals(UNKNOWN, status(spawn("Mewtwo (Spring)"), missing = emptySet()))
        assertEquals(UNKNOWN, status(spawn("Mega Charizard X"), missing = emptySet()))
        // Spawnable species, through tmc-backend's prefixes and labels.
        listOf(
            "PCG Absol", "Alolan Diglett", "Hisuian Zorua", "Diglett (Alola)", "Mega Medicham",
            "Meowstic (Spring)", "Unown (Spring)", "Sin Alo Marowak (F)"
        ).forEach { name ->
            assertEquals(name, REGISTERED, status(spawn(name), missing = setOf("pikachu")))
        }
        assertEquals(MISSING, status(spawn("Alolan Diglett"), missing = setOf("diglett")))
    }

    /**
     * Every entry name of the PCG main-Pokédex page, as a spawn, without the Smart Catch
     * metadata: REGISTERED when the page listed it under Spawnable and nothing of its species
     * is missing, UNKNOWN under Starters or Legendaries, and MISSING when its own stored key
     * is missing. 18 of the 1,025 names are no catalog name.
     */
    @Test
    fun everyMainDexPageNameFollowsTheRule() {
        val failures = mutableListOf<String>()
        var notCatalogNames = 0

        CapturedPcgMainDexCategories.entriesByCategory.forEach { (category, pageEntries) ->
            pageEntries.forEach { pageEntry ->
                val pageSpawn = spawn(pageEntry.name)
                if (pageSpawn.dexKey == null) notCatalogNames++
                val absentStatus = if (category == MainDexCategory.SPAWNABLE) REGISTERED else UNKNOWN
                val otherSpecies = if (pageEntry.name == "Pikachu") "cacnea" else "pikachu"

                fun check(label: String, missing: Set<String>, expected: QuickCatchDexEntryStatus) {
                    val actual = status(pageSpawn, missing)
                    if (actual != expected) failures += "${pageEntry.name} $label: $actual"
                }

                check("empty", emptySet(), absentStatus)
                check("other species", setOf(otherSpecies), absentStatus)
                check("own key", setOf(PcgPokemonNameNormalizer.normalize(pageEntry.name)), MISSING)
            }
        }

        assertEquals(emptyList<String>(), failures)
        assertEquals(18, notCatalogNames)
    }

    @Test
    fun catalogLookupFailureLeavesTheDexFactUnknown() {
        val failedIndex = QuickCatchProfileSpawnContextProvider.loadSpeciesIndex {
            throw IllegalStateException("catalog unavailable")
        }

        assertNull(failedIndex)
        listOf(emptySet(), setOf("vivillon meadow")).forEach { missing ->
            val context = QuickCatchProfileSpawnContextResolver.resolve(
                spawn = spawn("Vivillon (Jungle)"),
                pokedexSnapshot = PcgPokedexSnapshot(missingNameKeys = missing, updatedAtMs = 1_000L),
                mostWantedNames = emptySet(),
                speciesIndex = failedIndex
            )
            assertEquals(UNKNOWN, context.dexEntryStatus)
            assertNull(context.isAlreadyCaught)
        }
    }

    @Test
    fun missingKeyWithoutSpeciesMatchesOnlyItsOwnNameAndIsReportedOnceWithoutTheKey() {
        val reports = mutableListOf<String>()
        val reporter = UnresolvedMainDexKeyReporter(maxReportedKeys = 64, sink = reports::add)
        val missing = setOf("zzzmon", "vivillon meadow")

        repeat(3) {
            listOf("Cacnea" to REGISTERED, "Zzzmon" to MISSING, "Zzzmon (Spring)" to MISSING).forEach { (name, expected) ->
                val context = QuickCatchProfileSpawnContextResolver.resolve(
                    spawn = spawn(name),
                    pokedexSnapshot = PcgPokedexSnapshot(missingNameKeys = missing, updatedAtMs = 1_000L),
                    mostWantedNames = emptySet(),
                    speciesIndex = index,
                    onUnresolvedMissingKey = reporter::report
                )
                assertEquals(name, expected, context.dexEntryStatus)
            }
        }

        assertEquals(1, reports.size)
        assertFalse(reports.single().contains("zzzmon"))
    }

    @Test
    fun repeatBallFollowsTheDexFactFromResolverToRecommendation() {
        val vivillon = spawn("Vivillon (Jungle)")

        val missing = resolve(vivillon, missing = setOf("vivillon meadow"))
        val registered = resolve(vivillon, missing = emptySet())
        val unknown = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = vivillon,
            pokedexSnapshot = null,
            mostWantedNames = emptySet(),
            speciesIndex = index
        )

        assertEquals(MISSING, missing.dexEntryStatus)
        assertEquals(REGISTERED, registered.dexEntryStatus)
        assertEquals(UNKNOWN, unknown.dexEntryStatus)
        assertEquals(0, repeatBallScore(vivillon, missing))
        assertEquals(0, repeatBallScore(vivillon, unknown))
        assertEquals(75, repeatBallScore(vivillon, registered))
    }

    @Test
    fun mostWantedKeepsMatchingTheFullFormName() {
        val context = QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn("Vivillon (Fancy)"),
            pokedexSnapshot = PcgPokedexSnapshot(
                missingNameKeys = setOf("vivillon meadow"),
                updatedAtMs = 1_000L
            ),
            mostWantedNames = setOf("Vivillon (Meadow)"),
            speciesIndex = index
        )

        assertEquals(MISSING, context.dexEntryStatus)
        assertEquals(false, context.isMostWanted)
    }

    /**
     * Every catalog name, as a spawn: MISSING with its own name or its species' name in the
     * missing set, MISSING with any other form of its species there, and otherwise
     * REGISTERED when the PCG page listed its species under Spawnable, UNKNOWN when it listed
     * it under Starters or Legendaries. A missing set holding every other species never makes
     * it MISSING.
     *
     * The expected status comes from the captured page, not from the index's own coverage,
     * so that the table cannot agree with a wrong coverage rule.
     */
    @Test
    fun everyCatalogNameFollowsTheRule() {
        val counts = sortedMapOf<String, Int>()
        val entries = BundledPcgCatalogFixture.pcgCatalog.entries
        val speciesKeyByName = entries.associate { entry ->
            entry.normalizedName to index.speciesOf(entry.normalizedName)!!.key
        }
        val capturedSpawnableKeys = CapturedPcgMainDexCategories.entriesByCategory
            .getValue(MainDexCategory.SPAWNABLE)
            .mapTo(HashSet()) { pageEntry -> index.speciesOf(pageEntry.name)!!.key }
        val failures = mutableListOf<String>()

        entries.forEach { entry ->
            val spawn = spawn(entry.displayName)
            val species = index.speciesOf(entry.displayName)!!
            val sameSpecies = speciesKeyByName.filterValues { key -> key == species.key }.keys
            val otherSpecies = speciesKeyByName.filterValues { key -> key != species.key }.keys

            fun check(label: String, missing: Set<String>, expected: QuickCatchDexEntryStatus) {
                val actual = status(spawn, missing)
                if (actual != expected) failures += "${entry.displayName} $label: $actual"
            }

            check("own name", setOf(entry.normalizedName), MISSING)
            check("species name", setOf(species.key), MISSING)
            sameSpecies.forEach { form -> check("form $form", setOf(form), MISSING) }

            val absentStatus = if (species.key in capturedSpawnableKeys) REGISTERED else UNKNOWN
            check("empty", emptySet(), absentStatus)
            check("every other species", otherSpecies, absentStatus)
            counts[absentStatus.name] = (counts[absentStatus.name] ?: 0) + 1
        }

        assertEquals(emptyList<String>(), failures)
        // 1,118 names of Spawnable species; 165 of legendary species and 91 of starter species.
        assertEquals(sortedMapOf("REGISTERED" to 1_118, "UNKNOWN" to 256), counts)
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

    /** Every Smart preset's ball and score for [spawn], in the recommender's order. */
    private fun recommendations(spawn: SpawnSnapshot, isAlreadyCaught: Boolean?): List<Pair<String?, Int>> {
        return CatchBallRecommender.recommend(
            presets = CatchBallCatalog.createSmartCandidatePresets(),
            spawn = spawn,
            buddy = null,
            isAlreadyCaught = isAlreadyCaught
        ).map { recommendation -> recommendation.preset.ballId to recommendation.score }
    }

    /** A spawn resolved as the app resolves it, Smart Catch metadata included. */
    private fun spawnWithMetadata(name: String): SpawnSnapshot {
        return BundledPcgCatalogFixture.spawnWithMetadata(name)
    }

    private fun resolve(
        spawn: SpawnSnapshot,
        missing: Set<String>
    ): QuickCatchProfileSpawnContext {
        return QuickCatchProfileSpawnContextResolver.resolve(
            spawn = spawn,
            pokedexSnapshot = PcgPokedexSnapshot(
                missingNameKeys = missing,
                updatedAtMs = 1_000L
            ),
            mostWantedNames = emptySet(),
            speciesIndex = index
        )
    }

    private fun status(spawn: SpawnSnapshot, missing: Set<String>): QuickCatchDexEntryStatus {
        return resolve(spawn, missing).dexEntryStatus
    }

    private fun spawn(name: String): SpawnSnapshot {
        return BundledPcgCatalogFixture.spawn(name).let { snapshot ->
            // Same tier and type as before for the names the catalog does not know.
            if (snapshot.dexKey == null) {
                snapshot.copy(tier = PcgPokemonTier.C, type1 = "Grass")
            } else {
                snapshot
            }
        }
    }

    private companion object {
        val REGISTERED = QuickCatchDexEntryStatus.REGISTERED
        val MISSING = QuickCatchDexEntryStatus.MISSING
        val UNKNOWN = QuickCatchDexEntryStatus.UNKNOWN
    }
}
