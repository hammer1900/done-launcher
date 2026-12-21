# Settings screen — four explored directions

Status: **Atlas (04) implemented in app code (2026-12-21; logged in
`docs/state.md`), then superseded the same day: owner directed
“add 05 · Orion”, and 05 is now the implemented Settings-root
direction (see the decision entry in `docs/state.md`).** All trailing
`→` arrows and `>` chevrons were removed from mockup and
implementation — actions and values are plain text (functional
Back/search glyphs remain); this standing removal also overrides the
05 mockup's `›` glyphs.

Later the same day the owner asked to look at Orion Store's look and,
above all, its motion. Columns **05 · Orion** (Settings), **06 · Orion
Drawer**, and a playable **Motion study** were added to the same board.
05 is implemented (Settings root only; drawer unchanged, 06 not
adopted); the broader motion study remains undecided beyond the
switch-thumb spring. See "Later exploration" below.

Four full-scroll Settings-root variants in FigCraft at 360dp, using the real
copy and states from `docs/strings-v2.md` and `LauncherSettingsScreen.kt`.
All four stay monochrome on pure black and keep the existing information
architecture: Layout, Appearance, Gestures, Apps, Permissions & setup,
Privacy & credits.

Only one piece of UI repeats data rather than adding a feature: Console's
three-tile status strip repeats existing current values (Default launcher,
Usage access, Status bar). All other actions and destinations already exist
in the current Settings root.

## Files

- `settings-variants.figcraft` — editable FigCraft source (open this to iterate)
- `settings-variants.png` — 2400 × 3428 contact sheet (01–06 + Motion study)
- `settings-a-ledger.png` — 720 × 3482 (2×)
- `settings-b-console.png` — 720 × 3212 (2×)
- `settings-c-shelf.png` — 720 × 3598 (2×)
- `settings-d-atlas.png` — 720 × 3308 (2×)
- `settings-e-orion.png` — 720 × 2300 (2×): 05 · Orion Settings
- `settings-f-orion-drawer.png` — 720 × 1800 (2×): 06 · Orion Drawer

The FigCraft document also remains in the FigCraft agent folder at
`~/Documents/ArtCraft/Agents/FigCraft/still/`.

## Directions

| # | Direction | Idea | Strengths | Risks |
| --- | --- | --- | --- | --- |
| 01 | **Ledger** | Numbered editorial index; ruled search; thin dividers; inline states; underlined text actions | Closest evolution of Still's bare-list identity; compact; very legible; low implementation risk | Feels like a refined version of today's screen rather than a wholly new world |
| 02 | **Console** | Control-panel treatment; boxed search; three-tile status strip; monochrome value chips; boxed actions; privacy panel | Fastest to scan current states; clear differentiation between navigation, status and action; good for permission-heavy setups | More chrome per row; status strip duplicates rows and adds vertical weight |
| 03 | **Shelf** | Inset rounded cards per group; filled search; inset dividers; white pill actions | Soft, contemporary, obvious grouping; strong tap targets; clearly separates dense gesture/permission groups | Furthest from Still's text-first, borderless character; cards can start to feel like a template |
| 04 | **Atlas — CHOSEN** | Numbered rail with connecting line; airy borderless rows; large ruled search; plain text actions and values, no trailing `→`/`>` glyphs (removed by owner request) | Most distinctive and most Still-like in feel; groups read as a map; calm despite long content | Rail is decorative as well as structural; tappable rows have no chevron affordance, so whole-row tappability must stay discoverable |

## Later exploration — 05/06 Orion borrow + Motion study (2026-12-21)

Status: **05 implemented in app code (2026-12-21)** after the owner
directed “add 05 · Orion” (decision logged in `docs/state.md`): pill
search, grouped containers, white pill actions/switch in the Settings
root only, Still's own copy/tokens, chevrons still removed. 06 Drawer
not adopted (existing drawer kept, per owner direction); the motion
study enters code only as the switch-thumb spring so far.

