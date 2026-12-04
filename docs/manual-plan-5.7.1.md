# Device round — 5.7.1

**The final pre-release round for 5.7.1, on the dev app only,** on the OnePlus AC2003 (Android 12),
with the phone connected to `nbpromec1`. It runs after the release pull request merges, on a dev
debug build of that merge. It checks what 5.7.1 adds and changes for users:
- the terms gate, version 5, with its Starters and Legendaries line (#161);
- the version shown;
- the update dot and its window (#158);
- reading 1, Spawnable, unchanged (#159);
- reading 2, Starters and Legendaries, its upload and its refusals (#159, #161);
- the panel (#160);
- a smoke test.

Written on 2026-12-04, from the owner's release request, before any of it ran. The server side,
tmc-backend #15, was deployed on stream on 2026-12-04 (Federico's account), so
`/upload_dex_categories` is expected to answer.

Each item is reported as PASS, FAIL, UNCLEAR, NOT OBSERVED or NOT DONE, with its local phone time
and its evidence. An item whose evidence is absent has not passed. The phone times of every upload
in items 4, 5 and 7 are recorded, so that they can be matched in the production log.

**Not in this round:** the release build, its signature, and its install over the published 5.7.0
(`AGENTS.md`, release procedure, steps 4 to 6), and the web copy of the privacy page. They come
after the round, before publication.

## The build

**D:** `:app:assembleDevDebug`, from `main-v5` at the release pull request's merge.
- The tree is clean before the build: `git status --porcelain --untracked-files=all` prints
  nothing.
- Its code carries that commit with no `+`. A `+` or `unknown` disqualifies it.
- A copy of D is kept, with its sha256, beside the clone.
- It is installed with `adb install -r` over the dev app only. Look for `Success`, `5.7.1-dev`
  (`12`), D's sha256 on the phone, and `firstInstallTime` unchanged.

## Rules for the whole round

- **Dev app only.** Never touch, open, uninstall or clear the stable app. Never clear the dev app's
  data. Never open another app. Never read `no_backup/accounts_v1`.
- **Every tap** is sent only by a command that first checks, in the same command, that Do Not
  Disturb is on (`zen_mode` not 0) and that a window of `com.fs.twitchminichat.dev` has the focus,
  and sends nothing otherwise (`AGENTS.md`).
- **Nobody but the owner presses "Update Inventory", "Update Pokédex" or "Update Alt Dex",** and
  only when asked. The owner also sets the Pokédex filters. Nothing sends a chat message or a
  gameplay command.
- **"Download update" is never tapped.**
- **Screenshots of the accounts page** are taken on the dev app only, with names masked.
- **No account names, channel names or message text** in the record. Log lines are copied only
  when they hold none, and screenshots are cropped. Store 2 is recorded by counts and hashes only.
- **The Gradle daemons are stopped** between heavy steps, and **any background Logcat capture is
  stopped** when the round finishes with it.
- **Every alert category is left OFF** at the end.

## 1. The terms gate shows once, with the Starters and Legendaries line

**Do.** Launch the dev app after the install; it had accepted version 4. Read the gate, accept it.
Force-stop, launch again.

**Look for.** The gate shows `terms_gate_dex_categories` ("If you press Update Pokédex with the
Starters or Legendaries filter, TMC also sends the TwitchMiniChat server the Starters or
Legendaries missing from your Pokédex, so it can alert you when one spawns."), after the Alt Dex
line. After accepting and restarting, it does not show again.

## 2. The version shown is 5.7.1

**Do.** Read the welcome page after the update and the login screen's version line.

**Look for.** "Welcome to Twitch Mini Chat 5.7.1-dev", and "Version 5.7.1-dev (build 12,
<commit>)", with the merge's commit and no `+`. Logcat tag `TMC_WELCOME`, with
`start decision=UPDATED`.

## 3. The update dot, through the devDebug test hook

**Do.**
1. Send `com.fs.twitchminichat.dev.DEBUG_SET_LATEST_RELEASE` with `tag` `v5.7.2` and a `body`
   holding the "What's new" block of `docs/release-notes-5.7.1.md`, markers included
   (`DebugUpdateNoticeReceiver`'s KDoc has the command).
2. Open the window from the dot, read it, press **Close**.
3. Send the broadcast again with `tag` `v5.7.1`.

**Look for.**
- After step 1, the dot on both Safety & Privacy entries: the chat page's icon and the accounts
  page's button.
- In the window, "Twitch Mini Chat 5.7.2 is available." and, under "What's new", the block's
  three sentences as plain text.
- After **Close**, the dot stays.
- After step 3, the dot is gone.

## 4. Reading 1, Spawnable, unchanged

**Do.** The owner sets the Pokédex to Spawnable only and presses "Update Pokédex".

**Look for.** The same `PCG_PROBE` lines as before reading 2, the Spawnable toast, and an upload to
`/upload_dex_list` answered OK (`FCM_REGISTER`). Record its phone time.

## 5. Reading 2, Starters and Legendaries

**Do.** The owner sets Starters and Legendaries, with Spawnable off and Obtained off, and presses
"Update Pokédex". Then Starters only, then Legendaries only.

**Look for.**
- Each time, "Pokédex saved and sent for alerts: … Missing: N.", with the categories read.
- Each time, `upload_dex_categories responseCode=2xx` and `upload_dex_categories result=stored
  starters=<n|-> legendaries=<n|->` (`FCM_REGISTER`). Record each phone time.
- Store 2 written: counts and hashes only. Each later reading replaces only its own category.

## 6. Reading 2 refusals, nothing saved

**Do.** The owner presses "Update Pokédex" with:
1. Starters, Obtained on;
2. Starters, with text in the search box;
3. Spawnable and Starters.

**Look for.** Their messages, and no store 2 write and no upload:
1. "Turn off the Obtained filter, then press Update Pokédex.";
2. "Clear the Pokédex search box, then press Update Pokédex.";
3. "Set the Pokédex filter to Spawnable only, or to Starters and/or Legendaries, then try again."

## 7. Spawnable again after reading 2

**Do.** After item 5, the owner sets Spawnable only and presses "Update Pokédex" again.

**Look for.** `/upload_dex_list` answered OK. Record its phone time. That the server kept the
categories is checked later on stream, not here.

## 8. The panel on a natural spawn

**Do.** Wait for the next natural spawn and open the catch panel.

**Look for.** A tier and a Dex entry. A starter or a legendary only if one spawns: "Dex entry:
Registered" or "Missing" after item 5. Otherwise NOT OBSERVED.

## 9. Smoke

**Do.** Turn one alert category on for one account for the test, then off.

**Look for.** The chat connects; a spawn notification arrives; rotation and an app restart cause no
crash and no ANR (`AndroidRuntime`, `ANR in` absent for the dev package). Every category is OFF at
the end.

## Results

**Run on 2026-12-04, from 10:33 to 12:03 phone time (CET), on `nbpromec1`.** Every item passed. Item 6
passed with a note on timing, and the round found one issue outside its items. Both were ruled
known issues for a later release by Federico, not changes to 5.7.1. Times are the phone's.
Screenshots were cropped to the element read, and the full-screen frames taken while waiting
for toasts were deleted.

**The build, D.**
- `:app:assembleDevDebug` from `main-v5` at `37744e4` (#163's squash merge), with
  `git status --porcelain --untracked-files=all` printing nothing before and after. Its
  `GIT_SHA` is `37744e4`, with no `+`.
- arm64 APK sha256 `600ad49e7a4bdbe303fc1b52b7f43628435fc15daa381d6321ab61fed5353d23`. A copy is
  kept in `TMC-5.7.1-round` beside the clone, as `D-5.7.1-dev-12-37744e4-arm64-v8a.apk`, with
  `D.sha256`.
- `adb install -r` at 10:33:56: `Success`. The phone reports `5.7.1-dev` (12) and the same
  sha256. `firstInstallTime` 2026-10-05 11:42:01 is unchanged.
- The stable app was not touched: 5.7.0 (11), sha256 `c4ca0d18…`, `lastUpdateTime` 2026-11-30
  16:07:00, read again at 12:06.

| # | Result | Evidence (executed unless marked) |
|---|---|---|
| 1 | PASS | The gate showed at 10:34:18 with the Starters and Legendaries line after the Alt Dex line. Accepted at 10:34:58: `accepted_terms_version` went from 4 to 5. Force-stop and launch at 10:46:15: no gate, `TMC_WELCOME start decision=none`. A first restart attempt was interrupted by an incoming call taking the focus, and the restart was redone. |
| 2 | PASS | "Welcome to Twitch Mini Chat 5.7.1-dev". `TMC_WELCOME start decision=UPDATED` at 10:34:58.875. The login screen reads "Version 5.7.1-dev (build 12, 37744e4)". |
| 3 | PASS | Broadcast `v5.7.2` at 10:46:40: `debug release stored=true whatsNew=true whatsNewChars=289`. The dot showed on the accounts page's button and the chat page's icon, described as "Safety & Privacy. Update available: 5.7.2". The window read "Twitch Mini Chat 5.7.2 is available." and the three sentences. **Close** at 10:47:25 kept the dot. Broadcast `v5.7.1` at 10:48:20 (`whatsNew=false`): the dot was gone. "Download update" was not tapped. |
| 4 | PASS | `manual pokedex registration completed from recent passive Spawnable-only snapshot`, `manual pokedex upload accepted count=3` at 10:53:07.944. **`upload_dex_list` sent at 10:53:07.956, `responseCode=200` at 10:53:08.195.** Store 1 was rewritten (3 entries, `updatedAtMs` 10:53:07.936). `content.js` is the same blob as at `v5.7.0` (`4d07adb`), so the Spawnable path's lines are the same by construction. The owner read the toast (his account). |
| 5 | PASS | Starters and Legendaries: `reading accepted starters=10 legendaries=41`; **`upload_dex_categories responseCode=200` at 10:55:02.067**, `result=stored starters=10 legendaries=41`. Store 2 held STARTERS 10 and LEGENDARIES 41, no SPAWNABLE (counts and hashes only). The owner saw the toast confirm the reading without reading it closely; its text, "… Starters and Legendaries. Missing: 51.", is deduced from the code. Starters only: **200 at 10:56:34.579**, `result=stored starters=10 legendaries=-`, toast "Pokédex saved and sent for alerts: Starters. Missing: 10." seen; only STARTERS' `readAtMs` changed. Legendaries only: `still pending reason=UNSTABLE`, accepted 160 ms later, **200 at 10:58:58.006**, `result=stored starters=- legendaries=41`, toast "… Legendaries. Missing: 41." seen; only LEGENDARIES changed. |
| 6 | PASS, with a note | Obtained on, at 11:12:32.800: `rejected reason=OBTAINED_ON`, "Turn off the Obtained filter, then press Update Pokédex." seen. Search text, at 11:13:03.696: `rejected reason=SEARCH_ACTIVE`, "Clear the Pokédex search box, then press Update Pokédex." seen. Spawnable and Starters, pressed within 2 s of the filter change at 11:18:17.518: `manual pokedex rejected because Spawnable-only filter is required otherFilterCount=1`, "Set the Pokédex filter to Spawnable only, or to Starters and/or Legendaries, then try again." seen. No store 1 or store 2 write, no upload. **Note:** the same filters pressed 14 s and 25 s after the change, at 11:13:27 and 11:13:39, found the probe's state stale (`ageMs=13992 fresh=false`) and timed out after 6000 ms, with "Couldn’t read the Pokédex yet. Keep Pokédex open with Spawnable only, then try again.". `content.js` posts an invalid filter state once, when it changes, and the app accepts one no older than 3 s (`PCG_POKEDEX_STATE_MAX_AGE_MS`). That logic is the same at `v5.7.0` (read from the code, not run on 5.7.0). |
| 7 | PASS | `manual pokedex snapshot accepted ageMs=1151`, `upload accepted count=3`. **`upload_dex_list` sent at 11:19:09.221, `responseCode=200` at 11:19:09.435.** Store 2 unchanged. Whether the server kept the categories is checked on stream, not here. |
| 8 | PASS; starter or legendary NOT OBSERVED | Natural spawn at 11:33:00 (`SMART_CATCH_SPAWN … source=irc outcome=stored`, dev process). The panel read the species' type, "Tier C", and "Dex entry: Registered • Most Wanted: No". No starter or legendary spawned during the round. |
| 9 | PASS | The chat connected (status "Connected"). The owner turned "All spawns" on for one dev account at 11:56:20 (`set_spawn_alert_mode responseCode=200`); at 12:03:01.360 the dev process logged `Notification posted`. He set it back to none at 12:03:19 (`responseCode=200`). Cold start at 11:34:48: `Status: ok`, 1440 ms. The owner rotated the phone between 11:37 and 11:38: the time is deduced from the activity's repeated `TMC_WELCOME check trigger=START` lines then. No `AndroidRuntime`, `FATAL` or `ANR in` line from 10:33 on, and no dev-package entry in the crash buffer or `am_anr`/`am_crash`. |

**The notifications at 11:18, 11:33 and 11:48 came from the stable app, not the dev app.** The
round's `FCM` capture was not filtered by process, and those lines carry the stable app's process
id. The stable app's alerts are on by the owner's choice and were left so. The stable app was only
read in the log, never opened. Only the 12:03 notification counts for item 9.

**Found outside the items: the accounts page has no room for the account list in landscape.**
Federico saw it during item 9's rotation. A UI dump of the dev app's accounts page at 2400×1080
had no `recyclerAccounts` node. The Terms of Use button was cut at the screen's edge, at 95 of
115 px, and there was no version line. `fragment_login.xml` has no scrolling container. #158 did not
change its height, so 5.7.0 has it too: read from the code, not run on 5.7.0. It is a known issue in
the release notes.

**State at the end.**
- Every alert of both dev profiles is off: spawn alert mode 3 (none), event spawns and Alt Dex
  forms `false`, read from the dev app's preferences.
- The broadcast body file was removed from `/data/local/tmp`.
- Both Logcat captures were stopped, and no Gradle daemon was running.
- The last broadcast stored `v5.7.1`, equal to the installed version, so the dev app shows no dot.
