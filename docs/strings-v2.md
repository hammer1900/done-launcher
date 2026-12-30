# Done — v2 user-facing copy deck

> Naming note (2026-12-21): product name is **Done** (formerly Still). Copy in
> this deck and `strings.xml` has been renamed Still → Done (user-facing
> strings only; resource keys and code identifiers keep `still`). Listing and
> README must plainly state the app is under active development with frequent
> updates and no feature bloat.

Status: **approved copy deck (2026-12-20), implemented for v0.2/v0.3,
v0.4, the 2026-12-21 polish/Atlas pass, the 2026-12-21 floating-card
workflow (app action card, inline rename, drawer settings card, Category view
None/List, custom categories, Auto keyboard) and the 2026-12-21 schema v5
round (chips restored / List hidden, Home & shortcut action cards, Replace
picker, global drag reorder with retained Move up/Move down a11y actions,
members-first Category apps, consistency pass) — all copy below now exists in
`strings.xml` (see `docs/state.md` for verification).** English-only. Unchanged v1 strings remain in
`docs/strings.md`; every new or changed string/state must live in
`strings.xml`, not hard-coded in composables. All wording below is original
Done copy.

Implementation note: v0.2/v0.3 strings are in `strings.xml`. v0.4 copy below
lands with that stage. Privacy & credits ships owner-supplied links:
`Join the community on Discord`, highlighted `Star the repo on GitHub`
(`github.com/hammer1900/done-launcher`), and `Send feedback` (`mailto:`);
`Say thanks` was removed 2026-12-22. Everything else in Privacy & credits is
implemented.

Forbidden user-facing brand words: standalone competitor brand names
(case-insensitive; checked before code and before sign-off). `Productivity` is
a generic category label, not a brand word.

## Home status text (2026-12-21 polish)

| Context | Copy |
| --- | --- |
| Battery line | `Sun. 20 Dec. 38%`; identical charging or not — no charging glyph or spoken charging state (removed 2026-12-26) |
| Clock tap content description | `Open clock app` (tap opens the system clock app) |
| Date tap content description | `Open calendar app` (tap opens the calendar at today) |

## Changed / superseded v1 strings

| Context | v2 copy / behavior |
| --- | --- |
| Menu button content description | `Open menu` (replaces `Open app drawer`; ellipsis opens unified Settings directly; Settings hub removed) |
| Drawer opening | Swipe up on empty Home only; Settings has no drawer entry |
| Setup first-run behavior | Setup auto-opens once while setup unseen; `Done` marks seen; Wallpaper appears as the last, skippable first-run step (see Wallpaper) |
| Double-tap lock row | Stays always-on status/enable (`Ready` / `Not enabled`, action `Open accessibility settings`); no Off toggle |
| Right shortcuts rail | Up to 4 app shortcuts + fixed Menu button (`Open menu`); defaults Camera/Settings/Phone until changed in Settings > Layout > Right shortcuts |
| Drawer long-press | Opens app action sheet (no longer a no-op) |
| All Done screens status bar | Hidden by default on every Done screen (incl. Setup, first-run wallpaper and Notes), controlled in Settings › Appearance; other apps keep their own status bar |

## Settings

Single unified Settings root opened directly by the Menu button and by
long-press on empty Home. The former Settings hub (`Shortcut settings` /
`Launcher settings` rows) is removed. All paths use `Settings > ...`.

| Context | Copy |
| --- | --- |
| Screen title | `Settings` |
| Search field placeholder and content description | `Search settings` |
| Search clear control content description | `Clear search` |
| Search no-results state | `No settings found` |
| Back control content description | `Back` |
| Close control content description (sheets/dialogs) | `Close` |
| Group headings (in order) | `Layout`, `Appearance`, `Gestures`, `Apps`, `Permissions & setup`, `Privacy & credits` |
| Left empty Settings with Back | Returns Home; pushed sub-screen returns to Settings root; Back on active search clears query first; IME Back hides keyboard first |
| Search result tap | Invokes that row's normal action/destination only; never changes a value directly; returning from pushed screen preserves query/results |
| Search matching | Normalized case/diacritic-insensitive substring over closed registry: setting rows below, their group names, current row display values, and the keyword table; hidden/visible app labels, pickers, sub-screens, Notes, privacy prose/links, version, repo/community links excluded |

### Search keyword table (closed index)

Approved keywords supplement row labels, group names and current display
values (all lowercase, matched as normalized substrings).

| Row | Additional keywords |
| --- | --- |
| Right shortcuts | `shortcut, shortcuts, right, rail, icons` |
| Home alignment | `layout, align, left, center, right, home` |
| Font family | `font, typeface, poppins, system, text` |
| Font size | `font, size, scale, text, small, large` |
| Wallpaper | `wallpaper, background, black, photo, lock screen` |
| Status bar | `status bar, hidden, shown, home, drawer` |
| Swipe left | `gesture, swipe, left, notes, app` |
| Swipe right | `gesture, swipe, right, notes, app` |
| Double-tap lock | `lock, double tap, screen off, accessibility` |
| Home apps | `home, apps, labels, choose, selected` |
| Hidden apps | `hidden, hide, restore, show app, apps` |
| New apps window | `new, recent, installed, window, chip, hours, days` |
| Review apps | `review, unused, unopened, opened, last used, cleanup, snooze, threshold, days, custom, interval` (row value is static/blank in search; live count and app rows excluded) |
| Default launcher | `launcher, home, default` |
| Usage access | `usage, screen time, permission, access` |
| Weather location | `weather, location, forecast, permission` |
| Read font licence | `font, licence, license, poppins, sil, ofl` |
| Category view | `drawer, category, categories, view, none, chips, chips row, filter` |
| Edit categories | `drawer, category, categories, edit, custom, rename, delete, apps` |
| Auto keyboard | `drawer, keyboard, search, focus, auto, open` |
| Alphabet index | `drawer, alphabet, index, a-z, letters, rail` |

