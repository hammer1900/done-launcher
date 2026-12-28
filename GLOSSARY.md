# Done — glossary

> Naming note (2026-12-21): the product name is **Done** (Done Launcher),
> formerly Still. The code namespace/package is `io.github.hammer1900.done`
> (renamed 2026-12-22); "Still" in this glossary refers to the same app.
> User-facing copy was renamed Still → Done in `strings.xml` and the copy
> decks; resource keys/code identifiers keep `still`.

A minimalist, text-first Android home screen. Pure black background, white
type, thin line icons. At-a-glance Home shows clock/date/battery, weather,
today's screen time, chosen Home apps as text and Right shortcuts as line
icons, plus a Menu button. Double-tap on empty Home locks the screen.

Status: **current product vocabulary (updated 2026-12-21).** v0.1 Core, the
v0.2/v0.3 expansion, v0.4 (gestures + Notes + unified Settings/search +
drawer status bar), the 2026-12-21 floating-card workflow (schema v4) and the
2026-12-21 schema v5 round (drawer chips restored / List hidden, Home &
shortcut action cards, global drag reorder + accessibility actions, category
editor and per-category app order, members-first Category apps, auto-keyboard
IME fix, shared floating-card/field/checkbox/alignment-tile consistency) are
implemented in source; device/emulator verification passes in `docs/state.md`
remain pending before release. Copy decks live in `docs/strings.md` and
`docs/strings-v2.md`.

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
percentage (`Sun. 20 Dec. 38%`). If battery unknown omit the percentage. The
line is identical charging or not: there is no charging glyph or spoken
charging state (Done hides its status bar by default, so the app shows no
charging indication anywhere; owner reversal 2026-12-26, superseding the
2026-12-21 bolt indicator). Tapping the clock opens the system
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
in `contentDescription`. Tapping launches; long-press opens the Home app action
card (Remove from Home / Replace app / Change order / Cancel) in all
alignments. First-run seed Phone and Messages if resolvable. Edited in
Settings › Apps › Home apps: selected rows reorder with the shared ≡ drag grip
(accessibility Move up/Move down actions; no visible arrows); tapping a
selected name still removes it; Done saves the local selection/order and Back
discards it. Uninstalled/disabled apps removed automatically; zero renders
nothing and background gestures still work. Labels show custom **Rename**
labels when set. Home and drawer rows share a 22sp/28sp label and minimum 56dp
row pitch with 12dp vertical padding (interim tokens, grows with font scale;
48dp minimum target always holds).

