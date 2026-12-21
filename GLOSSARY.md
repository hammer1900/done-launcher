# Still — glossary

A minimalist, text-first Android home screen. Pure black background, white
type, thin line icons. At-a-glance Home shows clock/date/battery, weather,
today's screen time, chosen Home apps as text and Right shortcuts as line
icons, plus a Menu button. Double-tap on empty Home locks the screen.

Status: **current product vocabulary (updated 2026-12-21).** v0.1 Core, the
v0.2/v0.3 expansion, and v0.4 (gestures + Notes + unified Settings/search +
drawer status bar) are implemented in source; device/emulator verification
passes in `docs/state.md` remain pending before release. Copy decks live in
`docs/strings.md` and `docs/strings-v2.md`.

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

Tapping an app/shortcut launches it; tapping the clock, date or weather
opens the corresponding system app (see below); empty background accepts double-tap,
long-press, swipe-up and configured left/right swipes. The system status bar is
hidden on Home, the app drawer and settings screens by default (toggle in
Settings; Setup, first-run wallpaper and Notes keep it visible).

**Clock/Date**
Clock following the device's 12/24-hour setting and one line beneath showing
English abbreviated weekday, day, abbreviated month and integer battery
percentage (`Sun. 20 Dec. 38%`). If battery unknown omit the percentage. While
charging (`BATTERY_STATUS_CHARGING` or `BATTERY_STATUS_FULL` with a valid
percent) a thin line bolt glyph follows the percentage, with inline alternative
text `Charging`; charging state is read from the same sticky battery broadcast
as the percentage on each tick/resume. Tapping the clock opens the system
clock app (`SHOW_ALARMS`, fallback launcher app matching deskclock/clock);
tapping the date line opens the calendar at today (`VIEW` calendar URI,
fallback launcher app matching calendar); unresolved targets are silent
no-ops. These taps leave Home, so they never trigger double-tap lock. UI copy is
English-only (v2 still English-only; localization deferred).

**Weather/Screen time**
Current temperature in whole degrees Celsius with a weather glyph (`4°`,
`-4°`). In Left/Right Home alignment weather sits opposite the clock, centred
against the clock line, with date+battery and screen time sharing their
baseline in one footer row; if measured clock+weather exceed the available
width (e.g. 320dp/200% font) weather stacks below the clock right-aligned.
Center alignment keeps clock, date, weather, screen time stacked centered and
uses the same secondary line size for date+battery and screen time. Screen
time is today's total formatted `0m`, `38m`, `5h` or `5h 38m`. Weather comes from keyless Open-Meteo using coarse approximate
location when permission is granted; coordinates rounded before sending and
only temperature, WMO code and fetch time cached. Without permission, location
or cache it shows `–°` and tapping opens Settings' weather row; with a
reading showing, tapping opens the weather app if one resolves
(launcher app matching weather), otherwise a silent no-op.
Offline/network failure shows last cache when present; refresh on resume and
every 30 minutes foreground. Only weather leaves the device. Screen time is
merged, de-overlapped foreground time of personal-profile apps since local
midnight, excluding Still itself, from Android usage access on-device; without
permission `–` and tapping opens usage access (or Settings fallback);
refresh on resume + every 60 seconds while visible; recompute at midnight/
timezone change. Hidden apps still count in screen time. With usage access
granted the screen-time tap is a no-op (the weather tap behaves as above).

**Home apps**
Ordered, user-chosen subset of installed personal-profile launcher apps shown
as plain white text labels, max 5, single-line ellipsized, with the full label
in `contentDescription`. Tapping launches. First-run seed Phone and Messages if
resolvable. Edited in Settings › Apps › Home apps with ordered
checklist/up-down controls; uninstalled/disabled apps removed automatically;
zero renders nothing and background gestures still work. Labels show custom
**Rename** labels when set. Home and drawer rows share a 22sp/28sp label and
minimum 56dp row pitch with 12dp vertical padding (interim tokens, grows with
font scale; 48dp minimum target always holds).

