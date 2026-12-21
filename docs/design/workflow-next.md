# Next design round — chips, Home actions, global reorder, category manager, shape consistency

Status: **implemented in source 2026-12-21 (schema v5)** after the two
grills; see the dated decisions and verification in `docs/state.md` and
schema v5 contract in `docs/v2-persistence.md`. List view is hidden/legacy
only (decodes as Chips); optional Remove all was not added. Design source is
page 2 of `action-sheet-redesign.figcraft` (“Next — chips, home actions,
reorder, consistency”), exported as 2× PNGs in `workflow-next/01`–`14`.

The FigCraft document is also at
`~/Documents/ArtCraft/Agents/FigCraft/still/action-sheet-redesign.figcraft`.

## Files

- `docs/design/action-sheet-redesign.figcraft` — editable source (Page 1 =
  locked floating-card workflow; Page 2 = this round)
- `docs/design/workflow-next/00-contact-sheet-screens.png` — N1–N13 contact sheet
- `docs/design/workflow-next/01-drawer-chips.png` — N1 Drawer, chip view
- `docs/design/workflow-next/02-drawer-settings.png` — N2 Drawer settings card
- `docs/design/workflow-next/03-home-app-card.png` — N3 Home app long-press card
- `docs/design/workflow-next/04-home-change-order.png` — N4 Change-order card (recommended)
- `docs/design/workflow-next/05-home-inplace-alt.png` — N5 In-place Home reorder (alternative)
- `docs/design/workflow-next/06-home-shortcut-card.png` — N6 Shortcut long-press card
- `docs/design/workflow-next/07-replace-picker.png` — N7 Replace app / shortcut picker
- `docs/design/workflow-next/08-right-shortcuts.png` — N8 Right shortcuts reorder
- `docs/design/workflow-next/09-home-apps.png` — N9 Home apps reorder + rounded checks
- `docs/design/workflow-next/10-categories.png` — N10 Categories reorder
- `docs/design/workflow-next/11-category-apps.png` — N11 Category apps, members first
- `docs/design/workflow-next/12-dialog-choice.png` — N12 Floating-card Choice dialog
- `docs/design/workflow-next/13-edit-note.png` — N13 Edit note field consistency
- `docs/design/workflow-next/14-shape-tokens.png` — N14 Shape & surface tokens

## What this round proposes

### 1. Drawer chips return; List is kept but disabled

- Restore the category chips row under the ruled search row. Keep the ⋮
  drawer-settings button.
- Chip row geometry matches the reference feel: row starts 20dp in, bleeds
  to the right screen edge with no right padding/clipping at 20dp, 8dp gaps,
  ~3 full chips + half of the 4th visible at 360dp. Unselected chips are
  visible tonal pills (`#1E1E1E`, white text); selected is a white pill with
  black text. Horizontal swipe scrolls the rest.
- Chips are `All apps` (fixed first) followed by categories in Categories
  editor order, hiding empty categories. Selecting a chip filters the list
  to that category; search always searches all apps.
- Drawer settings `Category view` pills become **Chips** (selected) / **None**.
  `CategoryView.LIST` stays in the data model/codec but is hidden from the
  UI for now; a stored `LIST` falls back to Chips. Settings › Apps mirrors
  the same selector. List view is not deleted.

### 2. Home app long-press card

- Long-press any Home app → floating action card (same 28dp `#111111`
  card, scrim, motion as the drawer action card): app name, **Remove from
  Home**, **Replace app**, **Change order**, muted **Cancel**.
- Remove from Home removes only the Home placement (app stays installed
  and in the drawer).
- Replace app opens one picker at the same index. Change order swaps the
  card in place to the reorder list (see §3).
- Long-press on empty Home keeps opening Settings; the Menu/dots button
  keeps opening Settings.

### 3. Home reorder problem — two options

- **Recommended (N4): card swaps in place to a reorder list.** Same card,
  rows in the exact displayed order (top = first), trailing ≡ grip.
  Dragging lifts the row on `#1E1E1E` / 16dp with StillMotion; order saves
  on drop; Done closes. Works identically for Left/Center/Right alignment
  and for shortcuts.
- **Alternative (N5): reorder directly on Home in place.** More literal,
  but collides with the right shortcut rail at Left/Right alignment, the
  swipe-up drawer gesture, bottom-anchored dynamic layout, Center
  alignment's row of shortcuts, and is fragile at 200% font. Not
  recommended.

