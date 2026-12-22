# Done — persistence contract (schema v6, 2026-12-22)

Status: schema v2 implemented for **v0.2/v0.3** in `SettingsStore.kt`.
**Schema v3 + Notes file store (v0.4) implemented in source 2026-12-21**
(contract fixed; device fixture verification pending; decisions recorded in
`docs/state.md`). **Schema v4 (floating-card workflow: stable category IDs,
custom categories, drawer category view, auto keyboard) implemented in source
2026-12-21** (migration + codec JVM tests added; device fixture matrix pending;
see schema v4 section below). **Schema v5 (chips restored, category app order)
implemented in source 2026-12-21** (migration/codec JVM tests added; see
schema v5 section below). **Schema v6 (honor-based star prompt schedule)
implemented in source 2026-12-22** — additive reminder keys with initial
two-day delay; see schema v6 section below.
Preferences DataStore `still_settings` only; no Room; `allowBackup=false`,
`fullBackupContent=false`, empty data extraction rules. Corruption handler
replaces the settings file with empty preferences (fresh-like); Notes must not
use this fallback.

## Migration

- Schema key: `schema_version` (int), current **6** (v2/v3 history below; v4/v5/v6 in their sections).
- Fresh install (no schema key, no legacy keys): write `schema_version=6`,
  `drawer_category_view=chips`, and `star_prompt_next_at=now+2 days`; defaults
  apply (`wallpaper_flow_done=false`, categories absent = built-ins,
  `drawer_auto_keyboard` absent = `true`).
- Schema v5 → v6: set `schema_version=6`; if `star_prompt_next_at` is absent,
  set it to `now + 2 days` (no immediate prompt after upgrade); preserve all
  other keys.
- Schema v1 (or legacy v1 keys present with no schema): set
  `schema_version=2`; set `wallpaper_flow_done=true` so existing installs do
  not get the new first-run wallpaper prompt; preserve home apps, setup seen,
  weather cache, lock hint, home apps list format.
- Unknown newer schema: tolerate by reading known keys with safe defaults; do
  not downgrade/delete.
- Tests required: install-over-v0.1.0 with existing data on emulator; pure
  codec/default tests in JVM.

## Keys (Preferences DataStore)

| Key | Type | Default | Notes |
| --- | --- | --- | --- |
| `schema_version` | Int | 6 | Written on every setter; migration as above + schema v3/v4/v5/v6 sections |
| `home_apps` | String | seeded | Unchanged v1 newline-separated component list; max 5 |
| `setup_seen` | Boolean | false | Set true when Setup closes |
| `weather_temp_c` | Int | none | Weather cache only, unchanged v1 |
| `weather_code` | Int | none | WMO code, unchanged v1 |
| `weather_fetched_at` | Long | none | Fetch time ms, unchanged v1 |
| `lock_hint_shown` | Boolean | false | One-time lock hint, unchanged v1 |
| `shortcuts` | String | absent = default Camera/Settings/Phone resolution | JSON array, max 4; optional `icon` token (additive v5); see below |
| `font_family` | String | `system` | `system` or `poppins`; unknown → `system` |
| `font_size` | String | `1.0` | Preset `0.8`..`1.4` (0.1 steps); unknown → `1.0` |
| `home_alignment` | String | `left` | `left`, `center`, `right`; unknown → `left` |
| `status_bar_hidden` | Boolean | true | Home only; default hidden |
| `wallpaper_flow_done` | Boolean | false (true on v1 migration) | Set on first-run wallpaper apply/Not now |
| `custom_labels` | String | absent = original labels | JSON object `{"component":"custom label"}` (v0.3); trimmed, 40-char cap enforced in controller; blank/equal original removes entry |
| `hidden_apps` | String | absent = none | JSON array `["component", ...]` (v0.3); hidden everywhere in Still, restore via Hidden apps |
| `category_overrides` | String | absent = automatic | JSON object `{"component":"<category-id>"}` (schema v4; built-in IDs `games/social/productivity/media/other`, custom IDs `custom-<uuid>`); absence = `ApplicationInfo.category` mapping to built-in IDs |
| `drawer_auto_launch` | Boolean | true | Drawer search narrowing to one app auto-launches it (schema v3, unreleased); absent key (older installs) defaults to true, no schema bump |
| `categories` | String | absent = built-in defaults from resources | Schema v4 JSON array `[{"id":"games","name":"Games"}, ...]` in editor order; absent/malformed falls back to built-in defaults |
| `drawer_category_view` | String | `chips` | Schema v5 `chips` or `none`; legacy `list` is hidden and decodes as `chips`; unknown/absent → `chips` (v4 history in schema v4/v5 sections) |
| `category_app_orders` | String | absent = alphabetical | Schema v5 JSON object `{"category-id":["component", ...]}` for manual app order inside a category; malformed per-key ignored; pruned on package/category cleanup |
| `drawer_auto_keyboard` | Boolean | true | Schema v4; absent/older installs default to true (keyboard opens with drawer) |
| `star_prompt_done` | Boolean | false | Schema v6; true once `Star on GitHub` succeeds locally (honor-based; no GitHub verification), stops reminders |
| `star_prompt_next_at` | Long | now + 2 days on fresh/v6 migration | Schema v6 epoch-ms due time for the star reminder; `Later`/dismiss writes `now + 20 days`; 0/missing never fires |

