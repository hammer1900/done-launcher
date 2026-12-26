# Review unused apps — revised design after grills (2026-12-26)

Status: **post-grill design revision implemented in source 2026-12-26** (schema
v7; final copy lives in `res/values/strings.xml` + `docs/strings-v2.md`; not
released/tagged). Verified on API 36 emulator with seeded state; see
`docs/state.md` decision + verification sections. The earlier Atlas-style
first pass was wrong: Settings is implemented in **05 · Orion** (rounded tonal
groups, pill actions, no numbered rail), so the board was rebuilt in that
language.

## Files

- `docs/design/unused-app-review.figcraft` — editable FigCraft source
  (also at `~/Documents/ArtCraft/Agents/FigCraft/still/unused-app-review-v2.figcraft`)
- `docs/design/unused-app-review/00-board.png` — full board
- `docs/design/unused-app-review/01-settings-apps-entry.png` — M1
- `docs/design/unused-app-review/02-review-apps-off-first-run.png` — M2
- `docs/design/unused-app-review/03-review-apps-list.png` — M3
- `docs/design/unused-app-review/04a-review-is-on-warmup.png` — M4a
- `docs/design/unused-app-review/04b-nothing-to-review.png` — M4b
- `docs/design/unused-app-review/05-app-action-card.png` — M5
- `docs/design/unused-app-review/06-usage-access-off.png` — M6
- `docs/design/unused-app-review/07-uninstall-unavailable-card.png` — M7
- `docs/design/unused-app-review/08-hidden-return-card.png` — M8

## Screens and rules proposed

Orion styling: pure black, tonal `#111111` 24dp group container in Settings,
white pill actions, 28dp floating action card with **no hairlines**, text-first
rows, no red, no badges.

- **M1 Settings › Apps entry (05 · Orion).** New `Review apps` row inside the
  Apps tonal group. Values: `Off` / `%1$d to review` / `None to review` /
  `Usage access off`. Static search item; dynamic count and app rows excluded
  from search.
- **M2 Review apps — off / first run.** Opt-in; nothing sampled or written
  before `Turn on`. "Review looks at apps you haven't opened in a while, using
  Usage access on this device only." / "Nothing is hidden, removed or changed
  unless you choose. Nothing leaves this device." White pill `Turn on`; muted
  "You can turn this off any time." If access is missing, `Turn on` saves
  opt-in and lands on M6.
- **M3 Review apps — list.** Helper "Apps not opened in a while. Tap one to
  decide." Rows worst first with honest labels: observed open → "Not opened
  in 247 days"; installed after enabling and never observed → "Not opened
  since install · 38 days"; preexisting with no observed open → "No opens
  seen · N days". Footnote: "Done only knows what Usage access reports.
  Hidden apps still count in screen time; review checks hidden apps again
  after 30 days." Muted `Turn off` (deletes review records; never unhides).
- **M4a Review is on (warm-up / grace).** "Apps will appear here once they've
  gone unopened long enough." (7-day grace; never claims what the user did.)
- **M4b Nothing to review (true empty).** "No apps have gone unopened long
  enough to review."
- **M5 App action card.** `Not now` (snoozes review 30 days), `Hide app`
  (existing indefinite hide, placement confirmation first when placements are
  affected), `Uninstall` (existing confirmation flow, only when
  `canUninstall`), muted `Cancel` spaced below, no hairlines, stacked rows
  scrollable at 320dp/200%.
- **M6 Usage access off / data missing.** "Usage access is off" / "Review
  can't see when apps were last opened, so no apps are listed. Nothing has
  been changed." White pill `Open usage access` (keeps the existing manual
  fallback string when Settings can't open) + muted `Turn off`. Entries pause;
  no stale rows; re-grant re-baselines and never escalates from stale state.
- **M7 Uninstall unavailable.** No `System app` label; omit `Uninstall` when
  `canUninstall` is false and reuse existing `This app can't be uninstalled.`
- **M8 Hidden app returns to review (30 days).** Still hidden row/card:
  "Still hidden · Not opened in 37 days"; actions `Keep hidden` (snooze 30
  days), `Show app` (existing restore, clears review state), `Uninstall`,
  `Cancel`. Use elsewhere clears the review timer/snooze without unhiding;
  manual Hide from the drawer never enters review; never auto-unhides.

## Recorded thresholds

- 7-day global grace after opt-in.
- 30 days for apps installed after review was enabled with no observed open.
- 60 days since last observed open for everything else (including
  never-observed preexisting apps, measured from tracking baseline).
- 30-day `Not now` snooze and 30-day hidden re-check.
- `opened once` tier dropped. Schema v7 additive key
  `review_state` (`component → {lastUsedAt?, snoozeUntil?, hiddenAt?}`) plus
  enable/tracking/sample timestamps; never overloads `hidden_apps`; pruned in
  `applyPackageCleanup`; malformed review JSON drops only that key.
