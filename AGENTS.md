# Still — developer notes

Still is an independent, text-first Android home screen (pure black, white
type, thin line icons). Package/namespace: `io.github.hammer1900.still`.
Licence: **GPL-3.0-or-later** (see `LICENSE`). App label: **Still**.

## Stack & build

- Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle 8.14.7
  wrapper, compile/target SDK 36, **minSdk 28**, JDK 21 running Gradle with
  Java/Kotlin target 17, single `:app` module.
- Prereqs: JDK 21, Android SDK platform 36 + build-tools 36, and
  `local.properties` with `sdk.dir`.
- Green gate: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`
  (current: 26 JVM tests, lint 0 errors/8 existing warnings).
- Persistence: Preferences DataStore only, schema version 2 (no Room/
  WorkManager/OkHttp/material-icons-extended). Contract and migration rules:
  `docs/v2-persistence.md`; corruption fallback empties settings. Notes (v0.4)
  must use a separate local file store with atomic writes and never silently
  wipe.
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

## Code map

- `MainActivity.kt` — edge-to-edge single activity; new HOME intents reset
  overlays.
- `ui/LauncherController.kt` — state, navigation (`StillScreen`), DataStore
  actions, package refresh/cleanup, permission checks, weather/screen-time
  loops, wallpaper/font/alignment/shortcut settings.
- `ui/HomeScreen.kt` — Left/Center/Right Home; clock/date/battery, weather/
  screen time, Home apps, Right shortcuts + Menu button, double-tap lock,
  long-press Launcher settings, swipe-up drawer.
- `ui/DrawerScreen.kt` — searchable app list, category chips, long-press
  actions; `DrawerDialogs.kt` action sheet/rename dialog; `CategoryUi.kt`.
- `ui/SettingsHubScreen.kt`, `ShortcutSettingsScreen.kt`,
  `LauncherSettingsScreen.kt`, `HomeAppsPicker.kt`, `HiddenAppsScreen.kt`,
  `HomeAlignmentScreen.kt`, `WallpaperScreen.kt`, `FontLicenceScreen.kt`,
  `SettingsCommon.kt`, `SetupScreen.kt` — settings/first-run surfaces.
- `ui/StillApp.kt` — routing, font family/size scaling, status-bar visibility;
  `LineIcons.kt` own Canvas line glyphs (no reference icons).
- `data/` — `Models.kt` (app/category/font/alignment/shortcut models),
  `SettingsStore.kt` (schema v2), `ShortcutCodec`, `AppPrefsCodec`,
  `MiniJson`, `HomeFormatters`, `ScreenTimeCalculator`.
- `system/` — `ScreenLockService`, `UsageStatsReader`, `LocationProvider`,
  `WeatherRepository`, `PackageResolver`, `WallpaperHelper`, `WallpaperMath`.
- `docs/strings.md` / `docs/strings-v2.md` — copy decks; every user-visible
  string/state must exist in `res/values/strings.xml` rather than hard-coded.
- Tests: `app/src/test/java/io/github/hammer1900/still/`.

## Rules

- Keep changes consistent with GPL-3.0-or-later and SPDX headers on source
  files; third-party notices in `THIRD_PARTY_NOTICES.md`.
- Clean-room: do not copy code, assets, icons, fonts, category data, brand
  marks or string copy from other launchers. Bundled Poppins stays unmodified
  under SIL OFL 1.1 with its licence text and attribution; do not relicense
  the font files under GPL.
- No ads, tracking/analytics, accounts, subscriptions or data collection.
- Keep permissions minimal: no `QUERY_ALL_PACKAGES`, no device-admin, no
  storage/media permission for pickers (use system picker/SAF).
- Every new user-visible string/state goes in a copy deck and `strings.xml`;
  forbidden in user-facing copy: unrelated competitor brand names.
- Update `docs/v2-persistence.md` and add migration/codec tests for any schema
  change. Never commit keystores, signing properties, APKs/AABs or secrets.
- Never push, tag or publish a release without explicit maintainer consent; tag
  only after a signed release build is verified.
- Current v2 state: v0.2 (settings/fonts/alignment/wallpaper/status bar) and
  v0.3 (categories/rename/hide/category/uninstall/hidden restore) implemented;
  v0.4 (swipe gestures + Notes) pending; settings UX simplification queued.