### 4. Right shortcuts share the same three actions

- Long-press a shortcut glyph (rail or Center row) → floating card:
  shortcut name, **Remove shortcut**, **Replace shortcut**, **Change
  order**, muted **Cancel**.
- Remove deletes only the shortcut; Replace opens the same picker with
  title `Replace shortcut` (hidden apps and current app excluded; choosing
  an app takes the same slot as an App shortcut); Change order uses the
  same in-place reorder card with rows showing glyph + label + grip.

### 5. Global reorder pattern (no arrows)

- Replace every `↑` / `↓` arrow pair with a trailing **≡ grip** (48dp
  target): Right shortcuts screen, Home apps picker selected list, both
  Change-order cards, Categories editor, and Category apps rows where
  order matters (if any).
- Drag the grip (or touch & hold) to move a row; lifted state is `#1E1E1E`
  with 16dp radius; save on drop. Remove `move_up` / `move_down` copy and
  semantics once no longer used.
- Categories editor gets a grip per row: category order drives the drawer
  chip order and List-view heading order. `Other` stays last as the
  undeletable fallback and has no grip. Persisted as the existing ordered
  `categories` array — no schema change.
- Right shortcuts / Home apps settings keep an explicit remove affordance
  (`×` in Right shortcuts; tap name in selected Home apps list).

### 6. Category apps — members first

- Category apps opens on a two-pill view switcher: **In `<category>`
  (count)** (default for non-empty categories) and **All apps**. Members
  view lists only current members A–Z, checked; removing 36 apps becomes
  one scroll-and-tap list with no search needed. All apps is the existing
  full alphabetical list for adding. Search filters both views; count
  updates live; removal semantics unchanged (manual member → Automatic;
  automatic member → Other; non-member → this category); no Done.
- **Open question:** add an optional confirmed `Remove all` action in the
  members view to empty a category in one step? Not drawn in N11.

### 7. Auto keyboard + long-press jerk fix (behaviour, shown in notes)

- When an action card opens from the drawer with Auto keyboard on: clear
  search focus and hide the IME immediately; the action card uses
  system-bar/display-cutout insets only (not IME), so it opens at one fixed
  centred position while the keyboard dismisses — no recentre jerk.
- Only the inline rename state is IME-aware (centres above the keyboard),
  matching the locked floating-card workflow.

### 8. Consistency pass — shape & surface tokens

- One monochrome radius system (N14): 28dp floating card, 24dp grouped
  container, 16dp field / lifted row, 50% pill & circle, 5dp selection box.
  Tonal separation on `#000`: `#111111` card, `#141414` search, `#1E1E1E`
  field / lifted row, `#FFFFFF1A` tonal button. Hairlines only for search
  rules, list dividers and field outline — never around cards/dialogs.
- Convert the remaining sharp hairline boxes to the shared floating card:
  `ChoiceDialog` (Change category, Font family, Font size, Category view),
  `ConfirmDialog` (hide, delete, notes), Notes options/overflow, Edit note.
  Delete the old square `Void + 1dp Hairline` shell from `SettingsCommon`
  and `NotesScreen`.
- Unify fields to 16dp radius / `#1E1E1E` / 1dp `#FFFFFF2E` outline:
  inline app rename (already 16), category rename (was 14), Notes edit
  field (was square).
- Unify selection boxes to the shared 18dp / 5dp-radius / 1.5dp Ink stroke
  checkbox: Home apps picker, Category apps, Notes selection (all were
  sharp squares).
- Home alignment preview tiles move from 18dp with Ink/Hairline outlines
  to the 24dp `#111111` grouped surface; selected uses a subtle tonal tint
  rather than a sharp rule.

## Open questions for the owner

1. Confirm **N4** (card-swap reorder) over N5 (in-place Home reorder).
2. Confirm Chips / None as the Drawer settings pills, with List hidden but
   retained in code; should existing users default to Chips?
3. Do you want the optional confirmed `Remove all` in the Category apps
   members view?
4. For shortcuts, should Replace picker stay apps-only like Add shortcut,
   or also offer built-in Camera / Settings / Phone actions?
5. Any other sharp corners/screens to include in the consistency pass
   beyond N12–N14?
6. Category reorder assumes ordering the category list (chip order / List
   headings). Apps inside a category stay alphabetical; if you also want a
   manual app order inside a category, that needs a new stored order and a
   separate design.
