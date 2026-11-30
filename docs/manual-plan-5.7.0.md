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

Written on 2026-11-30, from the owner's release request, before any of it ran. It ran the same day:
see *Results*, which also hold a reduced round on #155's merge.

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

All times are the phone's local time, 2026-11-30. What was executed on the phone is marked so;
what was read in the code or the tests is said to be static.

### The final round, on D (`c8ac1d0`)

**D:** the dev debug build of `main-v5` at `c8ac1d0`, #154's squash merge. Built on `nbpromec1`
with the tree clean before and after; its dex names `c8ac1d0` with no `+`, and `aapt2` reads 11 /
`5.7.0-dev`. sha256 `bcbca22513d905287ad8abd4ca342ce9f3da3c633c5d9dd7d34bbfa9b3436ea2`, the same on
the phone. Installed with `adb install -r` at 11:54:18 (`Success`), `firstInstallTime` unchanged.
The stable app, 5.6.1 with sha256 `d888243f…`, was read at 12:26 and never opened.

| # | Result | Evidence |
|---|---|---|
| 1 | PASS, on R | **Closed on R, 2026-11-30:** R, the release build of `059a8d3`, was installed over the published 5.6.1 on the stable app at 16:07:00, keeping its data. Federico opened it: the terms screen appeared once with the Missing Alt Dex line, accepting it led to the welcome page for 5.7.0, every account was there and the chat connected (his account; Logcat `TMC_WELCOME start decision=UPDATED` at 16:15:32 from the stable app's process, no crash). **On D, before:** partial. **The gate did not show.** This dev app had already accepted terms version 4, on 2026-11-27 at 08:31:15, in #151's round (`accepted_terms_version`, the only key read). Seeing the gate again would need the app's data cleared, which the round forbids. That `dialog_terms_gate.xml` shows `terms_gate_alt_dex` was checked statically only. **It does not return after a restart: PASS,** no gate at 11:54:37, 11:56:11 and 11:57:56. **1: gate to be confirmed on the release build over stable 5.6.1.** |
| 2 | PASS | "Welcome to Twitch Mini Chat 5.7.0-dev" with `TMC_WELCOME` `start decision=UPDATED` (11:54:37); "Version 5.7.0-dev (build 11, c8ac1d0)"; `start decision=none` after a restart. |
| 3 | PASS | Every category was already off. After OK and after the restart: "No standard spawn alerts", and the off icon, dimmed red (124,56,56). |
| 4 | PASS | OK with Alt Dex on (11:58:43): `set_spawn_alert_mode responseCode=200`, then `upload_alt_dex responseCode=200`, `result=stored count=61 sent=61`. The "No Alt Dex reading yet" toast did not apply: the phone held a reading. The bell read "Missing Alt Dex form alerts", green (102,255,153). The owner's one "Update Alt Dex": one upload, at 12:05:31 (`stored count=61`). OK with Alt Dex off (12:06:32): `set_spawn_alert_mode responseCode=200` and no upload, 2 uploads in all. Left OFF. |
| 5 | PASS | A natural spawn at 12:15:20: the panel read "Normal • Tier C" and "Dex entry: Registered" for a common species. **No renamed base form spawned: not observed, covered by unit tests** (#152: `MainDexSpeciesCasesTest`, `QuickCatchProfileSpawnContextResolverTest`). |
| 6 | NOT DONE | No starter or legendary spawned during the round, and spawns cannot be caused. **Not observed, covered by unit tests** (#134: `MainDexSpeciesIndexTest`, `QuickCatchProfileSpawnContextResolverTest`). |
| 7 | PASS, one part not shown | The chat connected (`session ready`) and read two spawns from IRC, at 12:00:20 and 12:15:20. **That it receives ordinary messages was not shown:** the chat's rows did not change in a 30-second window. A spawn notification reached the dev app (its process, `Notification posted` at 12:15:20), with "Notify ALL spawns" on for one account from 12:09:00 to 12:16:40 for that purpose, then off again (`responseCode=200`). Three cold starts, two force-stops, and a rotation by the owner (12:25:53 and 12:25:59): the activity was recreated in the same process and the chat reached `session ready` again. `AndroidRuntime` 0 and `ANR in` 0 for the dev package. |

- Notifications at 12:00:21 belonged to the stable app, started by Android for a Firebase message
  (its process, checked before attributing them: both apps log under the same tags).
- Changing the rotation with `adb shell settings put system` was refused (`SecurityException`,
  `WRITE_SETTINGS`), so the owner rotated the phone by hand.
- At the end every alert category was OFF on both dev accounts.

### The reduced round, on E (`6188e4c`)

#155 adds the app version to `register_fcm` and to the privacy policy. Its device check ran on E,
after its merge, with the same rules.

**E:** the dev debug build of `main-v5` at `6188e4c`, #155's squash merge. Built on `nbpromec1`
with the tree clean before and after; `BuildConfig.GIT_SHA` `6188e4c`, with no `+`. sha256
`329b89b8b671e62410dfd783fc9c957be2fe47248df6d14d5e0b5f7935b5358f`, the same on the phone. Installed
with `adb install -r` at 14:06:18 (`Success`), `firstInstallTime` unchanged. The account list read
"Version 5.7.0-dev (build 11, 6188e4c)". The stable app stayed 5.6.1 (10), sha256 `d888243f…`, and
was not opened.

| Check | Result | Evidence |
|---|---|---|
| a. `register_fcm` | PASS | One category on, on one account: "Notify current PCG event spawns" ticked, OK at 14:11:31: `set_spawn_alert_mode responseCode=200`. **OK alone does not send `register_fcm`:** it is sent by the start-up registration pass, for an account with a category on (`MainActivity` → `FcmRegistrationUploader.uploadToken`, `PcgProfileRegistrationSyncPlanner.buildPlan`; read statically). After a restart with the category on: `register_fcm authMode=backend_session`, then `register_fcm responseCode=200` at 14:12:33.340, from the dev app's process; then `set_spawn_alert_mode responseCode=200` and `Alert selection sent ok=true deliveryRequired=true afterRegistration=true`. Unticked, OK at 14:13:42: `set_spawn_alert_mode responseCode=200`; the bell read "No standard spawn alerts". |
| b. Start, restart, rotation | PASS | Cold start at 14:06:51 and cold restarts at 14:07:18 and 14:12:31 (`am force-stop`, `am start`), each `Status: ok`. A rotation by the owner, to landscape at 14:32:27 and back at 14:32:32 (system log, `Display 0 rotation changed`); the dev app's process was the same before and after. `AndroidRuntime` 0 and `ANR in` 0 in the capture; the crash buffer held no line since 14:06:41; the newest file in `/data/anr` dates from 2026-11-26. |
| c. Privacy page | PASS | Safety & Privacy → Privacy Policy, in the app: "Last updated: 2026-11-30" and, in section 2, "Each registration also carries the phone's manufacturer and model name, as Android reports them, and the version of TMC installed on it." |

- The server answering `register_fcm` was tmc-backend `53fe1b4` as deployed: tmc-backend#10, which
  stores the version, was merged as `f282a8a` and not deployed. The 200 shows that the deployed
  server accepts the new keys, not that it stores them.
- At the end every alert category was OFF on both dev accounts (both menus read, the second one
  left with Cancel). The Logcat capture was stopped, and the raw interface dump was deleted from the
  phone.
