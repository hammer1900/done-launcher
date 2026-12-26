# Drawer ideas: New chip, keyboard button, A–Z rail — design (2026-12-26)

Status: **owner-settled, grilled (Claude build + Qwen domain), reconciled and
implemented in source 2026-12-26** (unreleased working tree; tests in
`NewAppAndIndexTest`; board built in FigCraft; API 36 emulator check done and
signed test build installed in place on the owner's TECNO phone with data
preserved). Verification, backup caveat and accepted limits are recorded in
`docs/state.md`.

## Files

- `docs/design/new-app-chip.figcraft` — editable FigCraft source (also at
  `~/Documents/ArtCraft/Agents/FigCraft/still/new-app-chip.figcraft`)
- `docs/design/new-app-chip/00-board.png` — full board (M1–M7 + settled rules)

## Screens and rules proposed

Same drawer language as today: pure black, Poppins/Inter type, chip pills
`#1E1E1E` unselected / white selected, 15sp chip label, 36dp pill height
inside the 48dp touch target, 8dp gaps, full-bleed right edge with the 4th
chip partially clipped.

- **M1 · Drawer — All apps (New chip visible).** Chips read
  `All apps · New · categories`. `New` sits directly after `All apps`; the
  app also stays in `All apps` and its category chip (subset filter, not an
  exclusive bucket).
- **M2 · Drawer — New selected.** Rows are visible apps with
  `firstInstallTime` within 48 h and no explicit category override, newest
  install first then label. `New` appears only when ≥1 such app exists.
  Tapping another chip clears the filter; chip selection stays session-only.
- **M3 · Drawer — New gone.** After 48 h, or once the app gets an explicit
  category (hidden/uninstalled too), `New` disappears. If it was selected,
  selection falls back to `All apps`.
- **M4 · Category view = None.** Opt-in None stays clean — no forced chip
  row. New apps remain in the `All apps` list; `New` appears only if the
  user switches to Chips while still within 48 h.
- **M5 · Keyboard button (keyboard down).** A floating thin-line keyboard
  glyph bottom-right (48dp target, no filled circle, transparent/quiet on
  black). Visible whenever the drawer is open and the keyboard is down — in
  Chips and None views, including after dismissing the keyboard with Auto
  keyboard on. Tap focuses the search field and opens the keyboard; keeps
  query, chip and scroll; opens only (no toggle). Hidden while the
  keyboard/search is up.
- **M6 · A–Z rail (touch/drag to W).** Rail hugs the right edge in its own
  vertical band below search/chips and above the bottom-right keyboard
  button. Shows only the letters present in the current displayed-label
  list (plus `#` for digits/non-Latin); touched letter is white (W here).
  Touch or drag jumps the list so the first app of that letter is at top
  (no letter bubble or section headings); row content gets a small end
  inset while the rail is visible. Shown only on alphabetical lists:
  `All apps` (no search) and `Category view = None` (no search); hidden on
  `New` (install order), category chips (manual order) and while searching.
- **M7 · None view with rail + keyboard button.** None stays clean (no chip
  row) but still gets the A–Z rail over its flat A–Z list and the keyboard
  button; `New` is never forced there.

## Keyboard button and A–Z rail — settled rules (2026-12-26)

- Keyboard button: bottom-right floating line glyph; 48dp touch target;
  visible when drawer open and keyboard down; tap = focus search + show
  keyboard; hidden while search/keyboard up; opens only, no toggle.
- A–Z rail: alphabetical lists only (All apps and None, not searching);
  letters present in the current list only, displayed-label based with `#`
  fallback; drag primary, tap secondary; no section headings; end inset on
  rows while rail visible; letter semantics content descriptions; no full
  TalkBack pass claim. Non-Latin labels fall under `#`.

## Settled rules

- Timer 48 h from `firstInstallTime`; no persisted state (schema stays v7).
  Updates don't reset; a reinstall that keeps an explicit category override
  isn't New; clock skew (`firstInstallTime > now` or ≤ 0) is not New.
- Search ignores chips and still matches all visible apps including new ones.
- Removal is derived: visible + within 48 h + no explicit category override.
  Choosing a category removes it immediately; resetting to Automatic within
  48 h re-enters `New`.
- Only new copy token: `New` (strings.xml, docs/strings-v2.md, GLOSSARY).
- Accepted limitation: Done is normally the home launcher so it opens within
  48 h; a user not running Done as launcher may miss the window.

## Post-grill reconciled implementation (2026-12-26)

- **New chip:** typed session selection (`All` / `New` / `Category(id)`);
  `New` = visible + `firstInstallTime > 0` + `0 <= now - firstInstallTime < 48 h`
  + no `category_overrides` entry (including explicit Other). `now` taken once
  per (`drawerSession`, `launcherApps`) pair. `New` sits second only when
  non-empty; newest install first using stable sort of the already sorted
  visible list; chip tap clears query, cancels pending auto-launch and scrolls
  to top. Switching to `None` drops selection to All and resets top; returning
  to Chips starts on All. Category deletion clears its overrides (apps become
  New again within 48 h); uninstall pruning usually removes overrides before a
  reinstall; pre-update installs inside 48 h appear as New; clock skew and
  bulk-restore cases accepted and documented. Category name `New` is reserved
  (`That name is reserved.`); a pre-existing category named New remains.
- **Keyboard button:** shown iff drawer open + Auto-keyboard first attempt
  completed + IME not visible + no floating card/inline rename open (Chips and
  None). Tap focuses search + requests IME, leaving query/chip/scroll alone;
  opens only; square `Void` backing, 48dp target, press feedback, bottom-end
  16dp inset, `systemGestureExclusion()`, list bottom content padding 64dp.
- **A–Z rail:** shown iff alphabetical list (`All apps` or `None`, query empty,
  IME down, no card, list actually scrolls, ≥2 buckets, area height ≥96dp).
  First code point bucketed by NFKD + strip marks + uppercase ROOT → A–Z else
  `#`; `#` sits first and maps to its first index (non-contiguous groups keep
  first index). Letters fixed-dp (non-scaling); tight height draws every nth
  label while drag maps all buckets; 48dp overlay band on right edge with
  `systemGestureExclusion()`, row end inset 48dp while visible; rail ends
  above the keyboard button when it shows; jump on touch-down and drag using
  `rememberUpdatedState`/`scrollToItem` only when the bucket changes; active
  letter highlights white; per-letter content descriptions (`Jump to W`,
  `Numbers and symbols`) with semantic click; drag primary, tap secondary;
  no letter bubble or headings. Manual device checks (IME/Back, hardware
  keyboard, locale `zh-CN`/`en-US`, edge gesture nav, 320dp/200%, 800dp
  landscape) remain required before release.

## Schema v8 follow-up (2026-12-26) — supersedes parts above

- `#` description is now `Other names` (not `Numbers and symbols`).
- The rail's "no letter bubble" rule is reversed: pressing/dragging shows a
  48dp tonal letter preview with the active letter (fixed-dp, hidden from
  accessibility; never a notification badge). Idle rail still has no bubble
  or headings.
- Visible letters are equally spaced by slot including first/last; tight
  heights draw an evenly distributed subset; touching a drawn letter selects
  that letter and positions between slots reach skipped buckets.
- Rail hides while the Auto-keyboard first attempt is pending and while the IME
  is visible; new `Alphabet index` toggle (schema v8, default on) in Settings ›
  Apps and the drawer settings card hides the rail and restores the 20dp list
  end padding when off.
- Every bucket (including skipped ones) is semantically exposed; preview is
  hidden from accessibility. See `docs/state.md` and `docs/strings-v2.md` for
  the current contract.
