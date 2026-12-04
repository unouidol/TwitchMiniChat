# Release state

What users actually have, what is waiting to reach them, and what the test device is
running. `AGENTS.md` describes *how* to release; this file records *where things are*.

It exists because that question kept being re-derived from scratch, and answered wrongly
once from a stale note, costing more time than keeping it written down.

**Every release updates this file in the same pull request that bumps the version.**
Between releases it changes only when a position git cannot answer changes: a release is
published, work starts or stops waiting on a branch behind a condition, or the test device
runs a different build. What has merged since the last tag, code or documentation, is not
listed here: it is read from the log, as "Waiting for release" says. A row recording a merge
cannot land with the merge it records - a squash merge's commit does not exist until the
merge has happened, and the merge cannot edit its own tree - so every such row cost a second
commit, and the rows went stale anyway. #61 (`ddf9da4`) removed them for that reason. Do not
put them back.

An earlier version of this paragraph said that a code change had to appear under "Waiting for
release". It predated #61 and was not updated with it, and neither was the matching rule in
`AGENTS.md`, so both contradicted the section they pointed to. On 2026-10-15 the `AGENTS.md`
rule produced a report of a missing update that was not missing.

Last verified: **2026-12-04, against `origin/main-v5` at `f113c9b`, with `v5.7.1` published.** The
pass #64 describes was made for *Published* and *Test device*:
- the latest release, and the commit its tag points at (`git ls-remote`);
- the three assets downloaded through `releases/latest/download/`, hashed and compared with `cmp`;
- the signer's certificate, and the package and version, read with `apksigner` and `aapt2` from the
  two APKs before upload;
- the phone, read over adb at 14:06 CET.

The rest of this file was not re-verified in this pass.

Earlier that day: partly read again on **2026-12-04, against `origin/main-v5` at `a0bbba4`, with `v5.7.0` still the
latest release** (`releases/latest` returns `v5.7.0`, and `git ls-remote` shows `v5.7.0^{}` at
`059a8d3` and no `v5.7.1` tag). Read in that pass, for 5.7.1's preparation:
- *Test device*, over adb at 09:51 CET;
- the content of *Waiting for release*, from the log and from each pull request's merge commit;
- the web copy of the privacy page waiting on `prepare/policies-5.7.1`, with `git ls-remote` and
  against the bundled copy at `a0bbba4`.

*Published* was not checked again beyond that. *Test device* was read again over adb at 12:06 CET
the same day, at the end of 5.7.1's dev device round, with `main-v5` at `37744e4`.

Before that: verified **2026-11-30, against `origin/main-v5` at `059a8d3`, with `v5.7.0` published.** The
pass #64 describes was made for *Published* and *Test device*:
- the latest release, and the commit its tag points at (`git ls-remote`);
- the three assets downloaded through `releases/latest/download/`, and hashed;
- the signer's certificate, and the package and version, read with `apksigner` and `aapt2` from the
  two APKs before upload;
- the phone, read over adb at 16:27 CET.

The rest of this file was not re-verified in this pass.

Earlier that day: partly read again on **2026-11-30, against `origin/main-v5` at `834473b`, with
`v5.6.1` still the latest release** (`releases/latest` returns `v5.6.1`, and `git ls-remote` shows `v5.6.1^{}` at
`a11a3a0` and no `v5.7*` tag). Read in that pass: *Test device*, over adb, and the content of
*Waiting for release*, from the log and from each pull request's merge commit. *Published* was not
checked again beyond that.

Before those: verified **2026-11-20, against `origin/main-v5` at `a11a3a0`, with `v5.6.1` published.**
The pass #64 describes was made for *Published* and *Test device*:
- the latest release, and the commit its tag points at (`git ls-remote`);
- the three assets downloaded through `releases/latest/download/`, and hashed;
- the signer's certificate digest and the package and version, read with `apksigner` and `aapt2`
  from the two APKs before upload;
- the phone, read over adb at the end of the device round.

The rest of this file was not re-verified in this pass.

Before that: verified 2026-11-14, against `origin/main-v5` at `5ae4bf2`, with `v5.6.0` published, by
the same pass.

Until then: verified 2026-10-01, against `origin/main-v5` at `4b8abe1`, with `v5.5.1` published.
**Stale, marked 2026-10-15:** not re-verified since. `main-v5` is now at `549e2f6`, 18 merges
later, and nothing below has been checked against it. Refreshing this needs the pass #64 made:
the latest release and the commit its tag points at, both assets downloaded through
`releases/latest/download/` and hashed against the recorded values and `SHA256SUMS.txt`, the
signer's certificate digest, and the package, version and commit the APK reports.

## Published — what users have

| | |
|---|---|
| Version | **5.7.1** (`versionCode 12`) |
| Tag | `v5.7.1`, annotated (tag object `718f7f7`), pointing at commit `f113c9b` |
| Published | 2026-12-04 (`published_at` 2026-12-04T12:57:32Z) |
| Release | https://github.com/unouidol/TwitchMiniChat/releases/tag/v5.7.1, titled `Twitch Mini Chat 5.7.1` |
| Assets | `TwitchMiniChat-Android-arm64-v8a.apk`, `TwitchMiniChat-Android-armeabi-v7a.apk`, `SHA256SUMS.txt` |
| Signer | `ST=Italy, L=Italy, CN=Unouidol`, SHA-256 `aca1170e9dcac79abfa6db078a7a9903ab1f6a935745033c0752177d22e237ed` |
| arm64-v8a | `b4620bcd63bfc7fa8ae2907ffed21703706724d7026ed59fd2b9d48c8f056100`, 190890921 bytes |
| armeabi-v7a | `faa3df30437325ad6ebc695074a47d1e94cc81a7f03aef295e0990d65e0cc5ac`, 154433091 bytes |
| `SHA256SUMS.txt` | `f76414a697bc78f500e760e1170576b0fae19f73fa0d0ecf7ff81215119be07a`, 208 bytes, 2 lines, LF |

**How the 5.7.1 APKs were made and checked:**
- **Built** on `nbpromec1` on 2026-12-04, with `:app:assembleStableRelease`, from `main-v5` at
  `f113c9b`, the squash merge of #164.
  - `f113c9b` has the same `app/` tree as `37744e4` (#163, the release pull request), on whose dev
    build the device round ran: `7861797`. Only three documentation files differ between them.
  - The tree was clean before and after: `git status --porcelain --untracked-files=all` printed
    nothing. The ignored `gradle/gradle-daemon-jvm.properties` was unchanged since 2026-03-30.
  - The dex of each APK carries `f113c9b`, with no `f113c9b+`. `BuildConfig.GIT_SHA` is `f113c9b`.
- **Verified before installing:**
  - the package `com.fs.twitchminichat`, versionCode 12 and versionName 5.7.1, read with `aapt2`
    (build-tools 36.1.0);
  - the signer above, with the v2 scheme and one signer, read with `apksigner`;
  - the full certificate, as PEM, identical byte for byte to the one of the published 5.7.0 arm64
    asset, downloaded again, which hashed to its recorded `c4ca0d18…`.
- **Installed over the published 5.7.0** on the test phone with `adb install -r` at 13:45:52 CET,
  at Federico's request: `Success`, 5.7.1 (12), the arm64 sha256 on the phone, `firstInstallTime`
  unchanged. Federico opened it: the terms screen appeared once with the Starters and Legendaries
  line, the welcome page for 5.7.1 followed, all accounts were there, the chat connected, and no
  update dot showed (his account). Logcat showed `TMC_WELCOME start decision=UPDATED` at 13:46:44
  from the stable app's process, and no crash.
- **Published without a rebuild.** The assets are copies of those files, compared with `cmp`. The
  release body is `docs/release-notes-5.7.1.md` at `f113c9b`, between its markers, with the two
  checksum placeholders filled from the artifacts. The file on `main-v5` was then brought to that
  text, so the two are equal.
- **Checked after publication:**
  - `releases/latest` returns `v5.7.1`, not a draft and not a prerelease;
  - the published body equals that text, apart from the final newline. It holds
    `<!-- tmc:whats-new -->` and `<!-- /tmc:whats-new -->` once each, and `ReleaseWhatsNew.extract`,
    run on it in a throwaway unit test that was not committed (1 test, 0 failures), returned the
    block's three sentences, 289 characters;
  - the three `releases/latest/download/…` assets were downloaded, hashed and compared with
    `cmp`, and match the table; they redirect to `releases/download/v5.7.1/…`;
  - `sha256sum -c` on the downloaded `SHA256SUMS.txt` passes;
  - `git ls-remote` shows `v5.7.1^{}` at `f113c9b`.

Previously published: **5.7.0** (`versionCode 11`), tag `v5.7.0`, annotated (tag object `25797f1`),
at `059a8d3`, 2026-11-30 (`published_at` 2026-11-30T15:21:11Z), titled `Twitch Mini Chat 5.7.0`.
arm64-v8a `c4ca0d1851d011e237a6f11785a2fe0ca75e064091ce7e31c0b857bb67274e9c`, 190864853 bytes;
armeabi-v7a `a2f4f6999a1b792f63fe3dae6aebbde0fd2c668d597da2f0ec70e8673af4815a`, 154407023 bytes;
same signer. Its `SHA256SUMS.txt` is
`a9f74251501b7d1ec331e23d97fcec7c296b08ab8597d9f0f09a925f36532acc`, 208 bytes, 2 lines, LF. On
2026-12-04 its arm64 asset was downloaded again, and it hashed to that value.

**How the 5.7.0 APKs were made and checked:**
- **Built** on `nbpromec1` on 2026-11-30, with `:app:assembleStableRelease`, from `main-v5` at
  `059a8d3`, the squash merge of #156.
  - The tree was clean before and after: `git status --porcelain --untracked-files=all` printed
    nothing. The ignored `gradle/gradle-daemon-jvm.properties` was unchanged since 2026-03-30.
  - The dex of each APK carries `059a8d3`, with no `+`.
- **Verified before installing:**
  - the package `com.fs.twitchminichat`, versionCode 11 and versionName 5.7.0, read with `aapt2`
    (build-tools 36.1.0);
  - the signer above, with the v2 scheme and one signer, read with `apksigner`;
  - the full certificate, as PEM, identical byte for byte to the one of the published 5.6.1
    asset, downloaded again, and to the one of the stable 5.6.1 pulled from the test phone.
- **Installed over the published 5.6.1** on the test phone with `adb install -r` at 16:07:00, with
  Federico's consent: `Success`, 5.7.0 (11), the arm64 sha256 on the phone, `firstInstallTime`
  unchanged. Federico opened it: the terms screen appeared once with the Missing Alt Dex line, the
  welcome page for 5.7.0 followed, all accounts were there and the chat connected (his account).
  Logcat showed `TMC_WELCOME start decision=UPDATED` at 16:15:32 from the stable app's process,
  and no crash.
- **Published without a rebuild.** The assets are copies of those files, compared with `cmp`. The
  release body is `docs/release-notes-5.7.0.md` at `059a8d3`, between its markers, with the two
  checksum placeholders filled from the artifacts and the blank lines next to the markers trimmed.
  The file on `main-v5` was then brought to that text, without the blank line after the opening
  marker, so the two are equal.
- **Checked after publication:**
  - `releases/latest` returns `v5.7.0`, not a draft and not a prerelease;
  - the published body equals that text, apart from the final newline GitHub drops;
  - the three `releases/latest/download/…` assets were downloaded, hashed and compared with
    `cmp`, and match the table; they redirect to `releases/download/v5.7.0/…`;
  - `sha256sum -c` on the downloaded `SHA256SUMS.txt` passes;
  - `git ls-remote` shows `v5.7.0^{}` at `059a8d3`.

Previously published: **5.6.1** (`versionCode 10`), tag `v5.6.1`, annotated (tag object `fdcdee6`),
at `a11a3a0`, 2026-11-20 (`published_at` 2026-11-20T08:36:14Z), titled `Twitch Mini Chat 5.6.1`.
arm64-v8a `d888243fe53353cbf1e44dacc77fab07303b10a140a1d58a48eb123f506b8111`, 190778146 bytes;
armeabi-v7a `45fd60a45c44aded269a4951a7588d5685e84b06571f02a915ce690ef188145b`, 154320316 bytes;
same signer. Its `SHA256SUMS.txt` is
`7ccafc79f252cba20ff6014932d334fbe12c215e9e3c5e42f1aa143fdc6008cb`, 208 bytes, 2 lines, LF. On
2026-11-30 its arm64 asset was downloaded again, and it hashed to that value.

**How the 5.6.1 APKs were made and checked:**
- **Built** on `nbpromec1` on 2026-11-20, from `main-v5` at `a11a3a0`, the squash merge of #132.
  - The tree was clean before and after: `git status --porcelain --untracked-files=all` printed
    nothing.
  - The dex of each APK carries `a11a3a0`, with no `+`.
- **Verified before the device round:**
  - the package `com.fs.twitchminichat`, versionCode 10 and versionName 5.6.1, read with `aapt2`;
  - the signer above, with the v2 scheme and one signer, read with `apksigner`;
  - the full certificate, as PEM, identical byte for byte to the one of the published 5.6.0 pulled
    from the test phone.
- **Installed in the round:** the arm64 APK was installed over the published 5.6.0 on the test phone,
  and updated it in place (`docs/manual-plan-5.6.1.md`, *Results*).
- **Published without a rebuild.** The assets are copies of those files, compared with `cmp`. The
  release body is `docs/release-notes-5.6.1.md` between its markers, as Federico approved it on
  2026-11-20.
- **Checked after publication:**
  - `releases/latest` returns `v5.6.1`;
  - the published body equals the file, apart from the final newline GitHub drops;
  - the three `releases/latest/download/…` assets were downloaded and hashed, and match the table;
  - `sha256sum -c` on the downloaded `SHA256SUMS.txt` passes;
  - `git ls-remote` shows `v5.6.1^{}` at `a11a3a0`.

Previously published: **5.6.0** (`versionCode 9`), tag `v5.6.0` (tag object `4df1d1c`) at `5ae4bf2`,
2026-11-14 (`published_at` 2026-11-14T07:29:24Z). arm64-v8a
`fd06d29e470337465f964841cce8f58551fe1497a45792daa5a8e4fbf0745ff3`, armeabi-v7a
`fcbdc83f60ad6787a2c0dafb29b405cf8d0fa95bfe31a97182553fa9604473ce`, same signer. Its
`SHA256SUMS.txt` is `8421ebcc40e60cfe412f44453e1672ebd7bdd8e622862799afa103cc3371ea4d`, 2 lines, LF.
On 2026-11-20 its arm64 asset was downloaded again, and it hashed to that value.

**How the 5.6.0 APKs were made and checked:**
- **Built** on `nbpromec1`, from `main-v5` at `5ae4bf2` with a clean tree. They report
  `Version 5.6.0 (build 9, 5ae4bf2)` with no `+`.
- **Verified before publication:** the package `com.fs.twitchminichat`, versionCode 9 and
  versionName 5.6.0. The signer above is the release certificate, and its PEM is identical byte for
  byte to the one recorded in the round. The arm64 APK was installed over the published 5.5.1 on the
  test phone in the device round, and updated it in place (`docs/manual-plan-5.6.0.md`,
  *Results*).
- **Published without a rebuild.** The release body is `docs/release-notes-5.6.0.md` between its
  markers.
- **Checked after publication:**
  - `releases/latest` returns `v5.6.0`;
  - the three `releases/latest/download/…` assets were downloaded and hashed, and match the table;
  - `sha256sum -c` on the downloaded `SHA256SUMS.txt` passes;
  - `git ls-remote` shows `v5.6.0^{}` at `5ae4bf2`.

Previously published: **5.5.1** (`versionCode 8`), tag `v5.5.1` at `007ee55`, 2026-09-25. arm64-v8a
`bf6c22c21f4f5d0b2a49cb2e5406659141cf0e87eb917183db692af67965aaf8`, armeabi-v7a
`7833fe2c3905f6af62cd32ad2fc9d9633e7ccc20deb6725c8c41ef359d58bf4e`, same signer. Its
`SHA256SUMS.txt` has CRLF line endings (210 bytes, 2 carriage returns).

The 5.5.1 APKs were built from `007ee55` with a clean tree, so they report
`GIT_SHA 007ee55` with no `+`: the login screen reads `Version 5.5.1 (build 8, 007ee55)`
and the journal export header `# app 5.5.1 (8) 007ee55`. Checked after publication by
downloading both `releases/latest/download/…` URLs and hashing them; both matched the
checksums above.

Before it: **5.5.0** (`versionCode 7`), tag `v5.5.0` at `f0e0d35`, 2026-08-31.

Asset names, tag shape and checksum file match the contract in `AGENTS.md`, so the public
download buttons on `https://tmc.ircminichat.party/` resolve. Read on 2026-11-20 at 08:47 UTC: the
live page's three download buttons link to `releases/latest/download/…`, and both APK names redirect
to `releases/download/v5.6.1/…`. On 2026-11-14 they redirected to `releases/download/v5.6.0/…`.
Read again on 2026-11-30 at 15:28 UTC: the live page has three download buttons, two for arm64-v8a
and one for armeabi-v7a, all on `releases/latest/download/…`, and both APK names and
`SHA256SUMS.txt` redirect to `releases/download/v5.7.0/…`.
Read again on 2026-12-04 at 13:05 UTC: the same three buttons, and both APK names and
`SHA256SUMS.txt` redirect to `releases/download/v5.7.1/…`.

### Open after publication — 5.7.1

- **The website's fallback version: CLOSED on 2026-12-04, live.**
  - **In the repository:** `unouidol/tmc-site#10` raised the two `data-tmc-version` fallbacks from
    5.7.0 to 5.7.1. It merged as `df22989` at 13:04:38 UTC, squashed and pinned to its head
    `79bff75`, whose tree it equals. The branch was kept.
  - **Live:** the `Cloudflare Pages` check on `df22989` completed with success. A fetch at 13:05:02
    UTC with a cache-busting query string and `cf-cache-status: DYNAMIC` served 5.7.1 twice. Apart
    from Cloudflare's two snippets, it was the merged `index.html`.
- **The release notes file matches the release: CLOSED with this record.**
  `docs/release-notes-5.7.1.md` no longer reads as a draft, carries the two published checksums,
  and the text between its markers equals the published body, apart from the final newline.
- **Known issues ruled for a later release** (Federico, 2026-12-04, from the device round in
  `docs/manual-plan-5.7.1.md`):
  - a wrong Pokédex filter pressed more than 3 s after the filter change times out instead of
    naming the filter;
  - the accounts page has no room for the account list in landscape. This one is in the release
    notes.
- **A starter or legendary in the catch panel was not observed** in the device round, where none
  spawned. It is covered by unit tests only.
- **The follow-up from 5.6.0's item 9.2 stays open:** observe the update notice on a phone that
  still runs an older version while a newer release is the latest. The test phone's stable app was
  updated to 5.7.1 before publication, so it cannot. The dev build's test hook showed the dot and
  the "What's new" window (`docs/manual-plan-5.7.1.md`, item 3).
- **Not done, by the release request's scope:** the announcement and the user guide.

### Open after publication — 5.7.0

- **The website's fallback version: CLOSED on 2026-11-30, live.**
  - **In the repository:** `unouidol/tmc-site#9` raised the two `data-tmc-version` fallbacks from
    5.6.1 to 5.7.0. Since tmc-site #6 the page has two such elements, not three. It merged as
    `0912272` at 15:26:46 UTC, squashed and pinned to its head `3db1bfe`, whose tree it equals. The
    branch was kept.
  - **Live:** the `Cloudflare Pages` check on `0912272` completed with success at 15:27:00 UTC. A
    fetch at 15:27:16 UTC with a cache-busting query string and `cf-cache-status: DYNAMIC` served
    5.7.0 twice. Apart from Cloudflare's two snippets, it was the merged `index.html`.
- **The release notes file matches the release: CLOSED with this record.**
  `docs/release-notes-5.7.0.md` no longer reads as a draft, carries the two published checksums,
  and the text between its markers equals the published body (`gh release view v5.7.0`), apart from
  the final newline.
- **The device rounds' open items** (`docs/manual-plan-5.7.0.md`, *Results*):
  - check 6, the starter panel, and the renamed base forms of check 5 were not observed, and are
    covered by unit tests only;
  - check 7 did not show the chat receiving ordinary messages.
- **The follow-up from 5.6.0's item 9.2 stays open:** observe the update notice on a phone that
  still runs an older version while a newer release is the latest. The test phone's stable app was
  updated to 5.7.0 before publication, so it cannot.
- **Not done, by the release request's scope:** the announcement and the user guide.

### Open after publication — 5.6.1

- **The website's fallback version: CLOSED on 2026-11-20, live.**
  - **In the repository:** `unouidol/tmc-site#5` raised the three `data-tmc-version` fallbacks
    from 5.6.0 to 5.6.1. It merged as `94afd51` at 08:44:40 UTC, and its tree is identical to the
    pull request's head `097f3cf`.
  - **Live:** Pages reported success on `94afd51` at 08:44:54 UTC. The first fetch after the merge,
    at 08:45:03 UTC with a cache-busting query string and `cf-cache-status: DYNAMIC`, served 5.6.1
    three times. Apart from Cloudflare's two snippets, it was the merged `index.html`.
  - **Checks on #5:** its head and its merge each carry one check run, `Cloudflare Pages`, a
    success. No `Workers Builds: tmc-site` check appeared, where #4's branch push had one that
    failed.
- **The user guide on tmc-site still says "For TMC 5.6.0".** It was not changed in this round, by
  Federico's instruction. Not done either, by the same instruction: the announcement.
- **The device round's open items** (`docs/manual-plan-5.6.1.md`, *Results*):
  - Item 4 ran on a base form only. The case of a form whose species is missing did not spawn
    during the round, and is covered by #131's unit tests only.
  - Item 6 is NOT DONE, as the plan says.
- **The follow-up from 5.6.0's item 9.2 stays open:** observe the update notice on a phone that
  still runs 5.6.0 while 5.6.1 is the latest release. The test phone's stable app was updated to
  5.6.1 before publication, so it cannot.

### Open after publication — 5.6.0

- **The website's fallback version: CLOSED on 2026-11-16, live.** Until 2026-11-16 this item
  read "OPEN, merged in the repository, not live".
  - **In the repository:** `unouidol/tmc-site#2` raised the three `data-tmc-version` fallbacks from
    5.5.0 to 5.6.0. It merged as `9ba7c24` on 2026-11-14, and its tree is identical to the pull
    request's head `07ee631`. It superseded #1, which raised them to 5.5.1.
  - **2026-11-14, not live:** for at least 3 minutes after the merge,
    `https://tmc.ircminichat.party` still served 5.5.0 three times, with
    `cf-cache-status: DYNAMIC`. The cause was not established, because Cloudflare was not
    inspected (`AGENTS.md`, *Release and distribution*). Federico was to look at the Cloudflare
    dashboard himself, and no other route to deploy it was to be tried. By his account, the site
    was then still published by uploading its files by hand.
  - **What visitors saw meanwhile:** the page's script fills the version from the releases API,
    so only a visitor whose browser runs no script, or the moment before the API answers, saw
    5.5.0. The download buttons already led to 5.6.0.
  - **2026-11-16, the site deploys from the repository:** Federico connected a Cloudflare Pages
    project to `unouidol/tmc-site`, with production branch `main` and no build command, and moved
    the domain to it. That is his account; Cloudflare's settings were not read. The two bullets
    below were observed first-hand.
  - **2026-11-16, live:** fetched at 08:23:46 UTC with a cache-busting query string, before any
    merge that day, the page served 5.6.0 three times, with `cf-cache-status: DYNAMIC`. Apart from
    two snippets of Cloudflare's own, it was `index.html` at `679579a`, `main`'s head, which
    carries #2. Pages had reported "Deployed successfully" on `679579a` at 07:33:02 UTC.
  - **2026-11-16, a merge reaches the page:** `unouidol/tmc-site#4` removes the guide's page count
    from `index.html`. It merged as `59c00ab` at 08:29:12 UTC, and its tree is identical to the
    pull request's head `e8e40ae`.
    - Pages reported "Deployed successfully" on `59c00ab` at 08:29:25.
    - The first fetch after the merge, at 08:29:36 UTC with `cf-cache-status: DYNAMIC`, served
      "Download the illustrated guide" in place of "Download the illustrated 12-page guide", and
      5.6.0 three times.
    - The page changed within 24 seconds of the merge. It was not fetched in between.
  - **Closed when:** the live page is fetched and serves 5.6.0 three times. Met at 08:23:46 UTC
    and again at 08:29:36 UTC on 2026-11-16.
- **The user guide on tmc-site: CLOSED on 2026-11-17, live,** by Federico's instruction of that
  day. Until then it was listed below, under *Not done in the publication*.
  - **In the repository:** `unouidol/tmc-site#3` replaced `downloads/TMC-Visual-Guide.pdf` with
    the guide for 5.6.0, same name and path, so the page's link is unchanged. It merged as
    `679579a` on 2026-11-14.
  - **Live:** the served PDF's blob was `main`'s on 2026-11-16. Fetched again on 2026-11-17 at
    08:31:52 UTC, it is 1521805 bytes with sha256
    `65997b83264cd2493906fc17e9b5a6487774248649b89e39ac8d132d7fb17657`, the value #3's commit
    records.
  - **Read, its text layer only** (`pdftotext`, 13 pages), against the defects recorded on
    2026-11-13 under *Also before the 5.6.0 release* below:
    - no "Video On / Off" anywhere;
    - the stream control reads "Show / Hide stream", with "Mute or unmute with the player's own
      controls", as #108 left the app;
    - "About TMC" and "Bug report" are both listed among Safety & Privacy's entries, and About
      TMC also has a page of its own.

    The illustrations were not inspected.
  - **It names a version:** its footer reads "For TMC 5.6.0". So it goes stale at the next
    release, as the page count in `index.html` did at this one.
- **Not done in the publication, by Federico's instruction:**
  - the announcement;
  - `unouidol/ircminichat#1`, which removes functions the 5.5.1 app's mute button still calls
    on the live player page.
- **The device round's NOT DONE items** (`docs/manual-plan-5.6.0.md`, *Results*):
  - 9.1 and 9.2, for want of a second device: covered by unit tests only, risk accepted by the
    owner;
  - 9.3;
  - 5.5.2 D5, and D7's browser-failure half.

  Follow-up from 9.2: observe the update notice on Federico's phone when the first release after
  5.6.0 is published.

`f0e0d35` is the merge commit of pull request #14. An earlier version of this file recorded
that tag as sitting at `8478d82`, which is the last commit *of its release branch* and the
parent on the other side of that merge. Both are on `main-v5`, so the mistake was invisible,
but the tag has always pointed at `f0e0d35`. Dereference a tag rather than reading a branch
head: `git rev-parse v5.5.1^{commit}` gives `007ee55…`.

**Three sets of 5.5.1 artifacts are void and must never be published**, and none of them is
what `v5.5.1` carries. Built from `cfc4591` on 2026-09-17, they play the fallback on a watch
that saw nothing: arm64 `fb2c9d59…652feaa6`, armeabi-v7a `dfb511c6…305ac00b79`. Built from
`7073284` on 2026-09-18, they still let the decision inside the sampling loop play on two
readings: arm64 `cb738466…f269b09d`, armeabi-v7a `fbb9462a…93d5fc4d`. Built from `e15c3e9`
on 2026-09-18, they carry no build identity: arm64
`d91d8dc8173f554a73f0149a3df3d285feaf4280b9567ac7f84bdc1cd8b3cda5`, armeabi-v7a
`12037cf946eb99f39bf2dbbd2cd1de4d07abac015ad026ea02f56c890fd11979`. The checksums are here
to recognise a copy if one survives.

## Waiting for release — on `main-v5`, not published

Everything merged since the `v5.7.1` tag. None of this has reached users. Read it with
`git log --first-parent v5.7.1..main-v5` rather than from a list copied here: a row added
before its own merge has to name a pull request, and then be replaced by the commit the
merge produces, which is a second edit this file kept needing.

Until 5.7.1 was published this section read the log from `v5.7.0`. Everything between `v5.7.0`
and `v5.7.1` shipped in 5.7.1: the reading below of what 5.7.1 carried, and of its web copy, is
kept as it was written.

**Nothing waits on a branch behind a condition since 2026-12-04:** the web copy of the privacy page
was published at the 5.7.1 release (see *Publication, in order* under the 5.7.1 release).

Until 5.7.0 was published this section read the log from `v5.6.1`, before 5.6.1 from `v5.6.0`,
and before 5.6.0 from `v5.5.1`. Everything between `v5.6.1` and `v5.7.0` shipped in 5.7.0: the
readings below, of what 5.7.0 carried and of its web copy, are kept as they were written.

**What 5.7.1 carries, read on 2026-12-04 at `main-v5` `a0bbba4`,** for the release's preparation:
5 commits in `git log --first-parent v5.7.0..main-v5`, and each pull request's merge commit checked
with `gh pr view`. This is a dated reading, not a list to keep up to date: the log is still the
source, and anything merged after `a0bbba4` is not here.
- **For users:**
  - the update dot on Safety & Privacy, the update check after an alert opens the app and after a
    long return, and "What's new" read from the release body: #158 `f1b1bc1`;
  - reading 2 of `docs/design-pcg-dex-readings.md`, Starters and Legendaries:
    - "Update Pokédex" reads the Starters and Legendaries filters and stores the reading on the
      phone: #159 `30893d4`;
    - the Quick Catch panel's Dex line reads those readings: #160 `02b8ca7`;
    - the readings are sent to `/upload_dex_categories` for the missing-dex alerts, the privacy
      policy says so, and `CURRENT_TERMS_VERSION` is 5, with a new line on the terms gate:
      #161 `a0bbba4`.
- **Documentation only:** #157 `deaea24`.
- **Its server side, tmc-backend #15, is merged and deployed.** The merge was read with `gh`:
  `935f267`, merged on 2026-12-03 at 17:35:43 UTC. The deployment is Federico's account: deployed
  on stream on 2026-12-04, the service restarted between 09:24:52 and 09:25:13, and
  `/upload_dex_categories` live. Stream cannot be reached from `nbpromec1`, so neither was read
  here. Until the deployment, the route answered 404, which the app reports as not sent.
- **Not yet on `main-v5`:** the version raised to 5.7.1, the release notes, and the device round.

**Until 2026-12-04, one thing waited on a branch behind a condition: the web copy of the privacy
page, for 5.7.1.** Published then, as above. What follows is kept as it was written.
- **What:** `tmc/privacy.html`, on the branch `prepare/policies-5.7.1` of
  `unouidol/unouidol.github.io`, head `513093a`, one commit on that repository's `main` at
  `d2fee71` (both read with `git ls-remote` on 2026-12-04). Pushed on 2026-12-03 for #161. No pull
  request, no merge: that repository's `main` is served live by GitHub Pages, so a merge there is
  the publication.
- **What it says:** that "Update Pokédex" sends the missing Pokémon of the categories the Pokédex is
  filtered to (Spawnable, Starters, Legendaries), and, for Starters and Legendaries, the time it was
  read. It is dated "Last updated: 2026-12-03", as the bundled copy is.
- **Checked on 2026-12-04:** the bundled `privacy.html` at `a0bbba4` (blob `ac35498`), with LF
  line endings, the four `href` targets hyphenated and a final newline, is the branch's file (blob
  `8a8ae76`); no other line differs. `data_deletion.html` is unchanged since `v5.7.0` (blob
  `edec70d`), so its live copy needs nothing.
