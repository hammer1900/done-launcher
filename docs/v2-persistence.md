# Still — v2 persistence contract (schema v2, 2026-12-20)

Status: schema v2 implemented for **v0.2/v0.3** in `SettingsStore.kt`.
**Schema v3 + Notes file store (v0.4) implemented in source 2026-12-21**
(contract fixed; device fixture verification pending; decisions recorded in
`docs/state.md`).
Preferences DataStore `still_settings` only; no Room; `allowBackup=false`,
`fullBackupContent=false`, empty data extraction rules. Corruption handler
replaces the settings file with empty preferences (fresh-like); Notes must not
use this fallback.

## Migration

- Schema key: `schema_version` (int), current **3** (v2 history below; v3 in its section).
- Fresh install (no schema key, no legacy keys): write `schema_version=2`;
  defaults apply (`wallpaper_flow_done=false`).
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
| `schema_version` | Int | 3 | Written on every setter; migration as above + schema v3 section |
| `home_apps` | String | seeded | Unchanged v1 newline-separated component list; max 5 |
| `setup_seen` | Boolean | false | Set true when Setup closes |
| `weather_temp_c` | Int | none | Weather cache only, unchanged v1 |
| `weather_code` | Int | none | WMO code, unchanged v1 |
| `weather_fetched_at` | Long | none | Fetch time ms, unchanged v1 |
| `lock_hint_shown` | Boolean | false | One-time lock hint, unchanged v1 |
| `shortcuts` | String | absent = default Camera/Settings/Phone resolution | JSON array, max 3; see below |
| `font_family` | String | `system` | `system` or `poppins`; unknown → `system` |
| `font_size` | String | `1.0` | Preset `0.8`..`1.4` (0.1 steps); unknown → `1.0` |
| `home_alignment` | String | `left` | `left`, `center`, `right`; unknown → `left` |
| `status_bar_hidden` | Boolean | true | Home only; default hidden |
| `wallpaper_flow_done` | Boolean | false (true on v1 migration) | Set on first-run wallpaper apply/Not now |
| `custom_labels` | String | absent = original labels | JSON object `{"component":"custom label"}` (v0.3); trimmed, 40-char cap enforced in controller; blank/equal original removes entry |
| `hidden_apps` | String | absent = none | JSON array `["component", ...]` (v0.3); hidden everywhere in Still, restore via Hidden apps |
| `category_overrides` | String | absent = automatic | JSON object `{"component":"games"}` with values `games/social/productivity/media/other` (v0.3); absence = `ApplicationInfo.category` mapping |
| `drawer_auto_launch` | Boolean | true | Drawer search narrowing to one app auto-launches it (schema v3, unreleased); absent key (older installs) defaults to true, no schema bump |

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
Present key = JSON array of objects, max 3, e.g.:

```json
[{"component":"pkg/.Camera","action":"android.media.action.STILL_IMAGE_CAMERA","kind":"CAMERA"},
 {"component":"pkg/.Activity","kind":"APP"}]
```

- `component` required non-blank string; `action` optional string; `kind` one
  of `CAMERA`, `SETTINGS`, `PHONE`, `APP` (unknown → `APP`).
- Malformed JSON or invalid entries decode to `null` (fall back to defaults)
  / skip invalid entries; never crash.
- On package refresh, entries whose component no longer resolves are pruned
  and persisted; default-kind entries validated via PackageManager activity
  resolution; APP entries require a current launcher app.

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

## Permissions

Manifest additions only as features land: v0.2 adds `SET_WALLPAPER`; v0.3 adds
`REQUEST_DELETE_PACKAGES` (normal) for the system uninstall confirmation; no
storage/media (`PickVisualMedia`/SAF), no `QUERY_ALL_PACKAGES`, no device-admin.
