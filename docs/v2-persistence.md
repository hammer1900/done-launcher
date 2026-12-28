# Done — persistence contract (schema v9, 2026-12-28)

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
two-day delay; see schema v6 section below. **Schema v7 (opt-in app review:
additive review-enable/tracking/sample keys + `review_state` JSON, never
overloading `hidden_apps`) implemented in source 2026-12-26** — see schema v7
section below. **Schema v8 (review threshold preset + A–Z rail toggle)
implemented in source 2026-12-26** — additive preference keys only; see schema
v8 section below. **Schema v9 (configurable New window + custom Review
threshold) implemented in source 2026-12-28** — additive key and widened
range; see schema v9 section below.
Preferences DataStore `still_settings` only; no Room; `allowBackup=false`,
`fullBackupContent=false`, empty data extraction rules. Corruption handler
replaces the settings file with empty preferences (fresh-like); Notes must not
use this fallback.

## Migration

- Schema key: `schema_version` (int), current **9** (v2/v3 history below; v4/v5/v6/v7/v8/v9 in their sections).
- Fresh install (no schema key, no legacy keys): write `schema_version=9`,
  `drawer_category_view=chips`, and `star_prompt_next_at=now+2 days`; defaults
  apply (`wallpaper_flow_done=false`, categories absent = built-ins,
  `drawer_auto_keyboard` absent = `true`, `review_threshold_days` absent = 60,
  `drawer_alphabet_index` absent = `true`, `new_window_hours` absent = 48).
- Schema v5 → v6: set `schema_version=6`; if `star_prompt_next_at` is absent,
  set it to `now + 2 days` (no immediate prompt after upgrade); preserve all
  other keys.
- Schema v6 → v7: set `schema_version=7`; write no review keys (absent
  defaults: `review_enabled=false`, timestamps 0/absent, `review_state`
  absent); preserve all other keys. Older builds meeting schema 7 tolerate
  unknown keys without wiping them; downgrade-loss of unknown review keys is
  tolerated (no corruption fallback).
- Schema v7 → v8: set `schema_version=8`; write no new preference keys
  (absent defaults: `review_threshold_days=60`, `drawer_alphabet_index=true`);
  preserve all other keys. Older builds meeting schema 8 tolerate unknown keys
  without wiping them; a later write by an older build restamps its own schema
  number (existing downgrade behavior).
- Schema v8 → v9: set `schema_version=9`; write no new preference keys
  (absent defaults: `new_window_hours=48`, widened `review_threshold_days`
  still 60); preserve all other keys. Older builds meeting schema 9 tolerate
  unknown keys without wiping them; an older build re-stamps its own schema
  number. An older build reading a custom review threshold outside
  `{30,60,90}` coerces it to 60; that downgrade loss is tolerated.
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
| `schema_version` | Int | 9 | Written on every setter; migration as above + schema v3/v4/v5/v6/v7/v8/v9 sections |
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
| `review_enabled` | Boolean | false | Schema v7 opt-in app review; absent/false = off; opt-out removes key and all review records/timestamps (the threshold preference is kept) |
| `review_enabled_at` | Long | 0/absent | Schema v7 epoch-ms opt-in time; removed on opt-out |
| `review_tracking_since` | Long | 0/absent | Schema v7 effective tracking baseline; `max(review_enabled_at, review_tracking_since)` is the earliest claim; reset on first sample, >72 h sample gap, clock rollback, or access re-grant |
| `review_last_sample_at` | Long | 0/absent | Schema v7 last successful sample (6 h throttle; 72 h gap guard); removed on opt-out |
| `review_state` | String | absent = empty | Schema v7 JSON object `{"component":{"lastUsedAt":ms,"snoozeUntil":ms,"hiddenAt":ms}}`; all fields optional, entry-local decode, cap 1,000 components (eviction keeps timer entries first, then oldest `lastUsedAt`), pruned on package cleanup; never overloads `hidden_apps` |
| `review_threshold_days` | Int | 60 | Schema v8 key, widened in v9 to custom 7–365 days (30/60/90 quick presets); absent/wrong-typed/out-of-range → 60; kept across `Turn off`; read through guarded helper |
| `drawer_alphabet_index` | Boolean | true | Schema v8 A–Z rail toggle; absent/wrong-typed → true; mirrored in Settings › Apps and the drawer settings card |
| `new_window_hours` | Int | 48 | Schema v9 New chip window in hours (1–168, default 48; presets 6/12/24/48/72/168); absent/wrong-typed/out-of-range → 48; read through guarded helper |