**Right shortcuts**
Up to four user-chosen apps as thin white line icons (default Camera,
Settings, Phone resolved via standard intents), always followed by the fixed
**Menu button**. Opened from Settings › Layout › **Right shortcuts** row;
the pushed **Right shortcuts** screen manages add/remove/reorder of non-hidden
personal-profile launcher apps. Rows reorder with the shared ≡ drag grip plus
accessibility Move up/Move down actions (no visible arrows); × removes; tapping
a row glyph (≥48dp target, `Choose icon for %1$s`) opens the chosen icon
picker. Long-press a shortcut glyph on Home opens the shortcut action card
(Remove shortcut / Replace shortcut / Choose icon / Change order / Cancel);
Remove deletes only that shortcut, Replace opens the one-slot picker as an App
shortcut (always clearing any icon override), Choose icon pushes the
full-screen `Choose icon` picker, Change order swaps the card in place to a
drag-grip list saved on drop. The picker offers `Default` plus a closed set of
16 bundled monochrome Phosphor Light glyphs with its own normalized
`Search icons` filter, `Default` first; selection = white 48dp circle + black
glyph + Ink Medium label, 4-column grid at 360dp with list fallback at
fontScale ≥1.5 or width <340dp. A choice is a presentation-only optional
`icon` token stored on the slot (never changes kind/component/action; failed
tokens resolve to the slot's default glyph at render); `Default` omits it and
restores the built-in or generic glyph. Built-in slots can be overridden;
an app shortcut with no override uses the generic glyph unless the user
assigns one from the bundled glyph set. Built-in Camera/Settings/Phone slots
replaced or removed cannot be restored as built-ins through the picker
(Add/Replace pickers stay apps-only; the icon picker is a separate
glyph-only picker and never changes a slot's kind). Replace clears the
override, new slots start at Default, reorder preserves it, and
remove/uninstall drops it with the slot. Unresolved/uninstalled slots drop and
the rail shrinks while Menu stays anchored. Rail slots match the 56dp Home
app-row pitch with the glyph centred, so bottom-aligned shortcuts centre on
app rows at default font size (rows grow with font scale; slots stay 56dp).
Row summary `%1$d selected` or `None selected`. Built-in monochrome line glyphs
exist for camera, settings, phone, menu and weather families; icons are
fixed-dp (not font-scaled). Picker contents stay out of Settings search.

**Menu button**
The bottom-right circle-ellipsis shortcut (accessibility label `Open menu`)
that opens the unified **Settings** screen directly. It is not a drawer
button; the drawer opens by swipe-up on empty Home only. Long-press on Menu is
a no-op; Menu is never part of shortcut action cards or reordering.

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
apps, Review apps, Category view, Edit categories, Auto keyboard, Alphabet
index, Auto-launch single match — Review apps added schema v7; the three
drawer rows implemented 2026-12-21; Alphabet index added schema v8),
**Permissions & setup** (Default launcher, Usage access, Weather
location), **Privacy & credits** (privacy text, external-links notice, Open-Meteo attribution,
Poppins OFL notice, Read font licence, GPL notice, `Join the community on
Discord`, highlighted `Star the repo on GitHub`, and `Send feedback` mail row,
minimal version; privacy prose/links and repo/community links excluded from
search). Back chain: pushed
sub-screen > Settings root (query preserved) > Home; active search clears
first. No hidden Settings entries. No reference-app clutter (membership, FAQs,
calendar task, daily wallpaper, theme mode, weather app/location naming,
backup/restore, generic About/developer pages). Own community/credits links
are allowed in Privacy & credits: feedback `mailto:` (from sibling app config,
address never in UI), highlighted star-the-repo, and the Discord invite
(<https://discord.gg/gUpTwwxfSu>). `Say thanks` was removed 2026-12-22 (the
star-repo row covers it). A local, honor-based **star prompt** appears on Home
after two days (or 20 days after `Later`); `Star on GitHub` stops it locally
and the app cannot verify whether the user actually starred — no accounts or
GitHub API. Double-tap lock remains always-on status/enable, no Off toggle.
Paths use `Settings > ...`.

**Home alignment**
Left / Center / Right layout variant selected in Settings › Layout (default
Left). Simple monochrome selector with a truthful live preview rendered from
the same shared Home layout and live state as Home itself (clock/date/battery,
weather, screen time, chosen Home apps, Right shortcuts, fixed Menu button),
inside a pure-black phone-proportioned canvas using the real window aspect,
font scale and Home insets (no status-bar icons drawn). Empty regions omit app
rows/glyphs only; Menu is always present and no placeholder rows appear. The
canvas is non-interactive and decorative; the whole option row is one
accessible button announcing `Left layout` / `Center layout` / `Right layout`
with selected state. Preview tiles are 24dp `#111111` grouped tiles with a
subtle white tint when selected (no hairline outline).

**Fonts**
Font family choice System default / Poppins; font size presets `0.8x`–`1.4x`
in 0.1 steps (default `1.0x`), applied as a multiplier on system-scaled sp
app-wide including clock, weather, Settings and Notes. Icons fixed-dp; the
A–Z rail letters and its press-only letter preview are fixed-dp exceptions so
the index stays usable and unclipped. System accessibility font scale is never
reduced; worst case 200% × max preset tested at 320dp. Poppins bundled unmodified under SIL OFL 1.1 (Copyright 2020 The
Poppins Project Authors) with OFL text in assets and attribution in notices and
Privacy & credits; font files stay under OFL, not GPL.

**Motion**
StillMotion tokens drive one motion language: fast 140 ms / standard 240 ms /
exit 160 ms / drawer 320 ms with emphasized cubic easing, respecting the
system animation scale. Screen navigation uses animated shared-axis/vertical
transitions (drawer slides up with live drag pull, sub-screens slide
horizontally, Home/Settings fade+rise); drawers, chips, status switch and the
app action card animate color/fade/scale; all clickable surfaces show press
feedback. No new motion dependency.

**Surface & shape tokens**
Consistency system (2026-12-21): radii 28dp floating card, 24dp grouped
container, 16dp field/lifted row, 50% pill/circular button, 5dp selection
checkbox. Surfaces on pure black: `#111111` card/grouped container, `#141414`
search, `#1E1E1E` field/lifted row, `#FFFFFF1A` tonal button. Scrim is black at
72%. Hairlines appear only on search rules, list dividers and field outlines,
never around cards or dialogs. `FloatingCardDialog` is the single shared
floating card (28dp, `#111111`, no border, fade+scale StillMotion, window-side
status-bar hiding when Status bar is hidden; non-IME cards use system-bar +
display-cutout insets/adjustNothing, inline rename is IME-aware). Choice,
Confirm, Notes options/overflow/Edit note, drawer/app/shortcut action cards and
drawer settings all use it; fields share 16dp `#1E1E1E` + 1dp `#FFFFFF2E`
outline (inline app rename, category rename, Notes edit); checkboxes share
18dp/5dp radius/1.5dp Ink stroke (Home apps picker, Category apps, Notes).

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
with hairline rule under it (auto-focus/keyboard per **Auto keyboard**, query
clears on close), locale-aware alphabetical list using the shared 56dp-minimum
app row token (22sp/28sp label, contiguous rows),
case/diacritic-insensitive substring matching across all apps regardless of
category view; tap launches; Enter/IME launches only when exactly one
exact displayed/custom/original match exists; zero results `No apps`; Back/
predictive back closes. A ⋮ `Drawer settings` button sits at the right of the search row and opens
the drawer settings card; **Category view** Chips (default) or None (List is
hidden/legacy only). Chips (2026-12-21 round): horizontal full-bleed row after
the search hairline, starting 20dp from the left and clipping at the right
screen edge, 8dp gaps, content-sized pills max 132dp single-line ellipsized,
unselected `#1E1E1E` tonal pills, selected white pill/black text, 48dp touch
targets; `All apps` fixed first, then the system `New` chip when non-empty,
then non-empty categories in Categories editor order. Selecting a chip filters
the list to that category in its manual app order, clears any search query,
cancels a pending auto-launch and scrolls to top, and is session-only (resets
to All apps on open; if the category becomes empty/deleted or `New` becomes
empty the drawer falls back to All apps); None hides the chips row and also
drops the selection to All apps, so returning to Chips starts on All apps.
**New** (drawer chip, 2026-12-26; configurable window schema v9 2026-12-28):
derived subset filter, no per-app persisted state — visible apps with
`firstInstallTime > 0`, `0 <= now - firstInstallTime < configured window`
(default 48 h, 1–168 h, Settings › Apps › `New apps window`) and no explicit
`category_overrides` entry (including an explicit Other); rows newest install
first then drawer label order; the app also stays in `All apps` and its
category chip. Choosing a category removes it from New at once; resetting to
Automatic re-enters New while inside the window; hidden and uninstalled apps
are excluded; a reinstall usually loses its overrides on package refresh and
is New again within the window (a surviving override excludes it); deleting a
category clears its overrides so recent apps re-enter New within the window;
installs made before this update inside the window appear as New; clock skew
(`firstInstallTime > now` or ≤ 0) is not New; updates do not reset the timer.
Changing the window applies immediately and retroactively; membership also
re-evaluates live while the drawer stays open. Accepted limitation: if Done is
not running as launcher and is not opened within the window, the window is
missed (no receiver/alarm/state). Distinct from **Review apps** (opt-in,
Settings-only, threshold 7–365 days) and never shown in Settings. Category
name `New` is reserved.
**A–Z rail** (fast-scroll index, 2026-12-26; schema v8 polish): right-edge
overlay band shown only on alphabetical lists — `All apps` in Chips view and
`Category view = None` — with empty query, the Auto-keyboard first attempt
finished, IME down, no floating card open, list actually scrollable, ≥2 letter
buckets and **Alphabet index** on; hidden on `New`, category chips, while
searching, while the IME is up and when Alphabet index is off. Buckets use the
displayed label's first code point folded by NFKD + stripped marks + uppercase
(else `#`); `#` (Other names) is first and maps to its first row even if
non-contiguous; non-Latin locales may show only `#` (known English-only v2
limit). Touch or drag jumps the list to the first app of that bucket; visible
letters are equally spaced by slot (first and last included; tight heights draw
an evenly distributed subset), and touching a drawn letter selects that letter
while positions between drawn slots interpolate skipped buckets. Pressing or
dragging shows a 48dp tonal letter preview with the active letter (fixed-dp,
hidden from accessibility; the earlier "no bubble" rule is reversed and this is
never a notification badge); active rail letter white; no section headings
(list stays flat); 48dp overlay with matching row end inset and
`systemGestureExclusion`; rail ends above the keyboard button when it shows;
every bucket (including skipped ones) has a semantic button with content
description (`Jump to %1$s`, `Other names`); drag primary, tap secondary, no
TalkBack pass claim.
Long-press opens the app action card. When
**Auto-launch single match** is on (Settings › Apps, default on), search
narrowing to exactly one partial match auto-launches it after a 350 ms pause
(continued typing cancels; multiple matches never launch); off restores
tap/Enter-only. Search always covers all apps regardless of chip/view (filter
ignored while query is non-empty). Opening a card/chip cancels a pending
auto-launch; dismissal never re-arms it until the query changes again.

**App categories**
Built-in categories `Games`, `Social`, `Productivity`, `Media`, `Other` plus
user-created custom categories (the name `New` is reserved for the drawer's
system chip: inline error `That name is reserved.`; a pre-existing category
named New remains); (implemented 2026-12-21;
schema v4 stores stable category IDs — built-ins keep theirs, renaming is
display-only; schema v5 adds `category_app_orders`). Auto placement maps Android `ApplicationInfo.category`
(API 26+) to built-in IDs; no language/Chinese chip; no label/package
heuristics in v2.0 (evaluate then add own documented table only if approved).
Manual per-component override stores a category ID, with `Automatic` reset;
cleaned on uninstall/package change and when its category is deleted.
`Other` is the undeletable, unrenamable, un-reorderable fallback and always
last. Editor order is user-defined via the drag grip (built-ins and custom
categories may interleave); new categories insert immediately before Other;
that order drives chips and any legacy List decoding (List UI hidden). Each
category also has an optional manual app order stored in schema v5
`category_app_orders` (component IDs): effective order = stored order for
current visible members + remaining members A–Z by displayed label; hidden
members stay stored and regain their position on unhide; uninstall prunes;
membership removal prunes; adding/override moves append when an order exists;
rename changes display only and never changes manual position; delete removes
the entry; Other order is allowed. Category apps opens on two pills:
`In <category> (count)` (default for non-empty categories; count is total
non-hidden members) and `All apps (count)`; search filters the current view;
removing the last member auto-switches to All apps; Other member rows are
informational (fallback cannot be removed; drag reorder still allowed) while
other categories keep removal semantics (manual override → Automatic when
that leaves the category, otherwise → Other; automatic member → Other;
non-member → this category); member rows drag-reorder with the shared grip;
no Done.

**Category view**
Drawer organisation setting, only `Chips` (default) or `None` (schema v5;
List is a hidden legacy stored value that decodes/renders as Chips). Chips =
horizontal chip row (`All apps`, then `New` when non-empty, then non-empty
categories in editor order) above a flat A–Z list or the selected category's
manual order/New install order. None = one flat A–Z list by display label and
no chips row (still gets the keyboard button and A–Z rail when eligible, never
the New chip). Search always covers all apps regardless of view/chip and
ignores the selected chip while non-empty. Set in
the ⋮ drawer settings card (Chips/None pills, applies immediately) and
mirrored in Settings › Apps (Chips/None ChoiceDialog).

**Auto keyboard**
Drawer setting (default on; implemented 2026-12-21). On =
the keyboard opens (search field focused) as soon as the drawer opens, as
today. Off = the drawer opens as a browsable list with no keyboard; tapping
the search field focuses it normally. Opening the app action card or drawer
settings card clears search focus and hides the IME; these cards use
system-bar + display-cutout insets only (no IME) so they stay centred while the
keyboard dismisses (no recenter jerk). Query text is preserved; dismissing a
card never refocuses the search field or re-shows the IME even with Auto
keyboard on; Back closes only the card and leaves the drawer open. Inline
rename is the only IME-aware card state (centres above the keyboard). **Floating
keyboard button** (2026-12-26): bottom-right thin-line glyph, 48dp target,
square `Void` backing, `Open keyboard` content description, press feedback;
shown while the drawer is open, the Auto-keyboard first attempt has completed,
the IME is not visible and no floating card/inline rename is open (Chips and
None); tapping focuses the search field and requests the IME without changing
query, chip or scroll (opens only, never toggles); hidden while the IME/search
is up; after card dismissal it may appear but never re-shows the IME itself.
Visibility follows IME visibility, not focus (hardware keyboards may leave the
button showing harmlessly). Set in the ⋮ drawer settings card and mirrored in
Settings › Apps beside Auto-launch single match (which is unaffected).
**Alphabet index** (schema v8, default on) is the separate A–Z rail toggle in
the same two places; the rail waits for the Auto-keyboard first attempt and
hides while the IME is visible, so it never flashes or fights the keyboard.

**Rename**
Custom launcher label per component, displayed everywhere in Still (drawer,
search results, Home apps, Right shortcuts screen/pickers, gesture rows, Hidden apps
restore, accessibility labels). Renaming changes display only: manual category
order is component-keyed and never changes position; alphabetical tails use
the drawer's locale-aware collator. Search matches both custom and original
installed labels and results display the custom label; sorting uses displayed
label. Trimmed; blank/whitespace resets to original; ~40-char cap with signed
error; `Reset name` inside the app action card's inline rename. Exact
IME/Enter match launches only when exactly one app matches across
custom/original names. Implemented 2026-12-21: rename
happens inline in the app action card — tap the pencil and the card swaps to
the field in place; the separate Rename dialog is deleted. Category names
rename the same way, inline in the category apps screen header; blank,
duplicate and >24-char names show inline errors.

**App action card** (formerly app action sheet)
Long-press an app row in the drawer to show a centred floating tonal card
(`#111111`, 28dp radius, no border or hairlines, dim scrim, fade+scale
StillMotion) with, in order: `Add to Home screen` (disabled muted `On Home`
when already on Home; disabled with helper `Home is full (5 apps). Remove one
to add this.` when Home has 5 apps; adding appends at the end, dismisses the
card, stays in the drawer and toasts `%1$s added to Home.`), `Hide app`,
`Change category`, `Uninstall`, and muted `Cancel` below spaced, not ruled,
rows are minimum 56dp high with press feedback and scroll when height is
constrained. The app name is a heading
with a circular tonal pencil button at the far right (content description
`Rename`, ≥48dp target) that swaps the card to inline rename; there is no
Rename action row and no separate Rename dialog. Implemented 2026-12-21,
superseding the former centred square
hairline-bordered dialog.

**Home action cards**
Long-press a Home app row (all alignments) or a Right shortcut glyph opens a
centred floating card using the same shared `FloatingCardDialog` surface/motion
as the drawer action card. Home app card: Remove from Home (placement-only; no
confirmation; app stays installed/visible elsewhere and does not trigger the
Hidden-apps warning), Replace app (pushes shared picker titled `Replace app`),
Change order (shown only with 2+ items; swaps the card in place to a drag-grip
list where the top is first on Home), muted Cancel. Shortcut card has Remove
shortcut / Replace shortcut / Choose icon / Change order (2+ shortcuts);
Choose icon only opens the glyph picker. Replace picker is
single-tap, excludes hidden apps and apps/current slots already in use,
revalidates at commit, preserves the slot index and returns Home; Back returns
unchanged. Reorder rows use the shared ≡ grip, lifted `#1E1E1E`/16dp; order
saves on drop and Done/Back/scrim close without reverting completed drops
(mid-drag cancel cancels the pending drop). Empty-Home long-press still opens
Settings; Home app/shortcut rows consume long-press so it never doubles.

**Hidden apps**
Apps hidden from everywhere in Done (drawer, search, Home apps, shortcuts,
gesture targets). Cosmetic, not privacy/security — hidden apps remain installed
and still count in screen time; notifications and alarms still run. Restore in
Settings › Apps › Hidden apps (`Show app`). Hiding an app that occupies a swipe
target, Home apps or Right shortcuts shows a confirmation before hiding;
confirmed hide removes those placements and sets affected swipes to `Off`
immediately (restoring later never reassigns). Uninstalled/unresolvable targets
silently reset assigned swipes to `Off`; no `Not available` state. Clean
labels/hidden/category/Home/shortcut/gesture references on uninstall/package
removal. Hidden apps remain in store inside `category_app_orders` and regain
their stored position on restore (order is not a placement; the never-reassign
swipe rule is unaffected); categories with only hidden members count as empty
for chips/pills. `Show app` also clears any app-review state for that component.
Review-hidden apps are ordinary hidden apps (see **App review**); the existing
Hide contract is unchanged and never auto-unhides.

**App review**
Opt-in, Settings-only watch for drawer apps not opened for a while (Settings ›
Apps › Review apps; schema v7/v8; English-only). Off by default; no sampling or
record writes happen before `Turn on`; it uses the existing Usage access and
never appears outside Settings (no badges, popups, notifications or Home/drawer
changes). Choices are `Not now` (snoozes review 30 days), `Hide app` (the
existing indefinite cosmetic Hide with placement confirmation/toast; review
checks back in 30 days while still hidden: `Still hidden · ...`, with `Keep
hidden` for another 30 days, `Show app` via Hidden apps, or `Uninstall`), and
`Uninstall` only when `canUninstall` (never a System-app label; when blocked
the row is omitted and `This app can't be uninstalled.` explains). Manual Hide
from the drawer never enters review; an observed open elsewhere clears review
timers/snooze without unhiding; nothing auto-unhides or restores placements.
`Review after` (schema v8; custom range schema v9 2026-12-28) offers 30/60/90-
day quick presets plus `Custom…` (7–365 days, default 60) for the last-used
and no-opens-seen thresholds, shown only while review is on with Usage access;
changing it re-evaluates stored data only (no sample, no timer changes).
New-app threshold stays 30 days, grace 7 days, snooze and hidden re-check
30 days, 6 h sample throttle, 72 h gap guard and 62-day usage query stay
fixed. Hidden-return ignores the threshold and shows true days.
Opt-out `Turn off` asks for confirmation (`Turn off Review apps?`; records and
snoozes on this device are deleted, hidden apps stay hidden and won't be
checked again), deletes all review records/timestamps without touching hidden
apps, and keeps the threshold preference. Done only claims what Usage access
reports: effective tracking starts at opt-in/first sample (reset on >72 h gap,
clock rollback or access re-grant); 7-day grace shows no rows (`Review is on`
warm-up); apps installed after tracking with no observed open surface at 30
days (`Not opened since install · N days`); everything else surfaces at the
chosen threshold since last observed open (`Not opened in N days`) or tracking
start (`No opens seen · N days`). Worst first (days descending, then label);
local calendar days; no "opened once" tier; Done itself excluded; work profiles
out of scope. Missing or revoked Usage access shows `Usage access is off` and
writes nothing, never a stale count; `Open usage access` keeps the existing
manual fallback. One static Settings-search row (label `Review apps`, keywords
`review, unused, unopened, opened, last used, cleanup, snooze, threshold,
days, custom, interval`); the `New apps window` row has its own Apps-group row
and search keywords; app rows and the live count stay out of search. On-device records only
(last-opened times, snooze/hidden timers); pruned in package cleanup; turn-off
deletes them (threshold preference kept).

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
long-press/swipe. Must not fire from app/shortcut labels or while any screen
(Drawer, Settings/Setup, Notes, pickers, sheets, action/replace cards, dialogs)
is open.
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
re-defaults. Swipe-up still opens the drawer. Precedence on empty Home: system edge gestures
> swipe-up drawer > horizontal swipes > double-tap lock > long-press Settings;
Home app/shortcut rows consume tap/long-press (their action cards open
instead), and home pointer handlers only apply to empty background;
axis-locked threshold, diagonals resolved by initial direction; never fires
while IME/overlays/pickers/sheets/cards/Notes/Settings/Drawer are open. Hidden/
uninstalled/disabled target resets assigned swipe(s) to `Off`; no `Not
available` row or copy; picker lists non-hidden installed apps only. Hiding an
assigned app warns before hiding and turns affected swipes Off; when neither
swipe targets Notes, Gestures shows `Set a swipe to Notes to open your notes.`.
Per-alignment hit regions documented.

**Notes**
Built-in local text notes opened only by swipe target (default left); helper
shown in Gestures if neither swipe targets Notes. UI name `Notes`; monochrome
Still style; original copy; dialogs/options/overflow/Edit note use the shared
floating card, Edit note field is 16dp `#1E1E1E` with hairline outline and
selection uses the shared 5dp-radius checkbox. Separate app-private file `filesDir/notes.json`
(versioned UTF-8 JSON envelope, not settings DataStore), single serialized
writer, temp write + fsync + atomic rename, caps 500 notes × 2,000 Unicode
code points (newlines count); no Room, backup, export or sync; zero-byte/
malformed/over-cap/unsupported file preserved untouched with load-error state
and edits disabled (never silently wiped; recovery only by clearing app
storage). State: bottom `Write a note` input + add; no blank/whitespace notes;
display not-done then done, oldest first within each group (stored array =
creation order newest-first; new notes appear at the bottom of active notes);
double-tap toggles done (single-tap sheet waits for the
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
