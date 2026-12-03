# Twitch Mini Chat Repository Guidelines

## Scope and project baseline

These instructions apply to the whole repository unless a more specific nested `AGENTS.md` overrides them.

Twitch Mini Chat (TMC) is an Android application built with Kotlin, XML layouts, AppCompat, and GeckoView. The Android package is `com.fs.twitchminichat`; the application has `stable` and `dev` product flavors. Do not introduce Jetpack Compose unless the task explicitly requires it.

Important areas:

- `app/src/main/java/com/fs/twitchminichat/`: chat, authentication, notifications, local stores, and application UI.
- `app/src/main/java/com/fs/twitchminichat/pcg/`: GeckoView sessions and Pokemon Community Game (PCG) integration.
- `app/src/main/assets/pcg_probe/`: passive WebExtension and Document Object Model (DOM) probes.
- `app/src/main/res/`: XML layouts and user-facing resources.
- `app/src/test/`: local unit tests.

## Architecture rules

- Keep `ChatFragment.kt` focused on lifecycle and UI orchestration. Put new protocol, persistence, networking, parsing, policy, and state logic in focused controllers, stores, providers, clients, builders, or helpers.
- Preserve the separation between runtime Smart Presets and persistent User Presets.
- Treat `GeckoSessionManager` as the owner of GeckoView sessions, PCG probe messages, snapshots, cache validation, and manual acquisition windows.
- Keep PCG probes passive. Android code remains the source of truth for validating the active tab, accepting snapshots, and deciding when manually requested data may be captured.
- Reuse existing abstractions before adding parallel implementations. Avoid duplicating authentication headers, network behavior, preference keys, message ordering, or reconnect policy.
- Put user-visible strings in `app/src/main/res/values/strings.xml`; do not hardcode them in Kotlin or layouts.
- Use AndroidX `SharedPreferences.edit { ... }` where appropriate.
- Add KDoc (`/** ... */`) to important classes, objects, functions, properties, and constants. Use inline comments only to explain non-obvious state, source-of-truth decisions, or side effects.
- Expand technical acronyms on first use in documentation or user-visible text.

## PCG gameplay safety

TMC is a manual assistive client. These constraints are mandatory:

- Never implement auto-catch or automatically send gameplay commands from a spawn, recommendation, timer, notification, snapshot, or inventory change.
- Never queue or automatically retry gameplay commands.
- Never bypass Twitch or PCG cooldowns.
- Chat commands, presets, Quick Catch, and similar shortcuts must be user-triggered. One deliberate tap may cause at most one visible action.
- Automatic behavior may observe, cache, notify, recommend, or display information. The user must remain responsible for every gameplay or chat action.
- Describe these features as quick chat commands, manual command shortcuts, or Stream Deck-style manual shortcuts.

## Security, privacy, and backend compatibility

- Never commit OAuth tokens, backend keys, Firebase credentials, signing material, device secrets, real `google-services.json` files, or production user data.
- Use backend session Bearer authentication where supported. Never downgrade an invalid or rejected Bearer session to a legacy key automatically.
- Do not log tokens, secrets, complete authorization headers, chat message bodies, or unnecessary personal identifiers.
- Never read a file that holds secrets in full. Extract only the line the task needs, as in taking `sdk.dir` from `local.properties`, so that a keystore password or a token never reaches a transcript, a log, or a summary. "I only needed one value" is not a reason to open the rest.
- Do not modify untracked local configuration outside the objective of the task. `local.properties`, per-flavor `google-services.json` and their kind are deliberately absent from git, so an edit to them cannot be reviewed in a diff, cannot be reverted with `git checkout`, and cannot be recovered once overwritten.
- Keep Firebase Cloud Messaging (FCM) registration, profile deletion, safety/privacy controls, and local-data reset behavior coherent with backend contracts and published disclosures.
- Every policy page exists twice, and nothing keeps the two copies aligned. One is bundled in the APK under `app/src/main/assets/policies/`; it is what users read in the acceptance gate and in Safety & Privacy, so it is the copy that matters most. The other is published at `https://unouidol.github.io/tmc/`, from the `tmc/` directory of the `unouidol/unouidol.github.io` repository; it is what the app's web button and anyone outside the app reach. Change both in the same step, with the same wording and the same "Last updated" date. The published file names use hyphens where the bundled ones use underscores (`data-deletion.html`, `data_deletion.html`). Publish the web copy before the release that bundles the new text, never after. Aligning only one copy leaves the two disclosures contradicting each other with nothing in this repository to show it.
- Treat authentication, deletion, reporting, and notification changes as coordinated Android/backend changes. Introduce backward-compatible server behavior before depending on it in the app; remove legacy behavior only after deployed clients have migrated.
- Fail safely on malformed or unauthenticated backend responses. Do not silently convert an authorization failure into a less secure mode.

