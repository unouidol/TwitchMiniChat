# Device round — 5.7.0

**The final pre-release round for 5.7.0, on the dev app only,** on the OnePlus AC2003 (Android 12),
with the phone connected to `nbpromec1`. It runs after the release pull request merges, on a dev
debug build of that merge. It checks what 5.7.0 adds and changes for users:
- the terms gate, version 4, with its Alt Dex line (#148);
- the version shown;
- the bell (#150, #151);
- Missing Alt Dex form alerts and "Update Alt Dex" (#138, #146, #148, #151);
- the main-dex panel, including renamed base forms (#134, #152);
- the starter fix (#134);
- a smoke test.

Written on 2026-11-30, from the owner's release request, before any of it runs. Nothing here has
been run.

Each item is reported as PASS, FAIL, UNCLEAR, NOT REACHED or NOT DONE, with its local time and its
evidence. An item whose evidence is absent has not passed.

**Not in this round:** the release build, its signature, and its install over the published 5.6.1
(`AGENTS.md`, release procedure, steps 4 to 6). They come after the round, before publication.

## The build

**D:** `:app:assembleDevDebug`, from `main-v5` at the release pull request's merge.
- The tree is clean before the build: `git status --porcelain --untracked-files=all` prints
  nothing.
- Its code carries that commit with no `+`. A `+` or `unknown` disqualifies it.
- A copy of D is kept, with its sha256, beside the clone.
- It is installed with `adb install -r` over the dev app only. Look for `Success`, `5.7.0-dev`
  (`11`), D's sha256 on the phone, and `firstInstallTime` unchanged.

## Rules for the whole round

- **Dev app only.** Never touch, open, uninstall or clear the stable app. Never clear the dev app's
  data. Never open another app. Never read `no_backup/accounts_v1`.
- **Every tap** is sent only by a command that first checks, in the same command, that Do Not
  Disturb is on (`zen_mode` not 0) and that a window of `com.fs.twitchminichat.dev` has the focus,
  and sends nothing otherwise (`AGENTS.md`).
- **Nobody but the owner presses "Update Inventory", "Update Pokédex" or "Update Alt Dex",** and
  only when asked. Nothing sends a chat message or a gameplay command.
- **Screenshots of the accounts page** are taken on the dev app only, with names masked.
- **No account names, channel names or message text** in the record. Log lines are copied only
  when they hold none, and screenshots are cropped.
- **Any background Logcat capture is stopped** when the round finishes with it.

## 1. The terms gate shows once, with the Alt Dex line

**Do.** Launch the dev app after the install. Read the gate, accept it. Force-stop, launch again.

**Look for.** The gate shows the line `terms_gate_alt_dex` ("If you turn on Missing Alt Dex form
alerts, …"), since `CURRENT_TERMS_VERSION` is 4. After accepting and restarting, it does not show
again.

## 2. The version shown is 5.7.0

**Do.** Read the version where the app shows it: the welcome page after the update, the login
screen's version line, About TMC.

**Look for.** "Welcome to Twitch Mini Chat 5.7.0-dev" (the dev flavour's `versionName`), and
"Version 5.7.0-dev (build 11, <commit>)", with the merge's commit and no `+`. Logcat tag
`TMC_WELCOME`.

## 3. The bell with every category off

**Do.** On one account, open PCG notifications, set every category off, press OK. Restart the app.

**Look for.** The off look (`ic_bell_off`, dimmed) and the content description "No standard spawn
alerts", both after OK and after the restart (`uiautomator dump` for the description).

## 4. Missing Alt Dex form alerts on one account

**Do.**
1. Tick "Enable Missing Alt Dex form alerts", press OK.
2. The owner presses "Update Alt Dex" once, when asked.
3. Untick it, press OK. Leave it OFF.

**Look for.**
- After step 1, one `upload_alt_dex` answered 200, or, with no reading on this phone, the toast
  "No Alt Dex reading yet. Press Update Alt Dex in the PCG Pokédex."
- After step 2, exactly one upload.
- After step 3, no upload.

## 5. The main-dex panel on a natural spawn

**Do.** Wait for the next natural spawn and open the catch panel.

**Look for.** A tier, and "Dex entry: Registered" or "Missing", not "Unknown", unless the species
is a starter or a legendary. If one of the 13 renamed base forms spawns ("Deerling (Spring)",
"Vivillon (Meadow)", …), record its title, tier and Dex entry. If none spawns, say so.

## 6. The starter panel (#134)

**Do.** Only if the PCG page lets it be checked without pressing an Update button: a starter or a
legendary in the panel.

**Look for.** "Dex entry: Unknown" and no Repeat Ball suggestion, unless the species is listed as
missing. Otherwise NOT DONE, with the reason.

## 7. Smoke

**Look for.** The chat connects and receives messages; a spawn notification arrives; rotation and
an app restart cause no crash and no ANR (`AndroidRuntime`, `ANR in` absent for the dev package).

## Results

Not run yet.