### v0.3 cleanup rules

- On package refresh (`refreshPackagesInternal`), prune `custom_labels`,
  `hidden_apps`, `category_overrides` and `review_state` to components present
  in the current launcher apps; hidden/uninstalled components are removed from
  Home apps and shortcut entries and persisted. Review records are written in
  the same `applyPackageCleanup` edit.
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

## Schema v7 (opt-in app review — implemented in source 2026-12-26)

- Additive only: `review_enabled`, `review_enabled_at`, `review_tracking_since`,
  `review_last_sample_at`, `review_state`; `hidden_apps` keeps its v0.3 shape.
- **Opt-in/opt-out:** review is off by default; no sampling or record writes
  happen before `Turn on`. `Turn on` writes enabled/at/tracking=now, clears
  sample + records. `Turn off` deletes all five review keys (records and
  timers) and never changes hidden apps/placements. Global DataStore corruption
  fallback wipes settings to fresh defaults, leaving review off with no
  records (nothing is flagged). Malformed `review_state` JSON/types decode
  entry-locally to empty and never trigger the corruption handler.
- **Observation contract:** only `Usage access` data is used: foreground
  events (`ACTIVITY_RESUMED`/`MOVE_TO_FOREGROUND`) since the previous sample
  capped at a 7-day lookback plus `queryUsageStats(INTERVAL_DAILY)` over 62
  days as seed/fallback. Sampling runs on IO only on foreground/package
  refresh when enabled + access granted, at most once per 6 h; no background
  service/WorkManager/new permission/network. Missing access or
  `SecurityException` returns `Unavailable` and writes nothing. Events older
  than `review_tracking_since` are ignored; clock rollback/future timestamps
  are clamped or skipped (never negative ages). Package-level mapping: an open
  of any activity of a package counts as use; custom labels are display-only.
  Done itself is excluded; work-profile apps remain out of scope
  (`PackageResolver.loadLauncherApps` is current-user only).
- **Tracking reset:** first successful sample, a >72 h sampling gap,
  clock rollback, and access re-grant re-baseline `review_tracking_since=now`
  so no stale entry can escalate. Hidden/placed/gesture state is untouched.
- **State rules:** effective start = `max(review_enabled_at,
  review_tracking_since)`; 7-day grace returns warm-up with no rows. After
  grace: installed after effective start with no observed open surfaces after
  30 days (`SINCE_INSTALL`); observed open surfaces 60 days after `lastUsedAt`
  (`LAST_USED`); other never-observed apps surface 60 days after effective
  start (`NO_OPENS_SEEN`). `opened once` tier is not stored. Days are local
  calendar-day differences, clamped at 0. Worst first (days descending, then
  label case-insensitive). `snoozeUntil` hides a row until then (Not now = +30
  days). `hiddenAt` is set only by review `Hide app` (together with
  `snoozeUntil=now+30d`, atomically with `applyHide`); 30 days later the still
  hidden app returns with `stillHidden` (manual hidden apps without `hiddenAt`
  never enter review); `Keep hidden` pushes 30 days; `Show app` restores via
  the existing hidden-apps path and clears the component record. Any observed
  open newer than the stored `lastUsedAt` updates it and clears
  `snoozeUntil`/`hiddenAt` without unhiding (use elsewhere cancels review
  timers, never the cosmetic Hide). Uninstall/package cleanup prunes records;
  reinstall starts fresh because the record is gone. `Uninstall` is offered
  only when `canUninstall` is true.