### v0.3 cleanup rules

- On package refresh (`refreshPackagesInternal`), prune `custom_labels`,
  `hidden_apps`, `category_overrides` to components present in the current
  launcher apps; hidden/uninstalled components are removed from Home apps and
  shortcut entries and persisted.
- Hidden apps remain in raw package list for Hidden apps restore and are
  excluded from drawer/search/Home apps/shortcuts/pickers.
- Rename display label replaces the name everywhere; drawer/picker search
  matches both display and original label; unique exact match launches on IME
  Search/Enter. When `drawer_auto_launch` is on (default), a search narrowing
  to exactly one matching app also auto-launches it after a short pause
  (350 ms, cancelled by further typing); off restores tap/Search only.
  Sorting uses displayed custom label.
- Malformed `custom_labels` / `hidden_apps` / `category_overrides` decode to
  empty defaults; no crash/wipe of unrelated settings.

## Shortcuts JSON shape

Absent key = resolve defaults dynamically via Camera/Settings/Phone intents.
Present key = JSON array of objects, max 4, e.g.:

```json
[{"component":"pkg/.Camera","action":"android.media.action.STILL_IMAGE_CAMERA","kind":"CAMERA","icon":"camera"},
 {"component":"pkg/.Activity","kind":"APP"}]
```

- `component` required non-blank string; `action` optional string; `kind` one
  of `CAMERA`, `SETTINGS`, `PHONE`, `APP` (unknown → `APP`).