## Change discipline

- Start each task from the current canonical branch and use a focused feature branch. Do not work directly on `main-v5`.
- Preserve unrelated local changes. Never use destructive Git commands or broad staging when the worktree contains user changes.
- Keep each pull request limited to one behavior or maintenance objective. Separate functional changes from unrelated refactors.
- Add or update characterization tests for protocol, authentication, parsing, ordering, retry, persistence, and policy changes.
- Do not use `clean` as a routine verification step; it hides incremental-build behavior and wastes time.
- **A delete never shares a command with the read that justifies it.** Check the read's result as a step of its own, and only then delete. Three times a destructive step has destroyed the evidence it was meant to come after: `clean` run before test results were counted, `clean` removing APKs that were under audit, and on 2026-10-23 one command that copied two capture files off the test phone and deleted them there, while the copy had failed (see the Git Bash entry under *Git and GitHub behavior already diagnosed*). The first two were survivable only because the facts had already been captured elsewhere; the third was not, and the difference was luck rather than method. The first two are from review of earlier rounds, not observed by whoever wrote this.
- **An interrupted verification step is an open item until it is rerun.** A run stopped before it finished - killed for memory, timed out, aborted - verified nothing, and saying so in a sentence does not close it: track it, and rerun it before anything relies on it. On 2026-10-21 the lint run on 5c's interim head was stopped for memory and only declared; the two errors it would have found were met two days later, on the final head. The shape is that of a mutant whose interrupted build leaves its edit in the tree (#86, T1's first attempt): the step's state outlives the step.
- Before adding diagnostic instrumentation, state which recorded value would separate the healthy case from the faulty one. If no field being recorded can tell them apart, the instrument is not ready: it will produce evidence that cannot settle the question it was built to answer, and the gap only becomes visible after the next occurrence has already been missed.
- Do not edit generated files or commit local build outputs, APKs, Android App Bundles, credentials, or patch backup directories.

## Git and GitHub behavior already diagnosed

Each entry is something git, the GitHub command-line interface (`gh`), GitHub itself, or Git Bash, the shell Git for Windows ships, did that a reader would not expect, seen before: a failure, or a command that reaches further than its name says. Each gives its symptom, how to recognise it, and what worked. None records the state of a machine. Whether a machine has the problem is read on that machine when it happens, never taken from here: a recorded machine state goes stale by itself, and a reader on another machine would apply it to theirs. Where and when an entry was seen is an observation, not a property that still holds. Unless a sentence says otherwise, what an entry states was seen first-hand by whoever wrote it, on the occasion its **Observed** line gives; what comes from documentation, from inference or from someone else's note says so where it stands, because whether the writer saw it happen decides how far it can be trusted.

**A `git push` that hangs, or fails at once asking for a sign-in, looks like a network problem, and is not.**

- **Symptom:** one of two.
  - The push prints nothing, not even its object count, and does not return.
  - With `GIT_TERMINAL_PROMPT=0` and `GCM_INTERACTIVE=never` set, as the command below sets them, it fails at once, exit 128, with `fatal: Cannot prompt because user interactivity has been disabled.` and then `fatal: could not read Username for 'https://github.com': terminal prompts disabled`.
- **How to recognise it:** `gh` works, and `git fetch` and `git ls-remote` against the same remote complete. That proves nothing about credentials: while the repository is public they need none, and a push is the first command that asks for any (how GitHub serves a public repository, known rather than observed). Replacing git's credential helper for one command removed the hang; that the wait is in the helper is inferred from it, not seen. The second form is the first with its prompt refused: the helper asks for an interactive sign-in, and the two variables answer no. That the push would otherwise have hung is inferred, since it was not tried without them. Do not debug the network, the proxy or GitHub.
- **What worked:** stop the hung push, check with `git ls-remote` whether it reached the remote anyway, then push once with `gh`'s credential in place of the helper, for that command only, in Git Bash:

  ```bash
  GIT_TERMINAL_PROMPT=0 GCM_INTERACTIVE=never timeout 90 git -c credential.helper= \
    -c 'credential.https://github.com.helper=!gh auth git-credential' push origin <ref>
  ```

  Seen since: the two variables turned the helper's request for a sign-in into the immediate failure of the second form, and the command then pushed at once, every time it was used. Still documented, not seen: that `timeout` ends a wait, since no push run with it has waited. The command borrows `gh`'s login, so check `gh auth status` first. It changes no configuration.
