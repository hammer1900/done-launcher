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
- Current release: `v1.2.1` (versionCode 6), signed GitHub latest release
  under package `io.github.hammer1900.done`. `v0.5.0-beta.1` (versionCode 1,
  old package `io.github.hammer1900.still`) is kept untouched as a
  historical superseded pre-release; see `docs/state.md`.

## Status

Stable `v1.2.1`: feature-complete for daily use; future releases are fixes,
polish and small focused improvements — no feature bloat. `v1.2.1` is
published as the GitHub latest release (`io.github.hammer1900.done`); it
ships release minification (R8 + resource shrinking, `-dontobfuscate`,
APK 25.6 MB → 3.6 MB) and a FAQ accordion screen, on schema v9 over
v1.2.0 (truthful shared-Home alignment previews, drawer Add to Home
screen, configurable New apps window and custom Review after interval)
and the v1.1.0 drawer round and Review apps.
`v0.5.0-beta.1` remains as a superseded pre-release for
reference (no in-place upgrade between packages). Orion issue #5556 was
withdrawn and closed 2026-12-27 at owner request. **Zapstore:** live since
2026-12-26 as `io.github.hammer1900.done`, indexer-managed (picks up
v1.2.1 / versionCode 6 from the GitHub release). F-Droid and Google Play remain parked.
Detail, decisions and verification debt: [`docs/state.md`](docs/state.md);
release records: [`docs/releases/v1.2.1.md`](docs/releases/v1.2.1.md),
[`docs/releases/v1.2.0.md`](docs/releases/v1.2.0.md),
[`docs/releases/v1.1.0.md`](docs/releases/v1.1.0.md),
[`docs/releases/v1.0.1.md`](docs/releases/v1.0.1.md),
[`docs/releases/v1.0.0.md`](docs/releases/v1.0.0.md) and
[`docs/releases/v0.5.0-beta.1.md`](docs/releases/v0.5.0-beta.1.md).

## Grill policy

