<p align="center">
  <img src="docs/marketing/social-preview-v110.png" alt="Done — Unlock. Do the thing. Done." width="100%">
</p>

<h1 align="center">done▪</h1>

<p align="center"><strong>Unlock. Do the thing. Done.</strong></p>

<p align="center">
  A quiet, text-first Android home screen — free and open source.<br>
  No ads · No tracking · No accounts · No paywall
</p>

<p align="center">
  <a href="https://github.com/hammer1900/done-launcher/releases/latest/download/app-release.apk"><img src="https://img.shields.io/badge/Download%20APK-000000?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK"></a>
  <a href="https://github.com/hammer1900/done-launcher/releases/latest"><img src="https://img.shields.io/github/v/release/hammer1900/done-launcher?style=for-the-badge&label=version&display_name=tag" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-green?style=for-the-badge" alt="GPL-3.0-or-later"></a>
  <a href="https://hammer1900.github.io/done-launcher/"><img src="https://img.shields.io/badge/Android-9%2B-3DDC84?style=for-the-badge&logo=android&logoColor=black" alt="Android 9 and newer"></a>
</p>

<p align="center">
  <a href="https://hammer1900.github.io/done-launcher/">Website</a> ·
  <a href="https://discord.gg/gUpTwwxfSu">Discord</a> ·
  <a href="https://github.com/hammer1900/done-launcher/issues">Issues</a> ·
  <a href="https://github.com/hammer1900/done-launcher/stargazers">Star</a>
</p>

<p align="center">
  <img src="docs/marketing/home-v110.png" alt="Done Home: clock, date, battery, weather, screen time and app labels as plain words" width="24%">
  <img src="docs/marketing/new-chip-v110.png" alt="Done drawer with the New chip selected, showing newly installed apps as plain words" width="24%">
  <img src="docs/marketing/drawer-v110.png" alt="Done drawer: search, All apps, New and category chips, plain-text app list, A–Z rail and keyboard button" width="24%">
  <img src="docs/marketing/review-v110.png" alt="Done Review apps: 30, 60 and 90 day review window choices" width="24%">
</p>

<p align="center"><sub>Home screen from a live phone. Done v1.1.0 — formerly Still.</sub></p>

## New in v1.2.1

- **Smaller install**: code minification drops the download from about 25.6 MB to 3.6 MB. Nothing changes on screen.
- **FAQ**: short answers in Settings › Privacy & credits › FAQ — the New chip, Review apps, notes, double-tap lock, hiding apps, and why location/usage access exist.

## New in v1.1.0

- **Review apps** (Settings › Apps): opt-in list of drawer apps not opened in 30, 60 or 90 days, using on-device Usage access. Keep, hide or uninstall only when you choose; turning review off deletes its records.
- **New chip**: apps installed in the last 48 hours get their own drawer chip, newest first — without being pulled out of a category.
- **A–Z rail**: touch or drag a letter to jump through the full app list; pressing shows the letter. `Alphabet index` turns it off in Settings.
- **Keyboard button & drawer switches**: the floating keyboard button reopens search; `Auto keyboard`, `Auto-launch single match` and `Alphabet index` share one Apps settings group.
- **Notes & polish**: Notes opens above the keyboard and lists oldest first; the charging bolt is gone from Home.

---

## The idea

Most launchers are built to keep you on the home screen. Done is built to get you **off** it.

- **Home is only what you truly need.** The clock, the weather, today's screen time — and up to five apps as plain words. The ones you open every day, chosen by you. Nothing else is shouting from this screen.
- **Everything else costs a little friction — on purpose.** The rest of your apps live in the drawer. Swipe up, type a few letters, and when one app remains, it opens. That tiny pause breaks the loop every other launcher feeds: badge catches your eye → tap icon → scroll → close → badge still there → tap again. Done makes you mean it before you open it.
- **The drawer is yours to arrange.** Create your own categories, rename them, drag them into the order you think in, and order the apps inside each category by hand. Nothing is filed away in an order some product manager picked.
- **Hide what you keep but never want to see.** Hidden apps stay installed but vanish from Home, the drawer and search. You open them only when you go to Hidden apps and fetch them because you really need them.
- **When you're done, double-tap and lock.** Screen off, nothing glowing, nothing badge-lit, waiting to pull you back.

## What you won't find here

No icon grid · No widgets · No notification badges · No ads or feeds · No account to create · No pro tier behind a paywall · No analytics

Done is an independent, clean-room Android launcher under **GPL-3.0-or-later**. Data stays on the device — the only network use is weather.

## Features

**Home**
- Pure black, white type, thin line icons. Left / Center / Right alignment.
- Clock, date and battery; keyless Open-Meteo weather with a cached last reading; today's screen time computed on-device.
- Up to five Home apps as text labels; up to four Right shortcuts (Camera/Settings/Phone by default) with a picker of 16 line icons each.
- Tap the clock, date or weather to open the system clock, calendar or weather app. Long-press any app or shortcut for its action card (remove, replace, reorder).

