# Still — v2 persistence contract (schema v2, 2026-12-20)

Status: implemented for **v0.2/v0.3** in `SettingsStore.kt`; Notes' separate
file store is planned for v0.4 (contract notes below). Preferences
DataStore `still_settings` only; no Room; `allowBackup=false`,
`fullBackupContent=false`, empty data extraction rules. Corruption handler
replaces the settings file with empty preferences (fresh-like); Notes must not
use this fallback.

## Migration

- Schema key: `schema_version` (int), current **2**.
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
| `schema_version` | Int | 2 | Written on every setter; migration as above |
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

### v0.3 cleanup rules

- On package refresh (`refreshPackagesInternal`), prune `custom_labels`,
  `hidden_apps`, `category_overrides` to components present in the current
  launcher apps; hidden/uninstalled components are removed from Home apps and
  shortcut entries and persisted.
- Hidden apps remain in raw package list for Hidden apps restore and are
  excluded from drawer/search/Home apps/shortcuts/pickers.
- Rename display label replaces the name everywhere; drawer/picker search
  matches both display and original label; unique exact match launches on IME
  Search/Enter only. Sorting uses displayed custom label.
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

## Notes (v0.4 planned)

Separate local file store under app files (name/format finalized with v0.4
implementation), atomic replace, bounded notes (~500 × 2,000 chars); never
share settings corruption fallback or silently wipe; corrupt file preserved
with error state; no backup/export.

## Permissions

Manifest additions only as features land: v0.2 adds `SET_WALLPAPER`; v0.3 adds
`REQUEST_DELETE_PACKAGES` (normal) for the system uninstall confirmation; no
storage/media (`PickVisualMedia`/SAF), no `QUERY_ALL_PACKAGES`, no device-admin.