## Right shortcuts

Pushed sub-screen reached from the single `Right shortcuts` row in Settings ›
Layout (design decision: not inlined). Screen title and row label are both
`Right shortcuts`; the old `Shortcut settings` label is retired.

| Context | Copy |
| --- | --- |
| Root row | `Right shortcuts` — value `%1$d selected` (1–4) or `None selected`; sits in `Layout` immediately after `Home alignment`; opens this screen |
| Screen title | `Right shortcuts` |
| Helper text | `Hold the grip to reorder. Choose up to 4 shortcuts.` |
| Empty state | `No shortcuts yet.` |
| Empty-state hint | `Add up to 4 apps to the right side of Home.` |
| Add action | `Add shortcut` |
| Picker title | `Add shortcut` |
| Picker search placeholder | `Search apps` |
| Picker zero results | `No apps` |
| Limit message (at 4) | `You can choose up to 4 shortcuts.` |
| Row controls content descriptions | `Reorder %1$s` grip with accessibility actions `Move up`, `Move down`; `Remove shortcut` for ×; no visible arrows |
| Unavailable app | Automatically removed; no extra toast |
| Rail terminator | Menu button `Open menu` (not editable/removable) |
| Reset to defaults | Not offered in v2 |

## Settings groups

| Context | Copy |
| --- | --- |
| Root screen title | `Settings` (groups listed above) |

### Layout

| Context | Copy |
| --- | --- |
| Row | `Home alignment` — value `Left`, `Center`, or `Right` |
| Row | `Right shortcuts` — value `%1$d selected` or `None selected`; opens Right shortcuts screen |
| Selector screen title | `Home alignment` |
| Selector option labels | `Left`, `Center`, `Right` |
| Selector option content descriptions | `Left layout`, `Center layout`, `Right layout` (one accessible node per option with selected state; preview canvas is decorative) |
| Preview rule | Shared live Home layout scaled into a pure-black phone-proportioned canvas inside the 24dp `#111111` tile using real window aspect, font scale and insets (no status-bar icons, RoleHint, lock hint or star prompt). Renders actual regions/caps/glyphs (max 5 Home apps, max 4 shortcuts + fixed Menu button); omit empty app rows/glyphs only, never Menu or placeholder App rows; non-interactive |

### Appearance

| Context | Copy |
| --- | --- |
| Row | `Font family` — value `System default` or `Poppins` |
| Row | `Font size` — values `0.8x`, `0.9x`, `1.0x`, `1.1x`, `1.2x`, `1.3x`, `1.4x` (default `1.0x`) |
| Row | `Wallpaper` — opens Wallpaper screen |
| Row | `Status bar` — value `Hidden` (default) or `Shown` |
| Status bar explanation | `Applies on every Done screen. Other apps keep their own status bar.` |
| Status bar switch content description | `Show status bar in Done` (state read as `Hidden` / `Shown`) |

### Gestures

| Context | Copy |
| --- | --- |
| Row | `Swipe left` — value `Off`, `Notes`, or an app's display label (default `Notes`) |
| Row | `Swipe right` — value `Off`, `Notes`, or an app's display label (default Camera if resolvable, else `Off`) |
| Helper text | `Swipes work on empty Home only.` |
| Conditional helper (when neither swipe targets `Notes`) | `Set a swipe to Notes to open your notes.` |
| Row content description | `Swipe left: %1$s`, `Swipe right: %1$s` |
| Picker title | `Swipe left` or `Swipe right` |
| Picker choices | `Off`, `Notes`, then section `Apps` listing non-hidden launcher apps |
| Picker zero apps | `No apps` |
| Hidden/uninstalled target | Removed from picker; assigned swipe(s) reset to `Off`; no `Not available` row/copy |
| Row | Double-tap lock — `Double-tap lock` with existing `Ready` / `Not enabled` status and `Open accessibility settings` action; existing explanation `Turns off the screen when you double-tap empty Home. Reads nothing, collects nothing.` |

### Apps

| Context | Copy |
| --- | --- |
| Row | `Home apps` — existing v1 summary (`%1$d selected` / `None selected`), action `Choose apps`; picker hint `Choose up to 5 apps. Hold the grip to reorder.`; selected rows reorder via ≡ grip (a11y Move up/Move down), tap name removes, Done saves, Back discards |
| Row | `Hidden apps` — summary `%1$d hidden` or `None hidden` |
| Hidden apps screen title | `Hidden apps` |
| Hidden apps explanation | `Hidden apps don't appear in Done. They still count in screen time.` |
| Hidden apps empty state | `No hidden apps` |
| Restore action | `Show app` |
| Restore control content description | `Show %1$s` (display label) |
| Review apps row (schema v7/v8) | `Review apps` — value `Off`, `%1$d to review` (plural), `None to review`, or `Usage access off`; opens the Review apps screen |
| Auto-launch row | `Auto-launch single match` with value `On` / `Off` (Settings › Apps; default on) |
| Auto-launch explanation | `In the app drawer, when search matches one app it opens by itself. Turn off to choose the app yourself.` |
| Auto-launch switch content description | `Auto-launch the only matching app in the drawer` |
| Category view row (schema v5, 2026-12-21 round) | `Category view` — value `Chips` (default) or `None`; opens the Chips/None selector; mirrors the drawer settings card pills (same state); legacy List is hidden |
| Edit categories row (locked 2026-12-21) | `Edit categories` — value `%1$d categories` (pluralised); opens the Categories screen; mirrors the drawer settings card row |
| Auto keyboard row (locked 2026-12-21) | `Auto keyboard` switch (default on) with explanation `Keyboard opens with the drawer.`; switch content description `Auto keyboard`; mirrors the drawer settings card switch (same state) |

