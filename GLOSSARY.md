# Still — glossary

A minimalist, text-first Android home screen. Pure black background, white
type, thin line icons. At-a-glance Home shows clock/date/battery, weather,
today's screen time, chosen Home apps as text and Right shortcuts as line
icons, plus a Menu button. Double-tap on empty Home locks the screen.

Status: **current product vocabulary (updated 2026-12-20).** v0.1 Core and the
v0.2/v0.3 expansion are implemented in source; v0.4 (gestures + Notes) is
pending. Copy decks live in `docs/strings.md` and `docs/strings-v2.md`.

## Language

**Home**
The default home screen surface shown when Still is the device's default home
app, always opaque pure black. Five anchored regions: **Clock/Date**,
**Weather/Screen time**, **Home apps**, **Right shortcuts** and empty
background, arranged by the chosen **Home alignment**:
- **Left (default, v1 layout):** clock/date top-left; weather/screen time
  top-right; Home apps bottom-left; Right shortcuts + Menu button bottom-right.
- **Right:** clock/date top-left and weather/screen time top-right unchanged;
  Right shortcuts + Menu button bottom-left; Home apps bottom-right.
- **Center:** clock/date/battery centered near the top with weather/screen time
  centered beneath; Home apps centered vertical column; Right shortcuts + Menu
  button in a horizontal centered row along the bottom.

Tapping an app/shortcut launches it; empty background accepts double-tap,
long-press, swipe-up and configured left/right swipes. The system status bar is
hidden on Home by default (toggle in Launcher settings; Home only).

**Clock/Date**
Clock following the device's 12/24-hour setting and one line beneath showing
English abbreviated weekday, day, abbreviated month and integer battery
percentage (`Sun. 20 Dec. 38%`). If battery unknown omit the percentage. No
charging indicator. Tapping it is not required. UI copy is English-only (v2
still English-only; localization deferred).

**Weather/Screen time**
Current temperature in whole degrees Celsius with a weather glyph (`4°`,
`-4°`), and beneath it today's total screen time formatted `0m`, `38m`, `5h` or
`5h 38m`. Weather comes from keyless Open-Meteo using coarse approximate
location when permission is granted; coordinates rounded before sending and
only temperature, WMO code and fetch time cached. Without permission, location
or cache it shows `–°`; tapping opens Launcher settings' weather row.
Offline/network failure shows last cache when present; refresh on resume and
every 30 minutes foreground. Only weather leaves the device. Screen time is
merged, de-overlapped foreground time of personal-profile apps since local
midnight, excluding Still itself, from Android usage access on-device; without
permission `–` and tapping opens usage access (or Launcher settings fallback);
refresh on resume + every 60 seconds while visible; recompute at midnight/
timezone change. Hidden apps still count in screen time. Both granted taps are
no-ops.

**Home apps**
Ordered, user-chosen subset of installed personal-profile launcher apps shown
as plain white text labels, max 5, single-line ellipsized. Tapping launches.
First-run seed Phone and Messages if resolvable. Edited in Launcher settings ›
Apps › Home apps with ordered checklist/up-down controls; uninstalled/disabled
apps removed automatically; zero renders nothing and background gestures still
work. Labels show custom **Rename** labels when set.

**Right shortcuts**
Up to three user-chosen apps as thin white line icons (default Camera,
Settings, Phone resolved via standard intents), always followed by the fixed
**Menu button**. Managed in **Shortcut settings**: add/remove/reorder
non-hidden personal-profile launcher apps; unresolved/uninstalled slots drop
and the rail shrinks while Menu stays anchored. Built-in monochrome line glyphs
exist for camera, settings, phone, menu and weather families; other apps use a
generic glyph. Icons are fixed-dp (not font-scaled).

**Menu button**
The bottom-right circle-ellipsis shortcut (accessibility label `Open menu`)
that opens the **Settings hub** with exactly two entries: **Shortcut settings**
and **Launcher settings**. It is not a drawer button; the drawer opens by
swipe-up on empty Home only.

**Settings hub**
Small full-screen two-row screen opened by the Menu button: `Shortcut
settings` and `Launcher settings`; Back/predictive Back returns Home. No
hidden third entry.

**Shortcut settings**
Screen for managing **Right shortcuts** only: max 3 non-hidden launcher apps,
add/remove/reorder; Menu button stays fixed at the end. Home apps live in
Launcher settings.

