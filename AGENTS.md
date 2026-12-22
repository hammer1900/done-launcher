# Done — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process)
are in [`../AGENTS.md`](../AGENTS.md). They are not repeated here.

Test phone access — the phone is on Wi-Fi (not USB), `adb devices` starts
empty, and the SDK adb must be pinned — read
[`../phone-access.md`](../phone-access.md) before saying there is no device.

## Identity

- Done (formerly Still) is an independent, text-first Android home screen
  (pure black, white type, thin line icons): unlock, do the thing you came for,
  done.
- Product display name / listing name: **Done** / **Done Launcher**.
  User-facing strings were renamed Still → Done on 2026-12-21; internal
  identifiers and resource keys keep `still` (e.g. `StillApp`,
  `still_licence`). Package/namespace `io.github.hammer1900.done` (renamed
  from `io.github.hammer1900.still` on 2026-12-22; see `docs/state.md`).
- Repo: <https://github.com/hammer1900/done-launcher> (renamed from
  `hammer1900/still`; old slug redirects) · Licence: **GPL-3.0-or-later** ·
  minSdk 28, compile/target SDK 36.
- Current release: `v1.0.0` (versionCode 2), signed GitHub latest release
  under package `io.github.hammer1900.done`. `v0.5.0-beta.1` (versionCode 1,
  old package `io.github.hammer1900.still`) is kept untouched as a
  historical superseded pre-release; see `docs/state.md`.

## Status

Stable `v1.0.0`: feature-complete; future releases are fixes and polish when
problems are found — no feature bloat. `v1.0.0` is published as the GitHub
latest release (`io.github.hammer1900.done`); `v0.5.0-beta.1` remains as a
superseded pre-release for reference (no in-place upgrade between packages).
Detail, decisions and verification debt: [`docs/state.md`](docs/state.md);
release records: [`docs/releases/v1.0.0.md`](docs/releases/v1.0.0.md) and
[`docs/releases/v0.5.0-beta.1.md`](docs/releases/v0.5.0-beta.1.md).

## Grill policy

- Per `../AGENTS.md` (user instruction 2026-12-10): no local grill agents.
  Two web-only grillers — Qwen (domain/UX/scope) and DeepSeek
  (build/Android-mechanics). Prompts are dropped in chat, self-contained (they
  have no repo access: same context block, per-agent job card); the user
  couriers prompts and pastes answers back. Run only when the user explicitly
  asks.
- The local skill's moves live in the prompt template, not in agents: ask the
  whole frontier in one round, recommendations in ❓/➡️ form worded so "yes"
  accepts, facts verified locally against the repo (never taken from the web
  on faith), decisions left to the user. The rounds loop runs here: prompt →
  pasted answers → local reconcile (keep what's solid, push back with
  evidence) → decisions recorded in `docs/state.md` (+ glossary/ADRs as
  touched) → next round. All local work and all building stays here.

## Build and verify

- Stack: Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle
  8.14.7 wrapper, compile/target SDK 36, **minSdk 28**, JDK 21 running Gradle
  with Java/Kotlin target 17, single `:app` module.
- Prereqs: JDK 21, Android SDK platform 36 + build-tools 36, and
  `local.properties` with `sdk.dir`.
