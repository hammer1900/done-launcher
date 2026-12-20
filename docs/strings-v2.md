# Still — v2 user-facing copy deck

Status: **approved copy deck (2026-12-20), implemented for v0.2/v0.3; v0.4
strings pending.** English-only. Unchanged v1 strings remain in
`docs/strings.md`; every new or changed string/state must live in
`strings.xml`, not hard-coded in composables. All wording below is original
Still copy.

Implementation note: v0.2/v0.3 strings are in `strings.xml`. v0.4 strings land
with that stage. The `Source code` action is deferred until the final public
repo URL exists; everything else in Privacy & credits is implemented.

Forbidden user-facing brand words: standalone competitor brand names
(case-insensitive; checked before code and before sign-off). `Productivity` is
a generic category label, not a brand word.

## Changed / superseded v1 strings

| Context | v2 copy / behavior |
| --- | --- |
| Menu button content description | `Open menu` (replaces `Open app drawer`; ellipsis opens the settings hub) |
| Drawer opening | Swipe up on empty Home only; hub has no drawer entry |
| Setup first-run behavior | Setup auto-opens once while setup unseen; `Done` marks seen; Wallpaper appears as the last, skippable first-run step (see Wallpaper) |
| Double-tap lock row | Stays always-on status/enable (`Ready` / `Not enabled`, action `Open accessibility settings`); no Off toggle |
| Right shortcuts rail | Up to 3 app shortcuts + fixed Menu button (`Open menu`); defaults Camera/Settings/Phone until changed in Shortcut settings |
| Drawer long-press | Opens app action sheet (no longer a no-op) |
| Home status bar | Hidden by default on Home only, controlled in Launcher settings › Appearance; other Still screens keep the status bar visible |

## Settings hub

| Context | Copy |
| --- | --- |
| Hub screen title | `Settings` |
| First row | `Shortcut settings` |
| Second row | `Launcher settings` |
| Back control content description | `Back` |
| Close control content description (sheets/dialogs) | `Close` |

## Shortcut settings

| Context | Copy |
| --- | --- |
| Screen title | `Shortcut settings` |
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

## Launcher settings

| Context | Copy |
| --- | --- |
| Screen title | `Launcher settings` |
| Group headings (in order) | `Layout`, `Appearance`, `Gestures`, `Apps`, `Permissions & setup`, `Privacy & credits` |

### Layout

| Context | Copy |
| --- | --- |
| Row | `Home alignment` — value `Left`, `Center`, or `Right` |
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
| Row | `Status bar` — value `Hidden on Home` (default) or `Shown on Home` |
| Status bar explanation | `Only affects Home. Other Still screens keep the status bar visible.` |
| Status bar switch content description | `Show status bar on Home` (state read as `Hidden on Home` / `Shown on Home`) |

### Gestures

| Context | Copy |
| --- | --- |
| Row | `Swipe left` — value `Off`, `Notes`, an app's display label, or `Not available` |
| Row | `Swipe right` — value `Off`, `Notes`, an app's display label, or `Not available` |
| Helper text | `Swipes work on empty Home only.` |
| Row content description | `Swipe left: %1$s`, `Swipe right: %1$s` |
| Picker title | `Swipe left` or `Swipe right` |
| Picker choices | `Off`, `Notes`, then section `Apps` listing non-hidden launcher apps |
| Picker zero apps | `No apps` |
| Unavailable target explanation | `The chosen app isn't available. Choose another action.` |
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
| Existing attribution (unchanged) | `Weather data by Open-Meteo (CC-BY 4.0)` |
| Font notice | `Poppins font: Copyright 2020 The Poppins Project Authors, licensed under the SIL Open Font License 1.1.` |
| Font licence action | `Read font licence` (opens bundled OFL text) |
| Still licence notice | `Still is free software under GPL-3.0-or-later.` |
| Source action | `Source code` (link target/URL to be confirmed before release) |
| Version line | `Still %1$s` (versionName) |

## Home alignment selector

Uses the Layout table above. Selecting `Left`, `Center`, or `Right` applies
immediately and persists; Back returns to Launcher settings. No separate
apply button.

## Wallpaper

| Context | Copy |
| --- | --- |
| Launcher settings row | `Wallpaper` |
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
| Sheet title | App's displayed name |
| Action 1 | `Rename` |
| Action 2 | `Hide app` |
| Action 3 | `Change category` |
| Action 4 | `Uninstall` |
| Uninstall unavailable (Still/system/uninstallable) | `This app can't be uninstalled.` |
| Uninstall screen could not open | `Couldn't open the uninstall screen for this app.` |
| Uninstall cancel | No message; nothing changed |
| Hide outcome toast | `%1$s is hidden. Restore it in Launcher settings > Apps > Hidden apps.` |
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
| Done ordering | Done notes sort below not-done notes |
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
| Edit actions | `Save`, `Cancel` |
| Multi-select toolbar count | `%1$d selected` |
| Multi-select actions | `Copy`, `Delete`, `Clear selection` |
| Multi-select checkbox content description | `Select note` |
| Back behavior | Exits selection first; otherwise closes Notes to Home |
| Copy feedback | `Copied to clipboard.` |
| Copy all behavior | Clipboard plain text of all notes, both active and done |
| Delete one confirmation title | `Delete note?` |
| Delete one confirmation body | `This note will be permanently deleted.` |
| Delete one confirm/cancel | `Delete` / `Cancel` |
| Delete selected confirmation title | `Delete selected notes?` |
| Delete selected confirmation body | `%1$d notes will be permanently deleted.` |
| Delete done confirmation title | `Delete done notes?` |
| Delete done confirmation body | `All notes marked done will be permanently deleted.` |
| Delete all confirmation title | `Delete all notes?` |
| Delete all confirmation body | `Every note will be permanently deleted. This can't be undone.` |
| Delete all confirm/cancel | `Delete all` / `Cancel` |
| Note count cap message | `You can have up to 500 notes.` |
| Note length cap message | `A note can be up to 2,000 characters long.` |
| Load error heading | `Notes couldn't be loaded` |
| Load error body | `Your note file was kept and nothing was deleted.` |
| Load error retry action | `Try again` |
| Save error | `Couldn't save your note. Try again.` |
| Limits | Max 500 notes; max 2,000 characters per note; no export/backup/sync |

## Status bar / gesture / accessibility additions

| Context | Copy |
| --- | --- |
| Home status bar hidden by default | No text on Home; setting row in Appearance above |
| Drawer, Launcher settings, Setup, Notes, pickers, dialogs | Status bar visible; no new copy |
| Swipe gesture no-fire states | Drawer/Settings/Notes/pickers/IME open: no gesture handling; no copy |
| Unavailable gesture target | `Not available` and explanation above |
| Hidden/uninstalled gesture target | No action fires; row shows `Not available` in settings |

## Sign-off

- [x] Copy deck reviewed and approved (2026-12-20)
- [x] Forbidden brand-word check run on `strings.xml` (v0.2/v0.3): standalone
      competitor brand words case-insensitive — clean
- [x] No third-party app copy used; all wording original Still
- [ ] Source-code link target confirmed before release
- [x] `strings.xml` updated from this deck for v0.2 and v0.3 (v0.4 strings
      added with that stage)