- **Observed first-hand** on nbpromec1 on 2026-10-20, on a tag push that printed nothing for more than 120 seconds, until it was stopped, after `git fetch` and `git ls-remote` against the same remote had completed earlier in the same session. Its cause was not examined.
- **Observed first-hand** on nbpromec1 on 2026-10-21: the second form, on the first push of a new branch, with the variables set and the helper left in place; the command above then pushed it, and every later push of that branch and of a tag, each completing at once.
- **Not observed first-hand:** a note that an earlier session left on the same machine records a push hanging the same way on 2026-09-30, while `gh` worked, with Git Credential Manager holding an invalid token and waiting on an interactive sign-in.

**A worktree that git refuses to read, because its `.git` belongs to another account.**

- **Symptom:** a git command run inside the worktree fails with `fatal: detected dubious ownership in repository at '<path>'`, naming the owner and the current user, and suggests `git config --global --add safe.directory <path>`. One command was seen to; that the check applies to every command that opens the repository is documented, not seen.
- **How to recognise it:** that message. `git worktree list`, run from the main clone, still lists the worktree and its commit, and with the override below its status read clean: the worktree is registered and intact. That only git's ownership check is refusing it is inferred from those two, not seen.
- **What worked:** the exception for one command, not the global one git suggests: `git -c safe.directory=<path> -C <path> status --porcelain`.
- **Why one command:** the check exists because a repository's configuration can make git run programs, so an exception declares that directory's owner trusted, and git's suggestion writes it into the global configuration, where it holds for every later command on that machine. That much is git's documentation, not observed. The global configuration is outside this repository, where an edit cannot be reviewed in a diff or undone with `git checkout`: the reason given above for untracked local configuration. Reading a worktree's state needs that trust for one command, and a `-c` override is documented to end with the command.
- **Observed first-hand** on nbpromec1 on 2026-10-20, with git 2.45.1, on a worktree whose `.git` was owned by `BUILTIN/Administrators`: the refusal and its message, `git worktree list` still listing the worktree, and the one-command override reading it.

**`git diff --quiet` reports no difference for a path that is in neither tree, so a comparison on a wrong path passes.**

- **Symptom:** `git diff --quiet <a> <b> -- <path>` exits 0, the answer for "identical", when `<path>` exists at neither commit. It prints nothing on stdout or stderr, and `git diff --stat` prints nothing either. Nothing fails: a mistyped path compares nothing and reads as a match.
- **How to recognise it:** only by checking the path itself. `git rev-parse -q --verify <rev>:<path>` prints nothing and exits 1 for a path missing at `<rev>`. The command itself works: on a file that does differ, `git diff --quiet` exits 1. What was never compared is the path.
- **What worked:** compare blobs instead. `git rev-parse -q --verify <a>:<path>` and `git rev-parse -q --verify <b>:<path>` must each print an object name, and the two must be equal. A path missing on either side then prints nothing and fails the comparison, instead of passing it. All four comparisons of the occasion below were rerun that way.
- **Observed first-hand** on nbpromec1 on 2026-11-06, with git 2.45.1.windows.1. Four files were compared between `main-v5` and a feature branch with `git diff --quiet`, one of them given without its `chat/` directory, and all four read identical. Rerun by blob, with each path checked to exist, the four matched. The same command on the wrong path, run again that day, exited 0 with nothing on stderr; on a file that differs, it exited 1.

**`gh pr merge --delete-branch` deletes the local branch too, not only the remote one.**