- Green gate: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`
  (current: 62 JVM tests, lint 0 errors/8 existing warnings).
- APK: `app/build/outputs/apk/debug/app-debug.apk`.
- A signed `assembleRelease` needs the signing material below; without it the
  release variant is unsigned. Delete `app/build/outputs/apk/release/` first:
  the signed and unsigned output share `app-release.apk`.
- Persistence: Preferences DataStore only, schema version 6 (no Room/
  WorkManager/OkHttp/material-icons-extended). Contract and migration rules:
  `docs/v2-persistence.md`; corruption fallback empties settings. Notes use
  separate app-private `filesDir/notes.json` with atomic writes and never
  silently wipe.
- Manifest: one exported `MainActivity` with HOME/DEFAULT and LAUNCHER filters
  (`singleTask`, `stateNotNeeded`, `excludeFromRecents`); `<queries>` for
  MAIN/LAUNCHER + dialer/settings/camera/smsto intents; permissions `INTERNET`,
  `ACCESS_COARSE_LOCATION`, `PACKAGE_USAGE_STATS`, `SET_WALLPAPER`,
  `REQUEST_DELETE_PACKAGES`; in-process `ScreenLockService` accessibility
  service (`canRetrieveWindowContent=false`, `isAccessibilityTool=false`,
  events scoped to Still). No `QUERY_ALL_PACKAGES`; no device-admin receiver;
  `allowBackup=false`, `fullBackupContent=false`, empty extraction rules.
- Weather uses keyless Open-Meteo with coarse location rounded to 0.1°; cache
  stores temperature/WMO code/fetch time only. Screen time merges
  `UsageEvents` foreground intervals excluding Still. Only weather leaves the
  device.

## Test phone and screenshots

- Phone pass hygiene — TECNO KJ6 colour-correction shortcut (owner,
  2026-12-18). First thing on every phone touch: record the current
  accessibility shortcut state, then turn off TECNO's colour-correction
  floating shortcut (the pencil icon, an Accessibility floating button
  targeting `com.android.server.accessibility/Daltonizer`). It sits over
  top-right app controls and can turn the whole screen grayscale, so never
  test or screenshot with it on. Save the original values, then:
  `settings get secure accessibility_button_targets` (expect
  `com.android.server.accessibility/Daltonizer`) and
  `settings get secure accessibility_button_mode` (expect `1`); clear the
  target with `settings delete secure accessibility_button_targets`. Confirm
  `accessibility_display_daltonizer_enabled=0` and that the SystemUI
  `NAVIGATION_BAR_PANEL` overlay window is gone. When the phone work is done,
  restore the shortcut exactly as it was:
  `settings put secure accessibility_button_targets com.android.server.accessibility/Daltonizer`
  (and the saved mode, normally `1`). Leave the phone as found.
- **Agent stay-awake over adb — no Coffee/tile app needed (verified
  2026-12-22, TECNO KJ6 Android 13).** For long agent-driven phone sessions
  (builds/installs, UI flows, screenshot passes): leave the phone **unlocked**,
  face up and untouched, record the current timeout
  (`settings get system screen_off_timeout`, normally `30000`), then raise it:
  `settings put system screen_off_timeout 3600000` (1 h in ms). Verified live:
  unlocked + untouched stayed `mWakefulness=Awake` at every 15 s sample for
  3 minutes. **Locked is different:** secure-locked and woken by shell, HiOS
  ignores the timeout and forces sleep in ~5 s (`Dozing` ~6 s, `Asleep` ~8 s,
  proximity/face-down ruled out), and `svc power stayon` does nothing while
  unplugged (`mIsPowered=false`) — adb cannot dismiss a secure lockscreen, so
  if the phone locks mid-session the owner must unlock it. While plugged in,
  `svc power stayon usb` is the tethered alternative. At session end, restore
  the recorded timeout (and `svc power stayon false` if it was changed); if a
  previous session died leaving `3600000` behind, restore `30000` instead and
  say so. Never leave the raised timeout behind.
- Any screenshot is cropped to the app window before it is kept, shown or
  pasted (no status bar or navigation bar). Never capture real personal
  content: use generated demo data. Full screenshot rules: `../AGENTS.md`.

## Assurance policy — owner decision 2026-12-17

This permanently supersedes the 2026-12-15 exhaustive device-matrix gate. The
exhaustive API × width × font grid is retired; do not reopen it. "Confidence"
means only: these checks passed on this configuration on this artifact — never
a claim about untested devices, versions, locales or assistive tech.

- Every change: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`
  green (JVM tests + build checks). A rendering defect closes only with dated
  screenshots on the configuration that reproduced it; a JVM test alone never
  closes one.
