# Still — v2 user-facing copy deck

Status: **approved copy deck (2026-12-20), implemented for v0.2/v0.3,
v0.4 and the 2026-12-21 polish/Atlas pass (copy and strings.xml updated
2026-12-21; see `docs/state.md`).** English-only. Unchanged v1 strings remain in
`docs/strings.md`; every new or changed string/state must live in
`strings.xml`, not hard-coded in composables. All wording below is original
Still copy.

Implementation note: v0.2/v0.3 strings are in `strings.xml`. v0.4 copy below
lands with that stage. The deferred `Source code` action is replaced by the
known repo link `Star the repo on GitHub` (`github.com/hammer1900/still`);
Discord, feedback `mailto:` and thank-you link copies/destinations are gated
on owner-supplied URLs and not shipped until supplied. Everything else in
Privacy & credits is implemented.

Forbidden user-facing brand words: standalone competitor brand names
(case-insensitive; checked before code and before sign-off). `Productivity` is
a generic category label, not a brand word.

## Home status text (2026-12-21 polish)

| Context | Copy |
| --- | --- |
| Battery line | `Sun. 20 Dec. 38%`; no trailing space when not charging |
| Charging visual | Our own thin line bolt glyph after the battery percentage, shown only while status is CHARGING or FULL with a valid percent; no emoji, Poppins-safe |
| Charging alternative text (inline content, read with the date line) | `Charging` |
| Clock tap content description | `Open clock app` (tap opens the system clock app) |
| Date tap content description | `Open calendar app` (tap opens the calendar at today) |

## Changed / superseded v1 strings

| Context | v2 copy / behavior |
| --- | --- |
| Menu button content description | `Open menu` (replaces `Open app drawer`; ellipsis opens unified Settings directly; Settings hub removed) |
| Drawer opening | Swipe up on empty Home only; Settings has no drawer entry |
| Setup first-run behavior | Setup auto-opens once while setup unseen; `Done` marks seen; Wallpaper appears as the last, skippable first-run step (see Wallpaper) |
| Double-tap lock row | Stays always-on status/enable (`Ready` / `Not enabled`, action `Open accessibility settings`); no Off toggle |
| Right shortcuts rail | Up to 3 app shortcuts + fixed Menu button (`Open menu`); defaults Camera/Settings/Phone until changed in Settings > Layout > Right shortcuts |
| Drawer long-press | Opens app action sheet (no longer a no-op) |
| All Still screens status bar | Hidden by default on every Still screen (incl. Setup, first-run wallpaper and Notes), controlled in Settings › Appearance; other apps keep their own status bar |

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
| Default launcher | `launcher, home, default` |
| Usage access | `usage, screen time, permission, access` |
| Weather location | `weather, location, forecast, permission` |
| Read font licence | `font, licence, license, poppins, sil, ofl` |

## Right shortcuts

Pushed sub-screen reached from the single `Right shortcuts` row in Settings ›
Layout (design decision: not inlined). Screen title and row label are both
`Right shortcuts`; the old `Shortcut settings` label is retired.

| Context | Copy |
| --- | --- |
| Root row | `Right shortcuts` — value `%1$d selected` (1–3) or `None selected`; sits in `Layout` immediately after `Home alignment`; opens this screen |
| Screen title | `Right shortcuts` |
| Helper text | `Choose up to 3 shortcuts.` |
| Empty state | `No shortcuts yet.` |
| Empty-state hint | `Add up to 3 apps to the right side of Home.` |
| Add action | `Add shortcut` |
| Picker title | `Add shortcut` |
| Picker search placeholder | `Search apps` |
| Picker zero results | `No apps` |
| Limit message (at 3) | `You can choose up to 3 shortcuts.` |
| Row controls content descriptions | `Move up`, `Move down`, `Remove shortcut` |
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
| Selector option content descriptions | `Left layout`, `Center layout`, `Right layout` |
| Preview content description | `Home alignment preview` |
| Preview rule | Renders Still's actual regions, caps (max 5 Home apps, max 3 shortcuts + Menu button) and available glyphs; omit empty regions; no placeholder App rows |

### Appearance