- **Symptom:** when the merge returns, the pull request's branch is gone from the clone as well as from GitHub. Nothing fails, so nothing stops you: the option reaches further than its name says, and in the non-interactive shell it was run from, gh printed nothing at all.
- **How to recognise it:** `gh pr merge --help` says the option will "Delete the local and remote branch after merge". Earlier merges here left their local branches behind, although the reflog shows the clone moved to `main-v5` seconds before each of the last two (#85, #86), so being checked out was not what spared them. What did is not known, so assume neither outcome.
- **What worked:** everything that depends on the local branch was done before the merge: the check that it is not the only ref reaching a commit `RELEASE-STATE.md` records, which is also the check to make before relying on it as the only local copy of a commit. Tree equality against the squash commit came after, because it needs only the tip's hash, and the deleted branch's tip was still in the object store.
- **Observed first-hand** on nbpromec1 on 2026-10-21, with gh 2.98.0: `gh pr merge 87 --squash --match-head-commit <head> --delete-branch`, run with the clone on `main-v5`, deleted #87's local branch, and the help text quoted above is that version's. The earlier branches were seen surviving on 2026-10-20, and the reflog entries read on 2026-10-21.

**After one pull request merges, the next one is refused by a rule, although its own check passed.**

- **Symptom:** `gh pr merge` fails with "Repository rule violations found" and "Required status check "Test, lint, and build" is expected", on a pull request whose run on its head succeeded and whose head nobody else has pushed to.
- **How to recognise it:** the refusal is about the base moving, not the head. This is not someone else pushing to the branch: the head is still the commit you pushed. The pull request shows `mergeStateStatus` `BEHIND`, its green run ran before the other merge moved the base, and the ruleset (read it with `gh api repos/<owner>/<repo>/rules/branches/main-v5`) has `strict_required_status_checks_policy` on, which requires a branch to be up to date with its base before it merges (documented, and the refusal fits it). While that is on, the second of any two pull requests is refused after the first merges, whatever files they touch: different files prevent conflicts, not this. That follows from the rule; it was seen for one pair.
- **What worked:** `gh pr update-branch <n>` merged the base into the branch, which made a new head. Then wait for continuous integration on that exact head, and merge pinned to it with `--match-head-commit`. That the pinned merge then succeeds cannot be recorded here: the pull request that adds this entry is the one merged that way, and a squash merge cannot edit its own tree.
- **Observed first-hand** on nbpromec1 on 2026-10-21: #88 was refused after #87 merged, while its head was unchanged and its run on that head had succeeded, and `gh pr update-branch` then made the new head.

**In Git Bash, an argument that looks like an absolute path reaches a Windows program as a Windows path.**

- **Symptom:** `adb pull /data/local/tmp/<file> <destination>` fails with `adb: error: failed to stat remote object 'C:/Program Files/Git/data/local/tmp/<file>': No such file or directory`. Nothing else fails, so a command after it carries on as if the file had arrived.
- **How to recognise it:** the path in the error is the one given, with the Git installation's directory in front of it. The command was right; the shell rewrote its argument before `adb` received it. Commands of the same shape pulled `/data/app/~~…==/base.apk` paths in the same round, on 2026-10-21 and 2026-10-23, and those arrived; why they escaped the rewrite was not examined.
- **What to do:** documented, not tried here: `MSYS_NO_PATHCONV=1` in front of the command turns the rewriting off for it, and a path written with a leading `//` is passed unconverted. A path inside a single quoted command for the device, `adb shell '…'`, was not rewritten: that session's `adb shell 'rm -f /data/local/tmp/…'` removed the device's files. Check that a transfer arrived before acting on it; see *Change discipline* for why that check must be a step of its own.
- **Observed first-hand** on nbpromec1 on 2026-10-23, with git 2.45.1.windows.1's Git Bash, pulling two capture files off the test phone. The pull's failure, in the same command as their deletion on the phone, lost both.

**A committed script that names one machine's tools runs on no other, and looks as if it would.**

- **Symptom:** a script from the repository fails on another machine at its first call of a program outside it. Seen in two forms, in one file. One is an absolute path to a tool under another account's home: `ADB=/c/Users/<account>/AppData/Local/Android/Sdk/platform-tools/adb`, where that directory does not exist. The other is a bare `python`, which in Git Bash resolved to the Microsoft Store's app alias, `…/AppData/Local/Microsoft/WindowsApps/python`: it printed that Python was not found, offered the Store, and exited 49.
- **How to recognise it:** read a script's paths and program names before its first run on a machine it was not written on. `command -v <name>` shows what a bare name resolves to, `<name> --version` whether it is the program meant, and `ls` whether an absolute path exists. The failure is loud, not silent, but it can name the wrong cause. `run.sh` sends its Python check's errors to `/dev/null` and then reports `COPY NOT A WHOLE RUN`, a copy that failed, although the copy was never examined. That is read from the script, not seen.
- **Why it is the worse form of the class:** it is the same class as the Git Bash path rewrite above, in which what a command does depends on the machine and the shell it runs in, not only on its text. A machine's state written in a note is visibly a note. Inside a committed file it looks portable, because the file is in the repository and has run before.
- **What was done, and has since run:** each program named by a variable, defaulting to the name on PATH (`ADB="${ADB:-adb}"`, `PYTHON="${PYTHON:-python}"`), and set for the machine when the script runs there. On DESKTOP-BCT68L9 `py --version` printed Python 3.14.0, so `PYTHON=py`. `docs/manual-plan-5d-recyclerview.md` records the script run on the round's second machine. Under *Every APK of the round comes from one machine*, "The second machine, read on 2026-11-03 from nothing", `nbpromec1`, lists "The host scripts' tools. `PYTHON=py`, Python 3.10.0; `DESKTOP-BCT68L9` used 3.14.0, and a bare `python` on `nbpromec1` is 3.7.0." Its *Recorded results* for "The second sitting, 2026-11-03, on `nbpromec1`" say of the excluded launch at 08:57: "How it ran: `run.sh` from `%USERPROFILE%\tmc-5d-round\C`, extracted from `92fbb4a` and checked file by file against it". `run.sh` at `92fbb4a` has the two variables, added in `03a8775`. That it ran is read from that record, not seen by whoever wrote this entry.
- **Observed first-hand** on DESKTOP-BCT68L9 on 2026-11-02, with git 2.52.0.windows.1's Git Bash, reading `experiment/startup-5d/run.sh` at `cee6695` before any launch: the adb path's directory did not exist, and `python` printed the Store's message and exited 49. The script itself was not run with them. That it could not have completed a launch there, and would have failed loudly, is read from it. It cost time and no evidence.

**On Windows, `git worktree remove` fails with "Filename too long" on a worktree that holds build output, after deleting part of it.**

- **Symptom:** the command fails with `failed to delete …: Filename too long`, on a path in Gradle's output under `app/build` that is longer than the 260 characters Windows allows. The paths there were 266 characters. It fails part-way. The worktree's `.git` file and its metadata in `.git/worktrees/<name>` are already deleted, so the folder is left on disk, unregistered, and git can no longer remove it.
- **How to recognise it:** that message, naming a path in `app/build`. The failure does not leave things as they were: what is left is a folder git no longer knows. Like the copy and delete under *Change discipline*, a step that fails part-way leaves a state of its own.
- **What worked:**
  1. Check what was left, file by file, against the commit's blobs.
  2. Only then, in a command of its own, delete the folder with PowerShell 7: `Remove-Item -LiteralPath <path> -Recurse -Force`. It removed the long paths that git could not.
- **What to do instead next time.** It was tried on 2026-11-18 and worked first time. Until 2026-11-20 this item read "not yet tried".
  1. Read the worktree's state first, as a step of its own (see *Change discipline*).
  2. Delete `app/build` with the same `Remove-Item`. It is ignored build output, so nothing in it is work or evidence.
  3. Then run `git worktree remove`.
- **Not observed first-hand by whoever wrote this entry.** Federico's account and a note an earlier session left on nbpromec1 both record it, on nbpromec1, on 2026-11-17, with git 2.45.1.windows.1, removing the worktree `TwitchMiniChat-wt-5d`. The details come from the note: the 266-character paths, the `.git` file and metadata already deleted, and the file-by-file check before the folder was deleted.
- **The procedure above, tried on 2026-11-18: not observed first-hand by whoever wrote this either.** Federico's account says that the removal of F3's worktree, following it, worked first time. A note an earlier session left on nbpromec1 gives the details:
  - git 2.45.1.windows.1, on a throwaway worktree detached at `cbb772d`;
  - the worktree's state was read first, and the files to keep were copied and checked by hash;
  - `app/build` was then deleted with `Remove-Item -LiteralPath … -Recurse -Force`;
  - `git worktree remove --force` completed with no error. `--force` was needed because the worktree held scratch edits.

## Required verification

Run the checks relevant to the change. The repository-wide baseline is:

```powershell
.\gradlew.bat :app:testStableDebugUnitTest :app:testDevDebugUnitTest
.\gradlew.bat :app:lintStableDebug :app:lintDevDebug
.\gradlew.bat :app:assembleStableDebug :app:assembleDevDebug
```

On Linux or in GitHub Actions, use `./gradlew` with the same tasks.

Device-dependent behavior cannot be proven by local unit tests. Changes involving GeckoView, OAuth callbacks, Firebase Cloud Messaging, the software keyboard, external links, notifications, or layout behavior also require a short manual test plan and Logcat tags or observable results in the pull request.

**Never screenshot the accounts page of the stable app** (owner's ruling, 2026-11-14). The accounts page is the page that lists the signed-in accounts. When a screenshot of it is needed, for a test, the user guide or a report, take it on the dev app ("TwitchMiniChat Dev") only. The stable app on the test phone holds accounts that must not be made public, and a dialog over that page does not make a screenshot of it safe to publish.

**Never touch the PCG manual update buttons in a device test** (owner's ruling, 2026-11-18).
- **What is fixed:** "Update Inventory" and "Update Pokédex", and the probes behind them, stay as they are in every build installed for a test. No hook on them, and no change to what they do. Their probes are calibrated to avoid misreads on a wrong tab, timeouts and wrong filters.
- **What may change:** other TMC buttons, as each test plan says. In #127's device step, for example, the chat's Refresh long press carried a test hook, in a build that was never committed, and the clean build was installed again afterwards.
- **What follows:** each of the two buttons is enabled only on its own tab, so a message that only their rejection paths show cannot be reached on the device. #127 checked `pcg_pokedex_wrong_tab` without the device, and its pull request says so.

**Tap the test phone only with Do Not Disturb on, and only in the dev app** (owner's ruling, 2026-11-23).
- **What is required:** an agent sends a tap to the phone, with `adb shell input tap` or any other synthetic input, only while "Do not disturb" is on. The same command that sends each tap first checks two things, and sends nothing if either fails: that a window of the dev app, `com.fs.twitchminichat.dev`, has the focus (`mCurrentFocus` in `adb shell dumpsys window`), and that `zen_mode` (`adb shell settings get global zen_mode`) is not 0. In #138's step the check named `PcgActivity`, the screen under test. Never tap in any other app, the stable app included.
- **Why:** on 2026-11-23 at 16:03, in #138's device step, a tap meant for "Update Pokédex", at the top of the screen, landed on a Discord notification banner that had appeared about a second earlier, and opened Discord. Nothing was sent there. The phone's log shows Discord's activity started at 16:03:34 by Discord's own app, and the next screenshot showed Discord in front; that the banner is what started it is inferred.
- **What it does not close:** the check in the same command still runs before the tap, so a banner that appears between the two is not excluded. Do Not Disturb is what keeps banners away. After the owner turned it on, no banner appeared for the rest of the step (observed). Whether it holds back every app's banners depends on the phone's Do Not Disturb exceptions, which were not read.

**Every claim states its provenance.** Say whether something was executed or reasoned about statically, and never let the two read alike. A Gradle task reported as `UP-TO-DATE` did not run: its cached result may well still be valid, but presenting it as a fresh verification is false. Anyone writing "verified" reports the counts that support it — tests run and failed, warnings by severity — because a claim carrying no numbers cannot be checked by the next reader.

**A verification holds at the moment it was made, and not after.** Anything happening between the check and the act it authorizes voids it: a rebase, a commit from another session, a merged pull request, an edit to the working tree. Re-run it immediately before the operation it is meant to justify, rather than citing the earlier run.

**Address a continuous integration run by the exact SHA of the current head, never by branch.** A branch-scoped query returns the most recent run the service happens to know for that branch, which after a force-push is often the *previous* head's — and it is usually green, because that head passed. The answer then reads as a success for code nobody has tested, which is worse than an error, because nothing looks wrong. Read the head with `git rev-parse HEAD`, ask for that commit's run with `gh run list --commit <sha>` rather than `--branch`, and check that the SHA in the answer is the one asked about. The head the pull request itself reports lags a force-push by some seconds, so re-read it instead of trusting the first answer. Step 3 of the release procedure depends on this: "merge it only after continuous integration passes" means the run for the commit being merged, and pinning the merge with `--match-head-commit` is worth nothing if the run that authorized it belongs to a different commit.

**A missing value is asked for, never guessed.** An instruction carrying an unresolved placeholder, a reference to something that does not exist, or a figure nobody measured is not carried out by inferring what was probably meant. Stop and ask. An invented value inside a binding specification is worse than a task left undone, because the undone task is visible and the invention is not: it reads exactly like a measurement, and every later decision made on top of it inherits the error without a way to notice.

**Lint configuration and comparison.** Lint must not report the remote version-availability checks (`GradleDependency`, `NewerVersionAvailable`, `AndroidGradlePluginVersion`). Their findings change with the dependency cache, the network, and whatever the library authors released that morning, so a count that includes them is a property of the world outside this repository rather than of the code in it, and two runs of the same commit can disagree.

A warning count is comparable only between runs of the same lint configuration. Obtain the reference by running lint on `main-v5` at the commit the branch was cut from. Do not rely on a figure recorded in a document: it is correct only until someone changes the configuration or fixes a warning, and nothing will announce that it has stopped being correct.

## Release and distribution

`RELEASE-STATE.md` is the source of truth for where every change currently is: what is
published, what is merged but unreleased, what is still waiting on a branch and behind which
condition, and what the test device is running. Read it before assuming a change has reached
users. A change whose position nobody recorded is one that will be re-derived from scratch
later, and answered wrongly at least once.

What is merged but unreleased is the one position the file does not list. It is read from the
log, with `git log --first-parent v<latest tag>..main-v5`, and a merge owes the file no edit.
This is a decision, not an omission, and its reason is mechanical: a squash merge's commit
identifier does not exist until the merge has happened, and a squash merge cannot edit its
own tree, so a row recording a merge can never land with that merge — it always costs a
second commit after the fact. The file recorded merges in a State column until #61
(`ddf9da4`) removed it on 2026-09-29. Its rows went stale one after another, and one needed a
pull request of its own to record itself: bookkeeping that produced work which then also
needed recording. The log cannot disagree with itself; a copy of it can. Do not put the list
back.

Edit the file only when a position that git cannot answer changes: a release is published,
work starts or stops waiting on a branch behind a condition, or the test device runs a
different build. Record the test device from the device, not from intent.

Published releases are consumed by the public website at `https://tmc.ircminichat.party/`,
which links straight to GitHub release assets and reads the version from the GitHub
releases application programming interface (API). The names and formats below are a
contract with that site, not a preference: breaking one of them breaks the public
download buttons silently, with no error anywhere in this repository.

- Tag every release `vMAJOR.MINOR.PATCH` on `main-v5`. The site takes `tag_name` from the
  `releases/latest` endpoint and strips the leading `v` to display the version, so a
  differently shaped tag shows a wrong version to every visitor.
- Name the published Android Package Kit (APK) assets exactly
  `TwitchMiniChat-Android-arm64-v8a.apk` and `TwitchMiniChat-Android-armeabi-v7a.apk`.
  The site links to `releases/latest/download/<name>`, which resolves only on an exact
  filename match. Gradle's own output names must be renamed before upload.
- Publish `SHA256SUMS.txt` next to them, listing the checksum of both APKs.
- Title releases `Twitch Mini Chat MAJOR.MINOR.PATCH`.
- Keep `versionName` equal to the tag without its leading `v`, and raise `versionCode` on
  every published build. A build whose `versionCode` is not higher than the installed one
  cannot update it.
- Raise the fallback version in `unouidol/tmc-site`, `index.html`, at publication, once the
  GitHub release is out, not when `versionName` is raised. The page fills its three
  `data-tmc-version` elements from the releases API at runtime and overwrites whatever the
  file says, so that number is what a visitor reads until the call answers, and what one
  whose browser never runs the script reads for good. Left behind after publication, it
  advertises the previous release from the page that announces the new one.
  - **Why at publication** (Federico's ruling, 2026-11-13): a merge on that site may go live
    at any moment. A fallback raised with `versionName` would advertise a version that nobody
    can download for as long as the release takes to build, verify and test. The ruling
    stands.
  - Until then this sentence said "in the same step that raises `versionName`".
  - **A merge on `tmc-site` does not prove the page changed.** Until 2026-11-14 the ruling
    above said that "a merge on that site is live at once". Nobody had observed that.
    - **2026-11-14: a merge did not go live.** `tmc-site#2` raised the fallback to 5.6.0 and
      was merged as `9ba7c24`. For at least 3 minutes afterwards,
      `https://tmc.ircminichat.party` still served the 5.5.0 fallback, with
      `cf-cache-status: DYNAMIC`. The repository then had no deployment, commit status,
      check or workflow tied to its commits. Cloudflare was not inspected. By Federico's
      account, the site was still published by uploading its files by hand in Cloudflare,
      so a merge changed nothing online.
    - **2026-11-16: a merge went live.** That day Federico connected a Cloudflare Pages
      project to `unouidol/tmc-site`, with production branch `main` and no build command,
      and moved the domain to it: his account, not inspected in Cloudflare. What follows was
      observed first-hand. `tmc-site#4` merged as `59c00ab` at 08:29:12 UTC. Pages
      reported "Deployed successfully" on that commit at 08:29:25. The first fetch after
      the merge, at 08:29:36 with `cf-cache-status: DYNAMIC`, already served its text. One
      merge was observed: it shows that the connection works, not how long a deploy always
      takes.
      - **What a reader now sees on GitHub:** Cloudflare's app posted a `Cloudflare Pages`
        check on `679579a`, on #4's head and on its merge, the head's with a preview URL for
        the branch. `9ba7c24`, merged on 2026-11-14, has none. A second check,
        `Workers Builds: tmc-site`, failed on #4's branch push with "This Worker does not
        exist on your account." It is not the Pages deployment, and was not examined.
      - **What a comparison has to allow for:** the served page is not byte for byte the
        merged file. Cloudflare adds a hidden `cdn-cgi/content` link after `<body>` and a
        challenge-platform script before `</body>`. With those two set aside, the page
        matched the merged `index.html` both before and after #4's merge.
    - **The consequence for the procedure stays:** after a merge on `tmc-site`, fetch the live
      page, bypassing caches, and compare its fallback with the merged file. Until they match,
      the change is merged but not live, and is recorded as open in `RELEASE-STATE.md`. A
      `Cloudflare Pages` check that reads "Deployed successfully" does not replace that fetch.
- Write release notes for users rather than for developers, following the structure of the
  previous releases: what the application is, what changed, what to download, how to
  install, and contacts.
- Mark the short "What's new" that the app shows in its update window (Federico's ruling,
  2026-12-03). Put the opening paragraph of the release's "What's new" section between
  these two lines, each on its own line:

  ```
  <!-- tmc:whats-new -->
  One to three sentences for users.
  <!-- /tmc:whats-new -->
  ```

  - **Why:** from 5.7.1 on, the app reads the latest release's body from the same GitHub
    response it already fetches, and shows only what lies between the two markers
    (`ReleaseWhatsNew`). GitHub does not display HTML comments, so the release page reads
    as before.
  - **What the app does with it:** it removes HTML and Markdown markup, shows the rest as
    plain text with no links, and cuts it at 500 characters. Keep it shorter than that.
  - **Without the markers,** or with nothing between them, the window shows no "What's
    new", only its download button. Nothing fails, so nothing reminds you: check the
    published body for both markers.
  - **Where it lives:** the markers go in `docs/release-notes-X.Y.Z.md` like the rest of the
    body, which is published as the release body.
- Do not announce a release with a Firebase Cloud Messaging push (Federico's ruling,
  2026-12-03, after a read-only analysis of the code at `v5.5.0` to `v5.7.0` and of
  `tmc-backend` at `f282a8a`; no message was sent).
  - **What the installed apps would do with it:** every version from 5.5.0 to 5.7.0 handles a
    message without a `pokemon` field as a spawn alert. `MyFirebaseMessagingService` drops only
    expired spawns (from 5.5.1) and reminders the user turned off. So a data-only message would
    show on a PCG alert channel, with the spawn sound where the user chose one,
    `PRIORITY_MAX` and `CATEGORY_ALARM`, and its tap opens the app with no account. A
    notification payload sent while the app is in the background would land instead on
    Firebase's fallback channel, because the manifest names no
    `default_notification_channel_id`. No push filter or throttle exists in the app.
  - **What the backend would send:** only data-only messages, to every registered device
    token: every device that registered, dev builds included, since both flavors register at
    the same URL, and whether or not it has alerts on. A one-off send would need a script on the
    server. Its count is the Control Center's "dispositivi registrati".
  - **Why not:** it would read as a false spawn alarm, also to users with every alert off. The
    privacy policy describes pushes as "optional push alerts". On 5.6.x and 5.7.0 the tap would
    still not show the update notice before the next start. From 5.7.1 on, the update dot
    reaches users who open the app.

Release procedure:

1. Branch `release/X.Y.Z` from the current `main-v5` and land every change intended for the
   release on that branch.
2. Update `versionCode` and `versionName` in `app/build.gradle.kts`.
3. Run the repository-wide verification baseline on the branch. Open a pull request into
   `main-v5`, and merge it only after continuous integration passes on its exact head.
   Continuous integration runs only for `main-v5`, so a release tagged from a release
   branch alone is never verified by it.
4. Build `:app:assembleStableRelease` from `main-v5` at that merge's commit. The tree must
   be clean: `git status --porcelain --untracked-files=all` prints nothing.
   - **Why the merge comes before the build** (Federico's ruling, 2026-11-13): this
     repository squash-merges. A build of the release branch's head would name a commit in
     its label that the merge does not keep on `main-v5`. Built from `main-v5`, the APK's
     embedded commit is on the primary branch, and it is the commit the tag points at.
     5.5.1's `007ee55` is built that way.
   - Until then, the build was step 3 and the merge step 6.
   - **If step 5 or 6 finds a defect,** its fix lands by a pull request of its own, and the
     build is made again from `main-v5`. The earlier artifacts are void.
5. Verify the built artifacts before anything is published: the signer is the release
   certificate and not the Android debug certificate, the package is
   `com.fs.twitchminichat` without the development suffix, and `versionCode` and
   `versionName` match the intended release.
6. Install the arm64 APK over the currently published stable build on a real device and
   confirm it updates in place.
7. Confirm that `main-v5` contains exactly the code the artifacts were built from, then tag
   it. Under step 4 that is the commit the build was made from.
8. Publish the release with the exact artifacts that were verified and installed. Never
   rebuild between verification and publication: Android builds are not reproducible byte
   for byte, so a rebuilt artifact is not the one that was tested and its checksums no
   longer match.

## Definition of done

A change is complete only when:

- the intended behavior and preserved behavior are both stated;
- relevant tests are added or updated and pass;
- stable and dev lint/build tasks pass, or any intentional limitation is documented;
- the final diff contains no unrelated edits, credentials, generated artifacts, or sensitive logs;
- user-visible text is resource-backed and understandable;
- PCG gameplay remains manual under the rules above;
- the pull request documents risk, compatibility, validation, manual testing, and rollback.