### Permissions & setup

Reuses approved v1 Setup strings unchanged: `Default launcher`, `Usage access`,
`Weather location`, their `Set`/`Not set`, `Granted`/`Not granted`/
`Unavailable`, actions (`Set as default`, `Open usage access`, `Allow
approximate location`), explanations, manual usage fallback and
location-services-off guidance. Usage access explanation (schema v7):
`Reads your app usage on this device only to show today's screen time and,
with app review on, when apps were last opened.`

### Privacy & credits

| Context | Copy |
| --- | --- |
| Heading | `Privacy & credits` |
| Privacy text (updated schema v7) | `Only weather leaves the device: rounded approximate coordinates are sent to Open-Meteo to fetch the forecast. With app review on, Done keeps last-opened times on this device; turning review off deletes them. Nothing else is sent anywhere.` |
| External links notice | `Links open in external apps, which have their own privacy policies.` |
| Existing attribution (unchanged) | `Weather data by Open-Meteo (CC-BY 4.0)` |
| Font notice | `Poppins font: Copyright 2020 The Poppins Project Authors, licensed under the SIL Open Font License 1.1.` |
| Font licence action | `Read font licence` (opens bundled OFL text) |
| Done licence notice | `Done is free software under GPL-3.0-or-later.` |
| Source/star action | `Star the repo on GitHub` — highlighted primary pill (white pill, black text); opens `https://github.com/hammer1900/done-launcher` in an external https handler; excluded from settings search |
| Feedback action | `Send feedback` — hands `mailto:` to the phone mail app with subject `Done feedback`; address lives only in code, never in UI text; excluded from settings search |
| Mail subjects | `Done feedback` |
| Star prompt title | `Enjoying Done?` |
| Star prompt body | `Done is free, open source and has no ads or tracking. If it makes your phone quieter, please star the repo on GitHub.` |
| Star prompt actions | `Later` (snoozes 20 days) and `Star on GitHub` (opens the repo; stops reminders locally — the app cannot verify a GitHub star) |
| Star prompt schedule | First due 2 days after install/upgrade; `Later` or dismissing snoozes 20 days; `Star on GitHub` marks it handled locally |
| External link failure | `No app found to open this link.` (toast; no package preflight queries/new permissions) |
| Mail app missing | `No email app found.` (toast) |
| Discord action | `Join the community on Discord` — opens `https://discord.gg/gUpTwwxfSu` in an external https handler; excluded from settings search |
| Version line | `Done %1$s` (versionName) |

## Home alignment selector

Uses the Layout table above. Selecting `Left`, `Center`, or `Right` applies
immediately and persists; Back returns to Settings. No separate apply button.
The preview is a live scaled rendering of the shared Home layout (same
formatters/live state as Home), not a bitmap screenshot; it never exposes
individual app/shortcut controls to accessibility.

## Wallpaper

| Context | Copy |
| --- | --- |
| Settings row | `Wallpaper` (Settings › Appearance) |
| Wallpaper screen title | `Wallpaper` / first-run step title `Wallpaper` |
| Intro | `Set both your Home screen and lock screen wallpaper to black, or choose your own.` |
| Choice 1 | `Use black` |
| Choice 2 | `Choose wallpaper` |
| Defer (first-run step) | `Not now` (leaves the current wallpaper untouched; closes first-run flow to Home) |
| Confirmation title | `Replace your wallpaper?` |
| Confirmation body | `Done will set both your Home screen and lock screen wallpaper. Your current wallpaper, including a live wallpaper, will be replaced and can't be restored from Done.` |
| Confirm action | `Replace wallpaper` |
| Cancel action | `Cancel` |
| Success toast | `Wallpaper updated.` |
| Picker could not open | `Couldn't open the photo picker. Nothing was changed.` |
| Wallpaper total failure | `Couldn't change the wallpaper. Nothing was changed.` |
| Lock screen failure after Home succeeded | `Home screen wallpaper changed. The lock screen wallpaper couldn't be changed on this device.` |
| Picker cancel | No message; nothing changed |
| No crop UI copy | None — automatic center-crop to the main display |

## App categories (App drawer) — schema v5 chips restored

Category chips row restored under the drawer search hairline (2026-12-21
schema v5 round); List view is hidden/legacy only and decodes as Chips.

| Context | Copy |
| --- | --- |
| Category view pills | `Chips` (default), `None`; selected = white pill/black text; pill tap applies immediately and closes the card |
| Chip bar content description | `App categories` |
| First chip | `All apps` (fixed first; not reorderable) |
| New chip | `New` (system chip, fixed directly after `All apps`, shown only when ≥1 visible app is New; newest install first; not a category, never in the Categories editor) |
| Following chips | Non-empty categories in Categories editor order (custom names as entered; category name `New` is reserved) |
| Chip content description | Live label with selected/tab state; content chips max 132dp single-line ellipsized, 8dp gaps, row starts 20dp in and clips at right screen edge |
| Chip selection | Session-only; resets to All apps on open; tapping a chip clears the search query, cancels pending auto-launch and scrolls to top; empty/deleted selected category or empty `New` falls back to All apps |
| None view | Flat A–Z list by display label; no chips row; selection resets to All apps (returning to Chips starts on All apps) |
| Chips view | Selected chip filters list to that category (manual app order); All apps is A–Z |
| Search scope | Always all apps regardless of active chip; existing `Search apps` / `No apps` strings; non-empty query shows global results and ignores selected chip |
| Auto-launch | Card/chip opens cancel pending timer; dismissal never re-arms until query changes |