**Launcher settings**
Grouped settings surface reached from long-press empty Home and the hub after
Setup; groups: **Layout** (Home alignment), **Appearance** (Font family, Font
size, Wallpaper, Status bar), **Gestures** (Swipe left, Swipe right,
Double-tap lock status/enable), **Apps** (Home apps, Hidden apps),
**Permissions & setup** (Default launcher, Usage access, Weather location),
**Privacy & credits** (privacy text, Open-Meteo attribution, Poppins OFL
notice, GPL/source info, minimal version). No reference-app clutter (membership,
FAQs, calendar task, daily wallpaper, theme mode, weather app/location naming,
backup/restore, About/developer/community pages). Double-tap lock remains
always-on status/enable, no Off toggle.

**Home alignment**
Left / Center / Right layout variant selected in Launcher settings › Layout
(default Left). Simple monochrome selector with a truthful live preview
rendering Still's real regions/caps/glyphs; empty regions omitted.

**Fonts**
Font family choice System default / Poppins; font size presets `0.8x`–`1.4x`
in 0.1 steps (default `1.0x`), applied as a multiplier on system-scaled sp
app-wide including clock, weather, Settings and Notes. Icons fixed-dp. System
accessibility font scale is never reduced; worst case 200% × max preset tested
at 320dp. Poppins bundled unmodified under SIL OFL 1.1 (Copyright 2020 The
Poppins Project Authors) with OFL text in assets and attribution in notices and
Privacy & credits; font files stay under OFL, not GPL.

**Status bar**
Hidden on Home by default; toggle in Launcher settings › Appearance (`Status
bar`, values `Hidden on Home` / `Shown on Home`). Home only: other Still
screens keep the status bar visible. System transient reveal allowed;
navigation/gesture bar untouched; cutout area used; reapply on resume;
`WindowInsetsControllerCompat` under edge-to-edge, no deprecated fullscreen
flags or permission. Changes v1's status-bar-visible baseline.

**Wallpaper**
First-run wallpaper step (last, skippable via `Not now`) and Launcher settings
› Appearance › Wallpaper. Choices: **Use black** (sets both Home and lock
screen wallpapers via `WallpaperManager` `FLAG_SYSTEM`/`FLAG_LOCK`) or **Choose
wallpaper** (system Photo Picker API 33+ / SAF API 28–32, automatic
center-crop, no crop UI, no storage permission). Before applying: destructive
confirmation naming Home + lock screen, warning current/live wallpaper replaced
and cannot be restored from Still. Picker cancel/no total failure changes
nothing; if lock write fails after Home changed, say so. Still's Home remains
opaque black regardless. No upgrade prompt (v0.1.0 unreleased).

**App drawer**
Full-screen searchable text list of personal-profile MAIN/LAUNCHER apps
excluding Still, opened by swiping up on empty Home only. Search field at top
(auto-focus/keyboard, query clears on close), locale-aware alphabetical list,
case/diacritic-insensitive substring matching across all apps regardless of
active category chip; tap launches; Enter/IME launches only when exactly one
exact displayed/custom/original match exists; zero results `No apps`; Back/
predictive back closes. Category chips sit above the list; long-press opens the
app action sheet. Single-result auto-launch while typing remains deferred.

**App categories**
Drawer-only chips `All apps`, `Games`, `Social`, `Productivity`, `Media`,
`Other` (fixed order; empty hidden). Auto placement maps Android
`ApplicationInfo.category` (API 26+) to buckets; no language/Chinese chip; no
label/package heuristics in v2.0 (evaluate then add own documented table only
if approved). Manual per-component override with `Automatic` reset; cleaned on
uninstall/package change.

**Rename**
Custom launcher label per component, displayed everywhere in Still (drawer,
search results, Home apps, Shortcut settings/pickers, gesture rows, Hidden apps
restore, accessibility labels). Search matches both custom and original
installed labels and results display the custom label; sorting uses displayed
label. Trimmed; blank/whitespace resets to original; ~40-char cap with signed
error; `Reset name` in the action sheet. Exact IME/Enter match launches only
when exactly one app matches across custom/original names.

**App action sheet**
Long-press an app row in the drawer to show, in order: `Rename`, `Hide app`,
`Change category`, `Uninstall`.

**Hidden apps**
Apps hidden from everywhere in Still (drawer, search, Home apps, shortcuts,
gesture targets). Cosmetic, not privacy/security — hidden apps remain installed
and still count in screen time. Restore in Launcher settings › Apps › Hidden
apps (`Show app`). Clean labels/hidden/category/gesture/Home/shortcut
references when an app is uninstalled or its component becomes unresolvable.