- **Tests:** JVM `V7DataTest` (codec round-trip, malformed entry-local decode,
  blank/empty drop, 1,000 cap) and `AppReviewLogicTest` (grace,
  threshold presets, snooze, hidden return, manual-hide exclusion, observed
  merge/clear timer, stale/future/rollback guards, throttle/gap guards, local
  calendar days, pruning/cap). Device fixture/smoke checks remain pending
  baseline debt per `~/apps` policy.

## Schema v8 (review threshold + A–Z rail toggle — implemented in source 2026-12-26)

- Additive only: `review_threshold_days` (Int, default 60, whitelist
  `{30,60,90}`) and `drawer_alphabet_index` (Boolean, default true). No
  changes to `hidden_apps` or `review_state` shapes.
- **Migration:** v7 → v8 writes only `schema_version=8`; fresh installs write
  `schema_version=8`; all existing keys are preserved. Wrong-typed values under
  either new key name are caught and read as the default (no crash, no eager
  default write). Unknown newer schema remains tolerated.
- **Review threshold:** `Review after` presets 30/60/90 days (default 60)
  apply to `LAST_USED` and `NO_OPENS_SEEN` only; new-app threshold stays 30
  days, grace 7 days, snooze 30 days, hidden re-check 30 days, sample throttle
  6 h and gap guard 72 h stay fixed. Changing the preset re-evaluates stored
  data only (no sample, no timestamp/snooze changes). `Turn off` still deletes
  the five v7 review data keys and never unhides; `review_threshold_days`
  survives as a preference. The 62-day usage-stats window is unchanged;
  cold-start observations older than it fall back to `NO_OPENS_SEEN` from the
  effective start, and a >72 h gap re-baselines never-observed counts.
- **A–Z rail toggle:** `drawer_alphabet_index` off hides the rail and restores
  the 20dp list end padding; default on. Rail visibility also waits for the
  Auto-keyboard first attempt and hides while the IME is visible.
- **Tests:** JVM `V8DataTest` (schema 8, preset whitelist/fallback, snapshot
  defaults, wrong-typed guarded reads, eviction policy) plus updated
  `AppReviewLogicTest` / `NewAppAndIndexTest`; device smoke/phone pass remain
  pending baseline debt per `~/apps` policy.


## Schema v9 (configurable New window + custom Review threshold — implemented in source 2026-12-28)

- Additive key `new_window_hours` (Int, default 48, valid 1–168) and widened
  `review_threshold_days` (Int, default 60, valid 7–365; presets 30/60/90 stay
  quick choices). No changes to `review_state`, `home_apps` or `hidden_apps`.
- **Migration:** v8 → v9 writes only `schema_version=9`; fresh installs write
  `schema_version=9`; all existing keys preserved. Wrong-typed or out-of-range
  values under either key fall back to the default on read (normalize, no
  eager default write). Unknown newer schema remains tolerated.
- **New chip window:** `NewAppLogic.isNew/newApps` take the configured window;
  membership is re-evaluated live while the drawer stays open (drawer-local
  ticker sleeps until the next expiry boundary or 60 s). Changing the setting
  applies immediately and retroactively; no per-app New state is stored.
  Category overrides (including explicit Other) still exclude; firstInstallTime
  > 0 and 0 <= age < window; updates do not reset; clock skew is not New.
- **Review threshold:** custom value applies to `LAST_USED` and `NO_OPENS_SEEN`
  only; fixed 7-day grace, 30-day new-app tier, 30-day snooze, 30-day hidden
  re-check, 6 h throttle, 72 h gap guard and 62-day usage-stats window remain
  unchanged. Changing it re-evaluates stored data only; `Turn off` preserves
  the preference. Cold-start observations older than 62 days still fall back
  to `NO_OPENS_SEEN` from the effective start (documented limitation for large
  custom values).
- **Tests:** JVM `V9DataTest` (schema 9, defaults, guarded reads for valid/
  invalid/wrong-typed values), updated `V8DataTest`/`AppReviewLogicTest`/
  `NewAppAndIndexTest`; device/emulator smoke remains pending baseline debt.
