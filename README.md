# Still

A quiet, text-first Android home screen. Still keeps the small set of things
you actually need on the home screen — clock, date and battery, weather, screen
time, chosen apps as plain text and a few thin line-icon shortcuts — and gets
everything else out of the way.

Still is an independent, clean-room Android launcher under
**GPL-3.0-or-later**, built to be shared with the community. It has no ads,
analytics, accounts, subscriptions or data collection. Data stays on-device;
the only network use is weather.

## Status

Source is under active development and **not yet released as an APK/tag**.
Implemented in source:

- **Core Home**: pure black, white text, thin white line icons; clock/date/
  battery with a thin line charging indicator while charging; keyless
  Open-Meteo weather with cached last reading; today's screen time from Android
  usage access; chosen Home apps as text labels; up to three
  Right shortcuts plus the Menu button; tapping clock/date/weather opens
  the system clock/calendar/weather app; swipe-up App drawer with search.
- **Double-tap lock** through a minimal in-process accessibility service.
- **Layout & appearance**: Left/Center/Right Home alignment with truthful
  preview, System default/Poppins font family, 0.8x–1.4x font size presets,
  optional status-bar hiding on Home and the app drawer, first-run/setting
  wallpaper flow (solid black or custom via the system picker).
- **Settings**: Menu button opens one unified Settings screen with global
  settings search; a Right shortcuts sub-screen manages the shortcut rail;
  groups cover Layout, Appearance, Gestures, Apps, Permissions & setup, and
  Privacy & credits.
- **Gestures & Notes**: swipe left/right on empty Home (configurable Off,
  Notes, or a non-hidden app; hiding a target warns and turns affected swipes
  Off), plus local text Notes stored in a separate atomic app-private file.
- **Drawer**: monochrome category chips (`All apps`, `Games`, `Social`,
  `Productivity`, `Media`, `Other`) from `ApplicationInfo.category` with manual
  per-app overrides; long-press app actions: Rename, Hide app, Change category,
  Uninstall; Hidden apps restore list; search matches custom and original names,
  and auto-launches a lone match while typing (Settings › Apps switch, default on).
- **Verification pending**: the installed-source green gate passes; the
  `docs/state.md` device/emulator passes (API 35/36 insets, phone gesture-nav,
  keyboard, storage fixtures, 320dp/200% canary) remain before any release.

## Permissions & privacy

- `INTERNET` and `ACCESS_COARSE_LOCATION`: fetch the weather forecast from
  Open-Meteo using rounded approximate coordinates (coordinates are not cached;
  only temperature, weather code and fetch time are stored).
- `PACKAGE_USAGE_STATS`: compute today's screen time on-device.
- `SET_WALLPAPER`: optional first-run/setting wallpaper changes.
- `REQUEST_DELETE_PACKAGES`: open the system uninstall confirmation for a
  chosen app.
- Accessibility service (`ScreenLockService`): turns the screen off for
  double-tap lock; it reads no screen content, has no gesture/key flags and
  collects no data.

No `QUERY_ALL_PACKAGES`; no device-admin receiver. App lists use `<queries>`
for launcher apps plus standard dialer/settings/camera intents and the
clock/calendar intents behind the Home clock/date taps. Data is stored
in Preferences DataStore (schema v3, `docs/v2-persistence.md`) and a separate
app-private Notes file (`filesDir/notes.json`); Android backup is disabled.

## Build

Prerequisites: JDK 21, Android SDK platform 36 and build-tools 36, and a
`local.properties` with `sdk.dir` pointing to your SDK.

```bash
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

Stack: Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle
8.14.7 wrapper, compile/target SDK 36, minSdk 28, single `:app` module.

## Project layout

- `app/src/main/java/io/github/hammer1900/still/` — activity, data models/
  codecs/DataStore, system helpers (weather, usage stats, location, lock
  service, wallpaper, package resolver), Compose UI screens.
- `app/src/main/res/` — strings, theme, launch icon, Poppins Regular font.
- `app/src/main/assets/licenses/` — Poppins OFL 1.1 licence text.
- `app/src/test/` — JVM unit tests for formatters, screen-time merging,
  schema codecs/migration helpers, gesture/search rules, Notes store/codec,
  category mapping, search/rename semantics, wallpaper math.
- `docs/strings.md`, `docs/strings-v2.md` — user-facing copy decks.
- `docs/v2-persistence.md` — DataStore schema v2 keys, JSON shapes and cleanup
  rules.
- `GLOSSARY.md` — product vocabulary.

## Licence

Still is licensed under the GNU General Public License v3.0 or later
(`GPL-3.0-or-later`). See [`LICENSE`](LICENSE).

Bundled Poppins font: Copyright 2020 The Poppins Project Authors, licensed
under the SIL Open Font License 1.1; full text in
`app/src/main/assets/licenses/Poppins-OFL.txt`. See
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