- Before every GitHub release, tag or Orion submission/update, run the release
  smoke on the signed release artifact with default x86_64 emulator images
  (`-gpu software`; never AOSP ATD, which renders blank): API 28 (minSdk
  floor), 33 (baseline), 35 (Android 15 edge-to-edge), 36 (target). Record
  each image build fingerprint. Flow: clean install → launch → core flow
  (Setup, Home, drawer/search, Settings, Notes/swipes) → error/read-only
  notices → system bars/insets. One force-stop/relaunch keeps stored data.
  Install over the exact published previous GitHub artifact with seeded
  older-schema data (migrates / intact); verify the signing cert matches the
  published key; check the release manifest still has `allowBackup=false` and
  only the expected permissions (`INTERNET` is expected for keyless weather).
  Use the same signed artifact/key for GitHub and Orion, or document in both
  listings that switching sources requires an uninstall and loses stored data.
- Layout canary, part of the release record, on API 28 and API 35: 320dp
  portrait, 200% font, worst-case content; 800dp landscape at 1.0; one
  rotation mid-flow on API 35.
- Phone-only evidence, never closed by an emulator: hardware legibility, OEM
  cutouts/gesture-nav conflicts, OEM keyboard/IME resize and pan, touch feel,
  and the app's manual visual matrix. Until a real phone pass exists,
  `docs/state.md` lists these as dated baseline debt; no listing claims "works
  on other devices", "tested on Android 8–16" or "accessible". Permitted:
  "Requires Android 8.0 or newer" (or the real minSdk), plus actual
  emulator/phone evidence once a release record exists.
- Change-forced checks (block release until done): fonts/text/Canvas/day
  labels/icons → floor+35 320dp/200% canary; insets/system bars/edge-to-edge/
  navigation mode → 35+36 inset pass and a physical phone gesture-nav pass (no
  exception: block without a phone); text input/keyboard → emulator keyboard
  pass at 1.0 and 2.0, plus phone OEM keyboard when available; storage/schema/
  codec → seeded old/new/corrupt/empty fixtures, update-with-data, read-only
  and corrupt notices (debug-build injection is acceptable; record the
  release-build limitation); visual UI change → refresh store screenshots if
  visible.
- TalkBack / screen-reader passes are not a gate (owner decision 2026-12-19):
  do not require one and never claim accessibility in listings. Accessible
  labels and content descriptions remain normal code hygiene, not a release
  gate.
- Exceptions are per release, dated, scoped to one previously-passed check,
  and name the residual user-visible risk and forcing trigger;
  never-verified checks are baseline debt, not exceptions. No auto-renewal
  past two releases without dated owner re-acceptance.
- One dated record per tag/store update lives in `docs/releases/vX.Y.Z.md`:
  commit, signed artifact SHA-256 and size, previous published version,
  versionCode/versionName, emulator fingerprints, checks and results,
  screenshots, failures, exceptions and owner sign-off. Tag only after the
  record exists. One record covers GitHub and Orion.
- A newly found defect is reproduced on its configuration, given a targeted
  regression test plus the nearest API/width check, fixed, and the policy is
  not widened without owner authorization. Only a dated owner decision in the
  app's `docs/state.md` changes this policy; sessions execute it and do not
  re-derive it.

## Signing

- Keystore convention: `~/.android/<app>.jks`, secrets in
  `~/.android/<app>-signing.properties` (chmod 600). For Done the existing
  files are `~/.android/still.jks` and
  `~/.android/still-signing.properties` (keys `storeFile`, `storePassword`,
  `keyAlias`, `keyPassword`); the `still` path was kept during the rename.
  Created 2026-12-21; back it up.
- The build reads the properties file only if it exists; without it the
  release variant is unsigned. That is what F-Droid wants. Do not invent a
  key to "fix" that.