| Context | Copy |
| --- | --- |
| Row | `Font family` — value `System default` or `Poppins` |
| Row | `Font size` — values `0.8x`, `0.9x`, `1.0x`, `1.1x`, `1.2x`, `1.3x`, `1.4x` (default `1.0x`) |
| Row | `Wallpaper` — opens Wallpaper screen |
| Row | `Status bar` — value `Hidden` (default) or `Shown` |
| Status bar explanation | `Applies on every Still screen. Other apps keep their own status bar.` |
| Status bar switch content description | `Show status bar in Still` (state read as `Hidden` / `Shown`) |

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
| Row | `Home apps` — existing v1 summary (`%1$d selected` / `None selected`), action `Choose apps`, picker strings unchanged |
| Row | `Hidden apps` — summary `%1$d hidden` or `None hidden` |
| Hidden apps screen title | `Hidden apps` |
| Hidden apps explanation | `Hidden apps don't appear in Still. They still count in screen time.` |
| Hidden apps empty state | `No hidden apps` |
| Restore action | `Show app` |
| Restore control content description | `Show %1$s` (display label) |
| Auto-launch row | `Auto-launch single match` with value `On` / `Off` (Settings › Apps; default on) |
| Auto-launch explanation | `In the app drawer, when search matches one app it opens by itself. Turn off to choose the app yourself.` |
| Auto-launch switch content description | `Auto-launch the only matching app in the drawer` |

### Permissions & setup

Reuses approved v1 Setup strings unchanged: `Default launcher`, `Usage access`,
`Weather location`, their `Set`/`Not set`, `Granted`/`Not granted`/
`Unavailable`, actions (`Set as default`, `Open usage access`, `Allow
approximate location`), explanations, manual usage fallback and
location-services-off guidance.

### Privacy & credits

| Context | Copy |
| --- | --- |
| Heading | `Privacy & credits` |
| Existing privacy text (unchanged) | `Only weather leaves the device: rounded approximate coordinates are sent to Open-Meteo to fetch the forecast; nothing else is transmitted or collected.` |
| External links notice | `Links open in external apps, which have their own privacy policies.` |
| Existing attribution (unchanged) | `Weather data by Open-Meteo (CC-BY 4.0)` |
| Font notice | `Poppins font: Copyright 2020 The Poppins Project Authors, licensed under the SIL Open Font License 1.1.` |
| Font licence action | `Read font licence` (opens bundled OFL text) |
| Still licence notice | `Still is free software under GPL-3.0-or-later.` |
| Source/star action | `Star the repo on GitHub` — opens `https://github.com/hammer1900/still` in an external https handler; excluded from settings search; replaces deferred `Source code` row |
| Feedback action | `Send feedback` — hands `mailto:` to the phone mail app with subject `Still feedback`; address lives only in code, never in UI text; excluded from settings search |
| Thanks action | `Say thanks` — hands `mailto:` to the phone mail app with subject `Still thanks`; excluded from settings search |
| Mail subjects | `Still feedback`, `Still thanks` |
| External link failure | `No app found to open this link.` (toast; no package preflight queries/new permissions) |
| Mail app missing | `No email app found.` (toast) |
| Pending owner-supplied links | Discord invite: no invite URL exists in the project app repos yet; not shipped until supplied |
| Version line | `Still %1$s` (versionName) |

## Home alignment selector

Uses the Layout table above. Selecting `Left`, `Center`, or `Right` applies
immediately and persists; Back returns to Settings. No separate apply button.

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
| Confirmation body | `Still will set both your Home screen and lock screen wallpaper. Your current wallpaper, including a live wallpaper, will be replaced and can't be restored from Still.` |
| Confirm action | `Replace wallpaper` |
| Cancel action | `Cancel` |
| Success toast | `Wallpaper updated.` |
| Picker could not open | `Couldn't open the photo picker. Nothing was changed.` |
| Wallpaper total failure | `Couldn't change the wallpaper. Nothing was changed.` |
| Lock screen failure after Home succeeded | `Home screen wallpaper changed. The lock screen wallpaper couldn't be changed on this device.` |
| Picker cancel | No message; nothing changed |
| No crop UI copy | None — automatic center-crop to the main display |

## App categories (App drawer)

