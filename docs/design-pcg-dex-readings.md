# Design: reading the whole PCG main dex and the alt dex

**Status: design note, partly implemented.** The owner chose this direction on 2026-11-23
("Design A" of that day's investigation).

- **Implemented:** reading 3, "Update Alt Dex", store 3 and the panel's Form line, by the pull
  request that adds *Reading 3 as implemented*, where it is described as built. #137 had added
  the probes' pin test and the bundled list of the alt dex's forms before it.
- **Reading 2 and store 2: in progress for 5.7.1,** under the owner's decisions of 2026-12-03,
  D1 to D7 (*Reading 2: the owner's decisions of 2026-12-03*). Those decisions replace this note's
  earlier text where the two differ: reading 2 accepts Starters or Legendaries alone as well as
  both; it reaches the server through a new endpoint, not a field of the dex upload; and the run
  number is left out of 5.7.1.
- **Not started:** the run number ("Pokedex #N"), for stores 1 and 2.

The second capture round ran on 2026-11-23, after the owner approved this note. Its answers are
under *Open questions*, and its captures under *The second capture round*.

Provenance is marked throughout:

- **Observed:** seen on the test phone on 2026-11-23, in the dev app, in one of two capture rounds:
  - the first, with one Pokémon Community Game (PCG) account whose main dex had one obtained
    entry and whose alt dex had none;
  - the second, with the owner's own account, whose main dex had 971 of 1025 entries obtained,
    and whose alt dex 310 of 371 forms.

  "Observed" alone means the first round; what the second round saw is stated where it stands.
- **Read in code:** read statically, not run.
- **Not observed:** stated as such, and listed again under *Open questions*.

## What stays exactly as it is

These stay byte for byte as they are at `a11a3a0`:

- `app/src/main/assets/pcg_probe/content.js` (blob `4d07adb`);
- `app/src/main/assets/pcg_probe/pcg_tab_state_scout.js` (blob `23f1fd0`).

Reading 1, today's "Update Pokédex" reading, behaves exactly as it does today:

- its gate and its messages;
- its write to `PcgPokedexSnapshotStore`;
- its upload to `/upload_dex_list`.

Any page state that is not reading 2's goes through "Update Pokédex" by today's path, with
today's message. Two things change around reading 1:

- **"Update Pokédex"'s enabling, and one branch of its request:** see *The two buttons*.
- **An optional run number in its store:** see *Main-dex resets*. Not in 5.7.1 (D4).
- **One message's text, from 5.7.1 (D2):** `pcg_pokedex_spawnable_only_required` now names both
  readings: "Set the Pokédex filter to Spawnable only, or to Starters and/or Legendaries, then
  try again." Its identifier and its log line stay.

`pcg_probe_inventory.js` and "Update Inventory" stay as they are too, under the owner's ruling of
2026-11-18 in `AGENTS.md`.

The new readings are added beside the existing one, never in place of it. The main dex and the alt
dex are never merged, in any store, upload or panel rule.

## Why

Today TMC takes one reading of the PCG Pokédex, "Update Pokédex". It is taken with the
"Spawnable" filter alone and stored as the list of missing names. That leaves two gaps:

1. **203 species are never read.** The page's three category filters, "Spawnable", "Starters"
   and "Legendaries", split the 1025 species with no overlap: 822, 81 and 122 (observed).
   - A Spawnable-only reading never lists a starter or a legendary, missing or not.
   - The Smart Catch panel can only say Unknown for them. Until #134 it said Registered for a
     missing starter.
   - tmc-backend never sends a missing-dex alert for them, because they are never in the
     uploaded list (read in code, tmc-backend `8ccf210`).
2. **The alt dex is not read at all.** The alt dex holds the forms (regional, Mega, PCG, Clone,
   Sin and others), and PCG never resets it. TMC has no form-level status.

## Facts the design rests on

| Fact | Provenance |
|---|---|
| Main and alt dex share the page's markup (`.pokedex__container`, `.pokedex__grid`, `.pokedex__entry`, `.pokedex__entry-name`). Only `label.alt-dex-label > span` tells them apart: "Main Dex" with class `""`, or "Alt Dex" with class `active`. | Observed |
| The scout and `content.js` report `pokedex` for both dexes. The active header button is marked only by `disabled`, so both fall back to "the Pokédex markup exists". | Observed |
| Main-dex filters: "Spawnable", "Starters", "Legendaries", "Obtained". The alt dex has only "Obtained"; the other three are removed from its markup. | Observed |
| "Obtained" off lists only missing entries. "Obtained" on adds the obtained ones. In the main dex, "Obtained" alone lists nothing. | Observed in the main dex in both rounds, except "Obtained" alone, seen in the first only. In the alt dex, observed in the second round (*Open question 1*). |
| The "Obtained" state carries over when switching between main and alt dex. | Observed once |
| `.pokedex__counter` reads "obtained / shown". | Observed: "1 / 203" with Starters + Legendaries + Obtained |
| A missing entry's sprite has the class `grayscale`; an obtained entry's has none. | Observed: in the first round on one obtained entry, Piplup; in the second on 819, 152 and 310 obtained entries, with every missing entry marked (*Open question 2*). |
| The sprite URL ends in `/pokemon/<number>.png`. Main-dex numbers are the national numbers 1 to 1025, in page order. Alt-dex numbers run from 10004 to 100432. | Observed |
| Every starter's name starts with 🎊. Every legendary's starts with 🔒, and so do 46 alt-dex forms. `content.js` removes 🎊 and rejects any list containing 🔒. | Observed. The `content.js` behaviour is read in code. |
| Every entry is in the page from the start, with nothing loaded while scrolling, and the count of entries equals the counter. | Observed, on the phone layout |
| The main dex has 1025 entries. 1007 are catalog names; 18 are base-form names such as "Vivillon (Meadow)" that the app resolves by species prefix. App and backend agree on all 1025 species. | Observed against the catalog |
| The alt dex has 371 forms: 349 catalog names and 22 names the catalog does not know (11 Mega forms, 4 PCG forms, and others). | Observed |
| The alt dex shows no progress line of its own: the two lines on its page are the main dex's. | Observed |
| `/upload_dex_list` stores only `profile_id`, `profile_label`, `updated_at` and `wanted_pokemon`, rewriting the profile's file each time. A field it does not know is dropped without error. A missing `wanted_pokemon` is stored as an empty list. | Read in code, tmc-backend `8ccf210` |

**What the second round saw again, on an account with most entries obtained:**

- the markup and the dex label, and each dex's filters;
- the sprite numbers, 1 to 1025 in page order and 10004 to 100432 in the alt dex;
- 🎊 on every starter, and 🔒 on every legendary and on 46 alt-dex forms;
- every entry in the page, with the count of entries equal to the counter;
- no progress line of the alt dex's own.

**What it adds:**

- **The categories are the same on both accounts.** Spawnable, Starters and Legendaries listed
  the fixture's 822, 81 and 122 species, by sprite number and name.
- **So are the alt dex's 371 forms**, by sprite number and name.

The categories as captured are committed as a test fixture,
`app/src/test/resources/pcg_main_dex_categories/pcg_main_dex_categories_2026-11-23.json`, with
their provenance (#134).

## The three readings

Two buttons take the three readings (*The two buttons*). One tap takes at most one reading and
sends nothing to chat. No reading clicks, scrolls or changes a filter: the user sets the page,
and the app only reads it.

| | Reading 1 (today's, unchanged) | Reading 2 (new) | Reading 3 (new) |
|---|---|---|---|
| Dex label | "Main Dex" | "Main Dex" | "Alt Dex", class `active` |
| Spawnable | on | **off** | absent from the page |
| Starters | off | **on**, or off with Legendaries on (D1) | absent from the page |
| Legendaries | off | **on**, or off with Starters on (D1) | absent from the page |
| Obtained | off | off | off |
| Lists | the missing Spawnable species | the missing starters and legendaries | the forms not obtained |
| Read by | `content.js` | a new passive script | the same new script |
| Button | "Update Pokédex" | "Update Pokédex" | "Update Alt Dex" (new) |

**The gates exclude one another.**

- Reading 1 needs Spawnable on; reading 2 needs it off.
- Reading 3 needs the alt dex. There `content.js` already reports `valid=false` and never
  extracts (observed).
- No page state can satisfy two readings, so a tap of either button takes at most one.

**Obtained stays off in all three.** The filter is shared between the dexes, so this saves the
user a tap on every switch.

**What a new reading checks before it is accepted.** Android checks these, as it does for reading
1, and a failed check is rejected with its own resource-backed message:

- the active tab, and the dex label;
- the exact filter combination, read from the live checkboxes;
- that the count of entries equals the counter's shown number, and the counter's obtained number
  is 0;
- that every entry is `grayscale`;
- reading 2 only: that every name resolves to a species of category `STARTERS` or `LEGENDARIES`
  in `MainDexSpeciesIndex`, and carries 🎊 or 🔒 (removed from the stored name, never a reason
  to reject);
- that two reads one second apart are identical, as the capture script required;
- reading 3 only: that the search box is empty, and that the list is not empty. Neither was in
  this note when the owner approved it. Both were added on 2026-11-23, with the owner's go,
  while reading 3 was implemented (*Reading 3 as implemented*).

**Known forms, for reading 3.** With "Obtained" off, reading 3 lists only forms not obtained, so
"obtained" means known but not listed. The app knows a form from two sources:

- a bundled list of the alt dex's forms, captured with its provenance as the category fixture
  was. Both rounds' accounts showed the same 371 forms;
- any name that an accepted reading has listed.

A form PCG adds later, and that the user obtains before any reading lists it, stays "?".

*Open question 1* is answered: with "Obtained" off the alt dex lists only the forms not obtained,
so reading 3 stands as designed.

## The two buttons

"Update Pokédex" takes reading 1 or reading 2, depending on the page state when it is tapped. A
new "Update Alt Dex" takes reading 3.

**Where the buttons learn the page state.** The page state they need comes from the new passive
script: the dex label, the live filter checkboxes and the title. The script reports them as a
state message, as the scout reports the tab. Neither `content.js` nor the scout is changed to
report anything.

**Enabling: `buildManualUpdateButtonState` (`GeckoSessionManager.kt:486-519`).** Today:

- `pokedexEnabled` is `isPokedexConfirmedActive`, from the scout alone;
- the scout reports `pokedex` in both dexes (observed);
- so "Update Pokédex" is enabled in the alt dex too.

With the design:

| New script's state | "Update Pokédex" | "Update Alt Dex" |
|---|---|---|
| fresh, "Main Dex" | as today: enabled when the Pokédex tab is confirmed | disabled |
| fresh, "Alt Dex" | disabled | enabled when the Pokédex tab is confirmed |
| absent or stale | as today | disabled |

- `PcgManualUpdateButtonState` gains `altDexEnabled`, and `reason` gains a value for the alt dex.
  `PcgActivity` gets the second button, with its label in `strings.xml`.
- A missing or failing new script never disables "Update Pokédex": the last row keeps today's
  behaviour.
- **In the main dex, "Update Pokédex" is enabled exactly when it is today.**
- **In the alt dex it goes from enabled to disabled.** A tap there with the clean build is not
  rejected at once, as this note said from the code until #138's device step.
  - **Observed on 2026-11-23, on `a11a3a0`:** the Pokédex state was 14 seconds old
    (`fresh=false`). The tap armed and timed out after 6 seconds ("manual pokedex registration
    timed out"), with the timeout's message.
  - **Not examined:** why the state was old. It fits `content.js` reporting nothing new while the
    alt dex is shown.

**The request: `requestManualPokedexUpdate` (`GeckoSessionManager.kt:1793`).**

- **Today:** a Pokédex state with `needsSpawnableOnlyHint`, meaning Spawnable off or another filter
  on, is rejected at once with `pcg_pokedex_spawnable_only_required`. Reading 2's state is such a
  state.
- **The design changes that branch only.**
  - When the new script's fresh state is exactly reading 2's gate, the tap takes reading 2, with
    its own manual window, timeout and messages.
  - In any other state the branch rejects exactly as today.
- **Every other branch stays as it is:**
  - the wrong tab;
  - the probe not confirming the tab;
  - the recent Spawnable-only snapshot;
  - the armed window and its timeout.

**This changes what "Update Pokédex" does, so it needs the owner's go.** The 2026-11-18 ruling
keeps "Update Pokédex" as it is in every build installed for a test. The new script needs the
same go when it is implemented.

## The three stores

They are three separate stores, each with its own preferences file and schema, never merged. Each
is per profile, and each is cleared when its profile is removed and by the local-data reset, like
`PcgPokedexSnapshotStore`.

| | Store 1: `PcgPokedexSnapshotStore` | Store 2: main dex outside Spawnable | Store 3: alt dex |
|---|---|---|---|
| Written by | reading 1, unchanged | reading 2 | reading 3 |
| Holds | missing name keys, `updatedAtMs` | missing name keys, the categories read (`STARTERS`, `LEGENDARIES`), `readAtMs` | obtained forms and the last reading's missing forms; each form as normalized key, raw name and sprite number; `readAtMs` |
| Main-dex run | the title's N (*Main-dex resets*) | the same | none |
| On a new accepted reading | replaced | replaced | obtained forms: **only grow**, by the known forms the reading does not list; missing forms: replaced |
| A main-dex reset in PCG | stale from a different N until the next reading; unseen otherwise, as today | the same | unaffected: PCG never resets the alt dex |

**Why store 3 only grows:** a form once obtained stays obtained, because PCG never resets the
alt dex. The price is that a wrong "obtained" cannot be corrected by a later reading, only by
clearing the profile's data. The acceptance checks above exist to keep a half-rendered list out.

Raw names and sprite numbers are stored because 22 alt-dex names are unknown to the catalog, and
15 of them resolve to no species (observed).

### Main-dex resets

**Not in 5.7.1 (owner's decision D4, 2026-12-03).** The title's selector is in no repository:
captures stay out of them. Reading N needs that capture, or a capture round of its own. Until
then a stale store 2 errs as store 1 does today: it says Missing for species still missing, and
can say Registered for one caught before a reset. What follows stays the design for a later
release.

Nothing in the design expires with time. A stored list stops counting only when:

- its next accepted reading replaces it; or
- the app sees a main-dex reset, as below.

**The page title's "Pokedex #N" counts main-dex runs, as far as the second round can show**
(*Open question 3*). So:

- stores 1 and 2 record the N they were read under, taken from the new script's fresh state when
  the reading is accepted;
- when the page shows a different N, that store is stale until its next reading;
- meanwhile the panel reads its species as Unknown, never Registered;
- store 3 is not affected.

Store 1 gets the N as an optional field under its current `schemaVersion` 1, because
`PcgPokedexSnapshotStore` reads any other schema version as no snapshot. A snapshot without the
field means "run unknown", never a reset.

**A reset itself was not observed.** If N ever behaves otherwise, the rule still never makes the
panel say Registered where today's code would not. This is reasoned, not observed:

- if N did not change at a reset, no store would turn stale, which is today's behaviour;
- if N changed without a reset, a store would turn stale, and its species would read Unknown
  until the next reading.

Device check 8 is the direct check. No time-based expiry stands in for it.

## The backend field

**Withdrawn on 2026-12-03 (owner's decision D3).** Reading 2's lists reach tmc-backend through a
new endpoint, `POST /upload_dex_categories`, described under *Reading 2: the owner's decisions of
2026-12-03*. The field below was this note's first design. It is kept as a withdrawn option, for
its reason:

- **Why it was withdrawn:** today's `/upload_dex_list` stores a missing `wanted_pokemon` as an
  empty list. A build that sent reading 2 alone as a field of that upload, to a server not yet
  deployed, would erase the profile's Spawnable list without any error. Point 3 below required
  the server to stop doing that, but the app could not know which server it was talking to. A
  new endpoint fails loudly on an old server instead: 404, and nothing written.

The withdrawn text follows.

Reading 2's missing list reaches tmc-backend as **one optional, dated field** of the dex upload,
for example:

```json
"outside_spawnable": {
  "categories": ["Starters", "Legendaries"],
  "read_at": "2026-11-23T07:24:49Z",
  "missing": ["Bulbasaur", "Mewtwo"]
}
```

**What the server must do, deployed and verified before any app build sends the field:**

1. Store the field with its own `read_at`, apart from `wanted_pokemon`.
2. Keep a stored field when an upload omits it. Reading 1's upload stays as it is and never
   carries it. Today every upload rewrites the file with four fields only.
3. If reading 2 is uploaded on its own, keep the stored `wanted_pokemon` when the upload omits
   it. Today a missing `wanted_pokemon` is stored as an empty list. The alternative is that the
   app resends store 1's list with it.
4. Match missing-dex alerts against `wanted_pokemon` and the field's `missing`, each by species,
   as `main_dex_key` matches today.
5. With no field stored, behave exactly as today. Old clients never send it.

**No age limit.** A list never expires with time, on the server as in the app.

- The server keeps the last uploaded lists until the next upload replaces them.
- It is not told about a main-dex reset: after one, its lists stay as they were until the user's
  next reading is uploaded, as `wanted_pokemon` does today.
- `read_at` records when the list was read. Nothing expires on it.

The alt dex is not uploaded in this design. A "missing in alt dex" alert would be a separate
project:

- it needs form-exact matching, not `registration_key`, which merges genders and seasons;
- it needs a new alert kind;
- it needs the policy pages updated, both copies, before any form data leaves the phone.

That project is designed in `docs/design-alt-dex-alert.md` (2026-11-25). Its upload is
implemented by its A1 pull request; the checkbox that turns it on, and the policy pages, come
with A2.

Authentication stays the backend session's Bearer, as for today's upload.

## The panel

**Dex entry (main dex)**, by the spawn's species as today:

- **Missing:** the species is in store 1's or store 2's missing set.
- **Registered:**
  - a Spawnable species not in store 1, when store 1 has a reading that is not stale; or
  - a starter or legendary not in store 2, when store 2 has a reading that is not stale.
- **Unknown:** every other case. That includes:
  - a starter or legendary while store 2 has no reading (#134);
  - any species whose store has no reading;
  - any species whose store is stale after a reset (*Main-dex resets*).

The Repeat Ball bonus stays tied to Registered only.

**As built for 5.7.1** (`QuickCatchProfileSpawnContextResolver`, read in code and run in unit
tests): the rule above, by category. Store 2 holds one reading per category, so Starters
registers starters and Legendaries registers legendaries, each only once its own category was
read. With no run number (D4), "not stale" is not checked: a stored reading counts until the
next one replaces it, as store 1's always has.

**Form (alt dex)** is a new line, shown only when the spawn's exact name is a known alt-dex form:

- **Obtained:** the form is in store 3's obtained forms.
- **Not obtained:** the form is in store 3's last missing forms.
- **?:** every other case.

Base forms ("Vivillon (Meadow)") get no form line: they exist only in the main dex, which a reset
clears. Every label is a string in `strings.xml`.

**PCG gameplay stays manual.** The readings and the panel only observe, cache and display. No
reading, store change or panel state sends a chat command, queues one, or triggers anything.

## Reading 3 as implemented

What was built on 2026-11-23. Read in code and run in unit tests, then tried on the device in
#138's device step, at the end of this section.

**The script: `pcg_dex_reader.js`.**

- It is last in `manifest.json`'s `js` list, after the three pinned probes, and the manifest's
  version went from 1.2.1 to 1.3.0, so `ensureBuiltIn` reloads the extension.
- Once a second, while `.pokedex__container` exists, it sends `pcg_dex_page_read`:
  - the dex label's text, and whether it is `active`;
  - each filter's label and live checkbox;
  - whether the search box is empty, never its text;
  - the counter's text and the number of entries;
  - in the alt dex only, each entry's name, sprite number and `grayscale` flag.
- It never clicks, scrolls, types, focuses or sets a filter. It does not read the title yet:
  reading 2's run number will need it.

**The gate: `PcgAltDexReadingGate`.** On the Pokédex tab confirmed by the scout, the latest read
must show:

- "Alt Dex", `active`;
- "Obtained" present and off, and no other filter on;
- the search box empty;
- the counter as "obtained / shown", with obtained 0;
- as many entries as the counter's shown number;
- every entry `grayscale`, with a name and a sprite number, and no name twice;
- at least one entry.

The read before it, one to three seconds earlier by the page's clock, must be the same page.

- **Refused at once,** because only the user can change it: the wrong tab, a dex other than the
  alt dex, Obtained on, another filter on, a search in the box.
- **Waited for,** because the page may still be rendering: everything else. The tap waits for its
  6-second window, the same as "Update Pokédex"'s, and is refused only if it still fails when the
  window ends, with the message for what it last failed on.
- Each refusal has its own message in `strings.xml`. One tap takes at most one reading.

**Two conditions this note did not have.**

- **The search box, `.pokedex__search`.** A search narrows the list. Whether the counter's shown
  number follows it was not observed. If it does, a search leaves every other check passing, and
  the gate would take a part of the missing forms for all of them. Every known form not listed
  would then be stored as obtained, and store 3 cannot take that back. So the gate refuses while
  the box holds text.
- **The empty list.** Refused, and nothing stored (owner's ruling, 2026-11-23).
  - **Why:** an empty list cannot be told from a page not yet loaded, and store 3 cannot undo a
    wrong "obtained": every bundled form would become obtained for good.
  - The tap waits for its window first, since a page still loading may yet list its forms.
  - A user who has every form is therefore never read: *Open questions*, 4.

**Reading 1 does not check the search box either.** `content.js` has no reference to it (read in
code). Whether a search with Spawnable alone could let reading 1 accept a partial list was not
examined. Reading 1 stays as it is; this is only recorded.

**Store 3: `PcgAltDexSnapshotStore`.**

- Its own preferences file, `pcg_alt_dex_snapshots`, with one key per profile and schema 1.
- It holds the obtained forms and the last reading's missing forms, each as normalized key, raw
  name and sprite number, and `readAtMs`.
- Cleared by the profile's removal (`AccountProfileRemovalController`) and by both local-data
  resets: `LocalDataCleaner` keeps no file by that name.
- Nothing in it left the phone until the Missing Alt Dex form alert. Now the last reading's
  missing names and its `read_at` are sent to `/upload_alt_dex`, only while that alert is on and
  confirmed for the profile (`docs/design-alt-dex-alert.md`, *a*). The obtained forms, the keys
  and the sprite numbers never are.

**The panel's Form line.**

- It follows the Dex entry: "Form: Obtained", "Form: Not obtained" or "Form: ?".
- It is matched by the spawn's exact name, the catalog's name first and then the name chat gave,
  against the bundled list and store 3's forms. A name that is none of them gets no line.
- The Dex entry and the Repeat Ball rule are unchanged. The subtitle now allows three lines
  instead of two, to make room for it.

**The device step, 2026-11-23** (#138, the owner's go that day). Observed on the test phone, on the
dev app only, with the owner's PCG account. The record of the build is under *Test device* in
`RELEASE-STATE.md`.

- **Reading 1 behaves as before.** The same sequence ran on the clean dev build of `main-v5` at
  `a11a3a0` and on #138's build `33a1b4d`. From `a11a3a0` to `c0f388f`, the base of #138, only
  #134's catalog and panel files and the unread forms asset changed, so reading 1's code is the
  same in both builds (read in the diff).
  - **Main dex, Spawnable alone, counter "0 / 3":** the same `PCG_PROBE` lines, in the same order,
    on both builds:
    - "manual pokedex registration completed from recent passive Spawnable-only snapshot";
    - "manual pokedex upload accepted count=3";
    - `upload_dex_list responseCode=200`.
  - **Store 1:** the same profile key and the same 3 missing keys, by hash; only `updatedAtMs`
    differed.
  - **Spawnable + Starters:** "manual pokedex rejected because Spawnable-only filter is required
    otherFilterCount=1", with the toast "Set the Pokédex filter to Spawnable only, then try
    again.", on both builds.
    - On #138's build, a first tap went to the timeout instead, because the page's state was 114
      seconds old after the app had been in the background.
    - With Starters turned off and on again just before the next tap, the state was 1.9 seconds
      old, and the tap was rejected at once.
  - `register_fcm responseCode=403` followed every upload on both builds: older than this change,
    and not examined.
- **The probes inside the installed APK.** `content.js`, the scout and `pcg_probe_inventory.js`
  were the exact CRLF form of `4d07adb`, `23f1fd0` and `4bdebb1`, the working copy's bytes under
  `core.autocrlf`. `pcg_dex_reader.js` and `manifest.json` were #138's blobs, and
  `extensions.json` listed the probe at `1.3.0`.
- **The buttons:**
  - Inventory tab: only "Update Inventory" enabled.
  - Main dex: only "Update Pokédex" enabled.
  - Alt dex: only "Update Alt Dex" enabled.
  - The three labels wrapped to two lines each, with nothing cut off.
- **Reading 3, accepted** in the alt dex with Obtained off, at "0 / 61":
  - "manual alt dex reading accepted listed=61 obtained=310 bundled=371 listedNotBundled=0
    obtainedListedAgain=0", 54 ms after "armed";
  - the toast "Alt Dex saved on this phone. Forms not obtained: 61.";
  - store 3 held 310 obtained and 61 missing forms, under the same profile key as store 1.
- **Reading 3, refused** with Obtained on, at "310 / 371": "manual alt dex rejected
  reason=OBTAINED_ON", with the toast "Turn off the Obtained filter, then press Update Alt Dex.".
  Store 3 was byte for byte unchanged.
- **Not reached:**
  - `pcg_alt_dex_not_alt_dex`: in the main dex the button is disabled, so the message can only
    follow a switch of dex during a tap's window. The unit tests cover it.
  - The search box and the empty list were not tried on the device. The unit tests cover them.
  - The Form line: no alt-dex form spawned during the step. The unit tests cover it.
- **The line "dex page read" is written only when the dex shown changes,** and its entry count
  is the page's at that moment:
  - 1396 when the main dex was first read. That is 1025 + 371, both dexes together: inferred from
    the sum, not read.
  - 3 when the alt dex was first shown: the main dex's list.
  - 61 when the main dex was shown again: the alt dex's list.

  That fits the page changing its label before its list (inferred). The tap came 20 seconds after
  the switch, and its accepted read had 61 entries, matching the counter. By the code, a read
  taken during a switch fails the gate's count and stability checks; not tried.

## Reading 2: the owner's decisions of 2026-12-03

Target: 5.7.1, released before the PCG Christmas event (about 2026-12-18), code merged by about
2026-12-10. Starters spawn only during events, so that is when their missing-dex alerts matter.

**The decisions:**

| | Decision |
|---|---|
| D1 | Accept Starters alone, Legendaries alone, and both. |
| D2 | Rewrite `pcg_pokedex_spawnable_only_required` to name both readings. |
| D3 | A new endpoint, `POST /upload_dex_categories`, not a field of `/upload_dex_list` (*The backend field*). `DEX_LOCK` on both uploads; `/upload_dex_list` keeps the stored categories. |
| D4 | The run number ("Pokedex #N") is not in 5.7.1. |
| D5 | `CURRENT_TERMS_VERSION` from 4 to 5. The privacy text names the uploaded categories, in both copies, with one "Last updated". The web copy waits on a `prepare/policies-5.7.1` branch and is published at release. |
| D6 | Go for test builds with `pcg_dex_reader.js` changed and the new branch in "Update Pokédex". `content.js`, the scout and the inventory probe stay byte-identical, pinned by test. |
| D7 | An empty reading is refused, as in reading 3. |

**The reading, as built** (read in code, run in unit tests; the device step is still to come):

- **The script.** `pcg_dex_reader.js` sends the entries of the main dex too, but only while
  Spawnable is off and Starters or Legendaries is on: at most the 203 starters and legendaries,
  never the Spawnable list, which `content.js` reads. The manifest goes from 1.3.0 to 1.4.0.
- **Where "Update Pokédex" takes it.** Decided by `PcgManualPokedexRouting` alone, a pure
  function under unit test (owner's review of #159): `GeckoSessionManager` passes it the latest
  states and acts on its answer. In `requestManualPokedexUpdate`, after today's tab check,
  when the script's fresh read shows reading 2's page and `content.js` does not disagree:
  - "does not disagree" means that `content.js`'s fresh state is absent, or is on the Pokédex
    tab and not valid for a Spawnable reading;
  - every other state takes today's path, line for line.
  - A tap already waiting as reading 1 is handed to reading 2 when `content.js`'s state then asks
    for the Spawnable-only hint while the script shows reading 2's page. That case arises when
    the tap comes before either script has reported, for example right after the app returns
    from the background.
- **The gate: `PcgMainDexCategoryReadingGate`.** The same discipline as reading 3, with the same
  pairing rules:
  - Refused at once, because only the user can change it: the wrong tab, the alt dex, Spawnable
    on, neither Starters nor Legendaries on, a filter the reading does not know on, Obtained on,
    a search in the box.
  - Waited for, then refused: everything else.
    - The counter's obtained number, the count against the counter, and grayscale.
    - Each entry's national number, from 1 to 1025.
    - Its marker against its species' category: 🎊 for a starter, 🔒 for a legendary.
    - Its species, which must belong to a category filtered.
    - No species twice.
    - The empty list (D7).
- **A category read with nothing missing.** In a non-empty reading of both categories, a
  category with no entries is read as complete: the page is loaded, because the other category
  is listed.
- **Store 2: `PcgPokedexCategorySnapshotStore`.**
  - Its own preferences file, `pcg_pokedex_category_snapshots`.
  - Per profile, one entry per category: the missing species' normalized keys and `readAtMs`.
  - Each reading replaces only the categories it read.
  - Store 1 is not written.
  - Cleared by the profile's removal and by both local-data resets.
- **Messages:**
  - accepted and sent: "Pokédex saved and sent for alerts: Starters and Legendaries.
    Missing: N.";
  - accepted, not sent: "Pokédex saved on this phone: … Missing: N. It could not be sent for
    alerts. Press Update Pokédex again later.";
  - refused: their own messages in `strings.xml` (`pcg_pokedex_categories_*`).
- **The upload** (third pull request): after store 2 is written, one request to
  `/upload_dex_categories` (`PcgDexCategoriesUploader`).
  - Bearer session only, never the legacy key.
  - `profile_id`, `profile_label`, and `categories` with each category read:
    `{read_at, missing}`, the names as the page shows them without 🎊 or 🔒.
  - A category read with nothing missing is sent as an empty list.
  - Only a 2xx counts as sent. A 404 from a server without the route, or any other answer,
    is reported as not sent, and the reading stays on the phone.
  - It is never retried or queued: the next "Update Pokédex" sends again.
  - It goes out whether or not the profile's missing-dex alerts are on, as `/upload_dex_list`
    does.
- **Disclosure (D5):** `privacy.html`, both copies, dated 2026-12-03; `CURRENT_TERMS_VERSION`
  is 5. The web copy waits on `prepare/policies-5.7.1` of `unouidol/unouidol.github.io`, to be
  published before the release.
  - The terms gate gains a line for version 5 (owner's decision of 2026-12-04), after the Alt
    Dex line, as versions 3 and 4 each did: "If you press Update Pokédex with the Starters or
    Legendaries filter, TMC also sends the TwitchMiniChat server the Starters or Legendaries
    missing from your Pokédex, so it can alert you when one spawns."
  - The privacy text keeps "and, for Starters and Legendaries, the time it was read" (same
    decision).

**The panel** reads store 2 from the second pull request on (*The panel*, "As built for 5.7.1").

With the third pull request, reading 2's three app pull requests are all written. **Still to
come, outside this repository's code:**

- deploying the server half, tmc-backend#15, and checking it before an app build uploads;
- publishing the web copy of the privacy policy before the 5.7.1 release.

## Risks

- **The extension bundle changes.**
  - Adding a content script changes `manifest.json` and its version. `ensureBuiltIn` reloaded the
    built-in extension when its version changed, from 1.2.1 to 1.2.1.3 and back (observed). That
    it keeps the old one when the version stays the same is GeckoView's documented behaviour,
    not observed here.
  - `content.js` and the scout stay byte for byte, but every build installed for a test carries
    the new script. That needs the owner's go under the 2026-11-18 ruling.
  - A unit test pins `content.js`, the scout and `pcg_probe_inventory.js` to their blobs:
    `PcgProbeScriptPinTest`, added by #137 before any behaviour changed.
- **"Obtained" is shared between the dexes.** A user who turns it on in one dex finds it on in the
  other. Every reading then refuses, with its message, until it is off.
- **The app sees a main-dex reset only through the title, and only once the user opens the
  Pokédex again.** Until then, stores 1 and 2 can say Registered for a species the user has not
  caught again since the reset. Store 1 can do that today too. The server's lists stay as they
  were until the next upload.

## Open questions

The second capture round answered them on 2026-11-23, as far as each answer says. The evidence
is under *The second capture round*.

1. **Does "Obtained" off in the alt dex hide the obtained forms?** Yes.
   - With it off, the alt dex listed 61 forms, all `grayscale`.
   - They were exactly the 61 `grayscale` forms of the list with it on, by sprite number and name.
   - None of the 310 obtained forms was listed.

   Reading 3 stands as designed, with "Obtained" off.
2. **Is `grayscale` absent on every obtained entry, and present on every missing one, with many
   entries obtained?** Yes. In the three states with "Obtained" on, the entries without
   `grayscale` matched the counter's obtained number:
   - 310 and 310 in the alt dex;
   - 819 and 819 with Spawnable;
   - 152 and 152 with Starters + Legendaries.

   In every state with "Obtained" off, every entry had it, and the counter's obtained number was 0.
3. **Does the page title's "Pokedex #N" count main-dex runs, and what else shows a reset?**
   - **The title** read "Pokedex #6" in every state of the second round, in the main and the alt
     dex.
   - **The runs:** the owner has reset the account's main dex 5 times. 6 is the account's runs as
     the owner counts them: the first, and one after each reset.
   - **The first round's account** read "Pokedex #1"; how many resets it had was not asked. The
     two accounts read different N on the same day, so N belongs to the account, not to the
     page.
   - **What this does not show:** a reset was not observed. So neither the moment N changes, nor
     whether anything else on the page shows a reset, is known. Resetting changes game state, so a
     test never does it. Device check 8 is the direct check.
   - **Stores 1 and 2 record N** (*Main-dex resets*).
4. **How can a user who has obtained every form be read?** Open, added on 2026-11-23.
   - Their alt dex, with "Obtained" off, lists nothing, and an empty list is refused (*Reading 3
     as implemented*).
   - Such a user could later be accepted by a separate positive check with "Obtained" on: the
     counter reading "371 / 371", and no `grayscale` entry. Never by an empty list.
   - Neither designed nor implemented.
5. **Does the counter's shown number follow the search box?** Not observed. The gate refuses a
   search either way, so the answer changes no rule; it would say whether reading 1 is exposed
   (*Reading 3 as implemented*).

## Capture method for PCG page investigations

This is the owner's decision, recorded on 2026-11-23 as the method for investigating the PCG
page.

- **Dev app only, never the stable.** The capture build is a dev debug build installed over the
  dev app (`com.fs.twitchminichat.dev`) with `adb install -r`, data kept. The stable app is not
  opened, rebuilt or reinstalled.
- **The probes stay as they are.** `content.js`, `pcg_tab_state_scout.js` and
  `pcg_probe_inventory.js` stay byte-identical, checked by blob in the tree and inside the APK.
  - The capture is a separate passive script, last in the manifest. It reads the document and
    saves it through one `when` branch and one writer class, and clicks, scrolls and sends
    nothing to PCG.
  - There is no hook on "Update Inventory" or "Update Pokédex", and neither is pressed during the
    round.
- **Throwaway.** It is built in a separate worktree, never committed and never pushed, and the
  worktree is removed afterwards. The Windows entry on `git worktree remove` in `AGENTS.md`
  applies: delete `app/build` first.
- **Captures stay out of every repository.** They are copied off the phone and verified by sha256
  before they are deleted there, in a separate step. Before any use they are screened for the
  account name, the Twitch login, tokens and other personal data. Only extracts such as names
  and numbers reach a repository.
- **The clean dev build is restored and verified by hash.**
  - Reinstall the clean dev build. Check its sha256 on the phone against the built APK, and check
    that `firstInstallTime` is unchanged.
  - Open the PCG screen once, then check that `extensions.json` lists `pcg-probe@example.com` at
    the clean version and that no capture runs any more.
- **Each round needs the owner's go.** The decision covers the method, not any particular build.

Two things the 2026-11-23 round learnt about the method:

- **The capture build raises the manifest's version** (1.2.1 to 1.2.1.x), because GeckoView is
  documented to keep the extension it already has otherwise; every capture build raised it, so
  that case was not observed. The clean build's own version then brought the clean extension
  back, after the PCG screen was opened once. Observed in both rounds; the second round's build
  was 1.2.1.4.
- **GeckoView's message bridge rejects an array of arrays of mixed types** ("Invalid event data
  property"). Metadata is sent as a JSON string.

One thing #138's device step learnt, on 2026-11-23:

- **A notification can take a tap meant for the app.**
  - A tap sent with `adb shell input tap` at the top of the screen, where the update buttons are,
    landed on a Discord notification banner that had appeared a second earlier, and opened
    Discord. Nothing was written there.
  - The step went on with "Do not disturb" on, switched on by the owner. Every tap was sent only
    after a check, in the same command, that the dev app's `PcgActivity` had the focus and that
    `zen_mode` was not 0.

## Device checks for the implementation

All on the dev app. The stable app's accounts page is never screenshotted.

1. **Reading 1 behaves exactly as before.** Run the same sequence twice, with the same account
   and the same page states: first on the clean dev build of `main-v5` from before the change,
   then on the new build.
   - The blobs of `content.js` and the scout inside the installed APK equal `a11a3a0`'s.
   - In the main dex, "Update Pokédex" is enabled and disabled in the same states on both builds.
   - With Spawnable alone, one tap gives the same `PCG_PROBE` lines in the same order on both
     builds:
     - the passive extraction;
     - "manual pokedex registration completed from recent passive Spawnable-only snapshot", or
       "armed" followed by the completion;
     - the upload, and the same toast.
   - Store 1's snapshot holds the same missing keys on both builds, and their count equals the
     counter's shown number. Its only new content is the run number.
   - The upload carries the same `wanted_pokemon`. On the server, `[DEX] saved … wanted_count=`
     reads the same.
   - The rejections are the same:
     - outside the Pokédex tab: `pcg_pokedex_wrong_tab`;
     - with a filter combination that is neither reading 1's nor reading 2's, such as Spawnable +
       Starters: `pcg_pokedex_spawnable_only_required` at once.
   - This check presses "Update Pokédex" in a device test, so it needs the owner's go under the
     2026-11-18 ruling.
2. **Reading 2, through "Update Pokédex".**
   - Accepted with Starters + Legendaries on, Spawnable and Obtained off. Its count equals the
     counter.
   - Store 1 is not written.
   - Every other combination takes today's path, as in check 1.
3. **Reading 3, through "Update Alt Dex".**
   - Accepted in the alt dex with Obtained off.
   - Refused in the alt dex with Obtained on, with its message.
   - Never offered in the main dex: the button is disabled there.
4. **The buttons' enabling.**
   - Main dex: "Update Pokédex" enabled as today, and "Update Alt Dex" disabled.
   - Alt dex: "Update Pokédex" disabled, and "Update Alt Dex" enabled.
   - Before the new script's first state arrives, "Update Pokédex" behaves as today, and "Update
     Alt Dex" is disabled.
   - `content.js` never extracts in the alt dex.
5. **Panel.**
   - A starter, a legendary and an alt form, each before and after its reading.
   - Logcat tags, and the panel's text, as the observable results.
6. **Backend**, after the server change is deployed:
   - an upload with the field, then one without it, leaves the field stored;
   - a spawn of a missing starter targets the profile.
7. **Clean-up:** the profile's removal and the local-data reset clear stores 2 and 3.
8. **A reset:** checked only when the owner resets the main dex for the owner's own play. A test
   never does. It is the direct observation that *Open question 3* lacks.
   - The page then shows a new N.
   - Stores 1 and 2 read as stale, and their species as Unknown, until each one's next reading.

## The second capture round

Run on 2026-11-23, after this note was approved, on the dev app, with the owner's own PCG
account, which has a real Pokédex. It follows the method above. It answers open questions 1 and
2, and question 3 as far as the title can.

| Page state | What it answers |
|---|---|
| Alt Dex, Obtained off | question 1: are obtained forms hidden? |
| Alt Dex, Obtained on | question 1, by difference; question 2 in the alt dex |
| Main Dex, Spawnable + Obtained | question 2 in the main dex, with the counter |
| Main Dex, Starters + Legendaries + Obtained | question 2 for the 🎊 and 🔒 entries |
| Main Dex, Starters + Legendaries | reading 2's state, with a real account |
| Main Dex, any of the above | question 3: the title's "Pokedex #N", against the main-dex runs the owner knows the account has had |

**Question 3 is settled only if the title's N matches the runs the owner knows of.** Otherwise it
stays open. A test never resets the main dex.

### Results, 2026-11-23

**How it ran:**

- The capture build was built from `30610e8`. Its `content.js`, scout and
  `pcg_probe_inventory.js` matched `main-v5`'s blobs, in the tree and inside the APK.
- Neither "Update Inventory" nor "Update Pokédex" was pressed.
- Every Pokédex state read "Pokedex #6". The progress lines read "National Dex: 971 / 1025
  (94.73%)" and "Spawnable: 819 / 822 (99.64%)" in every one, the alt dex's included. 971 is
  819 + 152.

| Page state | Counter | Entries | Without `grayscale` |
|---|---|---|---|
| Main Dex, Spawnable: reading 1's state, as the page opened | "0 / 3" | 3 | 0 |
| Main Dex, Starters + Legendaries: reading 2's state | "0 / 51" | 51 | 0 |
| Main Dex, Starters + Legendaries + Obtained | "152 / 203" | 203 | 152 |
| Main Dex, Spawnable + Obtained | "819 / 822" | 822 | 819 |
| Alt Dex, Obtained on | "310 / 371" | 371 | 310 |
| Alt Dex, Obtained off | "0 / 61" | 61 | 0 |

**What the lists show:**

- **"Obtained" off lists exactly the missing entries.** In each dex, the list with "Obtained" off
  was exactly the `grayscale` entries of the same filters with it on, by sprite number and name.
- **The title's N matched the runs the owner knows of** (*Open question 3*).
