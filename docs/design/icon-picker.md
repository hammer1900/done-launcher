# Choose icon — Right shortcut icon picker (mock, 2026-12-21)

Status: **implemented in source 2026-12-21** (mock retained as the design
record). Source of truth: `docs/design/shortcut-icon-picker.figcraft`
(page “Page 1”); exports in `docs/design/icon-picker/`. Owner added one change after the mock: the real screen includes a `Search icons` field above
the grid/list (normalized match over the closed glyph labels), and the cap is
4 Right shortcuts. The mock frames were not re-exported for the search field.
Final glyph set: the 16 labels below plus `Default`. Emulator verification
and remaining debt are recorded in `docs/state.md`; cropped verification
screenshots live in `docs/design/verification-icon-picker-2026-12-21/`.

## Frames

- `01-choose-icon-grid-image-selected.png` — 360dp grid, `Image` selected on
  a Gallery shortcut.
- `02-choose-icon-grid-default-selected.png` — 360dp grid, `Default`
  selected (app shortcut without an override).
- `03-choose-icon-320dp-200pct-list.png` — 320dp / 200% font list fallback.
- `04-shortcut-card-choose-icon-entry.png` — shortcut long-press card with
  `Choose icon` entry.

Mock glyph shapes are simplified line stand-ins; implementation uses bundled
Phosphor Light vectors (MIT, credited in `THIRD_PARTY_NOTICES.md` and
`assets/licenses/Phosphor-MIT.txt`; source commit `2b75f3ad12b420c9504ef05df8d2564a28f8500e`). The 16 glyph labels shown next to
`Default`: Camera, Phone, Messages, Browser, Music, Image, Video, Games,
Calendar, Clock, Weather, Maps, Mail, Notes, Files, Settings — frozen and
implemented in `app/src/main/res/drawable/ic_icon_*.xml`.

## Locked behaviour from the grill reconciliation

- Built-in Camera/Settings/Phone glyphs unchanged by default; APP shortcuts
  default to generic `squares-four`. The icon override is presentation-only:
  it never changes a shortcut's `component`, `action` or `kind`. Assigning a
  camera glyph to a Gallery shortcut does not make it a built-in; `Default`
  restores the slot's built-in or generic glyph.
- Entry points: shortcut long-press card action `Choose icon` (order: Remove
  shortcut / Replace shortcut / Choose icon / Change order (hidden below 2) /
  Cancel) and optional tap on the 24dp glyph in the Right shortcuts settings
  row with a ≥48dp target described `Choose icon for <app>`. No `Choose icon`
  on Home app cards, Add/Replace pickers or the alignment preview.
- Picker is a pushed full-screen route (not a dialog), reuses existing
  Standard 240 / Exit 160 ms pushed-screen motion, respects system animation
  scale. Header back + `Choose icon` + shortcut label context; `Default`
  first; `Default` on a built-in/generic slot omits the override key.
- 4-column grid at 360dp with 48dp targets; single-column list fallback at
  fontScale ≥1.5 or width <340dp. Selected state = white 48dp circle + black
  glyph + Ink Medium label (not colour-only). Rows/items grow with font
  scale; glyphs fixed-dp; list scrolls.
- Tap applies immediately and returns; duplicate taps ignored; Back writes
  nothing; if the slot disappeared while open, apply closes without saving;
  persistence errors follow the existing optimistic DataStore pattern (no
  new error UI). Selection state derives from persisted settings.
- Replace shortcut always clears the override (including same-component and
  APP→APP replace); newly added slots start at Default; reorder preserves the
  override; remove/uninstall drops slot + override; hide/cleanup semantics
  unchanged. Auto mappings, monograms, real app icons, colour/uploaded
  icons and uniqueness rules are excluded; the picker has its own normalized
  `Search icons` filter over the closed glyph labels.
- Storage: optional `icon` key on each `shortcuts` JSON entry
  (`{component, action?, kind, icon?}`), stable lowercase token; absent key =
  Default. Keep `schema_version` at 5 and document as an additive optional
  v5 field (no migration step/default re-resolution). Decode tolerates
  string-or-absent without throwing; unknown or blank strings are preserved
  verbatim on save and resolve to default only at render; allowlist is
  validated on user writes. Old v5 builds may drop the key on their next
  shortcuts save → document downgrade loss (no crash/wipe). A malformed icon
  is an entry-local fallback and never invokes the DataStore corruption
  handler.
- Copy/decks updated: `Choose icon`, `Default`, glyph labels, helper
  `The icon doesn't change the app this shortcut opens.`, search placeholder
  `Search icons`, `No icons found`, content descriptions; picker contents
  stay out of Settings search; updated
  `docs/strings-v2.md`, `res/values/strings.xml`, `GLOSSARY.md`,
  `docs/v2-persistence.md`; kept “built-ins cannot be restored through the
  picker” wording while noting the intentional new glyph set.
- Shortcut cap: resolved to **4** Right shortcuts (plus fixed Menu); strings,
  docs and tests updated from 3 → 4. Picker/resolver hardcode no slot count.
- Search: owner requested a search field in the icon picker; implemented as
  `Search icons` with normalized label matching over the closed glyph set and
  `No icons found` empty state. Picker contents stay out of Settings search.