What was looked at: Orion Store (`RookieEnough/Orion-Store`) native 2.0
— Material 3 Expressive. Observed in its screenshots and theme code:
`MotionScheme.expressive()` springs everywhere, custom spring press
feedback, shape morphing (selected dock item grows into a filled pill),
a radius scale of 28dp containers / 20dp cards / 16dp fields / pill
chips and circular buttons, and separation by surface tone
(`surfaceContainer*` on black) instead of hairline borders.

Borrowed into the mockup as design language only (clean-room: no Orion
code, assets, fonts, or copy; values re-expressed in Still's tokens):

- **05 · Orion (Settings frame `E · Orion — Settings`)**: pill search
  (54dp, 27dp radius, `#141414`); each section one grouped container
  (24dp radius, `#111111` on `#000000`, no hairlines, spacing separates
  rows); white pill switch; white pill actions. Same copy/states as
  01–04 for comparison.
- **06 · Orion Drawer (frame `F · Orion — Drawer`)**: pill search,
  pill category chips (selected chip inverts to a white pill — already
  true in current Still drawer code), grouped app containers (24dp)
  with 48dp tiles at 14dp radius and circular 38dp chevron buttons.
  App-icon tiles and package-name sublabels are mock stand-ins.

### Motion study (the point of the exercise)

The owner's objection was mainly motion: Still's `StillMotion.kt` is
tween-only (140/240/320ms cubic-bezier), which reads rigid next to
Orion's springs. Four playable prototype flows sit below the board
(frames `Motion 01a/01b` … `04a/04b`, same layer names per pair):
chip-selection morph, switch toggle, dialog scrim+card spring-in, and
a Settings→Drawer transition where the search pill is the shared
element. All use `smartAnimate` with a custom spring
(mass 1, stiffness 380, damping 26–32 — ζ ≈ 0.67–0.82, slight overshoot
settling smooth). Play: open the `.figcraft`, Prototype preview
(Shift+Space), pick a flow, tap the named element.

If adopted in code, the equivalent change is in `StillMotion.kt` plus
call sites: spring specs for spatial animation, spring press-scale on
chips/buttons/rows, spring dialog enter, and spring screen transitions
in `StillApp.kt` — keeping the existing durations/touch behaviour as
the starting point. Deliberately not borrowed: Orion's dynamic colour
palettes, Google Sans Flex, floating dock, and cookie-shape morphs;
Still's black/white identity and Home type-first screen stay untouched.

## Recommendation / decision

**Locked in by the owner (2026-12-21): Atlas — then superseded the same
day by 05 · Orion** (owner: “add 05 · Orion”; see the decision entry in
`docs/state.md`). Atlas was implemented first (numbered rail, plain-text
actions), then replaced in the Settings root by the 05 grouped-container
direction. All trailing `→` arrows and `>` chevrons were deleted from the
FigCraft frame and the exports re-rendered, and remain removed in both
implementations. See the Atlas decision entry in
`docs/state.md` for the pre-implementation checks (320dp/200% canary,
≥48dp touch targets, search-active state, heading font decision).

## Design-skill notes applied

- **impeccable** (Operate mode): hierarchy, scanability, real states, verified
  renders; kept all four restrained and avoided landing-page ornament.
- **ui-ux-pro-max**: its generated web/landing palette and hero pattern were
  rejected as irrelevant; used its native-app checks (touch-target spacing,
  text contrast, safe padding, consistent grouping, sum of states).
- **design-system** / **brand**: one shared token set across variants
  (`#000000`, `#FFFFFF`, `#FFFFFFAD` muted, `#FFFFFF2E` hairline), one type
  hierarchy per direction, existing Still copy only.
- **ui-styling**, **design-taste-frontend**, **hallmark**, **design**,
  **banner-design**, **slides**: mostly web/marketing-specific, so only the
  transferable rules were used — no invented facts, no purple gradients, no
  decorative cards, consistent rhythm, verify the actual render.
- **prototype**: treated as throwaway visual exploration in a separate
  `.figcraft` file; no app code or persistence changed.

## Fidelity note

FigCraft uses Inter as a stand-in for Android's system default face and
Poppins for display accents in Ledger/Atlas. In the real app, headings either
follow the selected `Font family` setting or would need a deliberate decision
to pin a display face on Settings only. The current Settings root applies the
selected family globally.
