# Done

> Formerly **Still**. The product name is **Done** (see the 2026-12-21 naming
> decision in `docs/state.md`); the code namespace/package remains
> `io.github.hammer1900.still` for now.

A quiet, text-first Android home screen. Done keeps the small set of things
you actually need on the home screen — clock, date and battery, weather, screen
time, chosen apps as plain text and a few thin line-icon shortcuts — and gets
everything else out of the way. Unlock, do the thing you came for, done.

Done is an independent, clean-room Android launcher under
**GPL-3.0-or-later**, built to be shared with the community. It has no ads,
analytics, accounts, subscriptions or data collection. Data stays on-device;
the only network use is weather.

## Status

**Public beta — under active development, updates will be frequent.**
Download the current pre-release APK from the
[latest release](https://github.com/hammer1900/done-launcher/releases/latest) (`Done`,
signed; package id still `io.github.hammer1900.still`). The feature set is
almost done and what remains is making it perfectly stable, so expect regular
bug fixes and polish until things settle. Done will not be filled with bloat,
so updates are fixes and refinement rather than new feature piles.
Implemented in source:

- **Core Home**: pure black, white text, thin white line icons; clock/date/
  battery with a thin line charging indicator while charging; keyless
  Open-Meteo weather with cached last reading; today's screen time from Android
  usage access; chosen Home apps as text labels; up to four
  Right shortcuts plus the Menu button; tapping clock/date/weather opens
  the system clock/calendar/weather app; swipe-up App drawer with search.
- **Double-tap lock** through a minimal in-process accessibility service.
- **Layout & appearance**: Left/Center/Right Home alignment with truthful
  preview, System default/Poppins font family, 0.8x–1.4x font size presets,
  status-bar visibility on every Still screen (hidden by default), first-run/
  setting wallpaper flow (solid black or custom via the system picker).
- **Settings**: Menu button opens one unified Settings screen with global
  settings search; a Right shortcuts sub-screen manages the shortcut rail;
  groups cover Layout, Appearance, Gestures, Apps, Permissions & setup, and
  Privacy & credits.
- **Gestures & Notes**: swipe left/right on empty Home (configurable Off,
  Notes, or a non-hidden app; hiding a target warns and turns affected swipes
  Off), plus local text Notes stored in a separate atomic app-private file.
- **Drawer**: searchable app list with restored category chips (default
  `Chips`; `None` hides the row; List is hidden/legacy-only); chip row shows
  `All apps` + non-empty categories in editor order with tonal pills and
  horizontal swipe; drawer settings card (`⋮`) for Category view, Edit
  categories and Auto keyboard; long-press opens the floating app action card
  with inline Rename, Hide app, Change category and Uninstall; custom
  categories with stable IDs, drag-reorder editor and members-first Category
  apps screen (`In <category>` / `All apps`), including manual app order inside
  a category; Hidden apps restore list; search matches custom and original
  names, and auto-launches a lone match while typing (Settings › Apps switch,
  default on).
- **Home & shortcut actions + reorder**: long-press a Home app row or Right
  shortcut glyph for the floating action card (Remove / Replace / Change
  order / Cancel; shortcuts also have `Choose icon`); the shortcut icon picker
  offers `Default` or 16 bundled monochrome glyphs with its own search field
  (stored as an additive optional token; never changes the app); shared
  drag-grip reorder (with accessibility Move up/Move down actions) replaces
  arrow controls across Right shortcuts, Home apps picker, Categories editor,
  Category apps members and Change-order cards.
- **Verification pending**: the installed-source green gate passes (62 JVM
  tests, 0 failures; lint 0 errors / 8 existing warnings); the 2026-12-21
  floating-card, schema v5 and shortcut icon picker emulator visual checks are
  recorded in `docs/state.md` (`docs/design/verification-next-2026-12-21/` and
  `docs/design/verification-icon-picker-2026-12-21/`), while the
  full device/emulator release passes (API 26/33/35/36 matrix, physical phone
  gesture-nav/keyboard, storage fixtures, 1.0/800dp canary, new-screen
  320dp/200% canary) remain before any release.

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
in Preferences DataStore (schema v5, `docs/v2-persistence.md`) and a separate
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
  category mapping/codec/delete/toggle/grouping/order rules, v5 schema
  defaults/order codec, app and category rename validation, search/rename
  semantics, wallpaper math.
- `docs/strings.md`, `docs/strings-v2.md` — user-facing copy decks.
- `docs/v2-persistence.md` — DataStore schema v5 keys, migration, JSON shapes
  and cleanup rules.
- `docs/design/verification-2026-12-21/` — cropped 320dp/200% emulator check
  screenshots for the floating-card workflow; `docs/design/verification-next-2026-12-21/`
  — cropped API 35 emulator check screenshots for the schema v5 round.
- `docs/design/icon-picker/` — mock exports for the Right shortcut
  `Choose icon` picker; `docs/design/verification-icon-picker-2026-12-21/` —
  cropped emulator check screenshots for the picker and 4-shortcut cap.
- `GLOSSARY.md` — product vocabulary.

## Licence

Still is licensed under the GNU General Public License v3.0 or later
(`GPL-3.0-or-later`). See [`LICENSE`](LICENSE).

Bundled Poppins font: Copyright 2020 The Poppins Project Authors, licensed
under the SIL Open Font License 1.1; full text in
`app/src/main/assets/licenses/Poppins-OFL.txt`. See
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).