**Right shortcuts**
Up to three user-chosen apps as thin white line icons (default Camera,
Settings, Phone resolved via standard intents), always followed by the fixed
**Menu button**. Opened from Settings › Layout › **Right shortcuts** row;
the pushed **Right shortcuts** screen manages add/remove/reorder of non-hidden
personal-profile launcher apps; unresolved/uninstalled slots drop and the rail
shrinks while Menu stays anchored. Rail slots match the 56dp Home app-row
pitch with the glyph centred, so bottom-aligned shortcuts centre on app rows
at default font size (rows grow with font scale; slots stay 56dp). Row summary `%1$d selected` or `None
selected`. Built-in monochrome line glyphs exist for camera, settings, phone,
menu and weather families; other apps use a generic glyph. Icons are fixed-dp
(not font-scaled).

**Menu button**
The bottom-right circle-ellipsis shortcut (accessibility label `Open menu`)
that opens the unified **Settings** screen directly. It is not a drawer
button; the drawer opens by swipe-up on empty Home only.

**Settings**
Single full-screen grouped settings surface opened by the Menu button and by
long-press on empty Home, implemented in the **05 · Orion** visual direction
(superseding Atlas): pill search (54dp filled pill), bold group headings and
one rounded tonal container per section (`#111111` on black, 24dp radius, no
hairlines or numbered rail), rows with plain right values, white pill
actions and pill switches, no chevrons. Status bar stays hidden on Settings and pushed settings screens by
default. Rows/actions/search registry/back rules below remain the same. The former two-row Settings hub, `Shortcut settings`
and `Launcher settings` labels are retired. Top search field (`Search
settings`, clear `Clear search`, no results `No settings found`) searches a
closed static registry of setting rows, group names, current row display
values and approved keywords; selecting a result runs the row's normal action
without changing values directly; returning from a pushed screen keeps the
query. Groups: **Layout** (Home alignment, Right shortcuts), **Appearance**
(Font family, Font size, Wallpaper, Status bar), **Gestures** (Swipe left,
Swipe right, Double-tap lock status/enable), **Apps** (Home apps, Hidden
apps, Auto-launch single match), **Permissions & setup** (Default launcher, Usage access, Weather
location), **Privacy & credits** (privacy text, external-links notice, Open-Meteo attribution,
Poppins OFL notice, Read font licence, GPL notice, `Star the repo on GitHub`,
`Send feedback` and `Say thanks` mail links, minimal version; privacy
prose/links and repo/community links excluded from search). Back chain: pushed
sub-screen > Settings root (query preserved) > Home; active search clears
first. No hidden Settings entries. No reference-app clutter (membership, FAQs,
calendar task, daily wallpaper, theme mode, weather app/location naming,
backup/restore, generic About/developer pages). Own community/credits links
are allowed in Privacy & credits: feedback `mailto:` (from sibling app config,
address never in UI), `Say thanks` mail, and star-the-repo; Discord invite
remains pending until a URL exists in the project repos. Double-tap lock remains
always-on status/enable, no Off toggle. Paths use `Settings > ...`.

**Home alignment**
Left / Center / Right layout variant selected in Settings › Layout (default
Left). Simple monochrome selector with a truthful live preview rendering
Still's real regions/caps/glyphs; empty regions omitted.

**Fonts**
Font family choice System default / Poppins; font size presets `0.8x`–`1.4x`
in 0.1 steps (default `1.0x`), applied as a multiplier on system-scaled sp
app-wide including clock, weather, Settings and Notes. Icons fixed-dp. System
accessibility font scale is never reduced; worst case 200% × max preset tested
at 320dp. Poppins bundled unmodified under SIL OFL 1.1 (Copyright 2020 The
Poppins Project Authors) with OFL text in assets and attribution in notices and
Privacy & credits; font files stay under OFL, not GPL.

**Motion**
StillMotion tokens drive one motion language: fast 140 ms / standard 240 ms /
exit 160 ms / drawer 320 ms with emphasized cubic easing, respecting the
system animation scale. Screen navigation uses animated shared-axis/vertical
transitions (drawer slides up with live drag pull, sub-screens slide
horizontally, Home/Settings fade+rise); drawers, chips, status switch and the
app action sheet animate color/fade/scale; all clickable surfaces show press
feedback. No new motion dependency.