- Never generate, replace or export a release key without asking. Losing it
  means the app can never be updated, only uninstalled and reinstalled.
- Verify a signed release with `apksigner verify --print-certs`; the cert is
  `CN=Done Launcher, O=hammer1900, C=US`.

## Release

1. Bump `versionCode` and `versionName` together in `app/build.gradle.kts`.
2. Create the dated release record `docs/releases/vX.Y.Z.md` and tag only
   after it exists. One tag per release; a tag is immutable once pushed.
3. Tag one tag by name; never `git push --tags`:

   ```sh
   git tag -a vX.Y.Z -m "Done X.Y.Z"
   git push origin vX.Y.Z
   ```

4. Build the signed release, verify it (`apksigner verify --print-certs`
   prints `CN=Done Launcher`), and create the release with the APK attached
   (`app/build/outputs/apk/release/app-release.apk`). Never attach an unsigned
   or debug APK.

The old package `io.github.hammer1900.still` beta cannot be updated in place
by a build under `io.github.hammer1900.done`; they are separate Android
identities with the same signing key.

## Store channels

- **Website:** GitHub Pages from `website/` via
  `.github/workflows/pages.yml` (expected URL
  `https://hammer1900.github.io/done-launcher/`; enable Pages → Source:
  GitHub Actions in repo settings). Marketing assets and screenshot sources
  live in `docs/marketing/`; the Home marketing shot uses generated demo
  time/weather over the real v1.0.0 capture — originals stay in
  `docs/design/verification-release-v1.0.0/`.
- **GitHub releases:** live, `v1.0.0` latest stable
  (`io.github.hammer1900.done`). `v0.5.0-beta.1` pre-release (old package
  `io.github.hammer1900.still`) is kept untouched as historical/superseded.
- **Orion:** not submitted yet; `releaseKeyword` must be `"apk"`. A GitHub
  release does not submit it and needs no Orion action. Process and JSON
  template: `../store-submission.md`; cross-app rules: `../AGENTS.md`.
  Submission/edit only with an explicit ask.
- **F-Droid / Google Play:** not attempted.

## Code map

- `MainActivity.kt` — edge-to-edge single activity; new HOME intents reset
  overlays.
- `ui/LauncherController.kt` — state, navigation (`StillScreen`), DataStore
  actions, package refresh/cleanup, permission checks, weather/screen-time
  loops, wallpaper/font/alignment/shortcut settings.
- `ui/HomeScreen.kt` — Left/Center/Right Home; clock/date/battery, weather/
  screen time, clock/date/weather taps to system apps, Home apps, Right
  shortcuts (56dp slots aligned to app rows) + Menu button, double-tap lock,
  long-press Launcher settings, swipe-up drawer; long-press Home app/shortcut
  cards (`HomeActionDialogs.kt`), Replace picker (`ReplacePickerScreen.kt`).
- `ui/DrawerScreen.kt` — searchable app list with lone-match auto-launch
  (Settings › Apps toggle), restored Chips/None category view (List
  hidden/legacy), drawer ⋮ settings card, long-press app action card;
  `DrawerDialogs.kt` floating app card / inline rename / drawer settings card;
  `FloatingCard.kt` shared card/field/checkbox primitives; `Reorder.kt`
  shared drag-grip reorder with accessibility Move up/Move down actions;
  `CategoriesScreen.kt` drag-reorder categories editor, members-first category
  apps, per-category manual order and inline category rename/delete.
- `ui/LauncherSettingsScreen.kt` (unified Settings + search),
  `ShortcutSettingsScreen.kt` (grip reorder), `SwipePickerScreen.kt`,
  `HomeAppsPicker.kt` (local drag reorder + shared checkbox),
  `ShortcutIconPickerScreen.kt` (searchable `Choose icon` grid/list, shared
  token→drawable/label table in `ShortcutIcons.kt`),
  `HiddenAppsScreen.kt`, `HomeAlignmentScreen.kt`, `WallpaperScreen.kt`,
  `FontLicenceScreen.kt`, `NotesScreen.kt`, `SettingsCommon.kt`
  (floating Choice/Confirm), `SetupScreen.kt` — settings/notes/first-run
  surfaces.
