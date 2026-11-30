# Release notes for 5.7.0

**This is the body of the `v5.7.0` release, as Federico approved it on 2026-11-30 and as it was
published that day.** The release body is everything between the two markers below, published
exactly as it stands. Nothing outside the markers belongs in the release.

**The two checksums** are those of R, built on `nbpromec1` from `main-v5` at `059a8d3` with a
clean tree, verified on 2026-11-30, and installed over the published 5.6.1 on the test phone
(`docs/manual-plan-5.7.0.md`, *Results*). They were not taken from a rebuild.

**What it was written from.** The pull requests merged on `main-v5` since `v5.6.1`, read on
2026-11-30: `git log --first-parent v5.6.1..main-v5`, up to `834473b` (#152). For users, that is
#134, #137 and #138, #146 and #148, #145, #147 and #149 (F3), #150 and #151, and #152. The
others are documentation only. The strings quoted in bold are those in
`app/src/main/res/values/strings.xml` at `834473b`. The privacy sentences follow the bundled
`privacy.html` and `data_deletion.html`, dated 2026-11-30 and 2026-11-26. The privacy page's
date moved on 2026-11-30, when its registration sentence began to name the app version: #155
`6188e4c`, merged after `834473b`. For that change the user-facing text here changed in two
places, both in the paragraph on the policies: the two dates, and one sentence added at its end,
"The Privacy Policy also says that alert registrations now include the TMC version installed."

**Rulings that still hold:**
- **No speed figures** (Federico's ruling 6, 2026-11-13).
- **The reconnect known issue stays** (Federico's ruling 3, 2026-11-13).

**The in-app update notice has no text of its own for a version.** The "Update available" page
reads "Twitch Mini Chat %1$s is available." (`welcome_update_notice`), with the version taken
from the `releases/latest` tag, and the page after an update reads "Welcome to Twitch Mini Chat
%1$s" (`welcome_title_updated`), with the installed `versionName`. So 5.7.0 needs no change there:
the tag `v5.7.0` and `versionName` 5.7.0 fill both.

**The 5.6.1 known issues, checked against the code at `834473b`.** Each check reads the file list
of `git diff v5.6.1..main-v5 -- app/src/main`. None of this was run.
- **Kept: the player's mute is not remembered; the chat can be squeezed; rotating hides the
  stream.** No stream player file and no chat layout changed. The layouts that changed are
  `activity_pcg.xml`, `dialog_quick_catch_presets.xml` and `dialog_terms_gate.xml`.
- **Kept: an alert may play its sound twice.** `MyFirebaseMessagingService.kt`,
  `NotificationAlertFallback*.kt` and `pcg/PcgNotification*.kt` did not change. The
  `PcgProfileAlert*` files that changed hold the alert settings and their confirmation, not the
  path that plays an alert.
- **Kept: a few messages briefly missing after a reconnect.** No `HistoryBackfill*` file and no
  `BackendHistoryClient.kt` changed.
- **Kept: with a larger font size, some messages can still be cut short.** #124 is still open.
- **Kept: "Could not remove this account." then "Account removed".** #126 is still open. F3 moved
  the account's removal and its answer under one lock (#147), and its pull request lists the
  removal's order among what is preserved.

<!-- release body begins -->
## What is Twitch Mini Chat?

Twitch Mini Chat (TMC) is an Android app that combines a lightweight Twitch client with companion tools for the Pokémon Community Game (PCG) extension, built for people who use several accounts at once.

## What's new in 5.7.0?

5.7.0 reads your Alt Dex, adds optional alerts for the Alt Dex forms you are missing, and makes the catch panel and the alert bell more accurate. It installs over your current version and keeps your accounts and settings.

**Alt Dex**
- **New button: Update Alt Dex.** In the PCG Pokédex, switch to Alt Dex, turn the Obtained filter off, and press **Update Alt Dex**. TMC saves on this phone which Alt Dex forms you have not obtained yet. Nothing is sent to chat or to PCG. While the Alt Dex is shown, **Update Pokédex** is not available.
- **The catch panel shows a Form line** for a spawn that is an Alt Dex form: **Form: Obtained**, **Form: Not obtained**, or **Form: ?** when no Alt Dex update has told TMC yet.
- **Missing Alt Dex form alerts (optional).** They are off by default. To turn them on for an account, open **PCG notifications** with the bell, tick **Enable Missing Alt Dex form alerts** and press OK. While they are on, TMC sends the TwitchMiniChat server the list of Alt Dex forms that account is missing, once when you turn them on and after each **Update Alt Dex**, so that it can alert you when one spawns. While they are off, nothing about your Alt Dex is sent. If you turn them on before your first Alt Dex update, TMC tells you to press **Update Alt Dex** first.

**Catch panel**
- **Base forms that PCG names with their form are now recognized,** such as "Deerling (Spring)", "Vivillon (Meadow)" or "Minior (Meteor)". They now show their tier and, once you have used **Update Pokédex**, **Dex entry: Registered** or **Missing**, where they used to show **Unknown**. The panel keeps the name the chat gave.
- **Starters and legendaries no longer show Dex entry: Registered by mistake.** **Update Pokédex** reads the Spawnable list only, so for a starter or a legendary that list cannot tell. Such a Pokémon now shows **Dex entry: Unknown**, or **Missing** if it is listed as missing, and Repeat Ball is no longer suggested for it.

**Alerts**
- **The bell shows the alerts that are actually on.** It is on when at least one alert is on for the account, and dimmed when every alert is off, also after you restart the app. Screen readers hear which alerts are on, or "No standard spawn alerts".
- **Alert settings stay in step with the server more reliably.** Sometimes TMC has to finish a change in the background, for example switching off the alerts of an account you removed while offline. That work no longer runs twice at once, and no longer clashes with signing in again, removing an account or erasing this phone's data.

**Privacy and your data**
- **The Privacy Policy (2026-11-30) and the Data Deletion page (2026-11-26) are updated.** They say what Missing Alt Dex form alerts send while they are on, and when the server deletes that list: once no device has them on for the account, or when you delete your data. Because of this, **the terms screen appears once** after the update. The Privacy Policy also says that alert registrations now include the TMC version installed.

## Known issues

- **A mute you set in the player is not remembered.** After you hide and show the stream, or switch channel, the stream plays with sound again.
- **The chat can be squeezed.** In landscape, or with the stream and the keyboard both open, the chat gets very little room. Holding the phone upright with the stream hidden gives it its full height.
- **Rotating the phone hides the stream.** Tap **Show stream** again.
- When a Pokémon you are missing spawns for several of your accounts at once, you get one alert per account, as intended. Now and then one of those alerts may play its sound twice. It is harmless. It was not fixed in this update.
- Right after the chat reconnects, a few messages may be briefly missing. They appear when you switch to another account and back.
- **With a larger font size, some messages can still be cut short.** On Android 12 and later, the short message that appears at the bottom of the screen after an erase, or after a login that could not be saved, can be cut off after two lines.
- **Removing an account can show "Could not remove this account." and then "Account removed".** This is rare: it needs the removal to fail on the phone while the TMC server cannot be reached. The account's data on this phone are deleted either way. If the account is no longer in your list, it is removed, and TMC keeps trying to switch its alerts off on its own, as the dialog says. If it shows up in your list again later, it was not removed: its alert settings are back to their defaults, and its alerts may keep arriving. Remove it again while you have a network connection.

## What to download

- For almost every modern Android phone: `TwitchMiniChat-Android-arm64-v8a.apk`
- Only for older 32-bit phones: `TwitchMiniChat-Android-armeabi-v7a.apk`

Requires Android 8.0 or later. SHA-256 checksums are in `SHA256SUMS.txt`:

```
c4ca0d1851d011e237a6f11785a2fe0ca75e064091ce7e31c0b857bb67274e9c  TwitchMiniChat-Android-arm64-v8a.apk
a2f4f6999a1b792f63fe3dae6aebbde0fd2c668d597da2f0ec70e8673af4815a  TwitchMiniChat-Android-armeabi-v7a.apk
```

## How to install

1. Download the APK on your phone.
2. If Android asks, allow your browser or file manager to install unknown apps.
3. Open the APK from your Downloads folder and tap **Update** (or **Install** on a first install). Your accounts and settings are kept.
4. On first opening after the update, accept the terms once more, and the welcome page follows.

## How to use

Sign in with Twitch to use the chat, then sign in again inside the app to open the PCG extension. The two logins serve different purposes: one connects the chat, the other the extension.

## Source code

The complete source code is in this repository. This release is under the `v5.7.0` tag.

## Disclaimer

TMC is an independent, unofficial project with no affiliation to Twitch or the Pokémon Community Game, which belong to their respective owners. TMC never catches automatically: every chat command or gameplay action is triggered by you, one tap at a time.

## Contacts

- For bug reports, feedback or suggestions, join the [TMC Discord server](https://discord.gg/E8yRUp2MBK)
- You can also find me on Twitch: [twitch.tv/unouidol](https://www.twitch.tv/unouidol)
- Business inquiries: unouidol.interactive@gmail.com
- [Privacy Policy](https://unouidol.github.io/tmc/privacy.html) · [Data Deletion](https://unouidol.github.io/tmc/data-deletion.html)

<!-- release body ends -->