**Uninstall**
System confirmation flow opened from the action sheet (`ACTION_DELETE`,
normal `REQUEST_DELETE_PACKAGES` permission). Cancel/failure is a no-op; if the
system screen cannot open, signed failure copy. Still/system/uninstallable and
work-profile apps are blocked. Cleanup after confirmed removal/package absence.

**Double-tap lock**
Two quick taps on empty Home turn the screen off (`GLOBAL_ACTION_LOCK_SCREEN`
through the **Lock service**, API 28+). Always on (no Off toggle). Empty Home
means background outside app/shortcut/region touch targets and system-bar
insets; gaps between labels count as empty. System double-tap/long-press
timeouts; single tap on empty is a no-op; completed double-tap cancels pending
long-press/swipe. Must not fire from app labels/shortcuts or while any screen
(Drawer, Settings hub, Launcher settings/Setup, Notes, pickers, sheets,
dialogs) is open. Unavailable/failed → one-time hint + Launcher settings lock
row.

**Lock service**
Still's in-process accessibility service (`ScreenLockService`). Exists only to
perform the lock-screen global action; reads no screen content, receives no
other apps' events, collects no data, honest description. No
window-content/gesture/key flags; enabled state checked each double-tap.
MinSdk 28, so no device-admin fallback.

**Swipe gestures**
On empty Home only, swipe-left and swipe-right each configurable to `Off`,
`Notes`, or any non-hidden installed launcher app (defaults: right = Camera if
resolvable, left = Notes). Swipe-up still opens the drawer. Precedence: system
edge gestures > swipe-up drawer > horizontal swipes > double-tap lock >
long-press Setup; axis-locked threshold, diagonals resolved by initial
direction; never fires while IME/overlays/pickers/sheets/Notes/Settings/Drawer
are open. Hidden/uninstalled target does nothing and shows `Not available` in
settings prompting reassignment. Per-alignment hit regions documented.

**Notes**
Built-in local text notes opened by swipe target (default left). UI name
`Notes`; monochrome Still style; original copy. Separate local file store (not
settings DataStore), atomic writes, caps ~500 notes × 2,000 characters; no
Room, backup, export or sync; corrupt file preserved with signed error state
(never silently wiped). State: bottom `Write a note` input + add; tap note →
Edit/Copy/Delete; double-tap toggles done (done sorted last); press-and-hold
multi-select; Back exits selection first then closes to Home; overflow actions
`Select all notes`, `Copy all text` (plain text incl. done), `Delete done
notes`, `Delete all notes`; delete confirmations; IME/multiline tested.

**Setup**
First-run setup screen: auto-opens once on first launch while setup unseen
(matches implementation), never again after Done; later settings via
long-press empty Home or hub (`Launcher settings`). Shows status/actions for
default launcher (RoleManager API 29+, HOME settings fallback API 28),
Double-tap lock/Lock service, usage access, weather location, Home apps;
**Wallpaper** is the last, skippable (`Not now`) first-run step. Optional
grants never auto-open Setup or trap. Closing returns Home. Privacy & credits
block repeats only-weather-leaves-device statement, Open-Meteo CC-BY 4.0,
Poppins OFL notice, GPL/source info and minimal version.

**Core / v2**
**V1 Core** = v1 screenshot regions + double-tap lock + Setup needed to make
them work. **V2 accepted expansion** = staged v0.2 Personalization & settings
(settings hub/IA, Shortcut settings, fonts, alignment, wallpaper, status bar),
v0.3 Drawer & apps (categories, long-press rename/hide/category/uninstall,
Hidden apps restore), v0.4 Gestures & Notes. Remaining **Bonus** out of scope:
Interrupt, tasks/widgets, step counter, notification vault, biometric lock,
backup/restore, subscriptions/paywalls, onboarding carousel, clock/calendar/
weather app replacement, localization, single-result search auto-launch,
landscape tablet specifics.

## Avoid

- "Dock" — say **Right shortcuts**.
- "Drawer button" for the ellipsis — say **Menu button** (v2; v1 called it
  Drawer button).
- "Launcher grid / icons" — the app list is text-only.
- "Desktop" — say **Home**.
- "Widget" for weather/screen-time blocks — they are fixed Home regions.
- Unrelated launcher brand names in user-facing copy — Still is its own product.
- "Hidden means private/secure" — hidden apps are cosmetic only.
- "Recommended crop UI" — v2 center-crops automatically; no crop screen.