## Drawer round (2026-12-26): New chip, keyboard button, A–Z rail

New copy tokens implemented in `strings.xml` (code hygiene; no accessibility
claim). The original drawer round added no Settings rows/search entries/keys;
the schema v8 follow-up below adds the `Alphabet index` row/key and the rail
letter preview. No permissions or network.

| Context | Copy |
| --- | --- |
| New chip label | `New` (system chip; semantics same label, selected/tab state; window configurable 1–168 hours in Settings › Apps) |
| Keyboard button content description | `Open keyboard` (floating 48dp thin-line keyboard glyph, no visible label; shown while drawer open, IME down, no card open; tap focuses search + opens IME, opens only) |
| A–Z rail letter content description | `Jump to %1$s` (e.g. `Jump to W`; shown on alphabetical `All apps` / `None` while search is empty and IME is down) |
| A–Z rail `#` content description | `Other names` (`#` sorts first on the rail; covers digits, symbols and non-Latin names) |
| Reserved category name error | `That name is reserved.` (inline; blocks a new/renamed category called `New` case/diacritic-insensitively) |

## Drawer app action card (locked 2026-12-21)

Floating tonal card replacing the former centred hairline dialog (and the
explored bottom sheet). Long-press opens it; pencil swaps it in place to
inline rename (below). No drag handle.

| Context | Copy |
| --- | --- |
| Card title | App's displayed name, with a circular pencil icon button at the far right whose content description is `Rename` (swaps the card to inline rename; no Rename action row, no separate dialog) |
| Action 1 | `Add to Home screen` (disabled muted `On Home` when already on Home, description `%1$s is on Home`; disabled with helper `Home is full (5 apps). Remove one to add this.` when Home has 5 apps; adds to end of Home and toasts `%1$s added to Home.`, stays in drawer) |
| Action 2 | `Hide app` |
| Action 3 | `Change category` |
| Action 4 | `Uninstall` |
| Cancel | `Cancel` |
| Uninstall unavailable (Done/system/uninstallable) | `This app can't be uninstalled.` |
| Uninstall screen could not open | `Couldn't open the uninstall screen for this app.` |
| Uninstall cancel | No message; nothing changed |
| Hide outcome toast | `%1$s is hidden. Restore it in Settings > Apps > Hidden apps.` |
| Hide confirmation when app is used by placements | Title `Hide %1$s?`; body `Hiding %1$s removes it from %2$s.` where %2$s joins affected placements from `Swipe left`, `Swipe right`, `Home apps`, `Right shortcuts`; if any swipe is affected append `Affected swipes will be set to Off.`; actions `Hide app` / `Cancel`; cancel changes nothing; no confirmation when no placements are affected |
| Row long-press content description | None extra; long-press opens the app action card |

## Inline rename — app (locked 2026-12-21)

Replaces the former Rename dialog. Tapping the pencil swaps the card to
this state in place; the card centres above the IME while editing.

| Context | Copy |
| --- | --- |
| Field label | `App name` (set small-caps in the card) |
| Helper text | `Shown everywhere in Done. Search still finds the original name.` |
| Original-name hint | `Original name: %1$s` |
| Save action | `Save` (white pill) |
| Cancel action | `Cancel` (discards; stays in the card) |
| Reset action | `Reset name` (shown only when a custom name exists) |
| Blank / whitespace behavior | Trimmed; saving blank resets to the original name (no error copy) |
| Length error | `Use 40 characters or fewer.` (inline; card stays open) |
| Search behavior | Matches displayed name and original installed name; results display the custom name |
| Sorting | Uses displayed custom label |
| Exact IME/Enter match | Launches only when exactly one app matches exactly across custom and original names; otherwise no launch |

## Change category picker

| Context | Copy |
| --- | --- |
| Title | `Change category` |
| Options | `Automatic`, then every category in editor order: `Games`, `Social`, `Productivity`, `Media`, custom names in creation order, `Other` |
| Helper | `Automatic uses the app's own category.` |
| Cancel action | `Cancel` |
| Current state | Current option marked selected; choosing `Automatic` clears the override; list scrolls when categories overflow |

## Drawer settings card & Category view (locked 2026-12-21)

The ⋮ button at the right of the drawer search row (content description
`Drawer settings`, 48dp) opens this floating card — same container as the
app action card. Category chips are restored (schema v5) and the List view is
hidden/legacy-only.