- Per `../AGENTS.md` (user instruction 2026-12-10): no local grill agents.
  Two web-only grillers — Claude (build/Android-mechanics) and DeepSeek or
  Qwen (domain/UX/scope). Web models can read the public GitHub repo
  (<https://github.com/hammer1900/done-launcher>), so prompts give repo links
  to source/docs alongside the same self-contained context block and a
  per-agent job card; the user couriers prompts and pastes answers back.
  Every grill prompt must end with: "Answer in English only — no Chinese
  characters anywhere in the reply; DeepSeek and Qwen default to Chinese
  unprompted." Run only when the user explicitly asks.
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
  (current: 106 JVM tests, lint 0 errors/10 existing warnings).
- APK: `app/build/outputs/apk/debug/app-debug.apk`.
- A signed `assembleRelease` needs the signing material below; without it the
  release variant is unsigned. Delete `app/build/outputs/apk/release/` first:
  the signed and unsigned output share `app-release.apk`.
- Persistence: Preferences DataStore only, schema version 9 (no Room/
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

## QA and release

- Follow the tiered QA policy and release order in [`../AGENTS.md`](../AGENTS.md).
  Do not copy the policy here.
- Core flow: Setup → Home → drawer/search → Settings → Notes/swipes.
- Expected permissions: `INTERNET` (keyless weather), `ACCESS_COARSE_LOCATION`,
  `SET_WALLPAPER`, `REQUEST_DELETE_PACKAGES`, `PACKAGE_USAGE_STATS`, plus
  AndroidX's signature `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`;
  `allowBackup=false`.
- Test data: seeded older-schema DataStore (schema v9; migrations in
  `docs/v2-persistence.md`), plus corrupt/empty settings and `notes.json`
  fixtures; generated demo data only for screenshots.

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

- Follow the release order and record format in [`../AGENTS.md`](../AGENTS.md):
  build signed APK → verify → write record → tag → publish. Never attach an
  unsigned or debug APK.
- Bump `versionCode` and `versionName` together in `app/build.gradle.kts`; tag
  `vX.Y.Z`; release APK is `app/build/outputs/apk/release/app-release.apk`.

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
- **GitHub releases:** live, `v1.2.1` latest stable
  (`io.github.hammer1900.done`). `v0.5.0-beta.1` pre-release (old package
  `io.github.hammer1900.still`) is kept untouched as historical/superseded.
- **Orion:** submission issue #5556 opened and withdrawn/closed 2026-12-27 at
  owner request; no open submission. Do not open Orion issues or launch the
  Orion Store client without a fresh explicit owner ask. Process and JSON
  template: `../store-submission.md`; cross-app rules: `../AGENTS.md`.
- **Zapstore:** live since 2026-12-26 as `io.github.hammer1900.done`, 1.2.1
  (versionCode 6), claimed under publisher
  `npub1730u8pqhhdmyd6eu5nvmu38ukepqkvag86gcnwepce72fx3dyqaqjpm7d0`; proof
  expires 2028-12-26; update mode "Let Zapstore publish them for you"
  (indexer-managed). `zapstore.yaml` (explicit icon, screenshots, description
  and tags; no fastlane folder) was committed and pushed to `main` on
  2026-12-27 (`f9f849f`); `zsp check` reports listed and authorized. Signing
  keystore `~/.android/still.jks`. Do not re-run the wizard; new GitHub
  releases reach Zapstore automatically. Keystore files, `.env` and passwords
  stay private (`chmod 600`, gitignored, never commit or print). Playbook:
  `../zapstore.md`.
- **Open Source Play Store:** live since 2026-12-27,
  `https://www.opensourceplaystore.com/app/done-launcher/`; manifest
  `data/apps/done-launcher.json` added to `ForPublicOrg/opensourceplaystore` in
  PR #43 (auto-merged 2026-12-27), stable (no `status: "testing"`, no testing
  badge, not in `/testing/`; latest release is stable v1.2.1, the historical
  `v0.5.0-beta.1` release is not latest so it does not trigger the automatic
  prerelease badge). New GitHub releases are picked up by the site's sync;
  listing edits need a PR (maintainer review) and an explicit owner ask.
  Playbook: `../opensourceplaystore.md`.
- **F-Droid / Google Play:** not attempted (parked).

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
  (Settings › Apps toggle), New chip, floating keyboard button, restored
  Chips/None category view (List hidden/legacy), equal-spaced A–Z rail with
  press-only letter preview and `Alphabet index` toggle, drawer ⋮ settings
  card, long-press app action card;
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
  `HiddenAppsScreen.kt`, `ReviewAppsScreen.kt` (opt-in app review: list,
  `Review after` presets, `Turn off` confirmation, action card,
  usage-access/off/warm-up/empty states), `HomeAlignmentScreen.kt`,
  `WallpaperScreen.kt`, `FontLicenceScreen.kt`, `NotesScreen.kt`, `SettingsCommon.kt`
  (floating Choice/Confirm), `SetupScreen.kt` — settings/notes/first-run
  surfaces.
- `ui/StillApp.kt` — routing, font family/size scaling, status-bar visibility
  (hidden on all Still screens when the setting is on; other apps control
  their own), saved settings search query;
  `LineIcons.kt` own Canvas line glyphs (weather/search/back/pencil) plus
  Phosphor Light shortcut icons (MIT, see `THIRD_PARTY_NOTICES.md`); no
  charging indicator (removed 2026-12-26; status bar is hidden by default).
- `data/` — `Models.kt` (app/category/font/alignment/shortcut/gesture models),
  `SettingsStore.kt` (schema v9), `AppReview.kt` (`ReviewRecord`,
  `AppReviewCodec`, `AppReviewLogic` threshold presets/state/pruning),
  `NewAppLogic`, `DrawerIndexLogic` (A–Z buckets, rail slots/touch mapping),
  `StarPromptLogic`, `CategoryCodec`, `CategoryLogic`,
  `CategoryOrderCodec` (`category_app_orders`),
  `ShortcutCodec`, `GestureCodec`,
  `AppPrefsCodec`, `NotesStore` (`notes.json` codec/atomic file store),
  `SettingsSearch`, `MiniJson`, `HomeFormatters`, `ScreenTimeCalculator`.
- `system/` — `ScreenLockService`, `UsageStatsReader` (today's screen time +
  `sampleLastUsed` for app review), `LocationProvider`,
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

## Agent skills

### Issue tracker

Issues and specs live in GitHub Issues on this repo. See `docs/agents/issue-tracker.md`.

### Triage labels

Canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` at the root and `docs/adr/`. See `docs/agents/domain.md`.