**Drawer & categories**
- Swipe up on empty Home. Search every app by its real or renamed label; a lone match auto-launches while typing (toggleable). New installs get a `New` chip for 48 hours; the A–Z rail jumps through the full list (press shows the letter), and a floating keyboard button reopens search.
- Category chips in your order, or a plain flat list. Custom categories with stable IDs, a drag-reorder editor, manual app order inside each category, and inline rename/delete.
- Long-press an app: rename inline, hide, change category, uninstall. Hidden apps are restorable from Settings › Apps › Hidden apps.
- Optional app review (Settings › Apps): opt-in list of drawer apps not opened in a while, using existing Usage access on-device, with a 30/60/90-day `Review after` window. Nothing changes unless you choose: Not now, Hide app or Uninstall; turning review off deletes its records.

**Gestures & Notes**
- Swipe left/right on empty Home: Off, Notes, or any app (defaults: Notes, Camera). Swipe up opens the drawer; double-tap locks via a minimal in-process accessibility service that reads no screen content.
- Local text Notes behind a swipe — stored in an app-private file, never synced, never wiped silently.

**Make it yours**
- Font family (System default / Poppins) and size (0.8×–1.4×), wallpaper (solid black or your photo), status bar hidden or shown on every Done screen, and one unified, searchable Settings screen.

## Install

1. **Download the signed APK** from the [latest release](https://github.com/hammer1900/done-launcher/releases/latest) — that's the whole price.
2. **Make Done your default home app.** Done's first-run Setup walks you through it (or: Android Settings → Apps → Default apps → Home app).
3. **Pick your five apps.** Done suggests Phone and Messages to start. Everything else stays one swipe away.

> **Upgrading from the Still beta?** `v0.5.0-beta.1` used the old package `io.github.hammer1900.still` and cannot update in place — its settings and Notes don't transfer. Copy any Notes to keep (Notes has Copy / Copy all), install Done v1.2.1, set it as default, then uninstall the old beta. Same signing key; the beta stays online as a superseded pre-release.

## Privacy & permissions

The only thing that leaves your phone is the weather:

| Permission | Plain words |
|---|---|
| `INTERNET` | Weather only, from Open-Meteo, with coordinates rounded to 0.1° (~11 km). Coordinates are never stored — only temperature, weather code and fetch time. |
| `ACCESS_COARSE_LOCATION` | Approximate location for that weather fetch. |
| `PACKAGE_USAGE_STATS` | Today's screen time, worked out on-device; with opt-in app review, also last-opened times kept on-device (deleted when review is turned off). |
| `SET_WALLPAPER` | Only if you choose a wallpaper in Setup or Settings. |
| `REQUEST_DELETE_PACKAGES` | Opens Android's own uninstall confirmation. |
| Accessibility service | Double-tap lock only. Reads no screen content, collects nothing, is not a device admin. |

No `QUERY_ALL_PACKAGES`; no device-admin receiver. Settings live in Preferences DataStore (schema v9, [`docs/v2-persistence.md`](docs/v2-persistence.md)), Notes in a separate app-private `notes.json`, and Android backup is disabled (`allowBackup=false`).

## Community

Questions, bug reports and feedback: join the [Done Discord](https://discord.gg/gUpTwwxfSu) or open an [issue](https://github.com/hammer1900/done-launcher/issues). If Done earns a place on your home screen, a ⭐ star is the only payment ever asked for.

## Status

Stable **v1.2.1** (package `io.github.hammer1900.done`, Android 9+). Feature-complete for daily use; future releases are fixes, polish and small focused improvements — Done will not be filled with bloat. Verification detail: [`docs/releases/v1.2.1.md`](docs/releases/v1.2.1.md).

<details>
<summary><strong>For developers — build &amp; project layout</strong></summary>

Prerequisites: JDK 21, Android SDK platform 36 + build-tools 36, and `local.properties` with `sdk.dir`.

```bash
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
# Debug APK: app/build/outputs/apk/debug/app-debug.apk
```

Stack: Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle 8.14.7 wrapper, compile/target SDK 36, minSdk 28, single `:app` module, 106 JVM unit tests.

- `app/src/main/java/io/github/hammer1900/done/` — activity, data models/codecs/DataStore, system helpers (weather, usage stats, location, lock service, wallpaper, package resolver), Compose UI screens.
- `app/src/main/res/` — strings, theme, launch icon (Stop Point mark), Poppins Regular font.
- `website/` — the GitHub Pages site (`index.html`, `style.css`); deploys via `.github/workflows/pages.yml`.
- `docs/marketing/` — README/website screenshots and the 1280×640 social preview (`social-preview.html` is its source).
- `docs/strings.md`, `docs/strings-v2.md` — user-facing copy decks (all copy lives in `res/values/strings.xml`).
- `docs/v2-persistence.md` — DataStore schema v9 keys, migration and cleanup rules.
- `docs/design/verification-release-v1.0.0/` — cropped release-check screenshots the marketing shots are derived from.
- `GLOSSARY.md` — product vocabulary; `docs/state.md` — decisions and verification debt.

</details>

## Licence

Done is licensed under the GNU General Public License v3.0 or later (`GPL-3.0-or-later`). See [`LICENSE`](LICENSE) and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

Bundled Poppins font: Copyright 2020 The Poppins Project Authors, under the SIL Open Font License 1.1 (`app/src/main/assets/licenses/Poppins-OFL.txt`) — the font files stay under OFL, not GPL. Shortcut glyphs: Phosphor Icons Light (MIT).

<p align="center"><sub>done▪ — unlock, do the thing, done.</sub></p>