**Status bar**
Hidden on every Still screen by default; toggle in Settings › Appearance
(`Status bar`, values `Hidden` / `Shown`; explanation `Applies on every Still
screen. Other apps keep their own status bar.`). It reappears in other apps,
which control their own status bar. System transient reveal allowed;
navigation/gesture bar untouched; cutout area used; reapply on resume;
`WindowInsetsControllerCompat` under edge-to-edge, no deprecated fullscreen
flags or permission. Drawer uses safe-drawing/cutout + navigation-bar + IME
insets. Changes v1's status-bar-visible baseline.

**Wallpaper**
First-run wallpaper step (last, skippable via `Not now`) and Settings ›
Appearance › Wallpaper. Choices: **Use black** (sets both Home and lock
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
with hairline rule under it (auto-focus/keyboard preserved, query clears on
close), locale-aware alphabetical list using the shared 56dp-minimum app row
token (22sp/28sp label, contiguous rows),
case/diacritic-insensitive substring matching across all apps regardless of
active category chip; tap launches; Enter/IME launches only when exactly one
exact displayed/custom/original match exists; zero results `No apps`; Back/
predictive back closes. Category chips sit above the list; long-press opens the
app action sheet. When **Auto-launch single match** is on (Settings › Apps,
default on), search narrowing to exactly one partial match auto-launches it
after a 350 ms pause (continued typing cancels; multiple matches never
launch); off restores tap/Enter-only. Open drawer dialogs suppress it.

**App categories**
Drawer-only chips `All apps`, `Games`, `Social`, `Productivity`, `Media`,
`Other` (fixed order; empty hidden). Selected chip is a white filled pill with
black text, animated; unselected chips are muted text; 48dp touch height. Auto placement maps Android
`ApplicationInfo.category` (API 26+) to buckets; no language/Chinese chip; no
label/package heuristics in v2.0 (evaluate then add own documented table only
if approved). Manual per-component override with `Automatic` reset; cleaned on
uninstall/package change.

**Rename**
Custom launcher label per component, displayed everywhere in Still (drawer,
search results, Home apps, Right shortcuts screen/pickers, gesture rows, Hidden apps
restore, accessibility labels). Search matches both custom and original
installed labels and results display the custom label; sorting uses displayed
label. Trimmed; blank/whitespace resets to original; ~40-char cap with signed
error; `Reset name` in the action sheet. Exact IME/Enter match launches only
when exactly one app matches across custom/original names.

**App action sheet**
Long-press an app row in the drawer to show, in order: `Hide app`,
`Change category`, `Uninstall`, with `Cancel` separated below. The app name is
a 22sp heading with a pencil icon button at the far right (content description
`Rename`) that opens the Rename dialog; there is no Rename action row.
Text-first monochrome centered dialog (not a bottom sheet); rows are minimum
56dp high with press feedback, scroll when height is constrained, and animate
in/out with fade+scale (StillMotion, reduced-motion respected).

**Hidden apps**
Apps hidden from everywhere in Still (drawer, search, Home apps, shortcuts,
gesture targets). Cosmetic, not privacy/security — hidden apps remain installed
and still count in screen time. Restore in Settings › Apps › Hidden apps
(`Show app`). Hiding an app that occupies a swipe target, Home apps or Right
shortcuts shows a confirmation before hiding; confirmed hide removes those
placements and sets affected swipes to `Off` immediately (restoring later
never reassigns). Uninstalled/unresolvable targets silently reset assigned
swipes to `Off`; no `Not available` state. Clean labels/hidden/category/Home/
shortcut/gesture references on uninstall/package removal.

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
(Drawer, Settings/Setup, Notes, pickers, sheets, dialogs) is open.
Unavailable/failed → one-time hint + Settings lock row.

**Lock service**
Still's in-process accessibility service (`ScreenLockService`). Exists only to
perform the lock-screen global action; reads no screen content, receives no
other apps' events, collects no data, honest description. No
window-content/gesture/key flags; enabled state checked each double-tap.
MinSdk 28, so no device-admin fallback.

**Swipe gestures**
On empty Home only, swipe-left and swipe-right each configurable to `Off`,
`Notes`, or any non-hidden installed launcher app. Defaults resolve once at
schema v3 creation/migration and are stored explicitly: left = `Notes`; right
= Camera if the existing package-visibility-safe resolver returns a component
among current non-hidden launcher apps, else `Off`; explicit `Off` never
re-defaults. Swipe-up still opens the drawer. Precedence: system edge gestures
> swipe-up drawer > horizontal swipes > double-tap lock > long-press Settings;
axis-locked threshold, diagonals resolved by initial direction; never fires
while IME/overlays/pickers/sheets/Notes/Settings/Drawer are open. Hidden/
uninstalled/disabled target resets assigned swipe(s) to `Off`; no `Not
available` row or copy; picker lists non-hidden installed apps only. Hiding an
assigned app warns before hiding and turns affected swipes Off; when neither
swipe targets Notes, Gestures shows `Set a swipe to Notes to open your notes.`.
Per-alignment hit regions documented.

**Notes**
Built-in local text notes opened only by swipe target (default left); helper
shown in Gestures if neither swipe targets Notes. UI name `Notes`; monochrome
Still style; original copy. Separate app-private file `filesDir/notes.json`
(versioned UTF-8 JSON envelope, not settings DataStore), single serialized
writer, temp write + fsync + atomic rename, caps 500 notes × 2,000 Unicode
code points (newlines count); no Room, backup, export or sync; zero-byte/
malformed/over-cap/unsupported file preserved untouched with load-error state
and edits disabled (never silently wiped; recovery only by clearing app
storage). State: bottom `Write a note` input + add; no blank/whitespace notes;
display not-done then done, newest first within each (stored array = creation
order newest-first); double-tap toggles done (single-tap sheet waits for the
double-tap timeout); tap in selection toggles selection; long-press enters
multi-select; Back exits selection first then closes to Home; edit Cancel/Back
discards edits; overflow actions `Select all notes`, `Copy all text` (displayed
order, blank-line separated, done included, no markers), `Delete done notes`,
`Delete all notes`; copy selected in displayed order; delete confirmations
with quantity plural; copy failure `Couldn't copy. Try again.`; IME/multiline
tested.

**Setup**
First-run setup screen: auto-opens once on first launch while setup unseen
(matches implementation), never again after Done; later settings via
long-press empty Home or Menu button opens Settings. Shows status/actions for
default launcher (RoleManager API 29+, HOME settings fallback API 28),
Double-tap lock/Lock service, usage access, weather location, Home apps;
**Wallpaper** is the last, skippable (`Not now`) first-run step. Optional
grants never auto-open Setup or trap. Closing returns Home. Privacy & credits
block repeats only-weather-leaves-device statement, external-links notice,
Open-Meteo CC-BY 4.0, Poppins OFL notice, Read font licence, GPL notice,
`Star the repo on GitHub` link and minimal version.

**Core / v2**
**V1 Core** = v1 screenshot regions + double-tap lock + Setup needed to make
them work. **V2 accepted expansion** = staged v0.2 Personalization & settings
(settings IA, shortcuts, fonts, alignment, wallpaper, status bar), v0.3 Drawer
& apps (categories, long-press rename/hide/category/uninstall, Hidden apps
restore), v0.4 Gestures & Notes (plus 2026-12-20 UX revision: unified Settings
with search, Right shortcuts sub-screen, drawer status bar hidden, hide-warning
gesture reset). Remaining **Bonus** out of scope:
Interrupt, tasks/widgets, step counter, notification vault, biometric lock,
backup/restore, subscriptions/paywalls, onboarding carousel, clock/calendar/
weather app replacement (Still opens the system apps; it does not replace
them), localization, landscape tablet specifics.

## Avoid

- "Dock" — say **Right shortcuts**.
- "Drawer button" for the ellipsis — say **Menu button** (v2; v1 called it
  Drawer button).
- "Settings hub", "Launcher settings", "Shortcut settings" — retired labels;
  say **Settings** and **Right shortcuts**.
- "Launcher grid / icons" — the app list is text-only.
- "Desktop" — say **Home**.
- "Widget" for weather/screen-time blocks — they are fixed Home regions.
- Unrelated launcher brand names in user-facing copy — Still is its own product.
- "Hidden means private/secure" — hidden apps are cosmetic only.
- "Recommended crop UI" — v2 center-crops automatically; no crop screen.
