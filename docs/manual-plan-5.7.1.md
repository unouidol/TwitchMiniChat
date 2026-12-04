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

Not run yet.