| Context | Copy |
| --- | --- |
| Card title | `Drawer` |
| Category view label | `Category view` |
| Category view pills | `Chips` (default), `None`; selected = white pill/black text; pill tap applies immediately and closes the card; List hidden |
| Edit categories row | `Edit categories` — value `%1$d categories` (pluralised); pushes the Categories screen |
| Auto keyboard label | `Auto keyboard` |
| Auto keyboard explanation | `Keyboard opens with the drawer.` |
| Auto keyboard switch content description | `Auto keyboard` (state On/Off); default on; toggling applies immediately in place |
| Alphabet index label | `Alphabet index` |
| Alphabet index explanation | `Letters for jumping through the full app list.` |
| Alphabet index switch content description | `Alphabet index` (state On/Off); default on; toggling applies immediately in place; mirrored in Settings › Apps |
| Cancel | `Cancel` |
| None view | Flat A–Z list by display label; no headings, no chips row; still gets the keyboard button and the A–Z rail when eligible (never the New chip) |
| Chips view | Chips row above filtered/flat list; legacy stored List renders as Chips and is not selectable |
| Search scope | Always all apps regardless of Category view/chip; includes New apps |
| Keyboard button | Floating `Open keyboard` button bottom-right; visible while the drawer is open with the IME down and no floating card/inline rename open; tap focuses search and opens the IME (opens only; query/chip/scroll preserved); appears after card dismissal but never re-shows the IME itself |
| A–Z rail | Right-edge fast-scroll index on alphabetical `All apps` and `None` only while query is empty, the Auto-keyboard first attempt has finished and the IME is down; letters present in the current displayed-label list, `#` (Other names) first for digits/non-Latin; touch/drag jumps to first app of that letter; equal visual spacing with slot-based touch mapping; a 48dp tonal letter preview shows the active letter only while pressing/dragging (hidden from accessibility); hidden on New, category chips, while searching, when Alphabet index is off, and while the IME is up |
| Card/IME behavior | Opening the card clears search focus and hides IME; card uses non-IME insets so it does not recenter while keyboard dismisses; query preserved; dismissal never refocuses or re-shows keyboard; Back closes card only |

## Edit categories screen (locked 2026-12-21)

Pushed screen; also reached from Settings › Apps › Edit categories.

| Context | Copy |
| --- | --- |
| Screen title | `Categories` |
| Helper text | `Tap a category to edit its apps. Hold the grip to reorder.` |
| New-category button content description | `New category` (`+` circular button, top right) |
| New-category row | `+ New category` (same action; creates a category and opens its apps screen in rename mode) |
| Row | Category name + count (`%1$d apps` pluralised, or `No apps`); content taps open category apps; trailing ≡ grip (a11y Move up/Move down) drag-reorders categories immediately; no visible arrows; no per-row pencil (chevron replaced by grip) |
| Reorder rules | Categories editor order is user-defined (built-ins/customs may interleave); `Other` stays fixed last with no grip; new category still inserts before Other |
| Other row count line | `%1$d apps · default` |
| Row content description | None extra; the row is a button to the category apps screen |

## Category apps screen (schema v5, 2026-12-21 round)

| Context | Copy |
| --- | --- |
| Screen title | The category's name (`Other` shows no pencil: it cannot be renamed) |
| Pencil content description | `Rename category` (absent for `Other`) |
| Count line | Non-Other: `%1$d apps · tap to add or remove` (pluralised; updates live as apps toggle). Other: `%1$s · default` (`57 apps · default`) |
| Removal helper | `Removed apps return to Automatic — or to Other if they land here automatically.` |
| Other helper | `Other is the automatic fallback — apps without another category stay here. Hold the grip to reorder.` |
| View pills | `In %1$s (%2$d)` (default for non-empty category; count = total non-hidden members) and `All apps (%1$d)`; selected = white pill/black text; disabled In pill when 0 members; pills max 2 lines ellipsized; removing the last member auto-switches to All apps |
| Search field placeholder | `Search apps` (existing drawer string); filters within the active view; pill count is never search-filtered |
| Member rows | Shared 18dp/5dp-radius checkbox (`✓` = member) + display label; tapping row toggles membership immediately; trailing ≡ grip (a11y Move up/Move down) drag-reorders members when search is empty and not renaming; order saves on drop |
| Other member rows | Informational only (no checkbox/toggle; cannot be removed); label + ≡ grip drag reorder allowed |
| All apps rows | Shared checkbox + display label + muted current-category word for non-members; alphabetical; tap toggles immediately; no grip |
| Zero search results | `No apps` (existing string) |
| Toggle semantics | Manual override → Automatic when that leaves the category, otherwise → `Other`; automatic member → `Other`; non-member → override this category |
| Order storage | `category_app_orders` per category: stored order for visible members then remaining A–Z; hidden members keep slots and return on restore; no Done (order saves on drop) |

## Category rename & delete (locked 2026-12-21)

Pencil in the category apps header turns the title into the field in
place; the app list pauses while editing. Back/Cancel discards.

