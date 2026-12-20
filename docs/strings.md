# Still — v1 user-facing copy deck

Status: **approved copy deck (2026-12-20).** English-only. Forbidden in
user-facing copy: unrelated competitor brand names (checked case-insensitively
before UI code). Every string/state below must exist in `strings.xml` rather
than hard-coded in composables. V2 additions/changes are in
[`docs/strings-v2.md`](strings-v2.md), implemented for the v0.2/v0.3 stages.

## App identity / system

| Key / context | Copy |
| --- | --- |
| App / launcher label | `Still` |
| Accessibility service label | `Still lock service` |
| Accessibility service description | `Turns off the screen when you double-tap empty Home. Reads nothing, collects nothing.` |

## Home

| Key / context | Copy |
| --- | --- |
| Clock | Device 12/24-hour time (e.g. `19:02`, or device 12-hour format) |
| Date + battery template | `Sun. 20 Dec. 38%` (English abbreviated weekday, day, abbreviated month, integer `%`; omit `%` if battery unknown; no charging indicator) |
| Weather value | Integer Celsius + degree, e.g. `4°`, `-4°` |
| Weather placeholder (denied / no location / no fix / first run) | `–°` |
| Weather content description | `Weather` (state appended when available, e.g. `Weather 4 degrees`) |
| Screen-time value | `0m`, `38m`, `5h`, `5h 38m` |
| Screen-time placeholder (permission denied/revoked) | `–` |
| Screen-time content description | `Screen time` |
| Home apps labels | Live launcher labels from selected installed apps (max 5, single-line ellipsized), no hard-coded copy |
| Right shortcuts content descriptions | `Camera`, `Settings`, `Phone` for the default resolved apps; generic apps use their live label |
| Drawer button content description | `Open app drawer` |
| Lock unavailable one-time hint | `Enable Still lock service in Accessibility settings to double-tap lock.` |
| Role lost dismissible hint | `Still is not your home app. Set it as default to use Home.` |

No other Home copy in v1 (empty Home has no placeholder; long-press opens Setup).

## App drawer

| Key / context | Copy |
| --- | --- |
| Search field placeholder | `Search apps` |
| Zero results | `No apps` |
| IME action | Search/Enter (launches exact match; no auto-launch while typing in v1) |
| App row | Live launcher label; no secondary text; long-press is a no-op |

## Setup

Title: `Setup`. Close/done button: `Done`. Sections/rows and status vocabulary:
use `Not set` / `Set`, `Not granted` / `Granted`, `Unavailable` consistently.

| Row / context | Copy |
| --- | --- |
| Default launcher | `Default launcher` — status `Set` or `Not set`; action `Set as default` |
| Double-tap lock / Lock service | `Double-tap lock` — status `Ready` or `Not enabled`; action `Open accessibility settings` |
| Usage access | `Usage access` — status `Granted` or `Not granted`; action `Open usage access` |
| Weather location | `Weather location` — status `Granted`, `Not granted`, or `Unavailable`; action `Allow approximate location` |
| Home apps | `Home apps` — summary e.g. `3 selected` or `None selected`; action `Choose apps` |
| Privacy & credits (heading) | `Privacy & credits` |
| Privacy text | `Only weather leaves the device: rounded approximate coordinates are sent to Open-Meteo to fetch the forecast; nothing else is transmitted or collected.` |
| Weather attribution/link | `Weather data by Open-Meteo (CC-BY 4.0)` |
| Usage-access manual fallback (when settings intent unavailable) | `Open Settings > Apps > Special app access > Usage access and allow Still.` |
| Location-services-off guidance | `Turn on Location in system settings, or leave weather off.` |
| Lock service explanation (row secondary) | `Turns off the screen when you double-tap empty Home. Reads nothing, collects nothing.` |
| Usage access explanation (row secondary) | `Reads your app usage on this device only to show today's screen time.` |
| Weather location explanation (row secondary) | `Uses approximate location, rounded before sending, only to fetch the forecast.` |

First-run behavior: Setup opens once on first launch when Still is not default;
`Done` dismisses it and it never auto-opens again. Optional grants are never
required to close Setup. Closing Setup returns to Home. Right shortcuts picker
has no row in v1.

## Home apps picker

| Key / context | Copy |
| --- | --- |
| Title | `Home apps` |
| Search placeholder | `Search apps` |
| Selection hint/cap | `Choose up to 5 apps` |
| Zero results | `No apps` |
| Row controls | Live launcher label; checkbox/selected state; up/down buttons with content descriptions `Move up` and `Move down` |
| Done action | `Done` |

## System grant helpers

| Context | Copy / behavior |
| --- | --- |
| Usage access settings intent unavailable | Open Setup with the manual fallback text above. |
| Location permission rationale (before OS prompt) | `Allow approximate location so Still can show local weather. Rounded coordinates are sent to Open-Meteo; nothing else leaves your device.` |
| Notification/status text | None in v1 (no foreground services, no notifications). |
| Error toasts | None required in v1; placeholders/states cover failure. |

## Sign-off

- [x] Copy deck reviewed and approved (2026-12-20).
- [x] Forbidden competitor brand-word check verified case-insensitively in
  `strings.xml` and user-facing Kotlin literals (clean).
- [x] `strings.xml` created from this deck before first UI implementation.