- **The condition:** publish at the 5.7.1 release, immediately before the tag, as for 5.6.0 to
  5.7.0. Not before: the page would describe an upload that no published app makes.
- **At publication:** derive the page again from the bundled copy on `main-v5` and compare it with
  the branch. If the text changed after `a0bbba4`, the branch is stale, and the bundled copy wins.
  Then fetch the published page back and compare it with the copy in the APK.

**From 2026-11-30 to 2026-12-03 nothing waited on a branch behind a condition:** the web copy of the
two policy pages was published at the 5.7.0 release (see *Publication, in order* under the 5.7.0
release).

**What 5.7.0 carries, read on 2026-11-30 at `main-v5` `834473b`,** for the release's preparation:
19 commits in `git log --first-parent v5.6.1..main-v5`, and each pull request's merge commit
checked with `gh pr view`. This is a dated reading, not a list to keep up to date: the log is still
the source, and anything merged after `834473b` is not here.
- **For users:**
  - the starter and legendary fix in the Smart Catch panel: #134 `25a0c6a`;
  - the alt dex reading, "Update Alt Dex", and the Form line: #137 `c0f388f` (the probes pinned,
    the known forms bundled) and #138 `d7a2036`;
  - Missing Alt Dex form alerts: A1 #146 `b44c830`, and A2 #148 `41a1245`, with the checkbox, the
    final strings, the policies and `CURRENT_TERMS_VERSION` 4;
  - F3 (#117), the owed work of the alert settings: #145 `bdf09bc` (seams, no behaviour change),
    #147 `363f1b1` and #149 `8639445`;
  - the bell: #150 `887e140` and #151 `43a2bb7`;
  - renamed main-dex base forms, such as "Deerling (Spring)", in the panel: #152 `834473b`.
- **Documentation only:** #133 `9939393`, #135 `30610e8`, #136 `f6d8fe7`, #139 `ae9d201`,
  #140 `11ab326`, #142 `c26d294`, #143 `2eef763`, #144 `3e5dfa7`.
- **Not yet on `main-v5`:** the version raised to 5.7.0, the release notes, and the device round.

**Merged after that reading, read on 2026-11-30 at `main-v5` `6188e4c`:** 22 commits in
`git log --first-parent v5.6.1..main-v5`. The three after `834473b`:
- **For users:** the app version in alert registrations, and the privacy sentence that says so:
  #155 `6188e4c`. Its server side is tmc-backend #10, outside this repository (see the 5.7.0
  release section).
- **The release itself:** `versionCode` 11 and `versionName` 5.7.0, the draft notes and the device
  round: #154 `c8ac1d0`.
- **Documentation only:** #153 `41245cc`.

**Until 2026-11-30, one thing waited on a branch behind a condition: the web copy of two policy
pages, for 5.7.0.** Published then, as above.

- **What:** `tmc/privacy.html` and `tmc/data-deletion.html`, on the branch
  `prepare/policies-5.7.0` of `unouidol/unouidol.github.io`, head `d2fee71`, two commits on that
  repository's `main` at `f3a6793`. Pushed on 2026-11-26, and again on 2026-11-30 for the
  privacy page alone. No pull request, no merge: that
  repository's `main` is served live by GitHub Pages (source `main`, `/`, read with
  `gh api repos/unouidol/unouidol.github.io/pages` on 2026-11-26), so a merge there is the
  publication.
- **What they say:** Missing Alt Dex form alerts, what is sent while they are on, and when the
  server deletes the list. Since 2026-11-30 the privacy page also says that a registration carries
  the installed TMC version. The privacy page is dated "Last updated: 2026-11-30" and the deletion
  page "Last updated: 2026-11-26", as their bundled copies are.
- **How they were made:** derived from the bundled copies by the rule under *Two web copies are
  written and must not be published yet* (LF, a trailing newline, the hyphenated link targets in
  every `href`). The rule was checked on 2026-11-26 first: `main-v5`'s bundled copies at
  `363f1b1` derive to the blobs on that repository's `main`, byte for byte, for both pages.
