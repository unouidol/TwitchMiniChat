# Release notes for 5.7.1

**This is the body of the `v5.7.1` release, as Federico approved it on 2026-12-04 and as it was
published that day.** The release body is everything between the two markers below, published
exactly as it stands. Nothing outside the markers belongs in the release.

**The two checksums** are those of R. R was built on `nbpromec1` from `main-v5` at `f113c9b`,
with a clean tree, and verified on 2026-12-04. It was then installed over the published 5.7.0 on
the test phone. The checksums were not taken from a rebuild. `f113c9b` has the same `app/` tree as
`37744e4`, the commit the dev device round ran on (`docs/manual-plan-5.7.1.md`, *Results*).

**What it was written from.** The pull requests merged on `main-v5` since `v5.7.0`, read on
2026-12-04: `git log --first-parent v5.7.0..main-v5`, up to `a0bbba4` (#161). For users, that is
#158 (the update dot and "What's new") and #159, #160 and #161 (Starters and Legendaries). #157 is
documentation only. The strings quoted in bold are those in `app/src/main/res/values/strings.xml`
at `a0bbba4`. The privacy sentences follow the bundled `privacy.html` at `a0bbba4`, dated
2026-12-03. The server side of #161, tmc-backend #15, is deployed (Federico's account, 2026-12-04).

**Rulings that still hold:**
- **No speed figures** (Federico's ruling 6, 2026-11-13).
- **The reconnect known issue stays** (Federico's ruling 3, 2026-11-13).

**The "What's new" block.** The first paragraph of *What's new in 5.7.1?* stands between
`<!-- tmc:whats-new -->` and `<!-- /tmc:whats-new -->`, as `AGENTS.md` asks: three sentences,
plain text. On 2026-12-04 `ReleaseWhatsNew.extract`, run on this file's release body in a
throwaway unit test that was not committed, returned the three sentences unchanged, 289
characters, under the 500 the app keeps. Apps from 5.7.1 on read that block from
the latest release and show it in the update window while the release is newer than the installed
version. 5.7.0 and older do not read it, and a 5.7.1 app shows no window for 5.7.1 itself, so in
practice it is shown only through the dev build's test hook, in the device round.

**The in-app update notice has no text of its own for a version.** The "Update available" page
and window read "Twitch Mini Chat %1$s is available." (`welcome_update_notice`), with the version
taken from the `releases/latest` tag, and the page after an update reads "Welcome to Twitch Mini
Chat %1$s" (`welcome_title_updated`), with the installed `versionName`. So 5.7.1 needs no change
there.

**The 5.7.0 known issues, checked against the code at `a0bbba4`.** Each check reads the file list
of `git diff v5.7.0..main-v5 -- app/src/main`. None of this was run.
- **Kept: the player's mute is not remembered; the chat can be squeezed; rotating hides the
  stream.** No stream player file changed. `fragment_chat.xml` changed only to put the update dot
  over the Safety & Privacy icon: the icon is wrapped in a `FrameLayout` of the same 48 dp height,
  and the dot is a 12 dp view over its corner. `fragment_login.xml` changed only to put the dot
  over the Safety & Privacy button, in a `FrameLayout` around it; the chat is not on that page.
- **Kept: an alert may play its sound twice.** `MyFirebaseMessagingService.kt`,
  `NotificationAlertFallback*.kt` and `pcg/PcgNotification*.kt` did not change.
- **Kept: a few messages briefly missing after a reconnect.** No `HistoryBackfill*` file and no
  `BackendHistoryClient.kt` changed.
- **Kept: with a larger font size, some messages can still be cut short.** #124 is still open.
- **Kept: "Could not remove this account." then "Account removed".** #126 is still open.
  `AccountProfileRemovalController.kt` gained one line: it clears the new Starters and Legendaries
  store with the account's other local data.
- **Added: a Pokédex with nothing missing is not saved.** `pcg_pokedex_categories_empty_list`
  refuses an empty reading (decision D7 of 2026-12-03), because an empty list cannot be told apart
  from a page still loading.
- **Added: the accounts page has no room for the account list in landscape** (Federico's report
  and ruling, 2026-12-04, in the 5.7.1 device round). On the test phone, dev build at `37744e4`,
  landscape 2400×1080, a UI dump of the accounts page had no `recyclerAccounts` node, the Terms of
  Use button cut at the screen's edge and no version line. `fragment_login.xml` is a vertical
  `LinearLayout` with no scrolling container, and the list takes only the height left over. That
  layout is not new: #158 only wrapped the Safety & Privacy button in a `FrameLayout` with the same
  margin, so 5.7.0 has it too. That is read from the code, not run on 5.7.0. A fix is left for a
  later release.

<!-- release body begins -->
## What is Twitch Mini Chat?

Twitch Mini Chat (TMC) is an Android app that combines a lightweight Twitch client with companion tools for the Pokémon Community Game (PCG) extension, built for people who use several accounts at once.

## What's new in 5.7.1?

<!-- tmc:whats-new -->
Update Pokédex now also reads your Starters and Legendaries, so the catch panel and the missing-dex alerts cover them, in time for event spawns. A dot on Safety & Privacy now tells you when an update is out, with what's new. The Privacy Policy is updated, so the terms screen appears once.
<!-- /tmc:whats-new -->

It installs over your current version and keeps your accounts and settings.

**Starters and Legendaries**
- **Update Pokédex reads them.** In the PCG Pokédex, on the Main Dex, set the filter to **Starters**, **Legendaries**, or both, with **Spawnable** and **Obtained** off and the search box empty, then press **Update Pokédex**. TMC saves which of them you are missing and shows "Pokédex saved and sent for alerts: Starters. Missing: N." Each update replaces only the categories it read. Spawnable only works as before.
- **The catch panel covers them.** After that update, a starter or legendary you have shows **Dex entry: Registered**, and Repeat Ball can be suggested for it; one you are missing shows **Dex entry: Missing**. Until you update a category, its Pokémon still show **Dex entry: Unknown**.
- **Missing-dex alerts cover them.** With **Notify only missing dex entries spawns** or **Notify missing dex entries spawns and A tiers** on, you are alerted when a starter or legendary you are missing spawns, which matters most during events.
- If the list cannot be sent, TMC keeps it on this phone and says so: "It could not be sent for alerts. Press Update Pokédex again later."

**Updates**
- **A dot on Safety & Privacy** (the icon on the chat page and the button on the accounts page) appears when a newer version is out. Tap it to see what's new and **Download update**. It goes away once you update.
- **TMC checks for updates more often:** also when you open it from a spawn alert, and when you come back after an hour or more. It still checks at most once a day.

**Privacy and your data**
- **The Privacy Policy (2026-12-03) is updated.** It says that when you tap Update Pokédex, the list of Pokémon missing from your Pokédex, in the categories you filtered it to (Spawnable, Starters, Legendaries), is sent to the TwitchMiniChat server, with your account's identifier and Twitch username, and, for Starters and Legendaries, the time it was read. Because of this, **the terms screen appears once** after the update.

## Known issues

- **A mute you set in the player is not remembered.** After you hide and show the stream, or switch channel, the stream plays with sound again.
- **The chat can be squeezed.** In landscape, or with the stream and the keyboard both open, the chat gets very little room. Holding the phone upright with the stream hidden gives it its full height.
- **Rotating the phone hides the stream.** Tap **Show stream** again.
- When a Pokémon you are missing spawns for several of your accounts at once, you get one alert per account, as intended. Now and then one of those alerts may play its sound twice. It is harmless. It was not fixed in this update.
- Right after the chat reconnects, a few messages may be briefly missing. They appear when you switch to another account and back.
- **With a larger font size, some messages can still be cut short.** On Android 12 and later, the short message that appears at the bottom of the screen after an erase, or after a login that could not be saved, can be cut off after two lines.
- **Removing an account can show "Could not remove this account." and then "Account removed".** This is rare: it needs the removal to fail on the phone while the TMC server cannot be reached. The account's data on this phone are deleted either way. If the account is no longer in your list, it is removed, and TMC keeps trying to switch its alerts off on its own, as the dialog says. If it shows up in your list again later, it was not removed: its alert settings are back to their defaults, and its alerts may keep arriving. Remove it again while you have a network connection.
- If you already have every Pokémon in the categories you filtered (for example every Starter), Update Pokédex saves nothing for them and says so, because an empty list cannot be told apart from a page still loading. Their Dex entry then stays Unknown.
- **In landscape, the accounts page has no room for the account list.** Hold the phone upright to see and switch accounts.

## What to download

- For almost every modern Android phone: `TwitchMiniChat-Android-arm64-v8a.apk`
- Only for older 32-bit phones: `TwitchMiniChat-Android-armeabi-v7a.apk`

Requires Android 8.0 or later. SHA-256 checksums are in `SHA256SUMS.txt`:

```
b4620bcd63bfc7fa8ae2907ffed21703706724d7026ed59fd2b9d48c8f056100  TwitchMiniChat-Android-arm64-v8a.apk
faa3df30437325ad6ebc695074a47d1e94cc81a7f03aef295e0990d65e0cc5ac  TwitchMiniChat-Android-armeabi-v7a.apk
```

## How to install

1. Download the APK on your phone.
2. If Android asks, allow your browser or file manager to install unknown apps.
3. Open the APK from your Downloads folder and tap **Update** (or **Install** on a first install). Your accounts and settings are kept.
4. On first opening after the update, accept the terms once more, and the welcome page follows.

## How to use

Sign in with Twitch to use the chat, then sign in again inside the app to open the PCG extension. The two logins serve different purposes: one connects the chat, the other the extension.

## Source code

The complete source code is in this repository. This release is under the `v5.7.1` tag.

## Disclaimer

TMC is an independent, unofficial project with no affiliation to Twitch or the Pokémon Community Game, which belong to their respective owners. TMC never catches automatically: every chat command or gameplay action is triggered by you, one tap at a time.

## Contacts

- For bug reports, feedback or suggestions, join the [TMC Discord server](https://discord.gg/E8yRUp2MBK)
- You can also find me on Twitch: [twitch.tv/unouidol](https://www.twitch.tv/unouidol)
- Business inquiries: unouidol.interactive@gmail.com
- [Privacy Policy](https://unouidol.github.io/tmc/privacy.html) · [Data Deletion](https://unouidol.github.io/tmc/data-deletion.html)

<!-- release body ends -->
