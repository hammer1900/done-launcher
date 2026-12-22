# Done — developer notes

Done (formerly Still) is an independent, text-first Android home screen (pure
black, white type, thin line icons). Package/namespace:
`io.github.hammer1900.done` (renamed from `io.github.hammer1900.still` on
2026-12-22; see `docs/state.md`). Licence: **GPL-3.0-or-later** (see
`LICENSE`). Product display name / listing name: **Done** / **Done Launcher**
(user-facing strings renamed Still → Done 2026-12-21; internal identifiers keep
`still`; Stop Point logo adopted 2026-12-22).

## Stack & build

- Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle 8.14.7
  wrapper, compile/target SDK 36, **minSdk 28**, JDK 21 running Gradle with
  Java/Kotlin target 17, single `:app` module.
- Prereqs: JDK 21, Android SDK platform 36 + build-tools 36, and
  `local.properties` with `sdk.dir`.
- Green gate: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`
  (current: 62 JVM tests, lint 0 errors/8 existing warnings).
- Persistence: Preferences DataStore only, schema version 5 (no Room/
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
  `SettingsStore.kt` (schema v5), `CategoryCodec`, `CategoryLogic`,
  `CategoryOrderCodec` (`category_app_orders`),
  `ShortcutCodec`, `GestureCodec`,
  `AppPrefsCodec`, `NotesStore` (`notes.json` codec/atomic file store),
  `SettingsSearch`, `MiniJson`, `HomeFormatters`, `ScreenTimeCalculator`.
- `system/` — `ScreenLockService`, `UsageStatsReader`, `LocationProvider`,
  `WeatherRepository`, `PackageResolver`, `WallpaperHelper`, `WallpaperMath`.
- `docs/strings.md` / `docs/strings-v2.md` — copy decks; every user-visible
  string/state must exist in `res/values/strings.xml` rather than hard-coded.
- Tests: `app/src/test/java/io/github/hammer1900/done/`.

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
- Current v2 state: v0.2 (settings/fonts/alignment/wallpaper/status bar), v0.3
  (categories/rename/hide/category/uninstall/hidden restore), v0.4
  (swipe gestures + Notes + unified Settings/search + drawer status bar +
  hide-warning gesture reset), and the 2026-12-21 floating-card workflow
  (app action card + inline rename, drawer ⋮ settings card, Category view
  None/List, Auto keyboard, custom categories + schema v4, Categories/Category
  apps screens), and the 2026-12-21 schema v5 round (chips restored, List
  hidden/legacy, Home/shortcut action cards + Replace picker, global drag
  reorder with a11y actions, category editor reorder, manual per-category app
  order, members-first Category apps, auto-keyboard IME fix, shared floating
  card/field/checkbox/alignment-tile consistency pass), and the 2026-12-21
  shortcut icon picker round (searchable `Choose icon` picker for Right
  shortcuts, optional per-slot icon token, 16-glyph Phosphor Light set, cap
  4) implemented in source;
  physical/emulator verification passes in `docs/state.md` remain pending
  before release (the 2026-12-21 320dp/200% floating-card check and API 35
  schema v5 checks are recorded there).