- **The condition:** publish at the 5.7.0 release, immediately before the tag, as for 5.6.0 and
  5.6.1 (owner's decision of 2026-11-25). Not before: the pages would describe alerts that no
  published app has.
- **At publication:** regenerate both pages from the bundled copies on `main-v5` and compare them
  with the branch. If A2's text changed after 2026-11-26, the branch is stale, and the bundled
  copies win. Then fetch each published page back and compare it with the copy in the APK.
- **Read on 2026-11-27, at `main-v5` `43a2bb7`:** A2 merged as #148 `41a1245` on 2026-11-26, and no
  later commit on `main-v5` touches `app/src/main/assets/policies/`. The branch is still at
  `49dd7e0`, and that repository's `main` still at `f3a6793` (`git ls-remote`). The comparison at
  publication is still owed: this reading does not replace it.
- **Read again on 2026-11-30, at `main-v5` `834473b`:** still no commit after #148 touches
  `app/src/main/assets/policies/`, the branch is still at `49dd7e0` and that repository's `main`
  at `f3a6793`. The comparison at publication is still owed.
- **Regenerated on 2026-11-30, from `f8ffe82` on `feat/registration-app-version`:** the rule was
  checked first, and `main-v5`'s bundled copies at `c8ac1d0` derived byte for byte to `49dd7e0`'s
  two pages (4 and 3 `href` substitutions). From `f8ffe82`, `tmc/privacy.html` changes in its date
  and its registration sentence; its blob is `22a1d72`, the derived file's. `tmc/data-deletion.html`
  derives unchanged. Committed as `d2fee71` and pushed; that repository's `main` is still at
  `f3a6793`. If that pull request merges with other text, or does not merge, the branch is
  stale: the comparison at publication decides.
- **Read on 2026-11-30, at `main-v5` `6188e4c`:** #155 merged as `6188e4c`. The bundled
  `privacy.html` there is blob `ba11999`, and `data_deletion.html` blob `edec70d`, the same blobs as
  at `f8ffe82`, from which `d2fee71` was derived. The comparison at publication is still owed.

The web copy of the data deletion page, which waited here until 2026-11-20, was published at the
5.6.1 release: see *Publication, in order* under the 5.6.1 release.

## What 5.5.1 shipped

Everything between the `v5.5.0` and `v5.5.1` tags, kept here because the reasoning behind
these changes is what the next question about them will need. List it with
`git log --first-parent v5.5.0..v5.5.1`.

| Commit | Date | Change |
|---|---|---|
| `a67cd37` | 08-31 | Document the release and distribution contract (docs only) |
| `f8ea482` | 09-01 | Encrypt locally stored Twitch credentials at rest |
| `a77b129` | 09-01 | Add "delete only this device" to Safety & Privacy — completes the app side of `/delete_device_data` |
| `7cf64f8` | 09-02 | Opt-out crash reporting; terms version raised to 2, so existing installs see the acceptance gate again |
| `71f9850` | 09-02 | Report the silent account storage failures |
| `502c11e` | 09-02 | Report the features that stop working without saying so |
| `f62d0bd` | 09-11 | Add `CLAUDE.md` importing `AGENTS.md`, so the repository rules load (docs only) |
| `d342e96` | 09-11 | Stop a failed read from erasing the stored accounts |
| `70c1d3c` | 09-11 | Verify the name on the certificate before sending the Twitch token |
| `9c14c72` | 09-11 | Create this file on `main-v5` (docs only) |
| `7083a14` | 09-11 | Say when the notification listener can be moved (docs only) |
| `0dfbc73` | 09-11 | Stop counting lint warnings that depend on the network |
| `94cee98` | 09-11 | Write down the six rules the month showed were missing (docs only) |
| `4439682` | 09-11 | Drop the `-v26` qualifier the minimum SDK already guarantees |
| `e191a09` | 09-11 | Make a new lint warning fail the build, on a baseline both flavours share |
| `21e0184` | 09-14 | The diagnostics journal, and a hidden gesture that gets it off the device (#30) |
| `2a22fed` | 09-14 | Replace the promised identifier for #30 in this file (docs only, #32) |
| `c4f4ffb` | 09-14 | Play the alert sound when the system never does (#31) |
| `17918a8` | 09-15 | Merge of `work/history-diagnostics-observability`: seven fixes, the diagnostics behind the journal, the notification listener removed before it (#34) |
| `5b1bd57` | 09-15 | Every local reset also erases the diagnostics journal (#35) |
| `a1f4d7e` | 09-15 | The privacy policy describes the local diagnostic record (#37) |
| `6055751` | 09-15 | The keep-accounts reset keeps the device credential, so the server registration stays reachable (#40) |
| `86566d7` | 09-15 | "Erase everything on this device" also clears the built-in browser data (#40) |
| `000318a` | 09-15 | Keep the two copies of every policy page aligned (docs only, #38) |
| `cf8832d` | 09-15 | The data deletion page, rewritten from the code. Corrected in 5.5.1: the published copy had drifted 35 lines from the APK's, a May section never brought back into the app, which is why the two-copies rule exists (#39) |
| `430e2e6` | 09-16 | The acceptance gate also reaches someone who updates straight into the chat, checked on resume (#41) |
| `cfc4591` | 09-17 | `versionCode 8`, `versionName 5.5.1`, and this file (#36) |
| `7073284` | 09-18 | The fallback no longer plays when its watch saw nothing, and reads the four settings again just before playing (#42) |
| `e15c3e9` | 09-18 | Every fallback playback passes one gate - enough readings, then the four settings read again - the decision inside the sampling loop included (#43) |
| `007ee55` | 09-18 | Every build carries its commit: `BuildConfig.GIT_SHA`, shown on the login screen and in the journal export header (#44) |

`d342e96` and `70c1d3c` are the two that most deserve a release: one prevents permanent
loss of every stored account after a single transient Keystore failure, the other stops the
Twitch token being handed to whoever can redirect the connection.

A row added before its own merge names the pull request, and is replaced by the commit once
the merge produces one: writing a plausible identifier for a commit that does not exist yet
would be an invention rather than a record.

### What the merge of the diagnostics branch brought

`17918a8` is a real merge commit, not a squash: the branch carried commits with distinct
objectives. Its second parent is `901ecdc`, and its tree is identical to that commit, which
continuous integration had verified on the pull request.

**Seven fixes that change what users experience**

| Commit | Change |
|---|---|
| `7a57893` | Recover the window an off-screen chat page cannot measure |
| `570580e` | Recover the offline window for a page that never resumes |
| `b7535a3` | Recover history on a mid-session IRC reconnect with no `onStop` |
| `ae141be` | Ask again for an hour the network refused to deliver |
| `bb319d4` | Retire the frozen notification channels and delete the ones earlier versions left behind — **per-channel customisations are reset once** |
| `1cad63c` | Stop alerting for spawns whose window has already closed |
| `39a4763` | Keep the account and channel out of Logcat |

Seven, not eight. `5e352df`, a two-second settling delay for alerts from a freshly started
process, is in this history but withdrawn by `99c730a`. The fallback from #31 repairs the
silence it guarded against only when that silence actually happens, and removing the delay
turns every cold alert into a trial: `processUptimeMs` is written beside the outcome on the
`fcm.notification.alert_audio` line.

**Nine commits of diagnostics**, all writing to the journal: `73521ef`, `f16aab1`, `a4c124e`,
`5ca53dc`, `af74bfb`, `5616371`, `b7b43ea`, `377d91c`, `a01f99a`. Two of them, `b7b43ea` and
`377d91c`, concern `NotificationAlertProbeService`, which `8350d2b` (#33) removed together
with its `BIND_NOTIFICATION_LISTENER_SERVICE` declaration before the merge. They remain as
history only: **no notification listener is in 5.5.1.**

**Follow-ups made on the branch before it merged**

| Commit | Change |
|---|---|
| `cc37594` | Move the audio observation off Firebase's dispatch thread, where it held each following alert back for 2.6 s |
| `99c730a` | Withdraw `5e352df` |
| `6f3a4ef` | Keep one export for the journal, the hidden gesture; the Safety & Privacy button is gone |
| `929d2af` | Ignore exported journals in git, as a second defence |
| `3462a32` | One sampler per alert, feeding both the fallback's verdict and the observation row |
| `901ecdc` | Pin that the sampler decides early but never stops early |

`cc37594` repairs a defect that was dated backwards by a discovery, not caused by
carelessness: that Firebase delivers messages through a single-threaded executor was
established only while building #31, by reading the library's sources.

Three commits on the branch are content duplicates of `f62d0bd`, `d342e96` and `70c1d3c`;
git reconciled them without conflict. Two documentation commits, `dc9f608` and `f7ab226`,
wrote earlier versions of this file there.

### The diagnostics journal and its hidden gesture

**The journal ships in 5.5.1.** `HistoryDiagnosticsLog` writes into `filesDir`, and a
release build is not debuggable, so without a way out from inside the application the file
could not be reached on the test device at all. The export is deliberately not a control: a
long press on the version label at the foot of the login screen exports the journal and
opens the system share sheet. Two toasts are the only text a user can meet, and only after
the gesture.

It sits in `src/main` rather than `src/dev` because the investigation runs on a
`stableRelease` build, so a development-only export would not exist where the evidence is.

**Account and channel are in the journal on purpose.** The `ChatFragment` wrapper puts both
on every line it writes, because a private file in a non-debuggable release is narrower
than Logcat and those fields make a report readable. `39a4763` took the same two fields out
of Logcat. The coincidence of names is a decision, not an oversight.

**Every local reset erases it**, since `5b1bd57`, including *Reset local data, keep
accounts*. The deletion runs on the journal's writer, in order with lines already queued.
Lines from a history backfill that started before the reset are dropped rather than written
into the fresh journal. One residue is accepted knowingly: an alert's audio watcher still
running at the reset writes at most two lines after it, `fcm.notification.audio` and
`fcm.notification.alert_audio`, carrying no account and no channel.

**The privacy policy declares it**, since `a1f4d7e`: what is recorded, that it stays on the
device, is never sent automatically, leaves only by a deliberate action of the user, and is
erased by every reset. It does not describe the gesture: a policy declares data practices,
not affordances. The copy the app links to, `https://unouidol.github.io/tmc/privacy.html`,
was updated with it on 2026-09-16, so the published policy does not lag the build. Terms version 2 (`7cf64f8`) puts
the acceptance gate in front of existing users on 5.5.1, with the updated policy behind it.

`DiagnosticsExportGesture` is reachable through a single `attach(View)` with one call site,
so confining it to the development flavour later is three moves, not one:

1. `git mv` the file into `src/dev/java/com/fs/twitchminichat/diagnostics/`;
2. a twin in `src/stable/java/...` declaring the same object with an empty `attach`;
3. move `diagnostics_export_empty` and `diagnostics_export_failed` into
   `src/dev/res/values/` — otherwise `UnusedResources` reports them in the stable flavour
   and, with `warningsAsErrors` in force, brings the build down.

The call site in `LoginFragment` does not change in any of the three.

### Policy pages: two copies, and the resets they describe

Every policy page exists twice: bundled in the APK under `app/src/main/assets/policies/`,
and published at `https://unouidol.github.io/tmc/` from the `unouidol/unouidol.github.io`
repository. `000318a` (#38) makes changing both together a rule in `AGENTS.md`. The rule
comes from a measurement: on 2026-09-15 the published data deletion page differed from the
APK's by 35 lines, a section added in May that never came back into the app, with option
names that no longer matched it. `cf8832d` (#39) corrects it in 5.5.1 by rewriting the page
from the code rather than from either copy. `style.css` still differs by 48 lines; that is
presentation only, and not corrected here.

Rewriting the page from the code found two defects, fixed in 5.5.1 by #40:

- the keep-accounts reset erased the device credential, leaving the phone's server
  registration unreachable by either deletion option (`6055751`);
- "Erase everything on this device" left the built-in browser data behind (`86566d7`).

One limit remains, and the page states it: the full erase still removes the credential, as
every reset did before 5.5.1, so a registration orphaned that way is reached only by an
email request. The first 5.5.2 change ends that limit by a different route - deleting the
push token, so the backend prunes the record itself - and reverses one part of `86566d7`:
the all-or-nothing rule, not the browser clear. See "5.6.0 in progress" below.

Both published pages went out in one publication on 2026-09-16,
`unouidol/unouidol.github.io@bcfbe2a`, before the tag. Fetched afterwards, each is identical
to the copy in the APK apart from the link names, and the privacy page's trailing newline.

### Silent alerts: where the investigation stands

The periods divide at **2026-09-11, after 15:23:25**. That is the last
`Couldn't open fd for content://settings/system/notification_sound` on the test device; in
the capture of 2026-09-14 the count is zero and the default sound is
`content://media/internal/audio/media/133`. Before that moment the device's own default
notification sound was broken, which was the dominant cause of silence and confounds every
observation made before it.

Measured on 2026-09-14 from three journal exports, deduplicated line by line because
rotation makes them overlap: **458** alerts posted, **402** in an audible environment (none
of the four suppressing conditions).

| Period | Alerts | Short or missing sound (< 1200 ms) |
|---|---|---|
| Before the boundary, 09-10 12:32 to 09-11 15:04 | 146 | 21 |
| After the boundary, 09-12 19:35 to 09-14 07:36 | 136 | 6 |

After the boundary the system's alert player never started for 3 of 135 alerts from a warm
process. There was one cold alert, which played normally with an audible span of 1743 ms,
so whether a young process alerts silently cannot be measured from these data in either
direction. Every defect after the boundary happened in a process alive for more than ten
minutes.

These figures supersede the ones in the message of `c4f4ffb` (279 alerts, 14.5% to 3.7%,
3 of 20 against 2 of 114), which cannot be reproduced and whose definition was never
written down.

What 5.5.1 adds to the question: the fallback from #31 plays the channel's sound itself when
no system player appears within 2500 ms, and every alert writes one
`fcm.notification.alert_audio` line with its outcome (`played`, `fallback`, `suppressed`,
`unobserved`), `processUptimeMs` and `sampleCount`. A cold alert now answers the open
question on its own line.

The same figures now replace the unreproducible ones in the code as well: the KDoc of
`NotificationAlertFallbackPolicy` carried the numbers from `c4f4ffb`'s message until the
change below.

#### Decision, 2026-09-18: the fallback does not play on a watch that saw nothing

This replaces an earlier instruction to play even when the watch was blind. Nothing
implementing that instruction had landed. The decision changed on data, measured on log27:
85 armed alerts between 16 and 18 September.

- **The sampler went blind 12 times, 14%.** The fallback played 13 times: once on 40
  readings, a real repair, and twelve times blind. The blind ones were heard as doubled
  alerts.
- **Silence is rare where it can be seen.** Of the 73 alerts observed regularly, 1 was
  really silent, 1.4%. Across 12 blind windows that predicts about 0.17 silent alerts.
- **So playing in the dark bought a sixth of a spawn and cost twelve doubled chimes.**

The mechanism is in the code, isolated rather than supposed. In `sampleAndDecide`, a single
`pause(60)` served after 2.7 seconds ends the `while` after one reading, before any reading
reaches the 2500 ms grace. `decided` stayed false, and the final branch played, treating
"the loop ended undecided" as "no player was born". The same branch also played when a pause
was interrupted.

What changed:

1. **No playback without adequate sampling**, at least `MIN_SAMPLES_FOR_SILENCE` readings.
   That is half the grace divided by the polling interval, derived from the two constants
   rather than written by hand: 2500 / 2 / 60, so 20 today. Below it the line reads
   `outcome=unobserved` with its `sampleCount`, and nothing plays.
2. **The four settings are read again just before playing**, not only before posting.
   Do Not Disturb switched on during the 2.5 seconds is now honoured; the line reads
   `outcome=suppressed checkedAt=before_playback` with the reason.
3. The path with no `AudioManager` used to play without a single reading. It is unreachable
   today, because a missing manager reads the ringer as a sentinel and disarms the fallback,
   but it follows the same rule now and reports `unobserved`.

The 2500 ms grace is untouched. In the field the system player started between 726 and
1039 ms across more than seventy alerts, so the margin stands.

**One gate for every playback** (the follow-up to #42). Three places could play the
fallback: the decision inside the sampling loop, the undecided end of it, and the path with
no `AudioManager`, each with its own rules. The first still played on as few as two
readings: a single pause served between 2.5 and 2.6 seconds late puts the second reading past
the grace. That case has never been seen in the field - the stretched pauses observed fell at
2700, 3700, 4600, 11200 and 25800 ms, none between 2500 and 2600 - but it is the same
conflation, and the sample is small. `PlaybackGate` in `NotificationAlertFallback` is now
the only code that calls the player. It checks the sampling first, then the four settings
through the service's `currentSuppressionReason`, so a fourth playback point cannot appear
without both checks.

## Not in 5.5.1 — `work/irc-read-timeout`

On `origin`, one commit, no pull request. Left out of this release by decision.

| Commit | Change |
|---|---|
| `0d7e9b1` | Bound the IRC socket read, so a half-open connection cannot silently freeze the chat |

Both ordering constraints are now satisfied. It must land after `70c1d3c`, which rewrites
the same ten lines of socket construction; in that order the merge places the read timeout
after the handshake, where it belongs. And it deliberately causes mid-session reconnects,
the case `b7535a3` repairs; `b7535a3` reached `main-v5` with `17918a8`, so a timeout no
longer opens a gap that nothing recovers.

The branch was cut from `502c11e`, before `f62d0bd`, so it has no `CLAUDE.md` and the
repository rules do not load on it. **Rebase it onto `main-v5` before anything else**, then
re-measure the merge rather than relying on the constraint above.

## Not in 5.5.1 — the server's copy of the alert settings can outlive the phone's

**A correction first.** An earlier version of this section said that start-up "runs only
`uploadToken`, which does not carry the mode". That was wrong, and the record is kept rather
than quietly replaced. Read again on 2026-09-25:

- `FcmRegistrationUploader.uploadToken` builds a plan with
  `PcgProfileRegistrationSyncPlanner.buildPlan(selection)` and runs it: `REGISTER_TOKEN`,
  then `RESTORE_ALERT_SELECTION`, which calls `setProfileSpawnAlertModeBlocking` with the
  **local** selection. So start-up does push the mode, and has since `092bb33`, 2026-08-20,
  "fix: restore alert selection after FCM registration".
- The local selection is read by `PcgProfileAlertSelectionStore.read`, combining
  `PcgSpawnAlertModeStore`, `PcgEventSpawnAlertStore` and `PcgMostWantedStore`.

**The defect, as it actually was, and what the third 5.5.2 change does about it.**
`buildPlan` returned an empty list when `selection.requiresFirebaseDelivery` was false, that
is when no category is active: no ordinary mode, no event spawns, no Most Wanted.
`uploadToken` then logged `register_fcm skipped: no active alert category` and returned
before sending anything. `MainActivity`'s start-up check did the same one level up: it
skipped the call entirely for a profile whose selection needs no delivery. So a phone whose
local state said "no alerts" never told the server so at start-up, and a server still holding
an active mode kept sending. **The app could show no alerts while alerts kept arriving**, and
nothing at a later start repaired it.

Both halves are removed by the third change: the planner produces a step for that profile,
and the boot loop no longer skips it. The acknowledged record decides when there is nothing
left to send.

What does *not* produce that state is a reset on its own: the defaults restored after
*Reset local data, keep accounts* are `PcgSpawnAlertMode.DEFAULT`, which is `DEX_AND_TIER_A`,
so a category is active and the next start pushes that default up. The dangerous state is
"locally nothing active" reached some other way - a disable that failed, which nothing
retries.

**Account removal told the server once, and that half is fixed by the second 5.5.2 change.**
`AccountProfileRemovalController` removes the account and its profile-scoped data locally,
calls back, and only then calls `setProfileSpawnAlertMode` with the disabled selection. The
outcome was logged as `backend notification disable completed ok=…` and nothing else: one
request, no retry anywhere. Worse, the backend session was removed immediately afterwards
whatever the outcome, so `BackendAuthHeaderProvider` resolved `Missing` and a retry could not
have authenticated even if something had attempted one. If it failed, the profile stayed in
that device's `profile_ids` on the server for good, because the account was already gone from
the phone and start-up only iterates the accounts still stored.

From the second change the session is kept until the backend acknowledges the disable, the
owed disable joins the same queue as the owed token deletion, and the user is told that alerts
for that account may keep arriving for a while. The other half - a profile still on the phone
with no category active, which start-up never mentions to the server - is the third change,
not this one.

The data deletion page's *"On the server: nothing. No request is sent."* was true for both
reset options that sent nothing. From the first 5.5.2 change it describes only *Reset local
data, keep accounts*: the local-only erase no longer exists, and the single erase that
replaced it always contacts the server. The page is rewritten for that in the fourth pull
request of this work, not the first.

**The work is a review, not a line of code.** At least four stores have a counterpart on the
server — the alert mode, the custom watchlist, the Pokédex snapshot and Most Wanted — across
three endpoints: `/set_spawn_alert_mode`, `/set_custom_watchlist` and `/upload_dex_list`. For
each one it has to be decided whether a local reset keeps the local state, or resets the
server's side with it. Adding a file to the reset's exclusions would answer one case by
accident and leave the rest as they are.

The page stays as it is and describes today's behaviour truthfully. When the behaviour
changes, the page changes with it, and both copies change together: the rule `000318a` (#38)
adds to `AGENTS.md`.

## Deferred — a pass over the rules an agent needs, and whether each is in this repository

Not started, by decision. Some of the method rules that govern work in this repository live outside
it, where an agent working from the clone cannot read them. That was found four times, each when such
a rule, or a fact a rule rested on, was given as if it were written here and the clone was checked
instead: the leaks inventory #80 cited, the battery figures #89's B1 started from, the project
instructions field, and a rule about interrupted mutation runs. Checking caught each, but checking
depends on someone doing it every time. The fix is a
deliberate pass over which rules an agent actually needs, and whether each is written here - not
anyone remembering to include them. The rules are not listed in this entry: finding them is the pass's
work, and a list guessed from one conversation would be the same error again. It waits until the
conversion to a recycling list is complete, 5d included: read from the clone, that has not happened
while `chatContainer` in `app/src/main/res/layout/fragment_chat.xml` is a `LinearLayout` inside a
`ScrollView`, holding a view for each row.

## Deferral closed — the Android Gradle Plugin 9.4 / Gradle 9.6 upgrade, after 5.6.0

**Closed on 2026-11-09: both halves of the condition below are met** (*The deferral of the
toolchain upgrade (#84)*, at the end of this section). The upgrade and the JDK pin are unlocked,
and scheduled after the release that ships the conversion, 5.6.0, not inside it. What follows
keeps the condition as it was written.

Not on any branch, by decision. The upgrade from Android Gradle Plugin (AGP) 9.2.1 and Gradle
9.4.1 waits until the conversion that shows the chat's rows in a recycling list is complete -
the work whose first steps are #79 (`a382c94`) and #80 (`549e2f6`) - and its closing start-up
measurement has been taken and recorded in this file. The start-up measurements of that work
were all taken on AGP 9.2.1 builds - the version `main-v5` has carried since `453d1de` - and an
upgrade before the closing measurement would put its before and after on two toolchains, which
is what this entry exists to prevent. Both halves are read from the clone. The first does not
hold while `chatContainer` in `app/src/main/res/layout/fragment_chat.xml` is a `LinearLayout`
inside a `ScrollView`, holding a view for each row, as it is at `549e2f6`. The second does not
hold while "Closing start-up measurement of the conversion", below, holds only its placeholder.

The Java Development Kit (JDK) is part of the same deferral. Pinning it is itself a toolchain
change and would confound the same measurements, so it waits for the same moment as the AGP
upgrade. Until then each machine builds with the JDK it selects, and a build's label does not
say which: the known limitation that #83 (`0d1288d`) documents beside `gitShaForBuild` in
`app/build.gradle.kts`.

It is not optional forever. The release notes of AGP 9.4.0 (September 2026) state that the new
Variant application programming interface (API) is mandatory for all projects from AGP 10, and
introduce `android.newDsl.optOut` to migrate module by module before then:
https://developer.android.com/build/releases/agp-9-4-0-release-notes. The pressure on this
repository is smaller than that sounds. No build script here uses either Variant API, so AGP
10 would reach it through the plugins it applies (Google services and Crashlytics), if at all.
Android Studio's Upgrade Assistant recommends the upgrade; decline it until the condition above
holds. Since 2026-11-09 it holds, so decline it until 5.6.0 has shipped.

### Closing start-up measurement of the conversion

**Taken on 2026-11-04, 14:03 to 14:23, and recorded here on 2026-11-05.** The full record is in
`docs/manual-plan-5d-recyclerview.md` on `feature/5d-recyclerview-timeline`, at `8f39772`: the
pre-registration (sha256 `0dbec904…`), the instrument's qualification, every launch and its void
checks. The launch data are published in `experiment/startup-5d/closing-measurement-2026-11-04/` on
`experiment/startup-5d-control` (`5d672ca`) and `experiment/startup-5d-treatment` (`53d9233`).

- **Before and after:** the conversion as `main-v5` has it at `ed41de1`, 5a and 5c merged, against
  the same code with 5d, the step that puts the rows in a `RecyclerView`. Each build adds the same
  start-up probe.
  - Before: `dea38cc`, on `experiment/startup-5d-control-measurement`, which is `ed41de1` plus the
    probe. APK sha256 `d005e9014367be922a4230a7a842438e723cf5b65373cab23de8ea0609824402`.
  - After: `a2f12f1`, on `experiment/startup-5d-treatment-measurement`, which is 5d at `fc63adb`
    plus the probe, merged with `ed41de1`. APK sha256
    `ece097acf6a53230af9a000cc9ab6a81bfc942683b35710f06a4a7876dffd00d`.
    - Since `fc63adb`, `feature/5d-recyclerview-timeline` has changed nothing under `app/src/main`, up
      to `8f39772`. What changed is 7 harness files of the dev flavour, under `app/src/dev`, and
      documentation (`git diff --stat fc63adb 8f39772 -- app/`).
- **How each build was made:** dev debug, `:app:assembleDevDebug`, on `nbpromec1` on 2026-11-03, with
  AGP 9.2.1 and Gradle 9.4.1. Both used the same JDK binary, the JetBrains Runtime
  `21.0.10+1-b1163.110`. That both builds ran in one Gradle daemon is inferred: it was the only
  daemon running, and no build log names its daemon. Both builds are debuggable and uncompiled
  (`run-from-apk`).
- **The device:** the OnePlus AC2003 of *Test device*, on Android 12 (API 31), as `getprop` read it
  on 2026-11-05. It ran at 90 Hz on USB power with battery saver off. Ten cold starts were made in one session, alternating and control
  first, with an install before every launch.

| Per launch | Before, `dea38cc` | After, `a2f12f1` |
|---|---|---|
| span of the history rows, ms | 2394.5, 2223.1, 2409.0, 2269.4, 2257.5 | 781.2, 786.3, 749.4, 684.1, 682.9 |
| first stable frame (burst end), ms | 3892.1, 4273.3, 4389.5, 3806.1, 3769.7 | 2037.0, 2370.4, 2155.0, 2126.8, 2127.5 |
| skipped frames | 287, 276, 315, 268, 248 | 91, 95, 87, 100, 87 |

- **The verdicts are `decide.py`'s,** under a rule fixed before the measurement.
  - **Span: HOLDS.** Its 25 ratios, after over before, ran from 0.2835 to 0.3537, against a
    threshold of 0.708.
  - **First stable frame: HOLDS.** Its 25 ratios ran from 0.4641 to 0.6288, against 0.825.
  - **Skipped frames: fell.** That is all the rule claims for them: the prediction gave no number.
- **Both HOLDS are weak.**
  - The thresholds come from 2.4 s and 4.0 s, measured on 2026-10-09. Those figures may have held the
    catalogue parse, which these builds no longer pay; if they did, the thresholds were easier to
    pass than intended.
  - Whether they did is not known.
- **The bound on that confound,** recorded beside it in the plan on 2026-11-05. It changes neither
  verdict.
  - In the confound's own model, a parse cost k inside both 2026-10-09 figures, the span's HOLDS
    stands for every k the model admits, 0 to 1.0 s.
  - The first stable frame's HOLDS stands for every k below 2.114 s. Between 2.114 s and 2.6 s it
    would be INCONCLUSIVE, and at no k would it FAIL.
  - 2.114 s is 598 ms above the longest wait any record of the round holds, 1516.1 ms. Comparing k with
    a wait is an inference.
- **What it supports,** on the span and the first stable frame only, in `decide.py`'s words: "the
  ingestion window fell by X on these builds", and NOT "users see X less on a release build". "The
  control's window reaches compiled code while 5d's does not, so the measured ratio is conservative
  relative to a cold-against-cold comparison." It does not say which phase 5d improves.

**The deferral of the toolchain upgrade (#84), above: CLOSED on 2026-11-09, both halves met.** Both
halves were read from the clone.
- **The measurement half, met on 2026-11-04.**
  - **The rule asks for the measurement to be taken and recorded in this file,** not for any
    outcome. That rule was decided before the measurement.
  - It was taken on 2026-11-04 and recorded above. It is on `main-v5` since #95 (`baef242`).
  - **Its verdicts were weak HOLDS.** They stand under the limits L1 to L4 that 5d's plan records,
    with the confound bounded as above.
  - **That has no bearing on this half:** the deferral required the measurement taken and
    recorded, not a particular result.
- **The conversion half, met by #97's merge, `5238077`, on 2026-11-09.** The entry's own test, read
  in `app/src/main/res/layout/fragment_chat.xml`:
  - at `98f235a`, the commit before it, the file holds a `ScrollView` (line 135) around
    `chatContainer` (line 143), a `LinearLayout`;
  - at `5238077` it holds a `RecyclerView`, `chatList` (lines 140 and 141), and neither of those.
- **So the AGP 9.4 / Gradle 9.6 upgrade and the JDK pin are unlocked.**
  - **When:** they are scheduled after the release that ships the conversion, 5.6.0, not inside it.
    "Unlocked" does not read as "do it now".
  - **Where that rule comes from:** 5d's plan records it, by the owner's reading of #84. The plan
    notes that this sentence is not in #84's description or in the entry.

## 5.7.1 release — published on 2026-12-04

**Published on 2026-12-04,** as *Published* above records. This section keeps what was written
before, and *Publication, in order* at its end says what was done. Until then its heading read
"merged as `37744e4`, dev round passed; not built, not installed, not published".


**Prepared on 2026-12-04,** from `main-v5` at `a0bbba4` (#161), and merged the same day as
`37744e4` (#163). The branch held:
- `versionCode` 12 and `versionName` `5.7.1`;
- the draft release notes, `docs/release-notes-5.7.1.md`, with the checksums as placeholders and
  the "What's new" block between `<!-- tmc:whats-new -->` and `<!-- /tmc:whats-new -->`;
- the dev device round, `docs/manual-plan-5.7.1.md`.

**What it carries:** everything in `git log --first-parent v5.7.0..main-v5`, read with that command.
The reading of 2026-12-04 is under *Waiting for release*.

**Its server side,** tmc-backend #15 (`935f267`), is deployed: Federico's account, 2026-12-04.

**The in-app update notice** takes no text of its own for a version: it names the version from
the latest release's tag (`welcome_update_notice`), so it needs no change.

**What it waits on, in order,** by `AGENTS.md`'s release procedure:
1. **The release pull request merges,** after continuous integration on its exact head. Done:
   #163 merged as `37744e4`.
2. **The dev device round,** `docs/manual-plan-5.7.1.md`, on a dev debug build of that merge.
   Done on 2026-12-04: every item passed, and the results are in that file. Federico ruled that its
   two findings are known issues for a later release, not changes to 5.7.1:
   - a wrong filter pressed more than 3 s after the change times out instead of naming the filter;
   - the accounts page has no room for the account list in landscape. This one is in the release
     notes.
3. **Federico checks the server side on stream:** that the categories uploaded in the round are
   still stored after item 7's `upload_dex_list`, sent at 11:19:09.221 phone time. Nothing below
   starts before he does.
4. **R is built from `main-v5` at that merge,** on `nbpromec1`, with a clean tree, verified, and
   installed over the published 5.7.0 on the test phone (steps 4 to 6). Not part of the round
   above.
5. **Publication,** each step after Federico's yes: the web copy of the privacy page first, as
   *Waiting for release* says, then the tag, the release, and the website's fallback.

### Publication, in order — 5.7.1

**Done on 2026-12-04,** with Federico's yes before each step that needed one:
1. **Federico checked the server side on stream** (his account, not read here): tmc-backend #15
   live, the Starters and Legendaries uploads stored, the categories kept after a Spawnable
   upload, no errors.
2. **R was built from `main-v5` at `f113c9b`** (#164's squash merge, after the round's record) and
   verified, as *Published* says. Kept on `nbpromec1` in `TMC-5.7.1-round\R`, beside the clone,
   with its `SHA256SUMS.txt`.
3. **R's arm64 APK was installed over the published 5.7.0** on the test phone, and Federico
   confirmed the four points of the release request on it.
4. **The web copy of the privacy page,** after Federico's "publish".
   - **Derived:** `tmc/privacy.html` and `tmc/data-deletion.html`, regenerated from the bundled
     copies at `f113c9b` (4 and 3 `href` substitutions), were byte for byte the files on
     `prepare/policies-5.7.1` at `513093a`: blobs `8a8ae76` and `233c5ab`. The deletion page's blob
     was already on that repository's `main`.
   - **Published:** `main` of `unouidol/unouidol.github.io` was fast-forwarded from `d2fee71` to
     `513093a` at 12:55:45 UTC, without a merge or a force. The branch was kept.
   - **Checked live:** Pages built `513093a` at 12:56:15 UTC. The two live pages, fetched at
     12:56:26 UTC with a cache-busting query string, were byte for byte the derived files:
     "Last updated: 2026-12-03" and "Last updated: 2026-11-26".
   - **Checked against the APK:** the copies inside R's arm64 APK are the blobs at `f113c9b` with
     CRLF line endings, from which the live pages are derived.
5. **The tag:** `main-v5` was at `f113c9b`, the commit the APKs embed (`AGENTS.md`, step 7), read
   again immediately before. `v5.7.1` is annotated, tag object `718f7f7`, with the message
   `Twitch Mini Chat 5.7.1`. `git ls-remote` shows `v5.7.1^{}` at `f113c9b`.
6. **The release,** `Twitch Mini Chat 5.7.1`, marked latest, as *Published* records.
7. **The website's fallback,** after Federico's yes: `unouidol/tmc-site#10`, live, as
   *Open after publication — 5.7.1* records.
8. **This record,** in a documentation pull request of its own.

## 5.7.0 release — published on 2026-11-30

**Published on 2026-11-30,** as *Published* above records. This section keeps what was written
before, and *Publication, in order* at its end says what was done. Until then its heading read
"merged on `main-v5`, device rounds passed; not built, not installed, not published".

**Where it stood, read on 2026-11-30 at `main-v5` `6188e4c`:**
- **The release pull request merged:** #154 as `c8ac1d0`, with `versionCode` 11 and `versionName`
  `5.7.0`.
- **The dev device round ran on D,** the dev debug build of `c8ac1d0`. Its results are in
  `docs/manual-plan-5.7.0.md`, *Results*. Check 1 is partial: the gate is to be confirmed on the
  release build over stable 5.6.1.
- **#155 merged after it, as `6188e4c`:** alert registrations carry the app version
  (`app_version_name`, `app_version_code`), and the privacy policy says so. A reduced round on E,
  the dev debug build of `6188e4c`, passed (same file, *Results*).
- **Its server side, tmc-backend #10, is merged and deployed on stream 2026-11-30 15:16,
  `f282a8a`.** The merge was read with `gh`. The deployment is Federico's account: stream cannot
  be reached from `nbpromec1`. Until it was deployed, the server ignored the two keys.
- **Not yet done:** R, its checks and its install over the published 5.6.1 (steps 4 to 6), then
  publication.

Until 2026-11-30 this heading read "prepared on `release/5.7.0`; not built, not installed, not
published". The preparation below is kept as it was written.

**Prepared on 2026-11-30,** from `main-v5` at `834473b` (#152). The branch holds:
- `versionCode` 11 and `versionName` `5.7.0`;
- the draft release notes, `docs/release-notes-5.7.0.md`, with the checksums as placeholders;
- the dev device round, `docs/manual-plan-5.7.0.md`.

**What it carries:** everything in `git log --first-parent v5.6.1..main-v5`, read with that command.

**The in-app update notice** takes no text of its own for a version: it names the version from
the latest release's tag (`welcome_update_notice`), so it needs no change.

**What it waits on, in order,** by `AGENTS.md`'s release procedure:
1. **This pull request merges,** after continuous integration on its exact head.
2. **The dev device round,** `docs/manual-plan-5.7.0.md`, on a dev debug build of that merge.
3. **R is built from `main-v5` at that merge,** on `nbpromec1`, with a clean tree, verified, and
   installed over the published 5.6.1 on the test phone (steps 4 to 6). Not part of the round
   above.
4. **Publication,** each step after Federico's yes: the web copy of the two policy pages first, as
   *Waiting for release* says, then the tag, the release, and the website's fallback.

### Publication, in order — 5.7.0

**Done on 2026-11-30,** with Federico's yes before each step that needed one:
1. **#156 merged** as `059a8d3`, squashed and pinned to its head `a30c55d`, after continuous
   integration passed on that head. Its tree equals the head's. The branch was kept. It made the
   release notes' preamble and this file's 5.7.0 section true at `6188e4c`.
2. **R was built from `main-v5` at `059a8d3`** and verified, as *Published* says. Kept on
   `nbpromec1` in `TMC-5.7.0-round`, beside the clone, with its `SHA256SUMS.txt`.
3. **R's arm64 APK was installed over the published 5.6.1** on the test phone, and Federico
   confirmed check 1 of `docs/manual-plan-5.7.0.md` on it.
4. **The web copy of the two policy pages,** after Federico's "publish".
   - **Derived:** `tmc/privacy.html` and `tmc/data-deletion.html`, regenerated from the bundled
     copies at `059a8d3` (4 and 3 `href` substitutions), were byte for byte the files on
     `prepare/policies-5.7.0` at `d2fee71`: blobs `22a1d72` and `233c5ab`.
   - **Published:** `main` of `unouidol/unouidol.github.io` was fast-forwarded from `f3a6793` to
     `d2fee71` at 15:18:50 UTC, without a merge or a force. The branch was kept.
   - **Checked live:** Pages built `d2fee71` at 15:19:28 UTC. The two live pages, fetched at
     15:19:35 UTC with a cache-busting query string, were byte for byte the derived files:
     "Last updated: 2026-11-30" and "Last updated: 2026-11-26".
   - **Checked against the APK:** the copies inside R's arm64 APK are the blobs at `059a8d3` with
     CRLF line endings, from which the live pages are derived.
5. **The tag:** `main-v5` was at `059a8d3`, the commit the APKs embed (`AGENTS.md`, step 7).
   `v5.7.0` is annotated, tag object `25797f1`, with the message `Twitch Mini Chat 5.7.0`.
   `git ls-remote` shows `v5.7.0^{}` at `059a8d3`.
6. **The release,** `Twitch Mini Chat 5.7.0`, marked latest, as *Published* records. The title
   follows `AGENTS.md`, by Federico's ruling of 2026-11-30: the release request had said "5.7.0".
7. **The website's fallback,** after Federico's yes: `unouidol/tmc-site#9`, live, as
   *Open after publication — 5.7.0* records.
8. **This record,** in a documentation pull request of its own.

## 5.6.1 release — published on 2026-11-20

The heading above was lost on 2026-11-30, when #154 (`c8ac1d0`) wrote the 5.7.0 heading in its
place, so that the 5.6.1 record below sat under the 5.7.0 heading. Restored by this
record, with the text below unchanged.

**Published on 2026-11-20,** as *Published* above records. This section keeps the preparation
as it was written, and *Publication, in order* below says what was done. Until then its heading
read "prepared on `release/5.6.1`; not built, not installed, not published".

**Prepared on 2026-11-20,** from `main-v5` at `f07fd27` (#131). The branch holds:
- `versionCode` 10 and `versionName` `5.6.1`;
- the draft release notes, `docs/release-notes-5.6.1.md`, with the checksums as placeholders;
- the device round, `docs/manual-plan-5.6.1.md`.

**What it carries:** everything in `git log --first-parent v5.6.0..main-v5`, read with that command.
It carries #123 (F1), #127 (F2), #129, #130 and #131. F3 (#117) was then planned for 5.6.2 and is
not in it.
- **Corrected on 2026-11-27:** there was no 5.6.2. F3 merged on `main-v5` after `v5.6.1`, in three
  pull requests, so it waits for 5.7.0 with the rest of `git log --first-parent v5.6.1..main-v5`.
  Read from that log: #145 `bdf09bc`, #147 `363f1b1` and #149 `8639445`.

**What it waits on, in order,** by `AGENTS.md`'s release procedure and the 5.6.0 rulings, which
still hold:
1. **This pull request merges,** after continuous integration on its exact head.
2. **R and D are built from `main-v5` at that merge,** on `nbpromec1`, with a clean tree, and verified
   before anything is installed.
3. **The device round,** `docs/manual-plan-5.6.1.md`. Its item 2, the stable flavour's chat, is
   BLOCKING.
4. **Publication.** The web copy of the data deletion page comes first, as *Waiting for release*
   says, then the tag, the release and the website's fallback, each after Federico's yes.

**The follow-up from 5.6.0's item 9.2 stays open.** It is to observe the update notice on
Federico's phone when the first release after 5.6.0 is published. In this round it is NOT DONE:
the phone's stable app is updated to 5.6.1 before publication, so it never runs 5.6.0 while 5.6.1
is the latest release.

### Publication, in order

**Done on 2026-11-20,** with Federico's yes before each public step:
1. **The merge:** #132 merged as `a11a3a0`, squashed and pinned to its head `3694831`, after
   continuous integration passed on that head. The branch was kept.
2. **The build and its checks:**
   - R and D were built from `main-v5` at `a11a3a0`, with a clean tree before and after.
   - Each one's dex carries `a11a3a0` with no `+`.
   - They were verified before anything was installed, as *Published* says.
3. **The device round:** items 1 to 5 PASS, item 2 (BLOCKING) included. Item 6 is NOT DONE, as the
   plan says. See `docs/manual-plan-5.6.1.md`, *Results*.
4. **The web copy of the data deletion page,** after Federico's yes (a).
   - **Derived:** `tmc/data-deletion.html` was regenerated from the bundled copy at `a11a3a0`, blob
     `aa16fae`. That is the three link substitutions, LF line endings and one trailing newline. It
     was byte for byte the file on `prepare/policies-5.6.1` at `f3a6793`: 8583 bytes, sha256
     `5ddeb1fcc1f8e6869736e87db056cd8569aa97e95604180d9d3c23489b671342`.
   - **Published:** `main` of `unouidol/unouidol.github.io` was fast-forwarded from `20e40a6` to
     `f3a6793` at 08:23:11 UTC, without a merge or a force. The branch was kept.
   - **Checked live:** Pages built `f3a6793` at 08:23:47 UTC. The live page, fetched at
     08:23:59 UTC with a cache-busting query string, was byte for byte the derived file.
   - **Checked against the APK:** the copy inside R's arm64 APK is blob `aa16fae` with CRLF line
     endings. The build took it from a working copy checked out with `core.autocrlf` true. Derived
     the same way, it gives the live page byte for byte.
   - `CURRENT_TERMS_VERSION` stays at 3: by the criterion of 2026-09-26 this is a correction, not a
     material change.
5. **The tag,** after Federico's yes (b): `main-v5` was at `a11a3a0`, the commit the APKs embed
   (`AGENTS.md`, step 7). `v5.6.1` is annotated, tag object `fdcdee6`, with the message
   `Twitch Mini Chat 5.6.1`. `git ls-remote` shows `v5.6.1^{}` at `a11a3a0`.
6. **The release,** after Federico's yes (c), as *Published* records. Federico approved the
   body on 2026-11-20. It was read from `docs/5.6.1-publication` at `51b51af`.
7. **The website's fallback,** after Federico's yes (d): `unouidol/tmc-site#5`, live, as
   *Open after publication — 5.6.1* records.
8. **This record,** in a documentation pull request of its own.
9. **Not done, by Federico's instruction:** the announcement, the user guide, F3.

## 5.6.0 release — published on 2026-11-14

**Published on 2026-11-14,** as *Published* above records. This section keeps the preparation
as it was written, and *Publication, in order* below says what was done. Until then its heading
read "prepared on `release/5.6.0`; not built, not installed, not published".

**Prepared on 2026-11-13.** The branch `release/5.6.0` holds:
- `versionCode` 9 and `versionName` `5.6.0`;
- the draft release notes, `docs/release-notes-5.6.0.md`;
- the device round, `docs/manual-plan-5.6.0.md`;
- `AGENTS.md`'s release procedure and fallback sentence, corrected by Federico's rulings below.

By the first ruling, its pull request merges before anything is built. *Published* above still
describes 5.5.1, and stays that way until 5.6.0 is published.

**Where a version number lives:**
- **`app/build.gradle.kts`, `defaultConfig`: `versionCode` and `versionName`.** This is the only live
  source.
  - The dev flavour appends `-dev` (`versionNameSuffix`).
  - Everything the app shows reads `BuildConfig.VERSION_NAME` and `BuildConfig.VERSION_CODE`: the
    login label, the journal export's header, the welcome page, Bug report, and the update notice's
    comparison.
- **The tag `v5.6.0` and the release title, `Twitch Mini Chat 5.6.0`,** both at publication.
- **`unouidol/tmc-site`, `index.html`: the three `data-tmc-version` elements, lines 65, 187 and
  229.**
  - On its `main` (`0fa3ec0`, read on 2026-11-13) they read 5.5.0.
  - Its #1 (`878d841`) raises them to 5.5.1.
  - They go to 5.6.0 at publication, by the second ruling below.
- **The user guide, `downloads/TMC-Visual-Guide.pdf` in tmc-site.** Whether it names a version was
  not read. It is being replaced before the release is announced (*5.6.0 in progress*, below).
- **Not live, and left as they are:**
  - "5.5.1" in comments: `BuildIdentity.kt`, `ChatFragment.kt` and `LatestReleaseResponse.kt`;
  - test inputs, in the welcome page's tests and `TermsVersionTest`;
  - the history the deletion page tells, in `data_deletion.html`.
  They describe the past, or are fixtures, and none reads the build's version.

**Federico's rulings of 2026-11-13, on the six questions this preparation raised:**
1. **Merge first, then build from `main-v5`,** as 5.5.1 was built, so that the APK's embedded commit
   is on the primary branch. `AGENTS.md`'s release procedure is corrected to that order, with the
   reason beside it.
   - The repository squash-merges, so a branch's head and its squash commit have the same tree and
     different identifiers.
   - A build of the branch's head would name, in `Version 5.6.0 (build 9, <commit>)`, a commit that
     `git log main-v5` does not reach.
   - 5.5.1's APKs report `007ee55`, #44's squash commit on `main-v5` and the commit its tag points
     at.
2. **The website's fallback version is raised at publication, not with `versionName`,** because a
   merge on that site is live at once. `AGENTS.md`'s sentence is reconciled with this, with the
   reason.
   - **The ruling stands; its reason was not right** (2026-11-14). A merge on tmc-site did not go
     live: see *Open after publication* above, and `AGENTS.md`.
   - **Since 2026-11-16 its reason holds.** The site is a Cloudflare Pages project connected to
     tmc-site, and #4's merge was live within 24 seconds: see *Open after publication* above.
3. **The known issue about messages missing after a reconnect stays in the release notes.**
4. **The two checks that need a second device are NOT DONE in this round.** There is no second
   phone, and an emulator is not feasible. Each is recorded as "NOT DONE — no second device
   available; covered by unit tests only; risk accepted by the owner". The checks are:
   - a fresh install's first launch;
   - the update notice against a real newer release.

   The tests are named in `docs/manual-plan-5.6.0.md`, part 9. **The release is not blocked by
   them.** Follow-up: observe the update notice on Federico's phone when the first release after
   5.6.0 is published.
5. **The 5.5.2 erases run on the dev debug build, never on the stable app.**
6. **No speed figures in the release notes.**

**What the release waits on, in order:**
1. **#112** (the Pokémon Community Game statement, and §2's) merges. This branch is then brought up
   to date with `main-v5` by a merge, never by a rewrite.
2. **This pull request merges,** after continuous integration on its exact head: `AGENTS.md`
   release step 3.
3. **The signed build from `main-v5`,** on a machine with the configuration below: release steps 4
   and 5.
4. **The device round, `docs/manual-plan-5.6.0.md`,** on the machine that holds the phone: release
   step 6. Its part 3, the stable flavour's chat, is BLOCKING.
5. **Publication,** in the order below.

### What only a particular machine has

Neither of these is in git, and both are deliberately untracked:
- the release signing configuration, in `local.properties`;
- the per-flavour `google-services.json`.

- **`nbpromec1`, read on 2026-11-13, with no value printed:**
  - `local.properties` holds a non-empty value for each of `RELEASE_STORE_FILE`,
    `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD`, which
    `app/build.gradle.kts` requires before it signs a release.
  - The keystore file that `RELEASE_STORE_FILE` names exists.
  - `app/src/stable/google-services.json` and `app/src/dev/google-services.json` exist, and each
    names both packages.
  - **Not checked:** whether that keystore holds the key whose certificate is `aca1170e…`. That
    needs the password. Release step 5's `apksigner` check settles it on the built APK.
- **`DESKTOP-BCT68L9`: not read.** It built the phone's latest dev builds (*Test device*).
- **Not recorded anywhere:** which machine signed 5.5.1.
- **The round runs on `nbpromec1`,** with the phone connected there, by Federico's instruction of
  2026-11-13.

  The checksums recorded at release step 5 are the ones published.

### Publication, in order

**Done on 2026-11-14,** with Federico's yes before each public step:
- **Step 1:** done. `origin/main-v5` was at `5ae4bf2`, and the diff from it was empty.
- **Step 2:** done. `main` of `unouidol.github.io` was moved from `bcfbe2a` to `20e40a6` without a
  merge. Pages built `20e40a6`, and the six live pages are identical to the published files.
- **Step 3:** done. `v5.6.0` is at `5ae4bf2`.
- **Step 4:** done. The `SHA256SUMS.txt` published this time has LF line endings.
- **Step 5:** merged on 2026-11-14 and not live that day. Live on 2026-11-16, once the site
  deployed from the repository. See *Open after publication*. Until 2026-11-16 this line read
  "merged, not live".
- **Step 6:** merged on 2026-11-14 as `unouidol/tmc-site#3` (`679579a`), and live when read on
  2026-11-16 and 2026-11-17. See *Open after publication*. Recorded on 2026-11-17.
- **Step 7:** this record.
- **Steps 8 and 9:** not done, by instruction. Until 2026-11-17 this line read "Steps 6, 8 and 9".

This heading read "none of it done" until then. The list below is kept as it was written.

1. **Confirm that `main-v5` holds the code the artifacts were built from** (`AGENTS.md`, step 7).
   Under release step 4 it is the commit the build was made from, which the APK's label names.
2. **Publish the policy pages on `unouidol/unouidol.github.io`,** immediately before the tag, as
   *Two web copies are written and must not be published yet* says.
   - **The pages:** `tmc/privacy.html`, `tmc/credits.html` and `tmc/data-deletion.html`,
     regenerated from the bundled copies of the built commit, and `tmc/style.css` with them.
   - **Compare them with `prepare/policies-5.6.0`.** On 2026-11-13 its head is `20e40a6`, which
     carries #112's statements.
   - **Then fetch each page back** and compare it with the copy in the APK.
   - **This comes before the tag, although the release request lists the pages after it.**
     `AGENTS.md` puts the web copy before the release that bundles it, never after.
3. **Tag `v5.6.0`, annotated,** on the commit from step 1. Push it, and confirm it with
   `git ls-remote --tags origin`.
4. **The GitHub release, `Twitch Mini Chat 5.6.0`,** on that tag.
   - **Body:** `docs/release-notes-5.6.0.md`, between its markers, with the checksums filled in.
   - **Assets:**
     - the two verified APKs, renamed to `TwitchMiniChat-Android-arm64-v8a.apk` and
       `TwitchMiniChat-Android-armeabi-v7a.apk`;
     - `SHA256SUMS.txt`, with LF line endings. **The published 5.5.1 file has CRLF**: 210 bytes,
       2 lines, 2 carriage returns, downloaded on 2026-11-13. So a `sha256sum -c` on Linux fails on
       it.
   - **Then check it:** download both `releases/latest/download/…` URLs and hash them against the
     recorded values and `SHA256SUMS.txt`.
5. **The website's fallback.** tmc-site #1 (5.5.0 to 5.5.1) is Federico's to merge. Then the three
   elements go to 5.6.0.
6. **Replace the user guide on tmc-site** with the corrected one before the release is announced.
7. **Record the publication here,** in *Published* and in *Test device*. This needs a commit of its
   own after the fact.
8. **Announce.**
9. **Afterwards, `unouidol/ircminichat` #1,** which Federico merges once the release is out.

## 5.6.0 in progress — deletion does what it says, planned as 5.5.2

**5.5.2 will never be tagged or published.** It is formally closed and fully tested, and it
was deliberately shelved. The decision was: the chat work is urgent, the previous release was
only a week earlier, and shipping another update for this alone was not worth it. The next
release is **5.6.0**, which carries everything 5.5.2 set out to do plus the chat work. The
5.5.2 version number retires unused.

So "5.5.2" elsewhere in this file - "the first 5.5.2 change", "the 5.5.2 device round" - names
this work as it was planned. It reaches users as 5.6.0.

**BLOCKING before the 5.6.0 release: the stable flavour's chat checks, on the release-signed
build.** Recorded on 2026-11-09, by the owner's ruling, from 5d's device round (#97,
`docs/manual-plan-5d-recyclerview.md`, *Recorded results*, the owner's six records). That round
ran the dev flavour only. The phone's stable app is 5.5.1, from before 5d, so the 5.6.0 device
round - where a release-signed stable build is installed over the published one, the release
procedure's steps 5 and 6 - is the first and only time the stable flavour executes 5d before
users do. Its chat checks are the gate, not a formality: launch, sign in, a page on a busy
channel, scroll and follow, an animated emote (5d's plan, section M, *The hands-on pass*, case
2). The release waits on them. A 5.6.0 plan written as a file of its own carries this over.

**Nothing from 5d's hands-on pass of 2026-11-09 is still queued to the 5.6.0 device round as a check
of its own**, by the owner's rulings (5d's plan, section M, cases 6 and 8;
`docs/manual-plan-5.5.2.md`, *Which build this round applies to*):
- **The row taller than the list (U2/U3): SUBSUMED** (2026-11-10) by the defect that the chat list
  has no minimum height (5d's plan, *Backlog*).
  - The device step measured lists of 200 px and 66 px in portrait, so an ordinary two-line message
    is taller than the list there.
  - In landscape the same defect leaves no chat at all.
  - The harness row is cancelled.
- **Case 8, TalkBack: CLOSED BY READING, not forgotten; its retry is cancelled** (the owner's
  ruling, 2026-11-09). The read in 5d's plan closes that if the list is activated the dismissal
  runs, through the list's click listener, RecyclerView's and androidx's accessibility delegates
  and `View`'s `ACTION_CLICK`. It does not close whether TalkBack can place its focus on the empty
  area at all. That leaves no question a user faces, and this is REASONING, not proof: a screen
  reader moves between elements and empty space is not one, so a screen-reader user would dismiss
  with Back.

**Also before the 5.6.0 release, recorded on 2026-11-13 by Federico's rulings:**
- **The user guide is out of date, and must be corrected before the release is announced.
  CLOSED on 2026-11-17.** Until then this item read "OPEN".
  - The published guide, `downloads/TMC-Visual-Guide.pdf` in `unouidol/tmc-site`, names a
    "Video On / Off" control and an in-app mute, which #108 removed.
  - It does not list "About TMC" or "Bug report", which #110 added.
  - Its source is in no repository. Federico corrects it with the owner once he recovers it.
  - **Closed by `unouidol/tmc-site#3`** (`679579a`, 2026-11-14), which replaced the guide. Its
    text was read for the defects above on 2026-11-17, and none of them is there: see
    *Open after publication — 5.6.0*.
- **The Discord invite is permanent. CLOSED.** Federico confirmed it on 2026-11-13. The risk that
  the invite compiled into the app expires (`docs/proposal-welcome-page.md`, *The risk in a
  compiled invite*) does not apply.
- **Two pull requests in other repositories. Federico merges them himself:**
  - **`unouidol/tmc-site` #1, at `878d841`,** raises the website's fallback version from 5.5.0 to
    5.5.1, the latest release. At publication the value goes to 5.6.0, as `AGENTS.md` asks.
  - **`unouidol/ircminichat` #1, at `f4206e4`,** removes the player page's two unused mute
    helpers. **It waits until after the 5.6.0 release.** That page is served live, and nothing
    should change under the app while the release is being verified.

**This table is a list of objectives. It records no state.** It answers *what did 5.5.2 set out
to do*, which is now part of what 5.6.0 sets out to do; the chat work is not in it. What has
landed is a different question, and git already answers it:

```
git log --first-parent v5.5.1..main-v5
```

One objective per pull request, and the log cannot disagree with itself.

| # | Objective |
|---|---|
| 1 | One erase instead of two, and it finishes on its own |
| 2 | A profile-alert disable that survives a failed request |
| 3 | Tell the server when no alert category is active |
| 4 | Rewrite the data deletion page, both copies, and one sentence of the privacy policy |
| 5 | The device round written into the repository |
| 6 | What the round taught, folded back into the plan |
| 7 | The owed-disable log must not report a cancellation with nothing to cancel |
| 8 | The erase must tell "never registered" apart from "the network refused" |
| 9 | Re-anchor the round to `50c3069`, name the two new checks, address CI by SHA |

A condition git cannot answer - whether something was published outside this repository, what
the test device is running - is not state of a change and does not belong in a row either. It
has its own section below, where the reasoning can sit beside it.

**Why the state column is gone, kept as the evidence for it.** Rows 3 and 4 said "pull request
open" after both had merged. Rows 6, 7 and 8 did the same one round later. Row 9 recorded its
own merge, which took a pull request of its own to write down - bookkeeping that produced work
which then also needed recording. Each staleness was corrected by the next pull request to
touch the table, which is not a process, only a coincidence repeated six times.

The earlier fix was "update the row in the merge that moves it". It cannot be followed. A
squash merge's commit identifier does not exist until the merge has happened, and a squash
merge cannot edit its own tree, so a row naming a merge commit always costs a second commit
after the fact. Removing the column removes the cost and the loop together: there is nothing
left in a row that can go out of date, because a row now says only what the change was for.

**What the first one changes.** *Reset local data* offered three actions; the local-only
*Erase everything on this device* is gone, and the action that removes this device from the
server absorbed it. The erase now wipes the phone whether or not the server was reached,
because erasing one's own data must not depend on a reachable server, and it deletes the
Firebase Cloud Messaging token so that carrying on is safe: a phone with no token receives
nothing, and the backend drops the registration the next time it tries to send to it
(`fcm_sender.remove_registered_device_by_token`, on `UnregisteredError`). That is not a
deletion at the moment the user taps — if no spawn ever matches those profiles again, the
record sits there with a dead token and no way to reach the phone. No backend change is
involved anywhere in this work.

**Why a queue, and why it is not the automation the product rules forbid.** A token
deletion needs the network, so it can fail. `androidx.work` (new dependency, 2.12.0) carries
one owed-operations queue: unique work, a connected-network constraint, exponential backoff
from 30 s, and a start-up attempt as well — the worker is the normal path, and the start-up
attempt is the backstop because on the test device family background work is deferred or
killed by the vendor's battery management, the same mechanism that blinds the alert sampler.
The product rule protects gameplay and alerts from acting without the user; finishing a
server operation the user has already asked for, and that only stops something, is the
opposite case. The reasoning is in `OwedServerOperationWorker`, not only here.

**What deliberately does not survive the wipe.** `/delete_device_data` needs both a backend
session and the device credential, and the wipe erases both, so the device removal itself
can never be retried afterwards. Keeping those across the wipe was considered and refused:
it would leave a usable session on a phone the user has been told is erased. Only the token
deletion is owed, because it needs neither. `OwedServerOperationStore` records that.

**One decision from #40 is reversed, deliberately.** `86566d7` made a failed browser clear
abort the erase and erase nothing. That was right for *Erase everything on this device*,
which touched nothing outside the phone: aborting left it as it was. The merged action has
already deregistered the device and deleted the token by the time the browser is cleared, so
aborting would leave a phone removed from the server with its data still on it - the worse
half-state. A browser clear also fails locally, not for want of a network, so refusing the
erase over it denies the user the thing they came for. The failure is reported in the same
message and the erase completes. The browser is still cleared, and still before the wipe;
only the all-or-nothing rule is gone. The reasoning is in `SafetyPrivacyFragment`, not only
in the pull request.

**Two consequences that outlive the first pull request:**

- its manual case E1, from #40, changes meaning. It used to check that a failed browser
  clear erased nothing; it now checks that the erase completes and that the message says the
  browser data could not be cleared.
- **the fourth pull request must say this on the data deletion page**: the erase completes
  even when the browser data cannot be cleared, and the page must not imply that the two are
  one atomic step.
- the same pull request should add one sentence, if it fits without making the page heavier:
  until the deactivation is confirmed, the phone keeps that account's session so it can
  complete it.

### Two web copies are written and must not be published yet

The fourth pull request rewrites **two** pages in both of their copies - the data deletion page
and, in one sentence, the privacy policy - with the same wording and the same
"Last updated: 2026-09-26" on both. The bundled copies,
`app/src/main/assets/policies/data_deletion.html` and `privacy.html`, merge with it. The
published copies do **not** go out then, and this is not an oversight: `AGENTS.md` requires the
web copy to precede the release that bundles the new text, and publishing at merge time would
put public pages describing 5.5.2 behaviour in front of users who are all on 5.5.1 and have the
old behaviour. The two disclosures would contradict each other in the opposite direction from
the usual mistake.

**The two pages now carry different dates, deliberately.** `data_deletion.html` is
`2026-09-28`, `privacy.html` is still `2026-09-26`. `AGENTS.md` does prescribe a rule about that
date, but it governs the **two copies of one page** - "Change both in the same step, with the same
wording and the same 'Last updated' date" - not two different pages. Nothing anywhere requires the
deletion page and the privacy policy to agree with each other, and the earlier note in this file
recording them both as `2026-09-26` was a record of what happened, not a rule. So the eighth
change moved only the page it edited. Both copies of `data_deletion.html` carry `2026-09-28`, and
both copies of `privacy.html` carry `2026-09-26`, which is what the rule actually asks.

**Changed on 2026-11-12 and 2026-11-13: three pages now, and the privacy policy moves to
`2026-11-13`.** The pull request that names GitHub and Cloudflare (#111), which follows the welcome
page's (#110), changes three bundled pages. **Publishing all three is now one step**, replacing
the two-page publication described below:

- **`privacy.html`, now `2026-11-13`.**
  - §3 gains a purpose: showing a stream when the user chooses to, and saying when a newer version
    exists.
  - §4 names GitHub, for two requests, with what each shows and what it does not. See *GitHub
    named, and the acceptance gate raised to 3* below.
  - §4 names Cloudflare, which carries every request between the app and the TwitchMiniChat
    server. See *Cloudflare named, without a line on the gate* below.
  - §4 says what happens when the user opens the Pokémon Community Game extension. See *The
    Pokémon Community Game extension, said, without a line on the gate* below.
  - §2 names the alert settings and Most Wanted watchlists the app uploads, and the phone's model,
    which each registration carries. See *Section 2: what the app uploads, said, without a line on
    the gate* below.
- **`credits.html`** names GitHub and Cloudflare among the third-party services. Its Firebase line
  now also names crash reporting, which 5.5.1 had added without saying so there. The page carries
  no date.
- **`data_deletion.html`** is unchanged, at `2026-09-28`. It describes what the four options
  remove from the phone and from the TwitchMiniChat server. Neither GitHub nor Cloudflare stores
  anything on the app's behalf, so there is nothing for it to say. What Cloudflare keeps of the
  traffic it carries falls under its own policy, which §4 of the privacy policy now names.

**The published copies are prepared, not published.** The derived `tmc/privacy.html`,
`tmc/credits.html` and `tmc/data-deletion.html` are on the branch `prepare/policies-5.6.0` of
`unouidol/unouidol.github.io`.

- **Pushed on 2026-11-13,** by Federico's ruling, so the copies survive the session that wrote
  them. Its head is `20e40a6`, four commits on that repository's `main` at `bcfbe2a`.
  - The third carries the Pokémon Community Game statement.
  - The fourth carries §2's new statements.
  - Both were pushed on the same day.
- **No pull request, no merge.** That repository's `main` is served live by GitHub Pages, so a
  merge there is the publication, and publishing is a release step.
- **Compared on 2026-11-13:** all six policy pages on the branch agree with their bundled copies
  at #111's head, apart from the links and the trailing newline described below.

At publication, regenerate the pages from the bundled copies anyway and compare them with the
branch: the bundled copies are the source, and the branch is only their last derivation.

**Publishing them is one step of the 5.6.0 release, immediately before the tag** - between
step 7 (confirming `main-v5` holds the code the artifacts were built from) and step 8
(publishing the release) of the procedure in `AGENTS.md`. **All the changed pages in the same
publication**, never two publications before one tag: that is how one of them gets forgotten,
and a privacy policy that still describes the old retention while the deletion page describes the new
behaviour is the exact contradiction the two-copies rule exists to prevent.

The published copies are not stored a second time in this repository, because a stored snapshot
is free to drift from the copy that ships. Each is **derived** from its bundled copy, and by
nothing else - verified with `diff` at the time of writing:

```
report_block.html  -> report-block.html
data_control.html  -> data-control.html
data_deletion.html -> data-deletion.html
```

Applied to **every** `href`, not only the navigation: `privacy.html` links to the deletion page
from its user-controls section as well, so it takes four substitutions where the deletion page
takes three. `privacy.html`, `terms.html` and `credits.html` keep their own names in both. The
published files are LF with a trailing newline, which for `privacy.html` is a real difference -
the bundled copy has no trailing newline, and that is the difference this file has recorded
since 5.5.1.

Regenerate them at publication time and commit them in `unouidol/unouidol.github.io` as:

- `tmc/data-deletion.html`;
- `tmc/privacy.html`;
- since 2026-11-12, `tmc/credits.html`;
- since 2026-11-13, by Federico's ruling, `tmc/style.css`, copied from the bundled
  `app/src/main/assets/policies/style.css`.

Then fetch each back and compare it against the copy in the APK, to confirm they agree apart from
those links and that newline.

**`tmc/style.css` differs from the bundled copy in formatting only.**

- **The measurement:** 48 lines of a `diff` differ, read on 2026-11-13: 40 only in the bundled
  copy, 8 only in the published one, after the bundled copy's missing trailing newline is
  supplied.
- **What the difference is:** the rules and their values are the same. With all whitespace removed,
  both are the same 776 characters. The published copy writes eight rules on one line each, where
  the bundled copy spreads them over several, with blank lines between rules.
- **What publishing changes:** a reader sees nothing different. Publishing the bundled copy with
  the others makes the two copies identical, rather than identical in effect.

#### GitHub named, and the acceptance gate raised to 3 (2026-11-12)

**Two requests reach GitHub, and the policy named neither.** Federico decided on 2026-11-12 to
name both in 5.6.0.

1. **The stream player page.** It is `https://unouidol.github.io/ircminichat/player.html`, loaded
   from GitHub Pages whenever a stream is shown, with the channel's name in its address.
   - **This is a correction of an omission that predates this work.** The page has been loaded
     from there since 5.4.1: releases up to `v5.4.0` contain no player, and `v5.4.1` and `v5.5.1`
     both load it.
   - **What it shows GitHub:**
     - the IP address;
     - the standard identification of the built-in browser. The session runs GeckoView in desktop
       User-Agent mode, `GeckoSessionManager.kt:1691`;
     - the channel name.
2. **The version check.** This is a new request, added by the welcome page (#110). It asks
   `releases/latest` at most once a day.
   - **What it shows GitHub:** the IP address and the fixed User-Agent `TwitchMiniChat-Android`.
   - **What it does not show:** anything about the phone, the account or the installation.

**Neither request carries a Twitch account, a token or an identifier,** and the developer receives
no record of either. The APK download is the user's own browser, after a tap.

**The sign-in does not pass through GitHub Pages.** This was the one open question about the
sentence "Neither request includes your Twitch account, a sign-in token…". The owner settled it on
2026-11-13 by reading the backend's `TWITCH_REDIRECT_URI` on the production machine; this session
did not read it. The return address is on `api.ircminichat.party`, the backend itself. The hops:

1. The app opens the backend's `/oauth/start` in the browser.
2. The user approves on `id.twitch.tv`.
3. Twitch redirects the browser to the backend's `/oauth/callback`, with the authorisation code in
   the address.
4. The backend exchanges the code with Twitch, server to server.
5. The backend returns the browser to the app with a single-use login token, valid for five
   minutes. It does not pass on the Twitch code.
6. The app posts that token, with its PKCE verifier, to `/oauth/finalize`.

What the app itself does, read in this repository on 2026-11-13:

- **What it opens:** `https://api.ircminichat.party/oauth/start`, in the browser
  (`LoginFragment.kt`, `ACTION_VIEW`).
- **The return address it asks for:**
  - stable: `ircminichat://auth`;
  - dev: `ircminichatdev://auth`.

  Both come from `authScheme` in `app/build.gradle.kts` and are registered by the one intent filter
  in `app/src/main/AndroidManifest.xml`.
- **What it never loads:**
  - `ircminichat`'s `docs/callback.html`, which is served at
    `unouidol.github.io/ircminichat/callback.html` and is not on the sign-in path. It links to
    `twitchminichat://` and `ircminichatv2://`, which this app does not register.
  - Anything else on GitHub Pages, apart from the player page and, when the user taps the web
    button, the policy pages under `unouidol.github.io/tmc`.

So the sentence is true as written.

**Decision, by the criterion of 2026-09-26 below: `CURRENT_TERMS_VERSION` goes to 3.** A new
recipient is a material change.

- **What a user sees:** every user who accepted version 2 sees the gate once on first opening
  5.6.0, then the welcome page.
- **How it is triggered:**
  - `TermsPrefs.isAccepted` counts an acceptance only if it is at least the current version;
  - `MainActivity.onResume` raises the gate for any acceptance below 3;
  - `TermsVersionTest` pins both.
- **What the gate itself says:** one new line, `terms_gate_github`. That is the same pattern
  version 2 used for crash reporting: the gate states the new recipient in a sentence, and the
  policy has the detail.

#### Cloudflare named, without a line on the gate (2026-11-13)

**Every request between the app and the TwitchMiniChat server passes through Cloudflare, and the
policy did not name it.**

- **Where this comes from:** the owner read it on the production machine on 2026-11-13, not this
  session. `api.ircminichat.party` is the backend itself, published through a Cloudflare tunnel to
  `127.0.0.1:8799`.
  - The app names no other backend address. Every backend address in `app/src/main` is
    `https://api.ircminichat.party`, read on 2026-11-13.
- **What passes through it:**
  - every request the app makes to the server, and the server's answers;
  - the sign-in pages the browser opens there.

  Chat does not: it connects to `irc.chat.twitch.tv` directly (`TwitchChatClient.kt`, `IRC_HOST`).
- **What §4 now says:**
  - Cloudflare publishes the server;
  - every request between the app and the server passes through its infrastructure, and so do the
    sign-in pages;
  - Cloudflare therefore handles the IP address, the requests themselves and the server's
    answers, under its own privacy policy.

  It does **not** say that Cloudflare cannot read them. Cloudflare carries that traffic, so it
  cannot be claimed that it is unable to see it.
- **Credits** names Cloudflare as the provider that publishes the server and hosts the website
  (Cloudflare Pages).

**The gate: no further raise, and no line of its own.** By the criterion of 2026-09-26, naming
Cloudflare is a correction, not a new recipient.

- **Cloudflare was already declared.** §4 already declared "Hosting or infrastructure providers
  used to operate the app backend", and every acceptance of version 2 covered that; Cloudflare is
  such a provider. So the change is a provider named that the policy had declared by category.
- **The version stays at 3.** It rises to 3 once, for GitHub, and users are asked once. Cloudflare
  is named in the same version.
- **Why no line on the gate:**
  - the gate's lines state what is material since the last acceptance: crash reporting at 2,
    GitHub at 3;
  - a line for a clarification is what the criterion says teaches people to tap through it;
  - the policy that names Cloudflare is one tap from the gate.

#### The Pokémon Community Game extension, said, without a line on the gate (2026-11-13)

**The policy never mentioned the extension, nor the Pokédex list the app sends to the server.**
The data deletion page already said that Pokédex lists are uploaded and what deletes them. §4 of
the privacy policy now says it too.

**What the app itself sends, read in this repository on 2026-11-13:**

- **The probes only read.** `app/src/main/assets/pcg_probe/` is three content scripts. They run in
  the extension's frames on `*.ext-twitch.tv`, excluding `supervisor.ext-twitch.tv`.
  - Their manifest asks only for native messaging to the app.
  - They make no network request: no `fetch`, `XMLHttpRequest`, `WebSocket` or beacon.
  - They change nothing on the page: no click, no dispatched event, no write to the page.
  - What they read goes to the app alone, through `sendNativeMessage`: the active tab, the
    Pokédex state, the missing spawnable Pokédex entries, the Poké Ball counts, and progress
    messages.
- **The app loads one page:** Twitch's own popout panel,
  `https://www.twitch.tv/popout/<channel>/extensions/<id>/panel` (`PcgFragment.kt`).
- **Poké Ball counts and the tab state stay on the phone.** They are kept in local stores, such
  as `InventoryBallStore`.
- **The missing Pokédex list leaves the phone once, and only on a tap.**
  - It is sent when the user taps Update Pokédex, and only while that manual request is pending
    (`GeckoSessionManager`, `consumeManualUpdateRequest`).
  - It goes to the TwitchMiniChat server's `upload_dex_list`, under the backend session.
  - The body holds `profile_id`, `profile_label` and `wanted_pokemon`. `profile_label` is the
    account's Twitch username (`PcgFragment.kt`).
  - The upload is in every release from `v5.4.1`, so it predates the acceptance of version 2.
- **Crash reports from this code are technical only:** an install failure, a refresh failure, or
  an upload failure with its reason or HTTP status. None carries what the probes read.

**What is not known: the extension's own traffic.** It has not been observed by anyone recorded
here, and this repository names neither the extension's operator nor its servers. The policy
therefore names no operator and no domain. It says only that the extension communicates with its
own operator's servers, under that operator's terms.

**The gate: no further raise, and no line of its own.** By the criterion of 2026-09-26, this is a
clarification and a correction, not a new recipient.

- **No new recipient.** The operator receives nothing from TMC's own code. Its traffic is the
  extension's, which the user chooses to open, on Twitch's extension platform, and Twitch is a
  declared recipient.
- **No new collection.** The Pokédex list goes to the TwitchMiniChat server, already declared, for
  push alerts, a purpose §3 already discloses. The upload predates version 2.
- **One nuance:** the privacy policy did not mention Twitch extensions by name before this.
  Nothing TMC sends, though, reaches anyone the policy did not already name.

#### Section 2: what the app uploads, said, without a line on the gate (2026-11-13)

**§2 did not list the alert settings, the watchlists, or the phone's model in a registration.**
The data deletion page already named the server's watchlists, and the alert settings kept on the
phone. Federico asked on 2026-11-13 for §2 to name what is uploaded, before version 3 ships.

**What is uploaded, read in this repository on 2026-11-13:**
- **The alert settings:** `set_spawn_alert_mode` (`FcmRegistrationUploader`).
  - **The body:** `device_id`, `device_name`, `fcm_token`, `profile_id`, `spawn_alert_mode`,
    `event_spawn_enabled` and `enabled`.
  - **When:** when the user changes them, and on the start-up registration pass while the server
    has not acknowledged the current selection (`PcgProfileRegistrationSyncPlanner`). An account's
    removal sends the disabled selection.
- **The Most Wanted watchlist:** `set_custom_watchlist` (`PcgMostWantedSyncClient`).
  - **The body:** `device_id`, `profile_id`, `enabled`, `pokemon` (the names picked) and
    `catalog_version`.
  - **When:** only on the user's Save, or when the user switches it on or off (`PcgMostWantedActivity`,
    `PcgMostWantedToggleController`). A failed request is not retried automatically.
- **The phone's model.** `register_fcm` and `set_spawn_alert_mode` both send `device_name`. It is
  `Build.MANUFACTURER` and `Build.MODEL`, then this installation's device identifier in brackets
  (`buildDeviceName`).
  - §2 already declared "app/device registration identifiers", which covers the identifier.
  - It did not name the model.

**The gate: no further raise, and no line of its own.** By the criterion of 2026-09-26, this is a
correction, not a new collection.
- `v5.4.1`, `v5.5.0` and `v5.5.1` all send the three: `set_custom_watchlist`,
  `set_spawn_alert_mode` and `Build.MODEL` are in each tag's tree.
- So every acceptance of version 2 was made while they were already sent.
- **The recipient** is the TwitchMiniChat server, which is declared.
- **The purpose** is push alerts, which §3 discloses.

#### What the privacy policy changed, and why the acceptance gate was not raised

Section 5, Retention, said only that *"Some local settings remain on-device until the user
clears app data, removes them, or uninstalls the app"*, which implied that removing an account
removes everything kept for it. Since the second 5.5.2 change it does not: that account's
sign-in with the server is kept until the server confirms its alerts are off. One added
sentence says so in the reader's terms, and deliberately says nothing about the queue or the
mechanism - the deletion page carries that detail.

**Decision, 2026-09-26: `CURRENT_TERMS_VERSION` stays at 2**, so this does not re-show the
acceptance gate. The criterion, recorded here so the next change to these pages is judged
against it rather than by feel:

> The gate is raised for a **material** change: data newly collected, a new recipient, or a new
> purpose. It is not raised for a clarification, for a correction, or for behaviour that
> collects nothing new.

Neither 5.5.2 change is material by that test. A credential kept longer than the page implied
is a correction to a disclosure, and the background work the owed-operations queue performs
collects nothing new, adds no recipient, and serves a purpose section 3 already discloses
("to provide optional push alerts and manage device registrations"). Re-showing the gate for a
clarification teaches people to tap through it, and the gate is worth something only while they
still read it - 5.5.1 raised it a month ago, on 2026-08-31.

Also considered and deliberately **not** added: a note in section 2 about when the push
notification token is deleted. Nothing new is collected, and the token's fate is deletion
mechanics, which belong on the data deletion page.

**What the second one changes.** Three things, in the order they matter:

1. **The credentials outlive the attempt.** The backend session is removed only once the
   disable is acknowledged, not right after it is attempted. That is the whole point: the
   session is what the retry authenticates with, and throwing it away made a retry
   impossible rather than merely absent. The device credential was never removed by an
   account removal, so it was already there.

   **Decision on how long the kept session stays, 2026-09-25: it stays.** Until the disable
   goes through, until that account is signed in again, or until a full erase - and
   indefinitely if the backend were never reachable again. It is scoped to one profile,
   grants nothing that profile did not already have, and is the only thing left on the phone
   that can finish what the user asked for. A timeout would protect nobody: it would only
   guarantee that the orphaned alerts stay on for good, reachable afterwards by an email
   request and nothing else. Deliberately **not** symmetric with the erase, which keeps no
   credential across its wipe: there the user asked for everything to go, here for one thing
   to stop. The two read as contradictory taken one at a time, so the reasoning sits in
   `AccountProfileRemovalController` beside the code that keeps it.
2. **One queue, two kinds.** The owed disable goes into the same
   `OwedServerOperationWorker`, with the same network constraint, the same backoff and the
   same start-up backstop as the owed token deletion. Both kinds are attempted on every
   pass, and one failure anywhere makes the pass a failure so everything still owed is
   retried.
3. **What the backend has acknowledged is now written down.**
   `PcgProfileAlertAcknowledgementStore` records a selection only after the backend answered
   2xx for it, recorded in the one function every push funnels through. Until then the
   application knew what the user had chosen but not what the server had been told, so
   "already sent" and "never sent" were indistinguishable and nothing could be either
   retried or skipped. `PcgProfileAlertPushPolicy` compares the two, and covers both cases
   that were missing: a selection with no category active still has to be sent, and a
   profile no longer on the phone can still owe a disable. The third change uses the same
   policy for the start-up path.

A profile with no acknowledgement is deliberately **not** read as acknowledged-disabled:
nothing is known about the backend's copy, so no request is made on a guess. That leaves one
gap the acknowledgement alone cannot cover - an installation upgrading into 5.6.0 has
acknowledged nothing, so a removal failing there would look as if it owed nothing - and an
explicit owed marker in `OwedServerOperationStore`, written only after an attempt has failed,
covers it. That is an addition to the shape agreed for this work, stated rather than slipped
in.

**What the fourth one changes on the page.** The page described the old behaviour in three
ways that are now wrong, each of which said something reassuring that was not true:

- it documented *Erase everything on this device*, which no longer exists, and told the reader
  its registration stays on the server and that they should choose the next option if they
  want alerts to stop;
- it said the erase wipes the phone *only after the server has confirmed*, and that nothing is
  erased if the request fails. The erase now completes either way, and deleting the push token
  is what stops the alerts;
- it said the built-in browser data is cleared first and that nothing is erased if that fails.
  The erase now completes and reports which part failed.

What the new page is careful **not** to say: that the registration is removed the moment the
user taps. It says the server drops it the next time it tries to reach the phone, and that the
record can sit there if nothing is ever sent again. It also keeps the erase and
*Delete app account and all data* apart - the erase does not delete profile-scoped server data
- and describes switching a profile's alerts off as the server dropping that profile from this
phone's list, never as deleting anything.

**What the third one changes.** `PcgProfileRegistrationSyncPlanner.buildPlan` returned an
empty plan whenever `selection.requiresFirebaseDelivery` was false, because the plan was
derived from whether a notification would be delivered: "nothing to deliver" was read as
"nothing to say". Such a profile now gets a plan that sends the disabled selection, and only
that - registering a token for a profile that wants no notification would put the
registration straight back.

`MainActivity`'s boot loop skipped the same profile one level up, so the new step had to be
made reachable from there or it would have been a step nobody runs. The skip is gone, and the
single decision now lives in the planner. The acknowledged record from the second change is
what keeps this from being one request per launch for ever: once the backend confirms the
disabled selection, later starts send nothing.

What the backend does with a disabled selection, stated because it is easy to describe
wrongly: it **drops the profile from that device's `profile_ids`**, which is what stops the
alerts. It deletes nothing.

**The rule that would break a working install if it were wrong:** an owed token deletion is
void the moment an account is signed in again, not merely postponed. Deleting the token then
would silently cut the alerts of a registration the user has just recreated, with no symptom
but alerts that never arrive. `OwedTokenDeletionPolicy` decides it, the worker re-reads the
record before acting, and signing in clears it.

**The same rule for the owed disable**, in `OwedProfileDisablePolicy`: sending it after the
account has been signed in again would switch off the registration that sign-in created. Both
guards are there - `AuthCallbackActivity` clears the record at sign-in, and the queue
re-reads whether the account is back before acting - because either alone would leave a
window.

## The 5.5.2 device round

**Executed in full, in two runs on the dev flavour, and no blocking defect was found in
either.** The first, 2026-09-26, at `80c042c` - the commit the round was anchored to then:
every case passed. The second, 2026-09-30, against `main-v5` at `bf7dd65`, covered the two
checks the first run never reached, A5 and D8: both passed. Results and measurements are in
the project document `claude/deletion-scope-architecture.md`, sections "Giro dispositivo della
5.5.2" and "Seconda esecuzione, 2026-09-30"; this file records the outcome and what the round
taught, not the measurements.

Two corrections came out of it, both inside 5.5.2 and neither touching an endpoint or a
registration key, so no backend coordination: the owed-disable policy reporting a cancellation
where there was no debt, and the erase failing to distinguish "never registered" from "the
network refused". They are rows 7 and 8 of the table above.

**What the second one turns on.** `DeletionCredentials.Blocked` covers three reasons the request
is not sent, and only one of them means the installation never registered: the device credential
is **absent**. A missing backend session is the state of a phone whose accounts have all gone -
which is registered, and still reports `ALERTS_STOPPED` - and a credential that exists but cannot
be read means a registration may well exist while this phone can no longer prove it owns it, which
is a failure. So the signal carried to the policy is `notRegistered`, set only for the absent case,
rather than derived from `Blocked`. The new outcome takes precedence over the other two, because
both of those describe a registration that exists.

`tokenDeletionOwed` stays `!tokenDeletionOk` in that case too: the token and the registration are
different things, and the user asked for everything on this phone to be gone. The message
deliberately says nothing about the token, and nothing about a future removal - the defect it
replaces was telling the user their device would be removed at the next attempt when there had
never been anything to remove.

The round is written down in `docs/manual-plan-5.5.2.md`, in the repository rather than spread
across four pull request bodies, so it travels with the clone and can be run with nothing open
beside it.

It is **one round for the whole objective**, not one per pull request: the cases are
deduplicated, ordered non-destructive first, the flight-mode ones grouped, and the erases last,
because each erase signs every account out.

**The anchor is retired.** "The round applies to `main-v5` at `50c3069`" - set by #59, after the
two corrections landed - was true only while 5.5.2 was heading for a tag. What it protected was
the release: the build tagged as 5.5.2 had to be the application the round had tested. 5.5.2
will never be tagged, so there is nothing left for the anchor to protect, and it is not a
constraint on anything any more. Code merged after `50c3069` breaks no rule by moving away from
it.

What replaces it: **the round has to be re-run on the final 5.6.0 build before that release**,
because the chat work changes the application between now and then. The two runs above are
results for the code they were made against, not for 5.6.0.

While the anchor stood, the label on the login screen named whichever commit was built, in the
shape `Version 5.5.1-dev (build 8, <commit>)`, and was **not** expected to read `50c3069`:
every document merged after the code moves the tip without changing the application. Whether
a build was this round was decided by the check in the plan's first section:

```
git diff 50c3069 HEAD -- app/ gradle/ build.gradle.kts settings.gradle.kts gradle.properties
```

Empty meant the build was this round, whatever commit its label named. Matching the label
against a commit written here decides nothing, and naming an expected label in this file would
make it a second place to keep true - the mistake this section has already made once. A `+` for
a dirty tree, or `unknown` in place of the commit, disqualifies a run outright whatever any
check says.

Three things the round deliberately cannot settle, each stated in the plan rather than left to
be discovered: the true upgrade case, because the dev flavour is a separate application id and
installs beside the release rather than over it; the backend's pruning of a dead token, which
happens on the backend's own schedule; and the worker's behaviour under a long run of failures,
which is not reachable by hand in a sitting.

Record the outcome in the test device section below, with the label actually read on the screen.

**Why there was a second run.** The 2026-09-26 run was made at `80c042c`, and the two
corrections it produced landed after it, as `31cdedc` and `50c3069`; that is why #59
re-anchored the plan to `50c3069`. Two cases were added for them, and the second run, on
2026-09-30, was their first: **A5**, the absence check for `31cdedc` - the line
`owed profile disable decision=VOID_SIGNED_IN` must **not** appear at start-up on a healthy phone -
and **D8**, the only check anywhere for the `NOT_REGISTERED` outcome, since
`resolveDeletionCredentials` is private and no unit test reaches the flag. D8 is marked blocking:
`ALERTS_STOPPED` or `NOTHING_REACHED` there means `notRegistered` never reaches the policy. Both
passed.

**Four things the first run cost time on, now written into the plan** so a second run does not
pay for them again:

- the device erase is the **second button inside the *Reset local data* dialog**, and nothing is
  called "Erase everything on this device" any more. Taking that phrase for a live menu entry
  ran *Delete app account and all data* twice in its place, and two cases had to be redone;
- the online erase needs the account **registered** first - sign in, then force-stop and reopen -
  because `uploadToken` runs from the boot pass. Without it the server call is never attempted
  (`delete_device_data skipped: device credential missing`) and the case proves nothing;
- the two `VOID_SIGNED_IN` cases are **not reachable by hand**: signing an account back in needs
  the network, and the network drains the queue within a couple of minutes. The plan carries the
  `adb` recipe for injecting the owed record instead;
- log capture that actually works is the **Android Studio Logcat panel** filtered
  `package:com.fs.twitchminichat.dev` at Debug. `adb logcat -d TAG:D *:S` returns nothing, and
  PowerShell's `>` writes UTF-16 that `findstr` cannot read. Filter by package, not process: the
  wipes restart the application under a new pid.

Also measured: `FirebaseMessaging.deleteToken()` fails without the network (`ExecutionException`)
and succeeds with it, so flight mode is a valid way to produce the token debt. And the v10 console
prints no timestamps - the authoritative time of a registry change is `updated_at` in
`registered_devices.json`.

## Branches: one that must be kept, one that only looks unfinished

Two facts that a list of branches does not show, recorded on 2026-11-10 by the owner's ruling.

- **On `origin`, `experiment/startup-5d-treatment-measurement` is the only ref that reaches
  `a2f12f1`,** the after build of *Closing start-up measurement of the conversion*. Do not delete or
  rewrite it while that record cites the commit.
  - **Read on 2026-11-10:** `git for-each-ref --contains a2f12f1`, over local branches, remote-tracking
    branches and tags, lists `refs/remotes/origin/experiment/startup-5d-treatment-measurement` and
    nothing else. On `origin` that branch's tip is `a2f12f1` itself. No tag on `origin` contains it:
    the two not fetched into this clone, `c1380af`'s and `d56812b`'s, were compared through GitHub's
    API and have diverged from it. No pull request was opened from the branch.
  - **The local branch of the same name in the clone on `DESKTOP-BCT68L9` does not reach it.** It is
    at `888489a`, three commits behind, so a forced push from it would drop `a2f12f1` from `origin`.
- **`work/fix-mojibake-fe1638f` is empty. No mojibake work is waiting on it.** It exists only in the
  clone on `DESKTOP-BCT68L9`.
  - It sits at `cd441e1`, #73's squash commit on `main-v5`, which is also its merge-base with
    `main-v5`. Its diff against that merge-base is empty, and `origin/main-v5..` lists no commit.
  - Its reflog holds one entry, its creation from `cd441e1` on 2026-10-06. Nothing has been committed
    on it since.
  - It is not on `origin` and is not pushed: pushing an empty branch insures nothing.
  - Whether to delete it locally is Federico's housekeeping.

## Test device

**Refreshed on 2026-12-04 at 14:06 CET, from the device,** after 5.7.1's publication. Read over adb
on the OnePlus AC2003 (Android 12), the same way as below.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.7.1 (12) | `f113c9b`, tag `v5.7.1` | `b4620bcd63bfc7fa8ae2907ffed21703706724d7026ed59fd2b9d48c8f056100` | 2026-12-04 13:45:52 |
| Dev | `com.fs.twitchminichat.dev` | 5.7.1-dev (12) | `37744e4`, on `main-v5`, #163 | `600ad49e7a4bdbe303fc1b52b7f43628435fc15daa381d6321ab61fed5353d23` | 2026-12-04 10:33:56 |

- **The stable app is the published 5.7.1:** R's arm64 APK, installed with `adb install -r` at
  13:45:52 over the published 5.7.0, which it updated in place (`firstInstallTime` 2026-04-08
  08:43:49 unchanged). Its sha256 is the published asset's. Federico opened it, as *Published*
  says. Its spawn alerts are on, by Federico's choice.
- **The dev app is unchanged since 10:33:56,** as the 12:06 reading below records.

**Until 13:45 on 2026-12-04 this section read as follows, refreshed on 2026-12-04 at 12:06 CET, from
the device,** at the end of 5.7.1's dev device round, `docs/manual-plan-5.7.1.md`. Its stable row was
rewritten as history at 14:06, in the past tense; what it says of the dev app still holds. It was
read over adb on the OnePlus AC2003 (Android 12): the version, build, `lastUpdateTime` and
`firstInstallTime` from the package manager, and the sha256 with `sha256sum` on the path `pm path`
gives.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.7.0 (11) | `059a8d3`, tag `v5.7.0` | `c4ca0d1851d011e237a6f11785a2fe0ca75e064091ce7e31c0b857bb67274e9c` | 2026-11-30 16:07:00 |
| Dev | `com.fs.twitchminichat.dev` | 5.7.1-dev (12) | `37744e4`, on `main-v5`, #163 | `600ad49e7a4bdbe303fc1b52b7f43628435fc15daa381d6321ab61fed5353d23` | 2026-12-04 10:33:56 |

- **The stable app was the published 5.7.0, unchanged since 2026-11-30.** Its sha256,
  `lastUpdateTime` and `firstInstallTime` (2026-04-08 08:43:49) matched the earlier readings. It was
  not opened. Its spawn alerts are on, by Federico's choice.
- **The dev app is D, the dev debug build of `main-v5` at `37744e4`,** #163's squash merge.
  - Built on `nbpromec1` with `:app:assembleDevDebug`. `git status --porcelain --untracked-files=all`
    printed nothing before and after the build. Its `BuildConfig.GIT_SHA` is `37744e4`, with no `+`.
    The login screen reads "Version 5.7.1-dev (build 12, 37744e4)".
  - The built arm64 APK hashed to the sha256 above, and so did the installed one. A copy is kept in
    `TMC-5.7.1-round` on `nbpromec1`. It was installed with `adb install -r` at 10:33:56
    (`Success`). `firstInstallTime` 2026-10-05 11:42:01 is unchanged, so the dev app's data was
    kept.
  - **Its commit is on `main-v5`,** so the rule at the end of this section asks for no tag, as for
    `6188e4c` and `5ae4bf2` below.
  - **The update notice test hook** last stored `v5.7.1`, equal to the installed version, so the
    dev app shows no update dot.
  - **Every alert of both dev profiles is off,** read from its preferences at the end of the round.
- **What it replaced:** #158's `66a7993`, recorded below.

**Until 10:33 on 2026-12-04 this section read as follows, refreshed on 2026-12-03 at 10:46 CET,
from the device,** after #158's second device step. It was rewritten as history on 2026-12-04, in the past
tense. It was read over adb on the OnePlus AC2003 (Android 12). The version and build number were what the phone's
package manager reported. The sha256 was read on the phone with `sha256sum` on the path `pm path`
gives.

**Read again on 2026-12-04 at 09:51 CET, from the device, the same way: unchanged.** Both apps
reported the version, build, sha256, `lastUpdateTime` and `firstInstallTime` below. The tag
`device-test/5.7.0-dev-11-66a7993` was on `origin`, read with `git ls-remote`. Neither app was
opened. The dev app therefore carried none of #159, #160 or #161: their device checks waited for
5.7.1's round.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.7.0 (11) | `059a8d3`, tag `v5.7.0` | `c4ca0d1851d011e237a6f11785a2fe0ca75e064091ce7e31c0b857bb67274e9c` | 2026-11-30 16:07:00 |
| Dev | `com.fs.twitchminichat.dev` | 5.7.0-dev (11) | `66a7993`, tag `device-test/5.7.0-dev-11-66a7993`, #158 | `a032c1ee93e683e9f4b07799454b0a1e6a8d78059f0de52c298cd65ce5aa9d3f` | 2026-12-03 10:43:02 |

- **The stable app was the published 5.7.0, unchanged since 2026-11-30:** the same sha256,
  `lastUpdateTime` and `firstInstallTime` (2026-04-08 08:43:49) as the 16:27 reading of that day.
  It was not opened.
- **The dev app was the dev debug build of #158's branch `feat/update-dot` at `66a7993`.**
  - Built on `nbpromec1` with `:app:assembleDevDebug` from the branch's head `66a7993`, with
    `git status --porcelain --untracked-files=all` printing nothing before and after. Its
    `BuildConfig.GIT_SHA` was `66a7993`, with no `+`, read from the generated source.
  - The built arm64 APK hashed to the sha256 above, and so did the installed one. It was installed
    with `adb install -r` at 10:43:02 (`Success`). `firstInstallTime` 2026-10-05 11:42:01 was
    unchanged, so the dev app's data was kept.
  - **Its commit was not on `main-v5`.** The tag `device-test/5.7.0-dev-11-66a7993` was pushed and
    confirmed with `git ls-remote origin`, which showed it on `66a7993`, as the rule at the end of
    this section asks.
  - **It carried the update notice test hook,** `DebugUpdateNoticeReceiver`, as every devDebug
    build from #158 on does. The device step stored a fake latest release through it. The last
    one stored was `v5.7.0`, equal to the installed version, so the dev app showed no update dot.
    Dev builds never check the network, so nothing replaced it until another broadcast or a
    reinstall that cleared the data.
- **What it replaced, the same morning: the build of #158's earlier head `cb70778`**, installed
  at 10:24:45 for the first device step. Its sha256 began `80ee68b9827e7e6f`, and only that
  prefix was recorded before the APK was rebuilt. It had no tag. The branch reaches `cb70778`.
- **Before it, from 2026-11-30 14:06:18, the dev build of `main-v5` at `6188e4c`**, recorded
  below.
- **"Disable permission monitoring": not read.** Nothing in either device step needed a system
  setting changed.

**Until 10:24 on 2026-12-03 this section read as follows, refreshed on 2026-11-30 at 16:27 CET,**
after 5.7.0's publication. It was rewritten as history on 2026-12-03, in the past tense. It was
read over adb on the same phone (Android 12, API 31).

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.7.0 (11) | `059a8d3`, tag `v5.7.0` | `c4ca0d1851d011e237a6f11785a2fe0ca75e064091ce7e31c0b857bb67274e9c` | 2026-11-30 16:07:00 |
| Dev | `com.fs.twitchminichat.dev` | 5.7.0-dev (11) | `6188e4c`, tag `device-test/5.7.0-dev-11-6188e4c`, #155 | `329b89b8b671e62410dfd783fc9c957be2fe47248df6d14d5e0b5f7935b5358f` | 2026-11-30 14:06:18 |

- **The stable app was the published 5.7.0:** R's arm64 APK, installed with `adb install -r` at
  16:07:00 over the published 5.6.1, which it updated in place (`firstInstallTime` 2026-04-08
  08:43:49 unchanged). Its sha256 was the published asset's. The 5.6.1 it replaced, sha256
  `d888243f…`, was pulled first and is kept in `TMC-5.7.0-round` on `nbpromec1`.
- **Until 16:07:00 on 2026-11-30 the stable app was the published 5.6.1,** unchanged since
  2026-11-20, as the 14:33 reading recorded.
- **The dev app was the dev debug build of `main-v5` at `6188e4c`, #155's squash merge.**
  - Built on `nbpromec1` with `:app:assembleDevDebug`, the clone detached at `6188e4c` and
    `git status --porcelain --untracked-files=all` printing nothing before and after. Its
    `BuildConfig.GIT_SHA` was `6188e4c`, with no `+`.
  - The built APK hashed to the sha256 above, and so did the installed one. It was installed with
    `adb install -r` at 14:06:18 (`Success`). `firstInstallTime` 2026-10-05 11:42:01 was
    unchanged, so the dev app's data was kept.
  - The account list read "Version 5.7.0-dev (build 11, 6188e4c)".
  - **Its commit is on `main-v5`,** so the rule at the end of this section did not ask for a tag,
    as for `5ae4bf2` below. The tag `device-test/5.7.0-dev-11-6188e4c` was pushed at the owner's
    request and confirmed with `git ls-remote --tags origin`.
- **What it replaced: D, the final round's build, never recorded here until then.** It was the dev
  debug build of `main-v5` at `c8ac1d0`, #154's squash merge, sha256
  `bcbca22513d905287ad8abd4ca342ce9f3da3c633c5d9dd7d34bbfa9b3436ea2`, installed at 11:54:18 on
  2026-11-30 for the final round of `docs/manual-plan-5.7.0.md`. Its commit is on `main-v5`, so it
  had no tag.
- **"Disable permission monitoring": not read.** On 2026-11-30, during the final round, changing the
  rotation with `adb shell settings put system` was refused with a `SecurityException` naming
  `WRITE_SETTINGS`. That the option is off is inferred from that, not read.

**Until 14:33 on 2026-11-30 this section read as follows, refreshed at 10:54 CET that day.** It was
rewritten as history at 14:33, in the past tense. It was read over adb on the same phone.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.1 (10) | `a11a3a0`, tag `v5.6.1` | `d888243fe53353cbf1e44dacc77fab07303b10a140a1d58a48eb123f506b8111` | 2026-11-20 08:30:27 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.1-dev (10) | `43f1347`, branch `fix/bell-look-and-short-toast`, #151 | `acc3e602b6a181ff365e1813d147e1b7ded03dd122fe14419ca04b4b14c4b70d` | 2026-11-27 11:14:27 |

- **The stable app was unchanged since 2026-11-20:** the published 5.6.1, with the same sha256 and
  last update. It was not opened.
- **The dev app was #151's head `43f1347`, merged on 2026-11-27 as `43a2bb7`.**
  - The two commits have the same tree, `7bb1ac9…`, so its code was `main-v5` at `43a2bb7`. It did
    not carry #152, merged after it.
  - **How the commit was read:** the installed APK was pulled off the phone, and it hashed to the
    sha256 above. Its dex held one seven-digit hexadecimal string that names a commit of this
    repository, `43f1347`, with no `+`. The login screen was not read.
  - Its embedded commit `43f1347` is not on `main-v5`. It is reached by the kept branch
    `fix/bell-look-and-short-toast`, on `origin` too, and, since later on 2026-11-30, by the tag
    `device-test/5.6.1-dev-10-43f1347`.
  - **No `device-test/` tag reached it at 10:54,** read with `git ls-remote --tags origin`: the rule
    at the end of this section asks for one. The kept branch reached the commit, as it did for
    #97's deviation, recorded below.
  - `firstInstallTime` 2026-10-05 11:42:01 was unchanged, so it was installed over the dev app with
    its data kept. Who installed it, and how, was not recorded at the time and was not read.
- **What it replaced:** #138's `33a1b4d`, recorded below.
- **"Disable permission monitoring": its state since 2026-11-14 was not read.**

**Until 2026-11-30 this section read as follows, refreshed on 2026-11-23, at the end of #138's
device step** (reading 3, "Update Alt Dex", of `docs/design-pcg-dex-readings.md`). It was rewritten
as history on 2026-11-30, in the past tense. It was read from the device over adb between 15:56 and
16:07 CET, on the OnePlus AC2003 (Android 12, API 31).

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.1 (10) | `a11a3a0`, tag `v5.6.1` | `d888243fe53353cbf1e44dacc77fab07303b10a140a1d58a48eb123f506b8111` | 2026-11-20 08:30:27 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.1-dev (10) | `33a1b4d`, tag `device-test/5.6.1-dev-10-33a1b4d`, #138 | `4676b807b493dfcaa2819914f0e6f6fd9f75615979ee37c8340fd8d02931187a` | 2026-11-23 16:00:21 |

- **The stable app was unchanged since 2026-11-20:** the published 5.6.1, with the same sha256 and
  last update, read at 15:56 and again at 16:11. It was not opened.
- **The dev app was #138's tested head `33a1b4d`, merged on 2026-11-23 as `d7a2036`.**
  - The two commits have the same tree, `b74b62d…`, so its code was `main-v5` at `d7a2036`.
  - Its embedded commit `33a1b4d` is not on `main-v5`. It is reached by the tag
    `device-test/5.6.1-dev-10-33a1b4d` and the kept branch `feat/pcg-alt-dex-reading`.
  - It was the dev debug build from `33a1b4d`, built on `nbpromec1` with a clean tree. Its login
    screen read "Version 5.6.1-dev (build 10, 33a1b4d)", with no `+`. The built APK's sha256 was
    the installed one.
  - It was installed with `adb install -r` over the dev app only, with its data kept:
    `firstInstallTime` 2026-10-05 11:42:01 was unchanged.
  - GeckoView's `extensions.json` listed `pcg-probe@example.com` at `1.3.0`, active, read after
    the device step.
  - It was to stay until the release round, by the owner's instruction for #138.
  - The tag was pushed and confirmed with `git ls-remote --tags origin` before that record was
    written.
- **What it replaced:** the 5.6.1 round's D, `a11a3a0`, sha256 `dddac120…f26634e1`, read on the
  phone at 15:56, before the install.
  - Its last update then read 2026-11-23 10:11:41, not the 08:35:12 recorded below, with the same
    sha256. That D was reinstalled once more after the second capture round of that morning is
    inferred, not read.
- **"Disable permission monitoring": its state since 2026-11-14 was not read.**

**Until 2026-11-23 this section read as follows, refreshed on 2026-11-20, at the end of the 5.6.1
device round** (`docs/manual-plan-5.6.1.md`). It was rewritten as history on 2026-11-23, in the
past tense. It was read from the device over adb at 09:14 CET, on the OnePlus AC2003 (Android 12,
API 31).

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.1 (10) | `a11a3a0`, tag `v5.6.1` | `d888243fe53353cbf1e44dacc77fab07303b10a140a1d58a48eb123f506b8111` | 2026-11-20 08:30:27 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.1-dev (10) | `a11a3a0`, on `main-v5` | `dddac120a5fa08abb04a7d5f965f36e349a7effd3cebe42cc75535e0f26634e1` | 2026-11-23 08:35:12 |

- **The stable app was the published 5.6.1:** R's arm64 APK, the published
  `TwitchMiniChat-Android-arm64-v8a.apk`. It was installed with `adb install -r` over the
  published 5.6.0, with its data kept: `firstInstallTime` 2026-04-08 was unchanged.
- **The dev app was the round's D,** the dev debug build from `a11a3a0`. It was built on `nbpromec1`
  with a clean tree, and its dex carried `a11a3a0` with no `+`.
  - It was installed with `adb install -r` over the dev app only, with its data kept:
    `firstInstallTime` 2026-10-05 was unchanged.
  - Its commit was on `main-v5`, so it needed no device-test tag.
- **The dev app's last update was corrected on 2026-11-23** (#134). Read from the device over adb at
  09:23 CET: the same version, commit and sha256, so the same D, reinstalled. Until then the row
  read 2026-11-20 08:18:50.
  - **Why it changed:** that morning the dev app ran three throwaway capture builds of the PCG
    Pokédex investigation, the owner's decision for it, never committed. They were C at 08:09:04,
    C2 at 08:15:55 and C3 at 08:19:32, read on the phone at the time.
  - **How D came back:** D was reinstalled with `adb install -r` at 08:35:12, with its data kept,
    and `firstInstallTime` 2026-10-05 is unchanged. GeckoView's `extensions.json` lists the PCG
    probe at `1.2.1` again, read at 08:41 and again at 09:23.
  - **The stable app:** read at the same time, and unchanged.
- **What they replaced:**
  - stable: the published 5.6.0, `fd06d29e…0745ff3`;
  - dev: #127's head `5354d8d`, `ce937e79…6807a84`, both read on the phone at 08:12 CET before the
    round.
- **"Disable permission monitoring": its state since 2026-11-14 was not read.**

**Until 2026-11-20 this section read as follows, refreshed on 2026-11-18, at the end of #127's
device step** (the fix for #116). It was rewritten as history on 2026-11-20, in the past tense. It
was read from the device over adb at 08:34, on the OnePlus AC2003 (Android 12, API 31).

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.0 (9) | `5ae4bf2`, tag `v5.6.0` | `fd06d29e470337465f964841cce8f58551fe1497a45792daa5a8e4fbf0745ff3` | 2026-11-13 17:44 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.0-dev (9) | `5354d8d`, tag `device-test/5.6.0-dev-9-5354d8d`, #127 | `ce937e79249d03cdcd0c436ec27f78b1ce2b47ab3186c8e1f025909556807a84` | 2026-11-18 08:08 |

- **The stable app was unchanged since 2026-11-14:** the published 5.6.0, same sha256 and last
  update, read again on 2026-11-18.
- **The dev app was #127's tested head `5354d8d`, merged on 2026-11-18 as `507c3c3`.**
  - Under `app/` the two commits have the same tree, `91ca4742…`, so its code was `main-v5` at
    `507c3c3`.
  - Its embedded commit `5354d8d` is not on `main-v5`. It is reached by the tag
    `device-test/5.6.0-dev-9-5354d8d` and the kept branch `fix/f2-truncated-toasts`.
  - It was the dev debug build from `5354d8d`, built on `nbpromec1` with a clean tree. Its code
    carries `5354d8d` with no `+`: read in the dex of the built APK, whose sha256 was the installed
    one.
  - It was installed with `adb install -r` over the dev app only, with its data kept:
    `firstInstallTime` 2026-10-05 was unchanged.
  - **The install sequence during #127's device step:**
    - the same build at 07:50;
    - at 08:02, a build of the same commit with a test hook that was never committed, on the
      chat's Refresh long press;
    - this build again at 08:08.
  - The tag was pushed and confirmed with `git ls-remote --tags origin` before that record was
    written.
- **What it replaced:** #123's head `7b9ac3a`, sha256 `be5641e7…3ea63c07d`, recorded below.
- **"Disable permission monitoring": its state since 2026-11-14 was not read.**

**Until 2026-11-18 this section read as follows, refreshed on 2026-11-17, at the end of #123's
device step** (the fix for #115). It was rewritten as history on 2026-11-18.
- **Why:** #123 merged on 2026-11-17 as `be27570`, so the dev app line no longer calls it not
  merged.
- **Gone:** its two points on how that build's reconnect differed from `main-v5`, which the merge
  made untrue.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.0 (9) | `5ae4bf2`, tag `v5.6.0` | `fd06d29e470337465f964841cce8f58551fe1497a45792daa5a8e4fbf0745ff3` | 2026-11-13 17:44 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.0-dev (9) | `7b9ac3a`, tag `device-test/5.6.0-dev-9-7b9ac3a`, #123 | `be5641e7a8e34c81bdf2ab1e9a4fd420bc124bfa4d94cecef711dfa3ea63c07d` | 2026-11-17 14:27 |

- **The stable app was unchanged since 2026-11-14:** the published 5.6.0, same sha256 and last
  update.
- **The dev app was #123's tested head `7b9ac3a`, merged on 2026-11-17 as `be27570`.**
  - Under `app/` the two commits have the same tree, `3271ea92…`, so its code was `main-v5` at
    `be27570`.
  - Its embedded commit `7b9ac3a` is not on `main-v5`. It is reached by the tag
    `device-test/5.6.0-dev-9-7b9ac3a` and the kept branch `fix/f1-reconnect-transient-token-failure`.
  - It was the dev debug build from `7b9ac3a`, built on `nbpromec1` with a clean tree, and its
    code carries `7b9ac3a` with no `+`.
  - It was installed with `adb install -r` over the dev app only, with its data kept:
    `firstInstallTime` 2026-10-05 was unchanged.
  - The tag was pushed and confirmed with `git ls-remote --tags origin` before that record was
    written.
- **What it replaced:** the round's D, `5ae4bf2`, sha256 `a754cf4f…ba9eeb2`. That commit is on
  `main-v5`, so it needs no tag. #115's investigation ran on it.
- **"Disable permission monitoring": its state since 2026-11-14 was not read.**

**Until 2026-11-17 this section read as follows, refreshed on 2026-11-14, at the end of the 5.6.0
device round** (`docs/manual-plan-5.6.0.md`, part 10).

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.6.0 (9) | `5ae4bf2`, tag `v5.6.0` | `fd06d29e470337465f964841cce8f58551fe1497a45792daa5a8e4fbf0745ff3` | 2026-11-13 17:44 |
| Dev | `com.fs.twitchminichat.dev` | 5.6.0-dev (9) | `5ae4bf2` | `a754cf4f8c834fa9ba914ef01876fcb12b98a2ff9424c5a10187e8ce3ba9eeb2` | 2026-11-13 18:44 |

- **The stable app is the published 5.6.0.** Its sha256 is the arm64 checksum under *Published*. It
  was installed with `adb install -r` over the published 5.5.1 and updated it in place. Its login
  screen read `Version 5.6.0 (build 9, 5ae4bf2)`.
- **The dev app is the round's D:** the dev debug build from `main-v5` at `5ae4bf2`, built on
  `nbpromec1` with a clean tree. It was installed with `adb install -r` over the dev app. Its label
  read `5.6.0-dev build 9 5ae4bf2`. No `device-test/` tag: its commit is on `main-v5`.
- **"Disable permission monitoring" was switched OFF** by Federico at the end of the round, on
  2026-11-14. He switched it on again the same day for the 6.3 redo with `uiautomator dump`. **Its
  state since then was not read.**

**Until 2026-11-14 this section read as follows, refreshed on 2026-11-12, at the end of #108's
device step.** The dev row below is the build that step left on the phone: #108's head, NOT
MERGED.

**Read from the device over adb,** from a OnePlus AC2003 on Android 12 (API 31): the Stable row on
2026-10-23, and its sha256 and last update again on 2026-11-12, unchanged; the Dev row on
2026-11-12. The version and build number are what the phone's package manager reports.
- **The Stable row's commit** was read from the APK installed on the phone, pulled back off it,
  with the build identity read from its code.
- **The Dev row's sha256** was read on the phone after the install, with `sha256sum` on the path
  `pm path` gives. It is the sha256 of the APK built on `DESKTOP-BCT68L9` from `6066f79` with a
  clean tree, whose `BuildConfig.GIT_SHA` is `6066f79`, with no `+`. That APK was installed with
  `adb install -r` over the dev app only, at 11:51:03.

| App | Package | Version (build) | Commit | Installed APK, sha256 | Last updated, phone time |
|---|---|---|---|---|---|
| Stable | `com.fs.twitchminichat` | 5.5.1 (8) | `007ee55` | `bf6c22c21f4f5d0b2a49cb2e5406659141cf0e87eb917183db692af67965aaf8` | 2026-09-18 14:08 |
| Dev | `com.fs.twitchminichat.dev` | 5.5.1-dev (8) | `6066f79`, tag `device-test/5.5.1-dev-8-6066f79`, #108 | `47a494cd1016948bc38190b9387bdbc32001938d7ff50def9fa20b54fc2a8376` | 2026-11-12 11:51 |

- **The stable app is the published 5.5.1.** Its APK's sha256 is the arm64 checksum recorded
  under *Published* above, as listed in the release's `SHA256SUMS.txt`, and its code carries
  `007ee55`, the commit `v5.5.1` points at.
- **The dev app is #108's head, NOT MERGED** (`docs/manual-plan-5d-recyclerview.md`,
  *Recorded results*, 2026-11-12, #108's device step).
  - **Its chat page differs from `main-v5`:**
    - the app's mute button and its row are gone;
    - the status line sits between the channel bar and the buttons row;
    - the stream starts with sound;
    - the stream button reads SHOW STREAM / HIDE STREAM.
  - **A check of the chat page on this build is a check of #108, not of `main-v5`,** until #108
    merges.
  - The tag was pushed and confirmed with `git ls-remote --tags origin` before this record was
    written.
  - **The login screen read `Version 5.5.1-dev (build 8, 6066f79)`,** on screen at 11:53. That
    screenshot was overwritten by the next one, so the reading is not kept.
- **What it replaced:** the 5d layout prototype, variant B, `059bc7b`, sha256 `ad35916f…`, tag
  `device-test/5.5.1-dev-8-059bc7b`, branch `prototype/5d-layout-b`, with no pull request.
  - Its APK was pulled off the phone before the install, checked against the phone's sha256, and is
    kept on `DESKTOP-BCT68L9`, in the step's folder.
- **Before the prototype:** #97's `00c1e78`, sha256 `ba1f88e3…`, tag
  `device-test/5.5.1-dev-8-00c1e78`. The long session `L5D2` and the hands-on pass ran on it.
  - Its APK was pulled off the phone before the prototype's install, checked against the phone's
    sha256, and is kept on `nbpromec1`, in that step's folder.
  - **#97 merged as `5238077`** from its head `a193a50`. Under `app/src/main`, that head differs from
    `00c1e78` only by the comment at the `ClickableViewAccessibility` suppression: 7 lines, changed
    in place.
  - **Its tag was pushed on 2026-11-09 after #97 merged,** not before, as this section asks. The
    branch is kept, so it still reaches the commit.
    - **The owner accepted the deviation as recorded, on 2026-11-10.** The rule's purpose, that the
      tested commit stays findable, is met, because the kept branch reaches it.
    - **The rule's wording below is left as it is.** Whether to relax it is deferred, not settled.
  - **Before `00c1e78`,** the phone held the round's control measurement build, `dea38cc`, sha256
    `d005e901…`. Before the round, it held #89's `d56812b`, sha256 `8519b894…`, tag
    `device-test/5.5.1-dev-8-d56812b`.
- **"Disable permission monitoring" is confirmed OFF,** on 2026-11-12 at 11:45:35. After Federico
  switched it off and restarted the phone, a same-value write (`wm density 382`) was refused with
  `SecurityException: Must hold permission android.permission.WRITE_SECURE_SETTINGS`. It had been
  on since the prototype's step of 2026-11-11.
- **Not read: a journal export's `# app` line.** It needs the app operated by hand.

This section had been marked stale on 2026-10-15: builds had been installed since its previous
reading and none was recorded. That reading, from the journal export of 2026-09-14, found
`listener.*` lines and `fcm.notification.audio` lines with `elevatedSpanMs`, and no
`fcm.notification.alert_audio` line: a build of the diagnostics branch **with the notification
listener and without the fallback**, reporting `versionCode 7` and `versionName 5.5.0`.

An earlier version of this section said that from 5.5.1 on builds are told apart by their
number. That was wrong. Three sets of 5.5.1 artifacts were built from three commits, all
reporting `versionName 5.5.1` and `versionCode 8`, and nothing on the device, in the journal
export or in the APK told them apart. A version number is shared by every build of a release.

From the commit that adds `BuildIdentity`, every build carries its commit. The login screen
reads `Version 5.5.1 (build 8, abc1234)`, and the journal export header has a line
`# app 5.5.1 (8) abc1234`. A `+` after the commit means the tree the build came from had
uncommitted or untracked changes, and `unknown` means the build could not read git at all.
Record the installed candidate here with the date and that commit. An `alert_audio` line in
the journal and the absence of `listener.*` lines still confirm, from the other side, that a
candidate is a 5.5.1 build.

**A build taken from a pull request's branch is recorded with a tag and the pull request's
number, beside its commit.** The squash merge does not keep that commit on `main-v5`, so
`git log main-v5` never reaches it. Put a lightweight tag on the tested commit, named
`device-test/<versionName>-<versionCode>-<commit>` as in `device-test/5.5.1-dev-8-c1380af`,
push it, and confirm it with `git ls-remote --tags origin` before writing the record: a tag
only in the clone that made it is not a record. Push it before the pull request merges, while
its branch still reaches the commit. Write the number beside it, as the dev entry above does.
The two are not redundant: the tag is how the commit is retrieved, the number is where the
build came from, which a tag name carries badly. The commit is in the tag's name because a
version and a build number are shared by every build of a release: `86eab10`, the dev build
before #86, has 5.5.1 and build 8 in its `app/build.gradle.kts` too, so a name without the
commit would already have collided once. A record written inside a pull request cannot carry
that pull request's own squash commit: its identifier does not exist until the merge has
happened and a squash merge cannot edit its own tree, so writing it in would always cost a
second commit after the fact - the bookkeeping #61 removed.

Why the tag: a pull request's number points at a record GitHub keeps, `refs/pull/<n>/head`, and
nothing in this repository can check that GitHub still keeps it, while a tag is in the log
itself. And a tag can be made only while something still reaches the commit, so it is made at
the device test: a tag kept back as the fallback for a lost pull ref could be applied only
after that loss, when nothing might reach the commit to put it on, and a fallback that can
only be applied after the loss is not a fallback. The cost is one tag per device test, a few
per release.

Pull request #87 first proposed the number alone, with a tag only as the fallback should the
pull ref ever be gone, and was changed before it merged. The number alone left the only way
to the commit outside this repository, in a copy of the log that GitHub keeps, which is the
case `AGENTS.md` means by "The log cannot disagree with itself; a copy of it can." And the
fallback could only be applied after the loss it was meant to cover, when nothing might reach
the commit any more to put a tag on it. Without this reason the tag reads as bookkeeping that
repeats the number, and the next pass removes it.

The pull ref stays as a second path, no longer the only one: `git fetch origin pull/<n>/head`,
the commit being that ref or one of its ancestors (`c1380af` is the parent of #86's last head,
`d0a984c`). That GitHub keeps such refs after a merge is known rather than measured; what was
measured is that `refs/pull/86/head` existed on 2026-10-19.

**The example itself is in the weaker state.** On 2026-10-23, after #89 merged, no ref in the clone
reached `d0a984c`: it lived only in GitHub's `refs/pull/86/head`, read that day - the dependency the
tag moved this rule away from. It is not a defect: it was never a recorded build, and `c1380af`, the
device build of that round, has its own tag and resolves. The example still explains the mechanism if
its command one day returns nothing, so it stays; whoever next changes this section should know it
rather than find it again.

Update this section from the device, not from intent.