- `ui/StillApp.kt` — routing, font family/size scaling, status-bar visibility
  (hidden on all Still screens when the setting is on; other apps control
  their own), saved settings search query;
  `LineIcons.kt` own Canvas line glyphs (weather/search/back/pencil/bolt)
  plus Phosphor Light shortcut icons (MIT, see `THIRD_PARTY_NOTICES.md`).
- `data/` — `Models.kt` (app/category/font/alignment/shortcut/gesture models),
  `SettingsStore.kt` (schema v6; `StarPromptLogic`), `CategoryCodec`, `CategoryLogic`,
  `CategoryOrderCodec` (`category_app_orders`),
  `ShortcutCodec`, `GestureCodec`,
  `AppPrefsCodec`, `NotesStore` (`notes.json` codec/atomic file store),
  `SettingsSearch`, `MiniJson`, `HomeFormatters`, `ScreenTimeCalculator`.
- `system/` — `ScreenLockService`, `UsageStatsReader`, `LocationProvider`,
  `WeatherRepository`, `PackageResolver`, `WallpaperHelper`, `WallpaperMath`.
- `docs/strings.md` / `docs/strings-v2.md` — copy decks; every user-visible
  string/state must exist in `res/values/strings.xml` rather than hard-coded.
- Tests: `app/src/test/java/io/github/hammer1900/done/`.

## Known traps

- **Old beta package vs current source:** `v0.5.0-beta.1` installs use
  `io.github.hammer1900.still`; v1.0.0 builds use `io.github.hammer1900.done`.
  They do not update in place and old app data is not carried over (same
  signing key). Keep historical docs/releases/v0.5.0-beta.1.md as-is.
- Internal code identifiers and resource keys still say `Still`/`still`
  (`StillApp`, `STILL_REPO_URL`, `still_licence`, `still-signing.properties`);
  do not rename them casually — copy was renamed, internal names were kept.
- Signed and unsigned release APKs share `app-release.apk`; delete
  `app/build/outputs/apk/release/` before the signed build and verify
  `apksigner` prints `CN=Done Launcher`.
- Status-bar setting hides it on every Done screen; other apps keep their own.
  Check insets/system bars on API 35+36 and on the physical phone before
  release.
- Weather needs `INTERNET` and `ACCESS_COARSE_LOCATION`; this is expected, not
  a manifest leak. Screen time needs `PACKAGE_USAGE_STATS`; uninstall
  confirmation needs `REQUEST_DELETE_PACKAGES`.

## Do not

- Add ads, tracking/analytics, accounts, subscriptions, data collection, or
  new feature bloat; update and polish the near-complete feature set.
- Add permissions or network access beyond the documented set without asking.
- Copy code, assets, icons, fonts, category data, brand marks or string copy
  from other launchers (clean-room). Bundled Poppins stays unmodified under
  SIL OFL 1.1 with its licence text and attribution; do not relicense the font
  files under GPL. Keep GPL-3.0-or-later and SPDX headers on source files;
  third-party notices in `THIRD_PARTY_NOTICES.md`.
- Hard-code user-visible strings/states outside the copy deck and
  `res/values/strings.xml`; forbidden in user-facing copy: unrelated competitor
  brand names.
- Change persistence schema without updating `docs/v2-persistence.md` and
  adding migration/codec tests.
- Commit keystores, signing properties, APKs/AABs or secrets.
- Push, tag, publish a release, or submit/edit a store listing without explicit
  maintainer consent; tag only after a signed release build and dated record
  are verified.