- `icon` optional string token from the closed picker set (`camera`, `phone`,
  `messages`, `browser`, `music`, `image`, `video`, `games`, `calendar`,
  `clock`, `weather`, `maps`, `mail`, `notes`, `files`, `settings`). Absent
  key = Default (slot's built-in or generic glyph); choosing Default omits the
  key. This is an **additive optional schema-v5 field**: `schema_version`
  stays 5 and no migration/default re-resolution runs. Decode treats a
  non-string `icon` (number/object/array/boolean/null) as absent entry-locally
  without throwing or triggering the DataStore corruption handler. Unknown or
  blank string tokens are preserved verbatim by encode and resolve to Default
  only at render; the allowlist is validated on user writes. Older v5 builds
  decode known fields and may drop `icon` on their next shortcuts save (their
  setters also restamp schema 5): downgrade is tolerated without crash/wipe
  but is not lossless; re-upgrading shows Default. Persistence is
  presentation-only — `icon` never changes `kind`, `component` or `action`.
  Replace clears the override (including same-component/APP→APP); new slots
  start Default; reorder preserves it; remove/uninstall drops it with the slot.
- Malformed JSON or invalid entries decode to `null` (fall back to defaults)
  / skip invalid entries; never crash.
- On package refresh, entries whose component no longer resolves are pruned
  and persisted; default-kind entries validated via PackageManager activity
  resolution; APP entries require a current launcher app.
- Tests: codec round-trip incl. optional icon omission; unknown/blank
  `icon` preservation; malformed icon types entry-local fallback; token
  allowlist/order uniqueness; normalized icon-label search; see
  `ShortcutIconTest` (JVM). Device fixture matrix remains pending baseline
  debt.

## Wallpaper

No wallpaper image is stored by Still. `SET_WALLPAPER` (normal) is the only
new permission in v0.2. WallpaperManager writes both `FLAG_SYSTEM` and
`FLAG_LOCK`; custom picker URI is read transiently and never copied into app
storage. `allowBackup=false` remains.

## Schema v3 (v0.4 implemented in source)

- `schema_version` becomes **3**.
- Additive keys `swipe_left` and `swipe_right`: string values `off`, `notes`,
  or a launcher component string. Unknown/malformed or absent after schema 3
  decode to `off`.
- Additive key `drawer_auto_launch`: boolean, absent decodes to `true`
  (auto-launch on); stored explicitly by the Settings › Apps toggle.
- Migration from schema 2 writes schema 3 and explicit gesture defaults once:
  left = `notes`; right = Camera component only if the existing
  package-visibility-safe default-camera resolver returns a component present
  among current non-hidden launcher apps, else `off`. Explicit `off` is
  sticky and never re-defaulted; corruption wipe re-applies creation defaults.
- `status_bar_hidden` key unchanged; meaning broadens to Home + app drawer
  (other screens remain visible). Existing true/false values are kept;
  update-with-data fixture asserts both meanings.
- All schema v2 keys and legacy v1 migration behavior are preserved; unknown
  newer schema remains tolerated by reading only known keys.
- Tests required: codec/decoder, v2->v3 and v1->v3 update-with-data, fresh,
  corrupt/empty, unknown newer schema, default camera resolvable/hidden/
  absent, explicit Off stickiness, and hide/uninstall/restore cleanup.

## Notes file store (v0.4 implemented in source, contract fixed)

Separate app-private file `filesDir/notes.json` (not settings DataStore).
UTF-8 JSON envelope `{"version":1,"notes":[{"id":"<uuid>","text":"...","done":false}, ...]}`.
Array order = creation order newest-first; displayed order = not-done in
array order then done in array order; new notes prepend, edits and done
toggles preserve array index. No Room, network, backup, export or sync; no
storage/media permission.

- Absent file = empty notes (first run).
- Strict validation: version exactly 1, notes array length <= 500, each note
  has non-blank unique string id, string text <= 2,000 Unicode code points
  (newlines count), boolean done. Zero-byte existing file, malformed JSON,
  unsupported version, invalid entries, duplicate/blank ids, or over-cap data
  = corrupt: file is preserved untouched, edits disabled, load-error state
  (`Notes couldn't be loaded` / `Your note file was kept and nothing was
  deleted.` / `Try again`); never truncated/clamped/clobbered; never uses
  settings DataStore corruption fallback.
- Writes: serialize all mutations through one writer; write temp file
  `filesDir/notes.json.tmp` in the same directory, fsync, atomic rename; temp
  is deleted only after success; original is never replaced/deleted on
  failure. Save failure keeps the draft and original and shows `Couldn't
  save your note. Try again.`. Read-only file/dir fails safely the same way.
  `Try again` rereads the same file.
- Recovery from persistent corrupt file is only clearing app storage (which
  also resets settings); accepted for v0.4.
- Fixtures required: absent, valid empty, valid max 500 x 2,000 code points,
  zero-byte existing, malformed/unsupported version, duplicate/missing id,
  >500 notes, >2,000 code points, read-only, update-with-data (no file ->
  empty), concurrent writes/save failure atomicity.

## Schema v4 (floating-card workflow implemented in source 2026-12-21)

- `schema_version` becomes **4**.
- `categories`: JSON array of `{"id":"...","name":"..."}` in editor order
  (built-ins `games`, `social`, `productivity`, `media` while present, then
  custom IDs `custom-<uuid>` in creation order, `other` last). Built-in IDs are
  stable; renaming changes only the stored display name. `other` is required,
  undeletable and unrenamable fallback. Name rules (controller): trimmed,
  non-blank, unique case/diacritic-insensitive, ≤24 characters. Absent or
  malformed JSON / invalid entries (blank id/name, duplicate ids or normalized
  names, missing `other`) fall back to built-in defaults from string
  resources; no unrelated settings are wiped.
- `category_overrides`: values are now category IDs (stable strings). Schema
  v3 values were `AppCategory.storageValue` (`games/social/productivity/media/
  other`), which are exactly the built-in IDs, so the v3→v4 migration decodes
  and re-encodes them through the new ID map, drops unknown values, leaves
  absent/Automatic absent, and writes `schema_version=4` once. Custom IDs only
  come from schema v4.
- Override/delete rules: deleting a category removes it from `categories` and
  clears every override pointing at it (Automatic); apps auto-mapped to a
  deleted built-in fall back to `other` because their mapped ID is no longer
  in the category list. Package refresh prunes overrides for components no
  longer installed and category IDs no longer present. Category membership
  toggle: manual member → override cleared (Automatic); automatic member →
  override `other`; non-member → override that category.
- `drawer_category_view` (v4 history; superseded by schema v5): `none` (v4 default) or `list`; unknown/absent → `none`. Schema v5 uses `chips`/`none` and maps legacy `list`/absent to `chips`.
  None = flat A–Z drawer list; List = same apps grouped under category headings
  in editor order, empty groups hidden; search always covers all apps.
- `drawer_auto_keyboard`: boolean, default `true` (absent key defaults true;
  existing auto-open behaviour preserved). `false` keeps the drawer from
  focusing/showing the keyboard on open; tapping the search field still
  focuses it. `drawer_auto_launch` semantics are unchanged.
- Schema v2/v3 keys, Notes file store and legacy migration behavior are
  preserved; unknown newer schema remains tolerated by reading known keys only.
- Tests implemented (JVM): `CategoriesDataTest` covers category codec
  round-trip/malformed/empty/missing-Other/duplicates, override codec custom
  IDs, v3→v4 override migration, delete fallback (custom and built-in),
  toggle/effective-category semantics, editor-order grouping/empty hiding,
  Auto keyboard/category-view defaults and 24-char/duplicate/case/diacritic
  name validation, plus app rename blank reset/40-char cap. Device/schema
  fixture matrix (corrupt/empty/read-only notices, release-build injection)
  remains pending baseline debt per `~/apps` policy.

## Permissions

Manifest additions only as features land: v0.2 adds `SET_WALLPAPER`; v0.3 adds
`REQUEST_DELETE_PACKAGES` (normal) for the system uninstall confirmation; no
storage/media (`PickVisualMedia`/SAF), no `QUERY_ALL_PACKAGES`, no device-admin.

## Schema v5 (chips restored, category app order — implemented in source 2026-12-21)

- `schema_version` becomes **5**.
- `drawer_category_view` migration/default matrix:
  - Fresh install (schema absent): writes `schema_version=5` and
    `drawer_category_view=chips`.
  - Schema < 5 with stored `none`: stays `none` (explicit preference).
  - Schema < 5 with stored `list`, `chips`, absent, or any invalid value:
    rewritten to `chips` on migration. Legacy stored `list` is hidden: the
    enum value stays for tolerance, decodes as `chips`, and no List UI is
    reachable. A v4 reader meeting schema 5 with `chips` falls back to its own
    default view and preserves unknown keys such as `category_app_orders`
    (older builds do not know them; no downgrade/delete of unknown keys).
  - Unknown/corrupt values in any version decode to `chips`; the DataStore
    corruption fallback (empty preferences) yields fresh default **Chips**,
    not None.
- UI selectors expose only `Chips` and `None` (Drawer settings card pills and
  Settings › Apps ChoiceDialog); `None` hides the chips row. Search always
  covers all apps regardless of view; chip selection is session-only (resets
  to All apps on open; tapping a chip clears the search query; a selected
  category that becomes empty/deleted falls back to All apps).
- `category_app_orders`: JSON object mapping category ID -> ordered component
  strings. Encode omits empty lists; decode accepts a JSON object whose values
  are arrays of non-blank strings, drops empty values/entries, deduplicates
  preserving order, caps each list at 1,000 components, ignores malformed
  values per key, and returns an empty map for malformed top-level data.
  Unknown category IDs are pruned by controller cleanup; never crashes or
  wipes unrelated keys.
- Order lifecycle:
  - Display order for a category = stored order filtered to current visible
    members (effective category matches, non-hidden), followed by any remaining
    current visible members A–Z by displayed label (locale-aware collator).
  - Hidden apps remain stored in the order and regain their position when
    restored (order is not a placement; hiding/unhiding does not clear it).
  - Uninstall / package refresh prunes components not present in the installed
    launcher apps; auto-category/override moves prune entries that no longer
    match the category ID.
  - Membership removal prunes the component from that category's stored order;
    adding a member appends it to the end when that category already has an
    order list (no order list is created for alphabetical categories).
  - Override changes (Change category / membership toggles) move the component
    out of the old category order and append to the new category's order if it
    has one, committed atomically with the override in one DataStore edit.
  - Category rename preserves the category ID and its order entry; category
    deletion removes its order entry (in the same atomic categories+overrides+
    orders write as delete cleanup).
  - On a drag drop the full ordered list of current members (visible + hidden)
    is stored; hidden members keep their slots while visible members reorder.
    Other's order entry is allowed and stored under `other`.
  - Order timing: Right shortcuts screen, both Home/shortcut action-card
    reorder states, Categories editor and Category apps members view apply on
    drop immediately (Done/Back/scrim close without reverting completed drops;
    mid-drag cancel cancels the unsaved drop). Home apps picker order stays
    local until Done; Back discards local order and removals.
  - Category apps cards stay unavailable for Other (fallback cannot be
    removed); Other members view is informational (drag reorder still
    allowed) while All apps view keeps add/toggle semantics; the membership
    toggle uses the fixed rule: manual override → Automatic when that leaves
    the category, otherwise → Other; automatic member → Other; non-member →
    this category.
- Cleanup is included in `applyPackageCleanup`/category delete/membership
  writes; all changes preserve v2/v3/v4 keys and notes storage untouched.
- Additive shortcut field (2026-12-21): optional `icon` string token in each
  `shortcuts` JSON entry, stored without bumping `schema_version` (see
  “Shortcuts JSON shape” above for decode/preserve/downgrade rules).
- Tests implemented (JVM): `V5DataTest` order codec round-trip/malformed/
  duplicates/cap, stored-order + alphabetical tail, hidden-slot preservation,
  override move/append, prune unknown/uninstalled/moved, category delete order
  removal; `CategoriesDataTest` CategoryView matrix/defaults and updated toggle
  semantics. Device/schema fixture matrix remains pending baseline debt per
  `~/apps` policy.