| Context | Copy |
| --- | --- |
| Category chips (in order) | `All apps`, `Games`, `Social`, `Productivity`, `Media`, `Other` |
| Chip bar content description | `App categories` |
| Chip content description | Live label (`All apps`, `Games`, etc.) with selected state |
| Empty categories | Hidden |
| Search scope | Always all apps regardless of active chip; existing `Search apps` / `No apps` strings |

## Drawer app action sheet

| Context | Copy |
| --- | --- |
| Sheet title | App's displayed name, with a pencil icon button at the far right whose content description is `Rename` (opens Rename dialog) |
| Action 1 | `Hide app` |
| Action 2 | `Change category` |
| Action 3 | `Uninstall` |
| Cancel | `Cancel` |
| Uninstall unavailable (Still/system/uninstallable) | `This app can't be uninstalled.` |
| Uninstall screen could not open | `Couldn't open the uninstall screen for this app.` |
| Uninstall cancel | No message; nothing changed |
| Hide outcome toast | `%1$s is hidden. Restore it in Settings > Apps > Hidden apps.` |
| Hide confirmation when app is used by placements | Title `Hide %1$s?`; body `Hiding %1$s removes it from %2$s.` where %2$s joins affected placements from `Swipe left`, `Swipe right`, `Home apps`, `Right shortcuts`; if any swipe is affected append `Affected swipes will be set to Off.`; actions `Hide app` / `Cancel`; cancel changes nothing; no confirmation when no placements are affected |
| Row long-press content description | None extra; long-press opens the action sheet |

## Rename dialog

| Context | Copy |
| --- | --- |
| Title | `Rename app` |
| Field label / placeholder | `App name` |
| Helper text | `Shown everywhere in Still. Search still finds the original name.` |
| Original-name hint | `Original name: %1$s` |
| Save action | `Save` |
| Cancel action | `Cancel` |
| Reset action | `Reset name` (shown only when a custom name exists) |
| Blank / whitespace behavior | Trimmed; saving blank resets to the original name (no error copy) |
| Length error | `Use 40 characters or fewer.` |
| Search behavior | Matches displayed name and original installed name; results display the custom name |
| Sorting | Uses displayed custom label |
| Exact IME/Enter match | Launches only when exactly one app matches exactly across custom and original names; otherwise no launch |

## Change category picker

| Context | Copy |
| --- | --- |
| Title | `Change category` |
| Options | `Automatic`, `Games`, `Social`, `Productivity`, `Media`, `Other` |
| Helper | `Automatic uses the app's own category.` |
| Cancel action | `Cancel` |
| Current state | Current option marked selected; choosing `Automatic` clears the override |

## Hidden apps screen

See Apps table above. `Show app` restores the app; no confirmation needed.

## Notes (built-in, opened by swipe target)

All copy below is original Still wording.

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
| Ordering | Stored array order is creation order newest-first; displayed not-done in array order then done in array order (done sorted last, newest first within each group); new notes prepend; editing/toggling done preserves index |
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
| Copy all behavior | Clipboard plain text of all notes in displayed order (not-done then done), one blank line between notes, no done markers |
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
| All Still screens status bar hidden by default | No text on any Still screen; setting row in Appearance above |
| Other apps | Status bar visible (each app controls its own); no new copy |
| Swipe gesture no-fire states | Drawer/Settings/Notes/pickers/IME open: no gesture handling; no copy |
| Unavailable gesture target | No `Not available` copy; hidden/uninstalled/disabled target resets assigned swipe(s) to `Off` |
| Hidden/uninstalled gesture target | No action fires; picker excludes hidden/uninstalled apps; no `Not available` row |

## Sign-off

- [x] Copy deck reviewed and approved (2026-12-20)
- [x] Forbidden brand-word check run on `strings.xml` (v0.2/v0.3): standalone
      competitor brand words case-insensitive — clean
- [x] No third-party app copy used; all wording original Still
- [x] Feedback mailto target confirmed from sibling app config (`ali84908@gmail.com`, never shown in UI)
- [ ] Discord invite URL not present in project repos; pending before that row ships
- [x] Repo/star link target confirmed (`github.com/hammer1900/still`)
- [x] `strings.xml` updated from this deck for v0.2 and v0.3
- [x] v0.4 copy decided and added to `strings.xml` 2026-12-21 (implemented
      in source; not yet shipped/released; device verification pending)