| Context | Copy |
| --- | --- |
| Field label | `App name` is **not** used here; the field holds the category name with no separate label |
| Save action | `Save` (white pill) |
| Cancel action | `Cancel` |
| Delete action | `Delete` (shown only while renaming; absent for `Other` and for a just-created unsaved category) |
| Blank-name error | `Give the category a name.` (inline; stays in edit mode) |
| Duplicate-name error | `A category with that name already exists.` (inline; case/diacritic-insensitive against other categories) |
| Reserved-name error | `That name is reserved.` (inline; `New` is reserved for the drawer's system chip) |
| Length error | `Use 24 characters or fewer.` (inline) |
| Delete confirmation (non-empty only) | Title `Delete %1$s?`; body `Apps in %1$s will move to Other or back to Automatic.`; actions `Delete` / `Cancel`; confirmed delete returns to the Categories list |
| Delete empty category | No confirmation; deletes immediately and returns to the Categories list |

## Hidden apps screen

See Apps table above. `Show app` restores the app; no confirmation needed, and
clears any app-review record for that component.

## New apps window (schema v9, Settings › Apps)

| Context | Copy |
| --- | --- |
| Row | `New apps window` — value `%1$d hours` or `%1$d days` (pluralised; default 48 hours); content description `New apps window: %1$s` |
| Dialog | Title `New apps window`; helper `Apps installed within this time appear in the New chip. Choosing a category removes an app from New.`; quick options `6 hours`, `12 hours`, `1 day`, `2 days`, `3 days`, `7 days`, `Custom…`; presets apply immediately and close |
| Custom dialog | Numeric field `Hours (1–168)` with `Save`/`Cancel`; inline error `Use 1 to 168 hours.`; valid range 1–168 hours, default 48; applies immediately and re-evaluates retroactively |
| Behavior | New membership derives live from `firstInstallTime`, current time and the configured window; category override still excludes; changing the window never changes Review data or timers |

## App review (opt-in, schema v7/v8/v9)

All copy lives in `strings.xml`; the screen is reached only from Settings ›
Apps › Review apps. No new permissions/network/background work; records stay
on-device and opt-out deletes them (the chosen threshold preference is kept).

| Context | Copy |
| --- | --- |
| Off / first run title | `Review apps` |
| Off explainer | `Review looks at apps you haven't opened in a while, using Usage access on this device only.` |
| Off reassurance | `Nothing is hidden, removed or changed unless you choose. Nothing leaves this device.` |
| Opt-in action | white pill `Turn on` |
| Off note | `You can turn this off any time.` |
| List helper | `Apps not opened in a while. Tap one to decide.` |
| List footnote | `Done only knows what Usage access reports. Hidden apps still count in screen time; review checks hidden apps again after 30 days.` |
| List meta (observed open, chosen threshold) | `Not opened in %1$d days` (plural) |
| List meta (installed after tracking, no observed open, fixed 30-day tier) | `Not opened since install · %1$d days` (plural) |
| List meta (no observed open since tracking start, chosen threshold) | `No opens seen · %1$d days` (plural) |
| Hidden-return prefix | `Still hidden · %1$s` |
| Turn off action | `Turn off` (muted text action; opens confirmation dialog) |
| Turn off confirmation | Title `Turn off Review apps?`; body `Done's review records and snoozes on this device will be deleted. Hidden apps stay hidden and won't be checked again.`; actions `Turn off` / `Cancel`; Cancel/Back/scrim change nothing; confirm deletes review records/timestamps and never unhides |
| Review after row | `Review after` — value `%1$d days` (pluralised; presets 30/60/90 plus any custom 7–365, default 60); shown only when review is on and Usage access is granted (warm-up, empty, list); content description `Review after: %1$s` |
| Review after dialog | Title `Review after`; helper `Apps not opened for this long appear in review. New apps you haven't opened still appear after 30 days.`; options `30 days`, `60 days`, `90 days`, `Custom…` (current marked selected); presets apply immediately and close; `Custom…` opens numeric field `Days (7–365)` with `Save`/`Cancel`, inline error `Use 7 to 365 days.`; Cancel/back/scrim change nothing |
| Warm-up heading / body | `Review is on` / `Apps will appear here once they've gone unopened long enough.` |
| True empty heading / body | `Nothing to review` / `No apps have gone unopened long enough to review.` |
| Usage access off heading / body | `Usage access is off` / `Review can't see when apps were last opened, so no apps are listed. Nothing has been changed.` |
| Usage access off actions | white pill `Open usage access`; existing `usage_access_manual_fallback` when settings screen can't open; muted `Turn off` |
| Action card — visible row | `Not now` (snoozes review 30 days), `Hide app` (existing indefinite hide, placement confirmation when needed), `Uninstall` (only if canUninstall), muted `Cancel`; no hairlines; when Uninstall is unavailable omit it and show `This app can't be uninstalled.` |
| Action card — still-hidden row | `Keep hidden` (snooze recheck 30 days), `Show app` (existing restore, clears review state), `Uninstall` (if canUninstall), muted `Cancel` |
| Per-app action content descriptions | `Not now: %1$s`, `Hide app: %1$s`, `Uninstall: %1$s`, `Keep hidden: %1$s`, `Show app: %1$s` |
| Thresholds / state | 7-day grace after effective tracking start (fixed); 30 days for apps installed after start with no observed open (fixed); chosen `Review after` value 30/60/90 `Custom…` 7–365 days (default 60) for last-used and no-opens-seen; 30-day snooze and hidden re-check (fixed); hidden-return ignores the threshold and shows true days; worst first (days desc, label tiebreak); no "opened once" tier; never label on missing access/gap; use elsewhere clears review timers without unhiding; manual Hide never enters review; never auto-unhides; changing the value re-evaluates stored data only |

## Notes (built-in, opened by swipe target)

All copy below is original Done wording.

| Context | Copy |
| --- | --- |
| Screen title | `Notes` |
| Bottom input placeholder | `Write a note` |
| Add button content description | `Add note` |
| Empty heading | `Nothing written yet` |
| Empty guidance line 1 | `Tap a note to edit, copy, or delete it.` |
| Empty guidance line 2 | `Double-tap a note to mark it done.` |
| Empty guidance line 3 | `Press and hold to select notes.` |
| Done state content description | `Done` / `Not done` |
| Ordering | Stored array order is creation order newest-first; displayed oldest-first within not-done, then oldest-first within done (done sorted last); new notes prepend in storage and appear at the bottom of active notes; editing/toggling done preserves index |
| Input/blank behavior | Add/Save disabled for blank or whitespace-only text |
| Tap / double-tap | Single tap opens `Note` sheet only after the double-tap timeout; double-tap toggles done and never opens sheet; in selection mode tap toggles selection; long-press enters selection |
| Overflow button content description | `More options` |
| Overflow item 1 | `Select all notes` |
| Overflow item 2 | `Copy all text` |
| Overflow item 3 | `Delete done notes` |
| Overflow item 4 | `Delete all notes` |
| Disabled overflow items | Shown disabled when inapplicable (no notes / nothing done / already all selected) |
| Note options sheet title | `Note` |
| Note options actions | `Edit note`, `Copy note`, `Delete note` |
| Note options cancel | `Cancel` |
| Edit dialog/screen title | `Edit note` |
| Edit field label/placeholder | `Note` |
| Edit actions | `Save`, `Cancel`; Cancel/Back discards edits immediately; bottom-bar draft discarded when Notes closes; no discard confirmation copy in v0.4 |
| Multi-select toolbar count | `%1$d selected` |
| Multi-select actions | `Copy`, `Delete`, `Clear selection` |
| Multi-select checkbox content description | `Select note` |
| Back behavior | Exits selection first; otherwise closes Notes to Home |
| Copy feedback | `Copied to clipboard.` |
| Copy failure | `Couldn't copy. Try again.` |
| Copy all behavior | Clipboard plain text of all notes in displayed order (not-done oldest-first then done oldest-first), one blank line between notes, no done markers |
| Multi-select Copy behavior | Selected notes joined in displayed order with one blank line, no done markers |
| Delete one confirmation title | `Delete note?` |
| Delete one confirmation body | `This note will be permanently deleted.` |
| Delete one confirm/cancel | `Delete` / `Cancel` |
| Delete selected confirmation title | `Delete selected notes?` |
| Delete selected confirmation body | Quantity plural: `1 note will be permanently deleted.` / `%1$d notes will be permanently deleted.` |
| Delete done confirmation title | `Delete done notes?` |
| Delete done confirmation body | `All notes marked done will be permanently deleted.` |
| Delete all confirmation title | `Delete all notes?` |
| Delete all confirmation body | `Every note will be permanently deleted. This can't be undone.` |
| Delete all confirm/cancel | `Delete all` / `Cancel` |
| Note count cap message | `You can have up to 500 notes.` (shown as toast when tapping Add at 500 notes including done; no live counter) |
| Note length cap message | `A note can be up to 2,000 characters long.` (2,000 Unicode code points including newlines; blocks Add/Save; never truncates; no live counter) |
| Load error heading | `Notes couldn't be loaded` |
| Load error body | `Your note file was kept and nothing was deleted.` |
| Load error retry action | `Try again` |
| Save error | `Couldn't save your note. Try again.` (draft kept, original file untouched) |
| Corrupt load consequence | Persistent load-error state, edits disabled, file preserved untouched; recovery only by clearing app storage (also resets settings); no reset flow in v0.4 |
| Limits | Max 500 notes including done; max 2,000 Unicode code points per note including newlines; no export/backup/sync |

## Status bar / gesture / accessibility additions

| Context | Copy |
| --- | --- |
| All Done screens status bar hidden by default | No text on any Done screen; setting row in Appearance above |
| Other apps | Status bar visible (each app controls its own); no new copy |
| Swipe gesture no-fire states | Drawer/Settings/Notes/pickers/IME open: no gesture handling; no copy |
| Unavailable gesture target | No `Not available` copy; hidden/uninstalled/disabled target resets assigned swipe(s) to `Off` |
| Hidden/uninstalled gesture target | No action fires; picker excludes hidden/uninstalled apps; no `Not available` row |

## Home app & Right shortcut action cards (schema v5, 2026-12-21 round)

| Context | Copy |
| --- | --- |
| Home app card actions | `Remove from Home`, `Replace app`, `Change order` (hidden when <2 apps), muted `Cancel` |
| Shortcut card actions | `Remove shortcut`, `Replace shortcut`, `Choose icon`, `Change order` (hidden when <2 shortcuts), muted `Cancel` |
| Card behavior | Remove is placement-only (no hide confirmation); Replace opens shared picker; Change order swaps same card to drag-grip reorder list (top = first on Home) with helper `Drag to reorder. Top is first.` and white `Done` pill; order saves on drop; Done/Back/scrim close without revert; mid-drag cancel cancels pending drop |
| Replace picker title | `Replace app` / `Replace shortcut` |
| Replace picker helper | `Pick an app to replace %1$s. It keeps its place on Home.` |
| Replace picker empty state | `No apps` (existing string) |
| Replace picker behavior | Single-tap replaces same index immediately and returns Home (no confirm); excludes hidden and current/already-used entries; revalidated at commit; Back returns Home unchanged; shortcut replacement becomes an App shortcut |

## Reorder & accessibility copy (schema v5, 2026-12-21 round)

| Context | Copy |
| --- | --- |
| Reorder grips | Visible ≡ grip (48dp target) on reorderable rows; content description `Reorder %1$s` |
| Accessibility actions | `Move up`, `Move down` retained as custom accessibility actions on every grip (no visible arrows) |
| Screens with drag reorder | Right shortcuts (helper `Hold the grip to reorder. Choose up to 4 shortcuts.`), Home apps picker (hint `Choose up to 5 apps. Hold the grip to reorder.`), Categories editor (helper `Tap a category to edit its apps. Hold the grip to reorder.`), Category apps members, Home/shortcut Change-order cards |
| Reorder timing | Right shortcuts, Change-order cards, Categories editor, Category apps members: save on drop immediately. Home apps picker: local until Done, Back discards |

## Choose icon — Right shortcut icon picker (2026-12-21 round)

| Context | Copy |
| --- | --- |
| Card action / screen title | `Choose icon` |
| Settings row glyph tap content description | `Choose icon for %1$s` |
| Shortcut context line | resolved app label (or stored label/component fallback) |
| Search placeholder / content description | `Search icons` |
| Empty search state | `No icons found` |
| Default item label | `Default` |
| Glyph labels (closed set) | `Camera`, `Phone`, `Messages`, `Browser`, `Music`, `Image`, `Video`, `Games`, `Calendar`, `Clock`, `Weather`, `Maps`, `Mail`, `Notes`, `Files`, `Settings` |
| Item content description | `%1$s icon for %2$s` (glyph/Default label, shortcut app label) |
| Selected state | white 48dp circle + black glyph + Ink Medium label (not colour-only); content semantics `selected`; list fallback at font scale >= 1.5 or width < 340dp |
| Behaviour | Tap applies immediately and returns to previous screen; duplicate taps ignored; Back writes nothing; slot removed while open closes without saving; Default omits stored `icon`; Replace clears override; built-ins overridable; picker contents stay out of Settings search (its own search matches the closed glyph labels only) |

## Consistency copy/behavior notes (schema v5, 2026-12-21 round)

| Context | Copy / behavior |
| --- | --- |
| Floating cards | ChoiceDialog, ConfirmDialog, Notes options/overflow, Edit note and all action/settings cards share `FloatingCardDialog`: `#111111`, 28dp radius, no border, 72% scrim, fade+scale, `Cancel` muted, primary action white pill; status bar hidden window-side when setting hidden |
| Fields | 16dp radius, `#1E1E1E` fill, 1dp `#FFFFFF2E` outline (inline app rename, category rename, Notes edit) |
| Checkboxes | Shared 18dp box, 5dp radius, 1.5dp Ink stroke with `✓` (Home apps picker, Category apps, Notes selection) |
| Alignment previews | 24dp `#111111` grouped tiles containing a pure-black phone-proportioned live Home canvas; selected uses subtle white tint, no hairline outline |

## Sign-off

- [x] Copy deck reviewed and approved (2026-12-20)
- [x] Forbidden brand-word check run on `strings.xml` (v0.2/v0.3): standalone
      competitor brand words case-insensitive — clean
- [x] No third-party app copy used; all wording original Done
- [x] Feedback mailto target confirmed from sibling app config (`ali84908@gmail.com`, never shown in UI); `Say thanks` row removed 2026-12-22 (star-repo row supersedes it)
- [x] Star prompt copy added 2026-12-22 (honor-based; no GitHub verification)
- [x] Discord invite URL supplied 2026-12-22 (`https://discord.gg/gUpTwwxfSu`, README); in-app row implemented
- [x] Repo/star link target confirmed (`github.com/hammer1900/done-launcher`)
- [x] `strings.xml` updated from this deck for v0.2 and v0.3
- [x] v0.4 copy decided and added to `strings.xml` 2026-12-21 (implemented
      in source; not yet shipped/released; device verification pending)
- [x] Floating-card workflow locked 2026-12-21 (app action card, inline
      rename, drawer settings card, Category view None/List, custom
      categories, Auto keyboard): copy recorded above; superseded in part by
      the schema v5 round below (Chips default, List hidden)
- [x] Floating-card workflow copy added to `strings.xml` and implemented in
      source 2026-12-21 (see `docs/state.md` for green gate + 320dp/200%
      emulator visual check; phone passes remain baseline debt)
- [x] Schema v5 / chips restored / global reorder / Home action cards /
      consistency copy decided and added to `strings.xml` 2026-12-21 (List
      strings removed; move_up/move_down retained for accessibility; see
      `docs/state.md` decision and verification)
- [x] App review copy + privacy/usage explanation updates + charging bolt
      removal added to `strings.xml` and this deck 2026-12-26 (schema v7;
      not yet shipped/released)
- [x] Right shortcut icon picker + search and 4-shortcut cap copy added to
      `strings.xml` 2026-12-21 (Choose icon helper, Default, 16 glyph labels,
      search placeholder/empty state, item/data descriptions, 3→4 cap copy;
      see `docs/state.md` decision and verification)
- [x] FAQ accordion copy added to `strings.xml` and this deck 2026-12-30
      (Settings > Privacy & credits > FAQ; six entries: New chip, Review
      apps, Notes reachability, double-tap lock, hiding apps, location/
      usage-access rationale)

## FAQ (added 2026-12-30)

- Title: `FAQ`
- Q: What is the New chip? A: When you install an app while the drawer is
  closed, a New chip appears in the drawer for apps installed within your
  New apps window. Change the window length in Settings > Apps > New apps
  window.
- Q: What is Review apps? A: Review is an optional list in Settings > Apps
  > Review apps of apps you have not opened for a while. You choose how
  long counts as unused, then Keep, Hide, or Uninstall each one. It needs
  usage access and never flags an app on missing data.
- Q: How do I reach my notes? A: Notes open from a swipe on empty Home.
  Set Swipe left or Swipe right to Notes in Settings > Gestures.
- Q: How does double-tap to lock work? A: Double-tapping empty Home locks
  the screen. It needs Done's lock service enabled in Settings >
  Gestures, which uses Android accessibility to lock without a
  device-admin permission.
- Q: What does hiding an app do? A: A hidden app leaves Home, the drawer,
  and your swipes, but stays installed. Hiding does not uninstall or
  freeze it, so its notifications and alarms still run. Restore it
  anytime in Settings > Apps > Hidden apps.
- Q: Why does Done ask for location and usage access? A: Approximate
  location is only for weather: it is rounded and sent only to
  Open-Meteo, and nothing else leaves the device. Usage access powers
  screen time and Review apps, on-device only. Done has no ads, tracking,
  accounts, or analytics.
