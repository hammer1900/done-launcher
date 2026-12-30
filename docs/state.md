# Done — state & decision record

Last updated: 2026-12-28. Current release: **v1.2.0** (versionCode 5) —
schema v9 (configurable New apps window 1–168h, custom Review after 7–365
days over 30/60/90 presets), truthful shared-Home alignment previews and
drawer Add to Home screen (issues #1–#4, feature commit `7640946`), over the
v1.1.0 schema v8 drawer round and opt-in Review apps. Released 2026-12-28 as
GitHub latest; see `docs/releases/v1.2.0.md`. Green gate on release source:
106 JVM tests, lint 0 errors / 10 pre-existing warnings; Tier 2 with owner
phone pass on TECNO KJ6 (Android 13) instead of emulator overlap passes (see
release record for skipped items). Store channels: **Zapstore live**
(indexer-managed; picks up v1.2.0 from the GitHub release); **Open Source
Play Store live** (stable; picks up v1.2.0 from the GitHub release sync);
Orion #5556 was withdrawn/closed 2026-12-27; F-Droid and Google Play remain
parked. Remaining follow-up: re-check Review surfacing after the fixed grace
ends ~2027-01-02.

## Decision — release minification (R8) approved with changes; owner go-ahead 2026-12-30

Owner confirmed 2026-12-30: proceed to implementation now as the next
release (proposed v1.2.1 / versionCode 6), including Claude's 3-day
signed-candidate soak on the owner phone before publishing as latest.
Owner shortened the soak to 1 day (candidate + reboot + overnight use)
later on 2026-12-30, accepting that the emulator Tier 3 pass carries
the rare-path weight. Same day, owner asked for the FAQ accordion
screen (below) on the phone too, so the candidate was rebuilt from
`main` including FAQ: new candidate APK 3.5 MB, SHA-256
`1a4f4a819ccdaa129856e9a36a7aec9a226c95db725650a7e0553dee651fd71f`
(supersedes `292fe380…`), installed over the previous candidate with
data intact, smoke-launch clean. The 1-day soak runs on this file;
it is the file that publishes.
No second grill round: both grillers approved with changes and the
reconciliation below is the settled plan; a new grill runs only if
implementation changes scope.

Owner asked why Done's APK is >20 MB when comparable text launchers are
2–20 MB. Measured locally on the v1.2.0 release APK (25,624,457 bytes):
`classes*.dex` is 23.4 MiB (stored uncompressed), resources ~0.2 MB,
Poppins 157 KB — root cause `isMinifyEnabled=false` (never revisited since
v0.1.0; see `app/proguard-rules.pro`). Owner then asked for the two-grill
round. **Claude (build) and DeepSeek (domain) both returned APPROVE WITH
CHANGES.** Every hit below was verified locally against the repo at
`5ae9eba` before recording; unmeasured web claims were dropped. Owner gave the
go-ahead the same day (see top of section).

**Agreed plan (next release, proposed v1.2.1 / versionCode 6, described as
a Tier 3 build-optimisation patch — DeepSeek Q1/Q2):**

- Release only: `isMinifyEnabled=true` (R8 full mode is AGP 8.13's default;
  no `fullMode` flag in `gradle.properties` — Claude, verified) and
  `isShrinkResources=true` (no experimental optimised-shrinking flag).
  Debug, dependencies, schema, permissions and features unchanged. No ABI
  splits/AAB switch (universal APK is what GitHub/Zapstore ship; splits
  would save only ~0.2 MB — Claude Q9/Q10).
- No speculative keeps (Claude Q5, verified logic: `MainActivity` and
  `ScreenLockService` are manifest-declared so aapt keeps apply; weather
  uses platform `org.json` (`WeatherRepository.kt:8`); `MiniJson` is
  handwritten; `RoleManager` is framework code, API 29+ guarded
  (`SetupScreen.kt:117`); no `getIdentifier` anywhere). Confirm both class
  names survive in `mapping.txt`/APK after the build. DataStore protobuf
  keep verified locally: the shipped `datastore-preferences-core 1.2.0`
  AAR already carries `-keepclassmembers class * extends
  androidx.datastore.preferences.protobuf.GeneratedMessageLite` in its
  `proguard.txt` — confirm it lands in `outputs/mapping/release/configuration.txt`
  after building and add locally only if absent (Claude Q2).
- **`-dontobfuscate`, keep shrinking/optimisation on; attach `mapping.txt`
  to the GitHub release and keep a local copy outside `build/`; test one
  retrace before tagging (Claude Q6).** Zapstore picking is safe:
  `zapstore.yaml` has `match: '\.apk$'` (verified locally), so the extra
  asset is ignored there; Open Source Play Store's handling of a non-APK
  asset is unverified and to be checked in the listing after upload.
  Rationale: source is public GPL, obfuscation protects nothing, and
  there is no Play Console — crash reports arrive as pasted traces.
- **Gate: add `assembleRelease`; all device QA runs on the one signed
  release APK whose SHA-256 is recorded in the release record, and that
  exact file is uploaded (Claude Q1).** Emulator Tier 3 smoke runs on the
  signed release (as in v1.0.0), not a debug build; the owner phone pass
  supplements it and does not substitute for it — the v1.2.0 substitution
  (release record: "owner phone pass used instead") is explicitly not
  repeated. `lintVitalRelease` becomes meaningful once R8 runs.
- **Data-survival matrix before publish (Claude Q3 + DeepSeek Q6/Q7):**
  seed non-default values through the UI or a rootable emulator image
  (`run-as` does not work on a release build) — renamed/hidden/categorised
  apps, category order, all four shortcut kinds with custom icons, swipes,
  font and size, alignment, review records, notes — install over v1.2.0,
  verify every value, change one setting, force-stop, verify again.
  Separately, the corrupt-DataStore fixture (already pending debt,
  `docs/v2-persistence.md:255` "release-build injection") must produce
  the documented fallback: settings empty and re-default
  (`SettingsStore.kt:21`, `ReplaceFileCorruptionHandler { emptyPreferences() }`),
  `notes.json` byte-identical and kept, double-tap lock still working.
  Healthy-data survival is the R8 regression test; corruption behaviour
  is asserted as documented, not as "nothing lost" (see overruled below).
- **Tier 3 flow gaps added (Claude Q4 + DeepSeek Q7):** Review apps usage
  sampling (`UsageStatsReader.sampleLastUsed`), Setup set-as-default on
  both sides of API 29, uninstall confirmation, Poppins + licence screen,
  icon picker, reboot with Done as Home, `ScreenLockService` enabled and
  actually locking on API 28 and 36 after install-over and force-stop,
  logcat grepped for `FATAL` / `NoSuchField` / `NoSuchMethod` /
  `ClassNotFound`.
- **Measure, then claim only what was measured (Claude Q10 + DeepSeek
  Q5):** record v1.2.0 vs v1.2.1 APK bytes, installed size, and cold start
  (`am start -W`, several runs). "Verified" means the measured byte count
  in the dated release record; no "lighter"/size wording in README,
  release notes, Zapstore or OSPS metadata until that record exists.
- **No staged rollout exists (Claude Q7/Q8):** publishing "latest"
  propagates to Zapstore and OSPS automatically. The signed candidate
  therefore runs as the owner's daily launcher (reboots, weather refresh)
  before the release is published as latest — 3 days, owner-confirmed
  2026-12-30. A GitHub pre-release is
  not relied on as canary (Zapstore prerelease behaviour unverified,
  OSPS unknown). Hotfix path written into the release record now:
  v1.2.2 / versionCode 7, same key, minify/shrink off, same data-survival
  QA; confirm v7 installs over v6 before publishing v6. No downgrade
  exists and uninstall erases everything (`allowBackup=false`).
- **Fallback kept in reserve (Claude Q9):** if R8 QA fails, compressed
  dex via `packaging { dex { useLegacyPackaging = true } }` (dex entries
  verified STORED today) instead — not combined with R8 in this release;
  its cost is installed size and possibly slower install/first start.
- **Reproducibility (Claude Q11, modified):** one compact toolchain line
  in the ≤15-line release record (commit already recorded; add JDK/AGP/R8
  versions, APK hash already standard, mapping hash). Does not block.

**Overruled / modified, with evidence:**

- DeepSeek Q4 (private `mapping.txt` is GPL-compatible, keep it private):
  **overruled** by Claude Q6 — DeepSeek only rationalised the plan's
  premise. The source is public GPL, so a private mapping protects
  nothing and only hurts crash-report handling. Mapping is published
  with the release.
- DeepSeek Q6 clause "Home apps/shortcuts are not silently lost" under a
  forced parse failure: **overruled** — the documented contract empties
  settings on corruption (`docs/v2-persistence.md`, `SettingsStore.kt:21`),
  which by design includes Home apps/shortcuts. The test asserts the
  documented fallback plus `notes.json` intact; preventing *silent*
  loss comes from the healthy-seed survival matrix, not from changing
  the corruption contract in a build-only patch.
- DeepSeek Q3 (exhaustive verification-debt section inside the release
  record): **modified on form, kept on substance** — the cross-app
  release-record cap is 15 lines, so debt reconciliation lands in the
  record's Skipped/result lines plus this file, not a new exhaustive
  section per release.

**Implementation scope when owner gives go-ahead:** `app/build.gradle.kts`
release block (`isMinifyEnabled=true`, `isShrinkResources=true`),
`app/proguard-rules.pro` (`-dontobfuscate` + corrected comment), then
signed build + measurements above, Tier 3 on the signed APK, dated
release record, tag, publish. Estimated outcome (unmeasured until built):
a minified Compose APK typically lands well under half the current dex;
no size figure is claimed in advance.

## Decision — release v1.1.0 + Orion reopen + page refresh (2026-12-27)

Owner asked to ship the latest source first, then adjust the GitHub page
using the phone screenshots. Version bumped to v1.1.0 (versionCode 4); signed
release APK verified, QA run (release record), pushed/tagged. Orion submission
is reopened; the admin notice's stricter rules were noted — use real device
captures, keep the repo truthful, never fabricate history/users, and do not
claim untested coverage. Marketing/README/website use live-phone captures
(`home-v110`, `drawer-v110`, `settings-v110`, `review-v110`), refreshed social
preview and a 512×512 Stop Point icon at
`fastlane/metadata/android/en-US/images/icon.png` for Orion. Old v1.0.1
screenshots remain in `docs/marketing/` for history; design mockups under
`docs/design/` are not used as store screenshots. Phone screenshot session:
TECNO KJ6, generated demo not needed (owner approved real Home/drawer
captures); colour-correction shortcut target/mode and `screen_off_timeout`
restored. Orion submission issue **#5556** was opened 2026-12-27 and
closed the same day at owner request ("Do not create the Orion store
issues"); no store submission is open, and do not create any Orion issues
without a fresh, explicit owner ask.

## Logged for next update — unused-app review + remove charging bolt (2026-12-22)

Owner-decided for the next update. **Implemented in source 2026-12-26** (after
two web grills; see the 2026-12-26 decision and verification sections below;
the original plan text is kept for history).

1. **Unused-app review (drawer apps, by real last use).** Owner motivation:
   impulse downloads from momentary bursts (e.g. a language app to "learn
   Chinese", a maths-exercise app) that sit unopened for months or years and
   provoke "why do I even have this?" when rediscovered. Design direction
   from the 2026-12-22 discussion:
   - Rolling per-app last-used record sampled on Done refresh (foreground /
     package refresh; no background service or WorkManager), using the
     existing `PACKAGE_USAGE_STATS` access, opt-in. Never label an app unused
     on missing data. First-seen/install baseline on enable plus a grace
     period, so day one produces no purge list. This needs per-component
     state beyond today's hidden-apps `Set<String>` (schema bump; hidden
     state already exists — extend it, e.g. `hiddenAt`/`snoozeUntil`/
     last-used), with pruning on uninstall following existing patterns.
   - Review surfacing, not popups: a Settings › Apps review list ("Not
     opened in N days", neutral wording, worst first, count badge). Apps
     never opened since install (or opened once) surface earlier (~30 days)
     than used-then-stopped apps (~60 days). Equal calm actions at every
     stage — Keep (snoozes re-review), Hide for 30 days, Uninstall via the
     existing Android confirmation flow (`canUninstall` gate; system apps
     Hide only). Hide reuses existing placement removal (Home apps, Right
     shortcuts, gestures). If a hidden app is actually used meanwhile
     (notification/Settings/other launcher), that use cancels escalation.
   - Naming honesty: Done-hide is a drawer filter, **not** a Hail-style
     freeze (component stays enabled, notifications/alarms still run). Do
     not label it "freezer". A true freeze needs Shizuku +
     `pm disable-user`, parked 2026-12-22 pending proven demand; silent
     shell uninstall as shell is a non-goal. Bundling a Coffee-style
     keep-awake tile was likewise declined the same day (agent testing is
     covered by the verified adb `screen_off_timeout` recipe logged in
     `AGENTS.md`); the two web grills still run before implementation,
     as this is non-trivial and touches persistence.
2. **Remove the charging bolt glyph.** Owner (2026-12-22): with the charger
   plugged in, the bolt rendered next to the battery percentage
   (`ChargingBoltGlyph` inlined after `dateBattery` in `DateBatteryText`,
   `ui/HomeScreen.kt`) "looks ugly with the % sign". Next update removes the
   inline bolt so the date/battery line is identical charging or not; the
   percentage itself stays. Cleanup at implementation: remove
   `ChargingBoltGlyph` (`ui/LineIcons.kt`) and the `charging` string
   resource if then unused, and refresh affected screenshots (visual UI
   change per assurance policy).
3. **Notes section repair.** Owner reported 2026-12-22 that the Notes
   section is "broken in some parts"; which screens/flows fail is not yet
   recorded. Before fixing: reproduce on the test phone and record the
   exact flows (swipe entry, create/edit/delete, copy, read-only/corrupt
   notices), close only with dated screenshots on the reproducing
   configuration per the assurance policy, and add targeted tests where
   the notes store/codec (`notes.json`, atomic writes) is implicated.
   Fix lands with the next-update batch above.

**FigCraft design (first pass + post-grill revision, 2026-12-26):** M1–M8
board in `docs/design/unused-app-review.figcraft` + PNGs under
`docs/design/unused-app-review/` (notes in `docs/design/unused-app-review.md`).
The first Atlas-style pass was rebuilt in the implemented 05 · Orion style
after the grills; still not implemented and not a release claim.

## Decision — v1.0.1 release + live-phone marketing Home (2026-12-22)

Owner direction: push the recent v1.0.1 APK (single-line change: removed the
`Choose icon` helper text) and replace the emulator-derived marketing Home
shot with a live-phone capture. Released as GitHub latest `v1.0.1`,
versionCode `3` — see `docs/releases/v1.0.1.md`. Owner explicitly waived
rerunning the full emulator release matrix for this single-line change;
targeted API 28 floor check screenshots in
`docs/design/verification-release-v1.0.1/`. Marketing Home/cover now use a
live TECNO KJ6 capture (1080×2316, app-window crop, real live values,
Phone/Messages demo rows restored afterward); social preview HTML/CSS updated for the taller phone,
README and website copy updated to v1.0.1. Site deploys via
`.github/workflows/pages.yml` on the website/** push; repo social preview
image still needs upload in GitHub repo Settings if not already set.

## Decision — marketing front page & website shipped in repo (2026-12-22)

Owner direction: development is done for now; sell the product. Lead promise
is **calm / anti-clutter** ("Unlock. Do the thing. Done."), sharpened by the
owner mid-build: Home holds only the apps you truly need; the rest sit behind
type-to-open friction that breaks the badge → tap → scroll → close → tap loop;
drawer categories, category order and per-category app order are all user's;
hidden apps stay installed but invisible until fetched. Deliverables:
killer `README.md` front page (banner hero, demo-value screenshots, idea →
features → install → privacy, developer detail folded below), 1280×640 social
preview (`docs/marketing/social-preview-v101.png`, source `.html`), and a static
GitHub Pages site in `website/` deployed by `.github/workflows/pages.yml`
(pure-black Done tokens, self-hosted Poppins, no JS). Marketing Home shot:
generated demo values (10:24 AM, 62% no bolt, 24°, 1h 12m) painted over the
real v1.0.0 emulator capture so weather/screen-time don't read as dead —
originals untouched in `docs/design/verification-release-v1.0.0/`; the site
footer discloses demo values. **Superseded 2026-12-22 by v1.0.1:** Home
shot is now the live-phone capture with its real values, no demo overlay. Not yet pushed/deployed: owner must push, enable
Pages (GitHub Actions source), and upload the social preview in repo Settings.

## Decision — v1.0.0 stable release; beta kept and superseded; community links shipped (2026-12-22)

Owner direction after two web grills (Qwen domain, DeepSeek build; both
returned REJECT as written and APPROVE WITH CHANGES):

- Full stable release **v1.0.0**, `versionCode 2` under package
  `io.github.hammer1900.done` (new package makes 1 legal, but 2 keeps explicit
  lineage and avoids any versionCode-reuse argument). Future releases are
  fixes and polish when problems are found; owner accepted the documented
  remaining baseline debt. Known debt is listed in the release record, not
  hidden or claimed as "perfect".
- `v0.5.0-beta.1` (old package `io.github.hammer1900.still`) is **kept
  untouched** — tag, release and signed APK unchanged — as a historical
  pre-release superseded by v1.0.0. v1.0.0 publishes as the latest
  non-pre-release; the old beta cannot update in place, and its settings and
  Notes do not transfer. Notes copy/copy-all to clipboard is the manual
  migration path; same signing key.
- Community links in Privacy & credits before release:
  `Join the community on Discord` (`https://discord.gg/gUpTwwxfSu`),
  highlighted `Star the repo on GitHub`, and `Send feedback` (`mailto:`).
  `Say thanks` removed 2026-12-22 per owner (star-repo covers it); link rows
  stay excluded from settings search. Owner also asked for an honor-based
  Home star prompt: due 2 days after install/upgrade, `Later` snoozes 20 days,
  `Star on GitHub` stops reminders locally. The app cannot verify a GitHub
  star without accounts/network, so it is trust-based (no claim of
  verification). Schema v6 adds `star_prompt_done` and `star_prompt_next_at`
  with defaults/migration in `docs/v2-persistence.md`.
- Release process: bump + links + docs → rerun green gate on final commit →
  signed release build verified with `apksigner` → signed-artifact release
  smoke on emulator API 28/33/35/36 with fingerprints and 320dp/200%
  canaries (floor+35) + landscape/rotation on API 35 → physical phone pass →
  manifest/permission diff → finish dated release record
  `docs/releases/v1.0.0.md` before tagging → tag → draft GitHub release →
  attach APK → verify attached asset → publish. Results and remaining debt
  live in the release record.

## Decision — product name is Done; shipping begins under active development (2026-12-21)

Owner direction after a naming review: the app's product name changes from
**Still** to **Done** (referred to as **Done Launcher** in listings/README).
The name must be immediately understandable with no lookup: unlock, do the
thing you came for, done — the launcher gets out of the way instead of
becoming a place to linger. Rejected directions were aesthetic/jargon names
that need a Google search first (e.g. Austere, Quoin, Offset, Proof, Staid)
and names already used by current launchers (Still, Slate, Plain, Clear, Just,
Next, Glyph, Margin, etc.).

- **Scope of the rename now:** superseded by the 2026-12-22 package/repo
  rename decision below for `applicationId`/namespace and repository slug.
  The GitHub repository was renamed `still` → `done-launcher` and the
  package/namespace `io.github.hammer1900.still` → `io.github.hammer1900.done`
  on 2026-12-22 (owner direction; GitHub redirects the old slug). Repo URLs
  in code/docs/tests updated to `github.com/hammer1900/done-launcher`.
  User-facing source strings (`app_name`, hints/messages, mail subjects,
  licence and version lines) and the copy decks were renamed Still → Done on
  2026-12-21; internal resource keys (`still_licence`, `still_version`) and
  code identifiers keep the old name. App icon/logo redesign was pending at
  that date; see the 2026-12-22 Stop Point lock below.
- **Shipping stance:** shipping starts now from current source while the app
  is clearly presented as **under active development**, with frequent updates
  until the owner is satisfied. The listing/README/description must say so
  plainly. The feature set is considered near-complete; remaining work is
  bug fixes, flaws and polish — no feature bloat will be added. Known release
  verification debt in this file still applies before a tag/store record.

## Decision — package, repo and local folder renamed to Done (2026-12-22)

Owner direction: finish the Still → Done rename beyond user-facing copy.

- **Changed:** GitHub repo `hammer1900/still` → `hammer1900/done-launcher`
  (done earlier; old slug redirects); `applicationId` and Kotlin
  `namespace` `io.github.hammer1900.still` → `io.github.hammer1900.done`;
  source/test package directories moved to
  `io/github/hammer1900/done/`; `accessibility_service_config.xml`
  `packageNames` updated; repo URLs in code/docs/tests updated; local folder
  `~/apps/still` → `~/apps/done-launcher`.
- **Kept:** internal resource keys/code identifiers (`StillApp`,
  `STILL_REPO_URL`, `still_licence`, etc.), signing properties path
  `~/.android/still-signing.properties` (signing key unchanged), historical
  release record `docs/releases/v0.5.0-beta.1.md` (artifact remains
  `io.github.hammer1900.still`).
- **Breaking, accepted by owner:** existing `v0.5.0-beta.1` installs use
  `io.github.hammer1900.still`; builds under `io.github.hammer1900.done` are a
  separate Android app identity — they do not update the old beta in place
  and old app data is not carried over. Same signing key.

## Decision — logo locked as Stop Point; adaptive icon built (2026-12-22)

Four designer-AI rounds (2026-12-22) converged on **Stop Point**: a short
horizontal line ending in a detached square sitting low on the line's
baseline, like a typographic full-stop — sentence → period → done, "there is
nothing else to do here". A centred square reads as a slider/UI control; a
checkmark reads as task completion; both were rejected. The same square on
the baseline after the wordmark (`done▪`) is the wordmark lockup; the symbol
alone carries the icon.

- **Geometry (stroke-weight units):** line 6.0, gap 1.0, square 1.5,
  square bottom-aligned with the line (protrudes 0.5 above it). In the
  108-unit adaptive viewport the mark spans x 24–84 (inside the 21–87 safe
  zone), bounding box centred at 54,54.
- **Built:** `drawable/ic_launcher_foreground.xml` (white mark),
  `drawable/ic_launcher_monochrome.xml` (themed-icon layer),
  `drawable/ic_launcher.xml` (legacy black composite, same geometry),
  `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml` (black
  background via `@color/ic_launcher_background`); manifest icon/roundIcon
  now point at the mipmaps. No legacy PNG densities needed (minSdk 28 ≥ 26).
- **Not from the AI sheets:** their printed proportions were inconsistent
  across panels and the wordmark letterforms were a generic sans, not
  Poppins — only the concept and panel-04 ratios above were locked. The
  drawn wordmark is not used anywhere; "Done" text stays real Poppins text.
- **Rejected from the final sheet:** long-line primary mark with oversized
  square, boxed inverse wordmark, underscore lockup, bracket/hollow
  terminals (read as input ports), and the phone mock showing a status bar.
- **Verification:** green gate passed 2026-12-22 (tests, lint,
  `assembleDebug`); APK resources confirm the adaptive mipmaps resolve.
  True-size (48dp) circle/squircle/square mask renders from the same
  coordinates keep the square clear and unclipped. Emulator/device launcher
  check still pending; not yet a release claim.

## Decision — status bar on all screens + Phosphor shortcut icons (2026-12-21)

Owner direction: the status bar is hidden on every Still screen, and it
reappears in other apps (each app/window controls its own status bar, so
leaving Still to another app shows that app's bar; returning to Still
re-hides it on resume when the setting is on). Implemented: `hideStatusBar`
is now just the persisted `statusBarHidden` toggle (default Hidden) with no
per-screen exclusions — Setup, first-run wallpaper and Notes are no longer
exceptions. Transient swipe-down reveal and the untouched navigation bar are
unchanged; no schema change. Copy updated in `strings-v2.md`/`strings.xml`
(explanation `Applies on every Still screen. Other apps keep their own status
bar.`, switch description `Show status bar in Still`) and `GLOSSARY.md`.

Also implemented the same day: Right-shortcut glyphs now use Phosphor Icons
Light weight (`camera`, `gear-six`, `phone`, `squares-four`, MIT) as Android
vector drawables tinted `Ink`, replacing the hand-drawn Canvas shortcut
glyphs in `LineIcons.kt`. Weather/search/back/pencil/bolt Canvas glyphs are
unchanged. Licence text ships at `assets/licenses/Phosphor-MIT.txt` and in
`THIRD_PARTY_NOTICES.md`; no new dependency (`material-icons-extended` still
excluded). Remaining checks per policy: API 35+36 inset pass and a physical
phone gesture-nav pass (notably Setup/Notes with the bar hidden), plus the
320dp/200% canary on Setup/Notes — baseline debt until recorded.

## Decision — v0.4 + Settings UX revision (2026-12-21)

We will build v0.4 as swipe gestures + local Notes, plus the requested UX
revision: the Menu button opens one unified **Settings** screen with a
global settings search, the two-row Settings hub is removed, Right shortcuts
management stays a pushed sub-screen under a single **Right shortcuts** row,
the status bar is also hidden on the app drawer, and hiding an app that is
used by a swipe warns first and turns those swipes Off. Deliberately left
out: inline shortcut editing, a dynamic search index over app labels/Notes,
an entry point to Notes outside the swipe settings (instead a conditional
Gestures helper tells the user how to reach Notes), any Notes export/backup/
sync or recovery flow, new permissions/storage access/package-visibility
queries, localization, and the deferred `Source code` action. Overruled
grill objections (verified against source/docs): retire Setup — rejected
(`SetupScreen.kt` first-run onboarding remains; `initialize()` routes to
`SETUP` while `setupSeen=false`, later setup never reopens; long-press Home
already opens settings, see `HomeScreen.kt`); "long-press documented as
Setup" — false, `GLOSSARY.md` says later settings via long-press empty Home
or hub (`Launcher settings`); unique-match-only camera default — rejected
because existing default Camera shortcut resolution uses the system
resolver (`PackageResolver.resolveDefaultShortcuts`), so gestures reuse that
resolver and only require the resolved component to be a current non-hidden
launcher app; indexing sub-screen/picker/dynamic app content — rejected in
favor of the closed static registry below; status-bar values `Hidden on
Home and drawer` — simplified to `Hidden` / `Shown` because the row title is
already `Status bar` and the explanation names the scope.

### 1. Settings: single root, global search, Right shortcuts sub-screen

- The Menu button (three-dot) opens ONE `Settings` root directly. The
  `Settings hub` screen, its `Shortcut settings`/`Launcher settings` rows,
  and the `HUB` route are removed. Long-press on empty Home also opens this
  unified Settings root (same as today's long-press -> Launcher settings).
- All existing Launcher settings groups stay in order: `Layout`,
  `Appearance`, `Gestures`, `Apps`, `Permissions & setup`, `Privacy &
  credits`. Terms/paths rename from `Launcher settings > ...` to
  `Settings > ...` everywhere (copy deck, strings.xml, GLOSSARY, toast:
  `%1$s is hidden. Restore it in Settings > Apps > Hidden apps.`).
- **Design decision:** Right shortcuts management stays a pushed sub-screen,
  not inline. One term everywhere: **Right shortcuts** (row, pushed screen
  title, GLOSSARY, copy deck); retire the `Shortcut settings` label; keep
  `shortcut`/`shortcuts` as search keywords. The row sits in `Layout`
  immediately after `Home alignment`; summary value `%1$d selected` (1-3)
  or `None selected`. Rationale: dynamic reorder/add/remove editor with
  picker/empty/limit states; inlining creates nested scroll/reorder conflicts
  and mixes editable content into the settings index; standard Android
  master-list + detail-screen pattern.
- **Search control:** a search field at the top of the Settings root
  (`Search settings` placeholder/content description; clear control
  `Clear search`; no results `No settings found`). Matching is normalized
  case/diacritic-insensitive substring over a **closed registry**: root
  interactive setting rows, their group names, current row display values
  (including custom display labels only where a row already shows one), and
  an approved static per-row keyword table in `docs/strings-v2.md`. Rows:
  Right shortcuts, Home alignment, Font family, Font size, Wallpaper,
  Status bar, Swipe left, Swipe right, Double-tap lock, Home apps, Hidden
  apps, Default launcher, Usage access, Weather location, Read font
  licence. Excluded from the index: app labels (visible or hidden), picker
  option lists, sub-screen contents, Notes, privacy prose/links, version
  line, deferred `Source code` row. No hidden app names can leak via search.
- **Search behavior:** typing filters rows to matches (groups with no
  matches hidden); selecting a result invokes that row's normal action/
  destination only (never changes a value directly, never adds shortcuts);
  returning from a pushed screen preserves the query and results; IME Back
  hides the keyboard; Back on an active search clears the query/stays on
  Settings root; Back on unfiltered Settings root returns Home; query/focus
  survive configuration change/process death via saved state. Navigation
  chain: pushed sub-screen -> Settings root -> Home.

### 2. Setup (unchanged, corrected docs)

- `Setup` remains the first-run-only onboarding screen (`SetupScreen.kt`):
  auto-opens once while `setupSeen=false`; never auto-opens after `Done`;
  optional grants never trap; wallpaper is its last skippable step. It is
  not a reachable hub screen later and is not retired.
- Setup keeps the status bar visible. The v1 copy line "long-press opens
  Setup" is stale; long-press empty Home opens Settings root. All permission
  grant rows remain under `Permissions & setup`.

### 3. Status bar hidden on Home and app drawer

- Rule: when the Status bar setting is hidden (default), it is hidden on
  **Home and the app drawer**; when shown, it is shown on both. Other Still
  screens (`Setup`, `Settings` and sub-screens, `Notes`, pickers, sheets,
  dialogs) keep the status bar visible. System transient reveal allowed;
  navigation/gesture bar untouched.
- Replacement copy (decided): row label `Status bar`; values `Hidden` /
  `Shown`; explanation `Applies to Home and the app drawer. Other Still
  screens keep the status bar visible.`; switch content description `Show
  status bar on Home and drawer`.
- Implementation/insets: status-bar visibility condition covers HOME and
  DRAWER; Drawer content uses safe-drawing/display-cutout + navigation-bar
  + IME insets (not statusBars insets alone) so search/content clears
  cutouts and the keyboard. Persist key stays `status_bar_hidden`; meaning
  broadens to Home+Drawer, asserted in migration fixture.
- Required verification: API 35+36 inset pass, physical-phone gesture-nav
  pass, cutout device, keyboard-open states (1.0 and 2.0 font), plus the
  320dp/200% portrait and 800dp landscape canary on Drawer and Settings.

### 4. Swipe gestures

- Launcher settings > Gestures rows `Swipe left` / `Swipe right`; picker
  `Off`, `Notes`, section `Apps` of non-hidden installed launcher apps;
  zero apps `No apps`; helper `Swipes work on empty Home only.` Defaults:
  left = `Notes`; right = Camera if the existing package-visibility-safe
  default-camera resolution returns a component present among current
  non-hidden launcher apps, else `Off` (no new permission/query).
- Defaults resolve **exactly once** at schema v3 migration / first settings
  creation and are stored explicitly. Explicit `Off` is sticky and never
  re-defaults. Corruption-wipe re-applies creation defaults.
- Off/unavailable behavior (supersedes prior `Not available` copy/state):
  picker lists only non-hidden installed apps; uninstalled/disabled/unresolvable
  target disappears and any swipe assigned to it silently resets to `Off`
  (persisted). No `Not available` row/picker/copy remains. Restoring a
  hidden app never reassigns a swipe.
- Hiding an app that is used by one or both swipes (and/or Home apps / Right
  shortcuts) shows a confirmation **before** hiding; confirmed hide
  atomically removes placements and resets affected swipes to `Off` and
  persists the resulting keys; cancel changes nothing. If the app is in no
  placement, existing immediate hide + toast remains.
- Hide confirmation copy (decided): title `Hide %1$s?` (display label);
  body first sentence `Hiding %1$s removes it from %2$s.` where `%2$s` is
  the affected placements joined naturally from `Swipe left`, `Swipe
  right`, `Home apps`, `Right shortcuts`; if any swipe is affected append
  `Affected swipes will be set to Off.`; actions `Hide app` / `Cancel`;
  after confirm show the revised toast from section 1. Uninstall cleanup
  stays silent (documented asymmetry). No `Not available` copy in the deck.
- Notes reachability guard: in `Gestures`, whenever neither swipe targets
  `Notes`, show helper `Set a swipe to Notes to open your notes.` (Notes
  not otherwise reachable, by design).
- Precedence/no-fire/axis-lock rules remain as documented (system edge
  gestures > swipe-up drawer > horizontal swipes > double-tap lock >
  long-press Settings; diagonals by initial direction; never while
  IME/overlays/pickers/sheets/Notes/Settings/Drawer open or on app labels/
  shortcuts).

### 5. Notes

- Opened only via a swipe target; English-only, monochrome Still style;
  status bar visible; strings/actions/interactions per approved Notes copy
  deck with the following resolved details:
  - Ordering: stored array order is creation order newest-first. Display
    = not-done in array order, then done in array order (done sorted last,
    newest first within each group). New notes prepend; editing preserves
    index; toggling done preserves index. `Select all notes` includes done.
  - Tap/double-tap: single tap opens `Note` sheet only after the double-tap
    timeout; double-tap toggles done and never opens the sheet; in selection
    mode tap toggles selection only; long-press enters selection.
  - Discard: `Cancel`/Back in `Edit note` discards edits immediately; the
    bottom-bar draft is discarded when Notes closes; no discard-confirmation
    copy in v0.4.
  - Caps: blank/whitespace-only notes cannot be added/saved (Add/Save
    disabled). Max 500 notes including done; tapping Add at 500 shows
    `You can have up to 500 notes.`. Max 2,000 Unicode code points per note
    (newlines count); over-limit blocks Add/Save with `A note can be up to
    2,000 characters long.`; no live counter; never silently truncate.
  - Copy: `Copy all text` (and multi-select copy) joins notes in displayed
    order with one blank line, no done markers; success `Copied to
    clipboard.`; failure `Couldn't copy. Try again.`.
  - Delete-selected body uses quantity plurals: `1 note will be permanently
    deleted.` / `%1$d notes will be permanently deleted.`.
  - A corrupt load leaves a permanent load-error state (`Notes couldn't be
    loaded` / `Your note file was kept and nothing was deleted.` / `Try
    again`) with edits disabled; recovery is only clearing app storage
    (which also resets settings); accepted and documented.
- **File-store contract fixed** (see `docs/v2-persistence.md`): app-private
  `filesDir/notes.json` (UTF-8 JSON envelope `{"version":1,"notes":[...]}`,
  each note `{id,text,done}`), temp file `notes.json.tmp` in the same
  directory, single serialized writer, write temp -> fsync -> atomic rename,
  never replace/delete original on failure. Absent file = empty notes;
  zero-byte existing file, malformed JSON, unsupported version, invalid
  entries, duplicate/blank ids, or over-cap data = corrupt, preserved
  untouched, load-error state (never truncated/clamped). Save failure keeps
  the draft and original file. Read-only file/dir fails safely with save
  error. No DataStore fallback, no Room/network/backup/export/sync, no
  storage permission.

### 6. Persistence — schema v3 (planned)

- `schema_version` becomes **3**. Additive keys `swipe_left` and
  `swipe_right`: string values `off`, `notes`, or a launcher component
  string; unknown/malformed decode to `off`; absent after schema 3 decode to
  `off`. Migration from v2 writes schema 3 and explicit resolved defaults
  once; keeps all existing keys/data. Fresh install writes schema 3 +
  defaults. Legacy v1 migration behavior retained. Unknown newer schema
  tolerated (read known keys).
- `status_bar_hidden` key unchanged; semantic broadening to Home+Drawer
  recorded; update-with-data fixture asserts true stays hidden on both and
  false stays shown on both.
- Full forced fixture matrix before release: seeded old/new/corrupt/empty,
  update-with-data (v2->v3 and v1->v3), read-only/corrupt notices, schema
  corruption wipe re-defaulting, explicit Off stickiness, default Camera
  resolution with/without camera and hidden camera, hide/uninstall/restore
  cleanup (one swipe, both swipes, plus Home apps/Right shortcuts), unknown
  newer schema.

### 7. Overruled grill findings (verified locally)

- **Retire Setup** (domain grill #2): overruled. `SetupScreen.kt` exists and
  owns first-run default launcher/lock/usage/location/Home apps/wallpaper;
  `LauncherController.initialize()` selects `SETUP` while `!setupSeen`;
  `finishSetup` sets seen and never reopens it. Keeping Setup does not
  contradict long-press opening Settings; long-press already opens
  Launcher settings in `HomeScreen.kt`.
- **Long-press documented as Setup** (build grill blocker/#14): overruled;
  `GLOSSARY.md` already says later settings via long-press empty Home or hub
  (`Launcher settings`). Only the stale v1 line in `docs/strings.md` says
  long-press opens Setup and is superseded by the v2 table.
- **Unique-match camera default only** (build grill #8): modified, not
  adopted as "multiple -> Off": existing default shortcut resolution uses
  `PackageResolver.resolveDefaultShortcuts` (`resolveActivity` on the camera
  intent). Gestures reuse that resolver and require the resolved component
  to be a current non-hidden launcher app; otherwise Off. No package query
  permission added.
- **Index sub-screen rows/actions and current shortcut labels** (build grill
  #1/#2): narrowed to the closed static root registry per domain #11/#12;
  visible app/shortcut labels are not indexed (row values only where
  displayed), hidden labels never indexed, and search results invoke normal
  row navigation/actions.
- **Status bar values `Hidden on Home and drawer`** (build grill #5):
  simplified to `Hidden` / `Shown` with the explanation naming Home + app
  drawer; content description remains `Show status bar on Home and drawer`.
- **Hide confirmation exact copy** (domain #7 / build #10): replaced by the
  placement-list body above so it also names Home apps/Right shortcuts
  removals (domain #8), keeping title `Hide %1$s?` and action `Hide app` /
  `Cancel`.
- **Search copy `No results`** (domain #12): changed to `No settings found`
  to match the explicit settings-deck style; placeholder/icon description
  `Search settings`; clear `Clear search`.

### 8. Docs/tests to update with implementation

- `GLOSSARY.md`: Settings root/search, Right shortcuts term, status bar rule
  (Home + Drawer), swipe target-loss/hide-warning rule, Notes contract,
  Setup clarification, hub removal.
- `docs/strings-v2.md` + `res/values/strings.xml`: all revised/new copy
  (Settings title/search/no-results/clear, Right shortcuts title/row,
  status bar values/explanation/desc, path rename incl. hide toast, hide
  confirmation, swipe picker rows, Notes helper/copy/failure/plurals,
  deferred Source code excluded from search), keyword table.
- `docs/v2-persistence.md`: schema v3 keys/migration and Notes file contract
  (updated alongside this record; implementation still pending).
- `README.md`, `AGENTS.md`: status/current test counts after code; v0.4
  landed only when implemented.
- JVM tests: codec/migration v3, default resolution, explicit Off, hide/
  uninstall/restore cleanup, Notes store atomic/corrupt/caps/concurrency,
  search registry matching and no-mutation, hide-warning trigger.
- Device/release checks per policy: API 35+36 inset pass + physical phone
  gesture-nav pass (status bar/Drawer); emulator keyboard 1.0/2.0 + phone
  OEM keyboard when available (Notes editor, Settings search, Drawer);
  storage fixture matrix; layout canary 320dp/200% portrait + 800dp
  landscape on Home/Settings/search/Drawer/Notes; refresh store screenshots
  if visible. Until a physical phone pass exists, hardware legibility/OEM
  cutouts/gesture-nav/keyboard/touch feel remain dated baseline debt here;
  no listing claims device coverage or accessibility.

## Logged requests (2026-12-21) — outcomes recorded below

User-requested changes captured verbatim in intent. Same-day outcomes:
items 1, 2, 5 and 6 implemented (decisions below); item 3's Atlas
direction implemented then superseded by 05 · Orion (decision below);
item 4 (app-wide smoothness/transitions) remains open beyond the
Settings switch spring.

1. **Home clock/date taps**: tapping the clock on Home should open the
   system's built-in clock app; tapping the date should open the calendar.
   (Scope/intents/fallbacks/copy to be decided later.)
   **Implemented 2026-12-21** — see "Decision — Home clock/date/weather
   taps" below.
2. **Drawer exact-name auto-launch** — in the app drawer, typing the complete
   name of an app should launch it directly instead of only displaying the
   row and waiting for a tap/Enter. Must be user-controllable: provide a
   setting/toggle that turns the entire auto-launch behaviour off (default,
   placement, label/copy, timing/ambiguity still pending). (Supersedes the
   current exact-match-on-IME-Search-only behavior.)
   **Implemented 2026-12-21, refined by the owner**: partial text
   narrowing to one app auto-launches (full name not required);
   Settings › Apps toggle, default on — see "Decision — drawer
   auto-launch single match" below.
3. **Settings visual redesign**: the current Settings screen is still
   considered ugly and needs a design pass. Direction now decided —
   see "Settings visual direction: Atlas" below; implementation is
   still not done. (Atlas was then implemented and, same day,
   superseded by 05 · Orion — see decisions below.)
4. **Smoothness / navigation transitions**: screens are jumpy with no
   smoothness; audit and improve screen transitions/animation smoothness
   across the app.
5. **Home temperature/weather tap**: tapping the temperature/weather block on
   Home should open the weather app (exact target/fallback behavior to be
   decided later). **Implemented 2026-12-21** — see decision below.
6. **Double-tap lock hit area**: double-tapping the clock/time, date, or
   weather currently triggers double-tap lock; the user does NOT want that.
   Double-tap lock must only fire on empty Home background, not on
   time/date/weather (nor other non-empty Home regions/tappable elements).
   **Implemented 2026-12-21 for these blocks** (their taps now leave
   Home; double-tap lock on empty background unchanged) — see decision
   below.

### Decision — Home clock/date/weather taps (2026-12-21)

Implements logged requests 1, 5 and 6 for the three top blocks:

- Clock tap opens the system clock via `AlarmClock.ACTION_SHOW_ALARMS`,
  falling back to a launcher app whose package/label matches
  `deskclock`, then `clock`. Date tap opens the calendar via
  `ACTION_VIEW content://com.android.calendar/time/<now>`, falling back
  to a launcher app matching `calendar`. Weather tap (only when a
  reading is showing) opens a launcher app matching `weather`; with no
  reading it keeps the existing behaviour of opening Still Settings,
  where location permission is granted. Unresolved taps are silent
  no-ops, matching other launch failures. `<queries>` entries added
  for `SHOW_ALARMS` and calendar `VIEW`.
- The three blocks are now real click targets, so a tap there goes to
  the target app and no longer falls through to the whole-screen
  double-tap lock (request 6 for these blocks). Double-tap lock on
  empty Home background and long-press Settings are unchanged.

### Decision — drawer auto-launch single match (2026-12-21)

Implements logged request 2 with the owner's refinement: the full name
is not required. While searching (category chips are ignored while
searching, as before), when the query narrows the visible apps to
exactly one match it auto-launches after a 350 ms pause; continued
typing cancels/reschedules the pause, and multiple matches never
launch. Examples: `you` matching both YouTube and another app waits;
`youtu` matching only YouTube launches YouTube. The existing
unique-exact-match on IME Search/Enter and tap-to-launch stay.

- User-controllable as logged: Settings › Apps › `Auto-launch single
  match` switch (default **on**, persisted `drawer_auto_launch`,
  absent key = on; schema stays v3, still unreleased). Off restores
  tap/Search-only behaviour.
- Query is cleared before launching, and an open drawer dialog
  (action/rename/category/hide) suppresses the launch.
- Pure matcher `findUniqueSearchMatch` (normalized contains over
  display + original label, blank query never matches) covered by JVM
  tests in `V3DataTest`.

### Decision — polish pass, charging indicator, credits link (2026-12-21)

Built from the side-by-side triage after the two grills:

- **Shared app-row tokens** in `StillTokens.kt` + shared `AppListRow.kt`:
  22sp label / 28sp line height, 12dp vertical padding, minimum 56dp row
  height, contiguous rows (no `spacedBy`) on Home and drawer; rows grow with
  font scale and keep a 48dp minimum target; full label in `contentDescription`.
  Home alignment insets (Left 20/30, Center 24, Right mirrored) are kept
  deliberately (right-rail optical clearance), not flattened to one inset.
- **Home top block:** clock 56sp/58sp line height, top padding reduced 30→22dp;
  Left/Right use measured layout (`TopPairLayout`) placing clock left and
  weather vertically centred at the right edge (clock+weather measured; stacks
  weather below clock right-aligned when they do not fit, e.g. 320dp/200%);
  date+battery and screen time use one 18sp/24sp secondary token and share a
  baseline in one footer row (date wraps to 2 lines if needed); fixed 56dp/22dp
  boxes removed. Center alignment keeps its stacked clock/date/weather/screen
  order centred with the same secondary token (no shared-baseline claim).
- **Charging indicator:** existing sticky `ACTION_BATTERY_CHANGED` read in
  `refreshBattery()` (already called every tick and on resume, no new receiver)
  now also reads `EXTRA_STATUS`/`EXTRA_PLUGGED`; pure `batteryPercent` clamps
  0..100 and handles invalid level/scale; `isBatteryCharging` is true only for
  CHARGING or FULL with a valid percent (unknown/not-charging/full-without-
  percent hidden). Shows our own thin line `ChargingBoltGlyph` via inline
  content after `%` with alternative text `Charging`; no trailing space when
  not charging. Tests cover percent/charging/invalid states.
- **Drawer header:** search field min 48dp with 1dp hairline rule below,
  tightened spacers, chips min 48dp with selected state (`Ink` + Medium weight
  + underline, not color-only; Hairline never used as state cue), single
  horizontal scroll row; auto-focus/keyboard/Back/search copy unchanged.
- **Long-press action sheet:** kept our text-first centered dialog (no bottom
  sheet, no icons, no new actions/copy). Title 22sp, hairline separations,
  actions 18sp with min 56dp rows, muted 16sp Cancel after a hairline, Material
  press indication, scrollable under constrained height, 24dp outer inset.
  Shared restyle of Rename/Choice/Confirm dialogs deferred; no behavior copied.
- **Privacy & credits:** added external-links notice and
  `Star the repo on GitHub` (`https://github.com/hammer1900/done-launcher`, implicit
  ACTION_VIEW only, no package preflight queries, failure toast `No app found
  to open this link.`). Replaces deferred `Source code`; context-search
  exclusion unchanged (not in registry). Discord invite, feedback `mailto:`,
  and thank-you rows are **not shipped** until owner supplies exact
  destinations/address (no placeholders). No new permissions/dependencies;
  system font scale continues to multiply under `LocalDensity`.

Deliberately left out: Pro bottom sheet/icons/extra actions, home menu clutter,
drawer category-view modes/auto-keyboard toggle, calendar line, paywall/
wellbeing/share, Atlas Settings implementation (still locked separately), and
the logged items 1–6. Grill objections overruled/decided: no new battery
receiver (existing tick + resume sticky read suffices); Center mode documents
stacked lines instead of claiming shared baseline; Home insets kept;
FULL-with-valid-percent shows bolt; shared dialog restyle deferred; no
placeholder link strings.

Phone pass (debug APK, TECNO KJ6 Android 13, 1080×2460 480dpi, 2026-12-21,
second pass): Atlas Settings renders numbered 01–06 rail, ruled search,
borderless rows, hidden status bar (top content starts at app inset); drawer
selected chip shows animated white filled pill; long-press sheet shows app name
with pencil button at top right (`Rename`), opens Rename dialog, actions Hide
app / Change category / Uninstall / Cancel; drawer opens from empty-Home
swipe-up, settings/back transitions work. Device settings, launcher role,
accessibility shortcut/Daltonizer, rotation, font scale and battery restored.
Canary/API 26/35 emulator release matrix remains pending baseline debt.

Phone pass (debug APK, TECNO KJ6 Android 13, 1080×2460 480dpi, 2026-12-21):
Home default shows 56dp app row pitch, clock 56sp, weather centred to clock,
date+battery and screen time on one baseline; simulated charging
(`dumpsys battery set ac 1` / `status 2`) showed the line bolt and TalkBack text
`Mon. 21 Dec. 57% Charging`, reset after; drawer search rule, underlined
selected chip, 56dp rows; long-press dialog shows new spacing/hairlines; Privacy
& credits shows external-links notice and `Star the repo on GitHub`. Canary on
device: 320dp logical width (`wm size 960x2187`) + system font scale 2.0 on
Home/Drawer/action dialog — clock/weather fit, date wraps to two lines with
screen-time on first baseline, app labels ellipsize with full
contentDescription, action dialog fits/wraps; landscape (w784dp/h336dp
window, 1.0 scale) Home adds scrollable app rows and compact 12dp bottom
padding so top block and right rail no longer overlap. Device settings restored.
Exact API 26/35 emulator canary and full release matrix remain pending baseline
debt.

### Decision — Atlas Settings, motion pass, drawer pill, pencil rename (2026-12-21)

Owner feedback after the polish pass: implement Atlas Settings, hide the status
bar on settings screens, replace underlined drawer chip with white filled
selected pill, move Rename into a pencil button on the long-press sheet title
row, and give the whole app one smooth motion language.

Implemented:
- **Atlas Settings root**: numbered 01–06 rail with connecting hairline,
  first visible group filled white circle, airy borderless rows with plain
  right values/action text and no chevrons/dividers, large ruled search with
  own magnifier glyph and functional back arrow. All existing rows, search
  registry, back/search preservation, dialogs and permissions unchanged.
  Status bar hidden on settings root and pushed settings screens (Setup,
  first-run wallpaper and Notes still visible); copy/deck/glossary updated.
- **Drawer chips**: selected chip is a white filled pill with black text
  (animated color transition), unselected muted text, 48dp touch target.
- **App action sheet**: title row gets a pencil icon button at far right
  (`Rename` content description) that opens Rename dialog; Rename removed from
  action list; smooth fade+scale entrance/exit with delayed close before parent
  updates; rows remain text-first/no icons; copy/glossary updated.
- **Motion system**: `StillMotion` tokens (Fast 140 / Standard 240 / Exit 160
  / Drawer 320 ms, emphasized cubic easing, system animation scale respected).
  `AnimatedContent` screen routing with depth-aware shared-axis/vertical
  transitions; Home swipe-up now uses touch-slop axis detection, 56dp drawer
  threshold, live pull progress translation/fade and drawer slide-up/fade;
  drawer keyboard waits 190ms for the transition; global `quietClickable`
  press ripple restored; status switch and chips animate. Still no new
  dependencies.
- **Credits links**: `Send feedback` and `Say thanks` mail rows added (mailto
  address comes from sibling app config `ali84908@gmail.com`, never shown in
  UI; subjects `Still feedback` / `Still thanks`; failure toast `No email app
  found.`); `Star the repo on GitHub` already present. Discord invite URL
  supplied 2026-12-22 (<https://discord.gg/gUpTwwxfSu>, README) and the in-app
  `Join the community on Discord` row implemented 2026-12-22 before the 1.0.0
  release.

Phone pass and gate results recorded after the build completes; exact API 26/35
emulator release matrix and logged items 1–6 remain pending.

These are logged only; nothing above is implemented or decided, except
item 3's visual direction, decided as follows.

### Side-by-side phone comparison triage (2026-12-21)

Compared on the phone against the Pro launcher (same 1080×2460 screen).
Narrowed decisions:

- **Take (proportions/rhythm only):** consistent app-row pitch between Home
  and drawer (currently 168px Home vs 198px drawer; Pro ~158/164px) with a
  slightly larger app label; align the top block (weather vertically centred
  with clock, date/battery/screen-time on one baseline, common right inset);
  add a charging indicator instead of a static `%`. Keep our line icons and
  monochrome identity (no Pro filled weather disc).
- **Polish our own way:** long-press app action menu stays our text-first
  action dialog/list, not Pro's rounded icon bottom sheet, but must be
  visually polished (hierarchy, spacing/touch rhythm, press states, motion).
- **Keep straight, no Pro clutter:** three-dot Menu stays a direct route to
  Settings; do not add Pro's home circle menu, drawer settings submenu
  (category view modes, auto-keyboard toggle), paywall/trial, share/show-off,
  step count, or extra long-press actions for now. No calendar-event line.
  **Our own credits/community links stay in Privacy & credits:** Discord
  link (<https://discord.gg/gUpTwwxfSu>, supplied 2026-12-22), feedback
  `mailto:`, star-the-repo link, and a thank-you link (remaining destinations
  to be supplied; repo is `github.com/hammer1900/done-launcher`).
- **Atlas** Settings remains the locked visual direction and still needs
  implementation before any Pro-like borderless group treatment is evaluated.

## Decision — Settings visual direction: Atlas (2026-12-21)

Four exploratory Settings-root directions were built in FigCraft at 360dp
with the real copy/states (see `docs/design/settings-variants.md`):
01 Ledger, 02 Console, 03 Shelf, 04 Atlas. The owner narrowed it to
Shelf vs Atlas and **locked in Atlas (04)**:

- **Atlas**: a numbered vertical rail (`01`–`06` with a connecting line)
  beside the existing groups — Layout, Appearance, Gestures, Apps,
  Permissions & setup, Privacy & credits — with airy borderless rows,
  a large ruled `Search settings` field, plain value text at the right
  edge, and plain text actions. It keeps Still's text-first, monochrome,
  borderless character instead of adding cards.
- **Shelf (03) not chosen**: grouped rounded cards with inset dividers
  and white pill actions read well, but they are further from Still's
  identity and add more chrome per row at large font scales.

**Owner corrections applied to the Atlas mockup (2026-12-21)**: remove the
trailing arrows/chevrons. All five `→`-suffixed actions/links were deleted
(`Open accessibility settings`, `Choose apps`, `Open usage access`,
`Weather data by Open-Meteo (CC-BY 4.0)`, `Read font licence`), and on
clarification all eight `>` chevrons on navigation/value rows were deleted
too (`Right shortcuts`, `Home alignment`, `Font family`, `Font size`,
`Wallpaper`, `Swipe left`, `Swipe right`, `Hidden apps`). Tappable rows
now show only title + plain value text — no trailing affordance glyph.
The header Back arrow and the search icon are functional, not trailing
chevrons, and remain. Residual check before implementation: confirm
whole-row tappability is discoverable without chevrons.

Status: **design direction locked, not implemented.** No Compose,
strings, persistence, or navigation changes are made or authorised by
this log entry. `Atlas` is an internal design codename only — not
user-facing copy, so no `strings.xml`/`GLOSSARY.md` entry. Source of
truth for the mockup: `docs/design/settings-variants.figcraft`
(frame `D · Atlas — chosen`) plus `docs/design/settings-d-atlas.png`
and the `docs/design/settings-variants.png` contact sheet.

Before any implementation: verify Atlas at 320dp portrait / 200% font
and landscape canary per policy, enforce ≥48dp touch targets on its
rows, check the search-active state (groups filtering under the rail),
and decide whether Settings headings follow the selected `Font family`
setting (current behaviour) or pin a display face. Per `~/apps`
rules, a non-trivial implementation still needs the two grills and a
written decision before code.

## Explored, not decided — Orion shape/motion study (2026-12-21)

Owner asked to study Orion Store's (`RookieEnough/Orion-Store`, native
2.0 / Material 3 Expressive) look and especially its motion, which the
owner prefers over Still's current sharp corners and tween-only motion
(`ui/StillMotion.kt`). Added to the settings-variants board, same file:
**05 · Orion** Settings (pill search, 24dp tonal grouped containers,
no hairlines, white pill switch/actions), **06 · Orion Drawer** (pill
chips, grouped rows, circular buttons), and a playable **Motion study**
below the board — four prototype flows (chip morph, switch, dialog
spring-in, Settings→Drawer shared-pill transition) using smart-animate
custom springs (mass 1, stiffness 380, damping 26–32). Owner direction
on the day: keep 05; the current drawer is fine as-is. Full notes,
spring values, file list (incl. `settings-e-orion.png`,
`settings-f-orion-drawer.png`, refreshed 2400 × 3428 contact sheet) in
`docs/design/settings-variants.md`, "Later exploration" section.

Status at the time: **exploration only — Atlas remained the locked, implemented
Settings direction; no Compose, strings, persistence, or navigation
changes are made or authorised by this entry.** (Superseded below:
owner then directed “add 05 · Orion”.) Clean-room: design
language/values only, re-expressed in Still's own tokens; no Orion
code, assets, fonts, or copy. If the owner later locks any of it, the
implementation still needs the two grills, a written decision here, and
the usual canary/green-gate checks before code.

### Decision — add 05 · Orion to Settings (2026-12-21)

Owner directed: add 05 · Orion. **05 supersedes Atlas (04) as the
implemented Settings-root direction; the drawer stays as-is (06 not
adopted).** Implemented in `LauncherSettingsScreen.kt` reusing Still's
own strings/states/tokens (clean-room, design language only):

- Pill search (54dp, 27dp radius, `#141414`); group headings bold,
  numbered rail/labelling removed; each section one grouped container
  (24dp radius, `#111111` on black, no hairlines, spacing separates
  rows); white pill actions; larger white pill switch (on = white
  track/black thumb) with the motion-study spring (mass 1, stiffness
  380, damping ratio 0.75) on the thumb — switch only in this pass.
- Trailing chevrons remain removed per the owner's standing request,
  overriding the mockup's `›` glyphs. Mockup-only shortened copy (e.g.
  status-bar explanation) not adopted; real strings unchanged.
- Full motion-study adoption (dialog/screen-transition springs,
  press-scale) remains a separate undecided step.

### Fixes — Home rail pitch, display-cutout padding (2026-12-21)

Owner-reported on device, fixed same day:

- **Right-shortcut rail alignment**: rail slots now match the 56dp
  Home app-row pitch (glyph centred, 22dp inter-icon spacing removed)
  so bottom-aligned shortcuts centre on app rows at default font
  size (rows grow with font scale; slots stay 56dp).
- **Display cutout**: `displayCutoutPadding()` added after
  `statusBarsPadding()` on every edge-to-edge screen that lacked it
  (Settings root and pushed settings screens, Setup); Home already
  had it and Drawer/Notes use `safeDrawing`. Settings content no
  longer slides under the TECNO punch-hole camera.
- Verified: green gate + API 35 emulator (rail centres match row
  centres; Settings renders 05). On-device punch-hole pass remains
  pending alongside the other phone passes above.

## Decision — Floating cards, inline rename, drawer settings & custom categories (2026-12-21)

Owner reviewed a FigCraft workflow (current centred dialog, a bottom-sheet
direction, and a floating-card direction, across the app menu, drawer,
drawer settings, category editor and category-apps screens) and **locked
the floating-card direction**, including the card versions of inline
rename and drawer settings. This supersedes both (1) the centred square
hairline-bordered dialog kept for the long-press action sheet in the
2026-12-21 polish pass and (2) the same-day "keep straight, no Pro
clutter" ruling against a drawer settings submenu, category view modes
and an auto-keyboard toggle. The owner explicitly reverses both.

Locked workflow — source of truth `docs/design/action-sheet-redesign.figcraft`
(frames C, D, F, G, H, I, J, K) plus the exported screens in
`docs/design/workflow-card/01`–`08`. Clean-room: behaviour was observed
from owner-supplied screenshots of a reference launcher; no code, assets,
icons or copy were taken from it. All layout/copy below is Still's own.

- **App action card**: long-press a drawer app → centred floating tonal
  card (`#111111`, 28dp radius, no border/hairlines, dim scrim,
  StillMotion fade+scale). App name (Medium) with a circular tonal pencil
  button at top right (`Rename`, ≥48dp target); rows `Hide app`,
  `Change category`, `Uninstall` (≥56dp); `Cancel` muted last. No drag
  handle — it is a card, not a sheet.
- **Inline rename (app)**: tap the pencil → the same card swaps in place
  to the rename field (no second dialog; `RenameAppDialog` is deleted on
  implementation). Field label `App name`, helper and original-name hint
  as before; `Reset name` only when a custom name exists; blank resets;
  >40 chars shows the existing inline error; `Cancel` discards and stays
  in the card; `Save` is a white pill. The card centres in the space
  above the IME so the keyboard never covers the field.
- **Drawer entry**: category chips row is deleted. A ⋮ button (48dp,
  `Drawer settings`) sits at the right of the search row, hairline
  spanning the full row.
- **Drawer settings card**: title `Drawer`; `Category view` as two pills
  (**None** / **List**; selected = white pill/black text — pill tap
  applies immediately and closes); `Edit categories` row (value =
  category count) pushing the editor; `Auto keyboard` switch with
  explanation; `Cancel`. The same three settings are mirrored in
  Settings › Apps (Category view value row, Edit categories row, Auto
  keyboard switch beside Auto-launch single match) sharing one state and
  searchable there.
- **Category view**: only **None** (one flat A–Z list by display label,
  default) and **List** (same list grouped under small-caps category
  headings; editor order; empty categories hidden). No Tabs/chips/filter.
  Search always covers all apps regardless of view.
- **Edit categories**: pushed screen; back + `Categories` title + `+`
  circular button (`New category`); helper line; rows are name + app
  count + chevron with **no per-row pencil** — tap a row to manage it.
  `+` / `+ New category` creates a category and opens its apps screen in
  rename mode.
- **Category apps**: back + category-name title + pencil button (absent
  for `Other`); live count; removal-semantics helper; ruled
  Search apps field; alphabetical non-hidden apps with the existing
  Home-apps-picker square checkbox (`✓` = in category). Muted right-hand
  word = a non-member's current category. Toggles apply immediately, no
  Done. Removal semantics: manual member → override cleared (back to
  Automatic); automatic member → override set to `Other`; non-member →
  override set to this category.
- **Category rename/delete**: the H pencil turns the title into a field
  in place (Delete / Cancel / Save pill; app list paused/dimmed; Back or
  Cancel discards). Delete on a non-empty category confirms once and
  clears/move its apps as above; an empty category deletes immediately.
  `Other` cannot be renamed or deleted — it is the undeletable fallback.
- **Custom categories (data)**: categories get stable IDs. Built-ins
  (Games, Social, Productivity, Media, Other) keep their IDs — renaming
  is display-only. Android auto-mapping points at built-in IDs; per-app
  overrides store a category ID; Change category lists Automatic + all
  categories in editor order. Requires schema v3 → v4 migration
  (v3 override storage values map to built-in IDs; Automatic unchanged),
  codec + migration tests, and a `docs/v2-persistence.md` update at
  implementation time. Name rules locked: trimmed, non-blank, unique
  (case/diacritic-insensitive), ≤24 chars — errors inline (copy deck).
- **Auto keyboard**: new `drawerAutoKeyboard`, default on (preserves
  today's auto-open). Off = no focus/keyboard on drawer open; tapping the
  search field focuses normally. Auto-launch behaviour unchanged.

Status: **implemented in source 2026-12-21.** Implemented in the locked
order:

1. **App action card + inline rename** (`DrawerDialogs.kt`, `DrawerScreen.kt`):
   floating `#111111` 28dp-radius tonal card (no border/hairlines, dim scrim,
   StillMotion fade+scale), app name + ≥48dp circular tonal pencil button
   (`Rename`), 56dp-min `Hide app` / `Change category` / `Uninstall` rows and
   muted `Cancel`. Pencil swaps the same card to inline rename in place
   (field, helper, original-name hint, `Reset name` only with custom label,
   Cancel discards in place, white `Save` pill, blank resets, >40 inline
   error). Card window is edge-to-edge/IME-aware and centres above the IME;
   floating dialogs hide the status bar window-side when the setting is
   hidden. `RenameAppDialog`
   and its route/state were deleted. Choice options scroll in `ChoiceDialog`
   so Change category scrolls with many custom categories.
2. **Drawer entry + settings** (`DrawerScreen.kt`, `DrawerDialogs.kt`,
   `LauncherSettingsScreen.kt`, `LauncherController.kt`): category chips row
   deleted; 48dp ⋮ (`Drawer settings`) at right of search row with full-width
   hairline. Drawer settings card has `Drawer`, None/List pills (apply
   immediately + close), Edit categories row with count, Auto keyboard switch
   + explanation, Cancel. Category view None (flat A–Z default) / List
   (small-caps headings in editor order, empty hidden); search always covers
   all apps. Auto keyboard setting persisted, default ON; OFF skips initial
   focus/keyboard while tap-to-search still works; auto-launch unchanged.
   Mirrored in Settings › Apps (Category view selector, Edit categories,
   Auto keyboard switch) and added to the closed Settings search registry
   (and copy-deck keyword table). Lazy list resets to top on view change.
3. **Custom categories / schema v4** (`Models.kt`, `CategoryCodec.kt`,
   `CategoryLogic.kt`, `AppPrefsCodec.kt`, `SettingsStore.kt`,
   `LauncherController.kt`, `CategoriesScreen.kt`, `StillApp.kt`): stable
   category IDs (`games/social/productivity/media/other`, custom
   `custom-<uuid>`), built-ins renameable/deletable display-wise, Other
   undeletable/unrenamable fallback; overrides store IDs; v3 values map to
   built-in IDs (Automatic unchanged); package/delete cleanup; schema v4 keys
   `categories`, `drawer_category_view`, `drawer_auto_keyboard`. Categories
   screen: back + title + `+` button, helper, rows name/count/chevron (no
   per-row pencil), `+ New category`; tap row opens Category apps. New
   category is an unsaved draft opened in rename mode with no Delete;
   Save persists before Other, Cancel/Back discards. Category apps: title,
   pencil absent for Other, live count, removal helper, ruled Search apps,
   alphabetical non-hidden apps with Home-apps-picker square checkbox (`✓` =
   member), muted current-category word for non-members; toggles immediate
   (manual member → clear override/Automatic; automatic member → override
   Other; non-member → override this); no Done. Inline category rename/
   delete: field in place, list dimmed/paused, Back/Cancel discards, Delete/
   Cancel/Save (stacked at large font scale), inline blank/duplicate/
   >24-char errors, non-empty delete confirms once and returns to Categories,
   empty deletes immediately. Docs updated: `docs/v2-persistence.md` schema
   v4 contract, `docs/strings-v2.md` copy + keyword rows + sign-off tick,
   `GLOSSARY.md`, `AGENTS.md`.

### Verification (2026-12-21)

- **Green gate:** `./gradlew --no-daemon testDebugUnitTest lintDebug
  assembleDebug` — BUILD SUCCESSFUL; **51 JVM tests, 0 failures**; lint
  **0 errors / 8 warnings** (same existing dependency/plurals warnings);
  debug APK assembled.
- **New/updated JVM tests:** `CategoriesDataTest` (category codec round-trip,
  malformed/empty/missing Other/duplicate id+name rejection, custom override
  IDs, v3→v4 override migration, schema/defaults incl. Auto keyboard true and
  Category view None, delete fallback semantics for custom and built-in IDs,
  membership toggle semantics, List grouping/editor order/empty hidden,
  app-label blank reset/40-char cap, category 24-char/blank/case+diacritic
  duplicate rules); `V3DataTest` updated for ID-string overrides.
- **Emulator visual check (320dp, 200% font):** AVD `u35` (API 35, default
  `x86_64` image, `-gpu software -no-window`), debug APK, `wm size
  840x1600` + density 420 (= 320dp width), `font_scale 2.0`. Cropped to the
  app window (status/nav bars removed) in
  `docs/design/verification-2026-12-21/`: `01-app-card.png`,
  `02-app-card-rename.png` (Gboard visible, card above IME),
  `03-drawer-settings-card.png`, `04-categories.png`,
  `05-category-apps.png`, `06-category-rename.png`. Checked visible layout,
  touch targets, #111 28dp card/no hairline, status bar hidden (including
  dialog windows), IME not covering rename field, and adaptive reflow at
  200% (stacked Categories/Category apps headers and action rows). At
  320dp/200% the inline rename card scrolls internally when content exceeds
  space above the IME (field stays visible; action row reachable by scroll) —
  verified scroll/layout bounds, not a pixel-perfect claim at default font.
- **Emulator interaction checks (same AVD):** long-press → card; pencil →
  inline rename field focused + keyboard; drawer ⋮ card pills toggle view
  (List shows small-caps `OTHER` heading, None returns flat and scroll resets);
  create custom category draft (no Delete) → Save adds before Other;
  add/remove member toggles live count and returns Automatic; non-empty
  delete shows one confirmation then returns to Categories; Auto keyboard
  off → reopening drawer keeps `mInputShown=false` and search
  `focused=false`. Update-over-existing-session data (pre-v4 prefs without
  `categories`; home apps, gestures, auto-launch kept) migrated and wrote
  schema v4 state on launch; this was session data, not the signed-release
  seeded fixture matrix.
- **Not verified / remaining debt:** no physical phone pass (TECNO/OEM
  keyboard IME resize/pan, gesture-nav conflicts, hardware legibility, touch
  feel remain phone-only baseline debt); no TalkBack/accessibility pass and
  no accessibility claims; no API 26/33/36 signed-release smoke, 800dp
  landscape/rotation, 1.0-font recapture, release-build corrupt/empty/
  read-only storage fixtures, or refreshed store screenshots; Poppins-
  selected and default-360dp visual captures were not re-run in this pass.
  Release/tag/store record not created (not requested).

## Explored, not locked — next design round (2026-12-21)

Owner asked to change the next set of screen designs before implementation:
bring back the drawer chip view (List view kept in code but disabled for
now), fix the chip row so ~3 full chips + half of the 4th are visible and
swipeable (reference: Pro Launcher), add a Home-app long-press card (Remove
from Home / Replace app / Change order), add the same three actions for
Right shortcuts, replace arrow reorder controls globally with drag grips,
add category reorder in the Categories editor, make category app removal
practical (members-first view), remove the Auto-keyboard + action-card
jerk when the keyboard hides, and fix remaining sharp/hairline corners for
visual consistency.

Designs produced only — **no source, string, persistence or navigation
changes**. Source: page 2 of `docs/design/action-sheet-redesign.figcraft`
(“Next — chips, home actions, reorder, consistency”); exported PNGs in
`docs/design/workflow-next/01`–`14`; full notes and open questions in
`docs/design/workflow-next.md`. Recommended Home reorder = card swaps in
place to a drag-grip list (N4); in-place Home reorder (N5) drawn as the
alternative and not recommended due to alignment/gesture/font-scale
conflicts. Consistency pass defines tokens (28/24/16/50%/5dp radii,
`#111111`/`#141414`/`#1E1E1E`/`#FFFFFF1A` surfaces, hairlines only for
search rules, list dividers and field outlines) and moves Choice, Confirm,
Notes dialogs, fields, checkboxes and alignment tiles onto them. Status:
awaiting owner lock on the open questions before implementation; no code
is authorised by this entry yet.

## Decision — next round implementation after two grills (2026-12-21)

Owner confirmed: N4 card-swap reorder; Chips default with List hidden (kept in
code only); fix any remaining sharp/hairline corners; manual app order inside
a category. Grill reports (domain Qwen + build DeepSeek) were fact-checked
against the repo. Decisions recorded before code:

- **Build:** Drawer chips restored as default (3 full + partial 4th at 360dp;
  content chips max 132dp single-line ellipsized, 8dp gaps, full-bleed right
  edge); CategoryView gains `chips`, `none` stays, legacy `list` is hidden and
  maps to Chips; Settings › Apps mirrors Chips/None; `None` hides chips row.
  Chip selection is session-only (All apps on open; tap chip clears query;
  search ignores chip and matches all apps; empty/deleted selected category
  falls back to All apps; auto-launch canceled by card/chip and never re-armed
  by dismissal until query changes).
- **Schema v5:** `schema_version=5`; fresh install writes `chips`; migration
  preserves all keys, keeps explicit `none`, maps `list`/absent/invalid to
  `chips`; add `category_app_orders` (JSON object categoryId -> ordered
  components). Hidden apps stay stored in order (restore returns position);
  uninstalled/package changes prune; membership removal prunes; adding
  appends when an order exists; override moves move/append; rename keeps ID;
  delete removes entry. Order saves on drop; Home apps picker remains local
  until Done and Back discards; action-card reorder saves on drop and
  Done/Back/scrim close without revert (mid-drag cancel cancels drop).
- **Category apps:** two pills `In <category> (n)` / `All apps`; default In for
  non-empty, auto-switch to All apps if count reaches zero; pill count is
  total non-hidden members, search filters current view; Other members rows
  are informational (fallback cannot be removed), helper copy explains; drag
  reorder allowed in members view (incl. Other) and stored under its id;
  `toggleMembershipOverride` fixes manual-override-same-as-auto to Other so
  removal always leaves the category; all other categories keep removal
  semantics. List ordering work dropped (List unreachable legacy).
- **Home/shortcuts:** long-press Home app row (all alignments) and shortcut
  glyph opens shared floating action card (Remove from Home / Replace app or
  shortcut / Change order / Cancel); placement-only remove, no hide confirm;
  replace picker single-tap, excludes hidden/duplicates, revalidates at commit,
  preserves slot; built-in shortcut replace becomes APP (irreversible via
  picker, existing semantics); Change order hidden below 2 items; drag reorder
  saves on drop; Menu long-press no-op; rows consume gestures so empty-Home
  long-press Settings/lock/swipes stay empty-background-only.
- **Reorder/accessibility:** global trailing ≡ grip (48dp) replaces visible
  arrows in Right shortcuts, Home apps picker, Categories editor, both
  Change-order cards and Category apps members; drag only from grip, stable
  keys, consume drag, no drag while search query non-empty, lifted #1E1E1E/16dp;
  auto-scroll on long lists. Keep Move up/Move down strings and expose them as
  accessibility custom actions on reorderable rows; no visible arrows.
  Categories editor manual order (built-ins/customs may interleave; Other fixed
  last/un-reorderable); new category still inserts before Other.
- **Auto keyboard:** opening action/settings card clears search focus, hides
  IME, cancels pending auto-launch; cards use system-bar + display-cutout
  insets only (`adjustNothing` for non-IME cards) so no recenter jerk; inline
  rename stays IME-aware; query preserved; dismissal never refocuses or
  re-shows IME even with Auto keyboard on; Back closes card only; dialog
  window still hides status bar window-side when hidden.
- **Consistency:** adopt tokens (28/24/16/50%/5dp radii; #111111/#141414/
  #1E1E1E/#FFFFFF1A surfaces; hairlines only search rules, list dividers and
  field outlines; 72% scrim). Extract shared FloatingCardDialog and move
  ChoiceDialog, ConfirmDialog, Notes options/overflow/Edit note onto it;
  16dp fields; shared 5dp-radius checkbox for Home apps, Category apps, Notes;
  24dp #111111 alignment tiles with subtle selected tint. Cosmetic alignment on
  Setup/Wallpaper allowed; behavior changes there remain out of scope. No
  Remove all in this round. Docs/copy/registry/GLOSSARY updated together; old
  build reading v5 tolerates known keys/default view and preserves unknown
  keys (documented). Verification: green gate + JVM codec/migration/logic
  tests, emulator screenshots/gesture/IME checks per policy; physical
  gesture-nav remains baseline debt. Release/tag only with consent.

### Verification — schema v5 / chips / reorder / consistency (2026-12-21)

- **Green gate:** `./gradlew --no-daemon testDebugUnitTest lintDebug
  assembleDebug` — BUILD SUCCESSFUL; **57 JVM tests, 0 failures**; lint
  **0 errors / 8 warnings** (same existing Gradle/dependency/plural
  warnings); debug APK assembled.
- **New/updated JVM tests:** `V5DataTest` (CategoryOrderCodec round-trip/
  malformed/duplicates/cap; stored-order + alphabetical tail; hidden-slot
  preservation; override move/append; prune unknown/uninstalled/moved;
  delete order entry); `CategoriesDataTest` updated for schema version 5,
  CategoryView CHIPS/NONE/legacy list matrix including migration helper,
  snapshot defaults, and corrected removal semantics (manual override same
  as automatic → Other; Other fallback cannot be removed).
- **Emulator visual/interaction check:** AVD `u35` (API 35, default
  `x86_64` image, `-gpu software -no-window`), debug APK, physical
  1080×1920 @ 420dpi, font scale 1.0. Cropped app-window screenshots
  (nav bar removed) in `docs/design/verification-next-2026-12-21/`:
  `01-drawer-chips.png`, `02-drawer-settings-chips.png`,
  `03-categories-grips.png`, `04-other-members.png`,
  `05-home-app-action-card.png`, `06-replace-app-picker.png`.
  Observed: update-over existing v4 prefs preserved explicit `none` and
  showed Chips/None card with Chips selected after tap; keyboard hidden on
  card open; chips row rendered under search hairline; Categories editor
  showed grip handles and drag reorder swapped Games/Social immediately;
  Other category opened on `In Other (13)` / `All apps (13)` with
  informational rows (no checkboxes) and grip drag reorder moved Calendar
  below Camera; Home app long-press opened the Home app action card
  (Remove from Home / Replace app / Change order / Cancel) without opening
  Settings; Replace app opened the picker and a selection replaced the slot
  in place (Home label changed). Root empty-Home gestures were not
  instrumented in this pass.
- **Known adjustment not re-run on emulator:** after observing a LazyColumn
  anchor clip when the first member moved during drag, the Category apps
  member list was switched from LazyColumn to a keyed scrollable Column
  (keeps drag order stable, auto-scroll preserved); final green gate passed
  after this change, but the emulator pass above ran before it.
- **Not verified / remaining debt:** 320dp/200% dated canary screenshots
  for the new screens/cards/pills/chips; API 36 and API 35/36 inset pass;
  keyboard 1.0/2.0 and inline-rename IME-avoidance re-check after the
  card-inset change; shortcut action card/replace/reorder; Change-order
  cards drag; Home apps picker drag/Back discard; Right shortcuts settings
  drag; seeded old/new/corrupt/empty schema v5 fixtures and release-build
  injection; rotation/800dp landscape; physical phone gesture-nav/OEM
  keyboard pass remains phone-only baseline debt. Release/tag/store not
  created (not requested).

## Decision — Right shortcut icon picker + cap 4 (2026-12-21)

Owner asked for user-assignable icons on Right shortcuts after two grills
(domain + build reports reconciled against source). **Implemented in source
2026-12-21; not released** (cap raised to 4 shortcuts and picker search
added by owner direction after the mock). We build a per-slot
icon override for Right shortcuts only: built-in Camera/Settings/Phone
glyphs stay unchanged by default, APP shortcuts default to the generic
`squares-four` glyph, and the user may choose from a closed bundled set of
Phosphor Light monochrome glyphs (`Default` first) with a `Search icons`
field. No automatic icon
mapping, monograms, real app icons, colour/uploaded icons or glyph
uniqueness rules. Leaving out: Home app cards, Add/Replace pickers, swipes,
Notes, alignment preview, and any change to uninstall/hidden cleanup.

Reconciled grill decisions:
- **Storage:** optional `icon` field on each `shortcuts` JSON entry
  (`{component, action?, kind, icon?}`), stable lowercase token, absent =
  Default, choosing Default omits the key. Keep `schema_version` at 5 as an
  additive optional v5 field (no migration/default re-resolution; bumping to
  v6 does not protect old-build write-back because old setters restamp their
  own schema). Decode string-or-absent without throwing; preserve unknown
  strings verbatim on save and resolve unknown/blank to default only at
  render; allowlist validated on user writes. Malformed icon is an
  entry-local fallback, never the DataStore corruption handler. Old v5
  builds may drop `icon` on their next shortcuts save; document downgrade
  loss in `docs/v2-persistence.md`.
- **Semantics:** override is presentation-only and never changes `kind`,
  `component` or `action`. Built-ins may be overridden; `Default` restores
  the built-in/generic glyph. Replace shortcut always clears the override
  (including same-component and APP→APP); new slots start Default; reorder
  preserves it; remove/uninstall drops slot + override.
- **UI:** shortcut long-press card action order Remove shortcut / Replace
  shortcut / Choose icon / Change order (hidden below 2) / Cancel
  (reserving placement before Change order so the pending Add action can
  land without reordering). Optional second entry: tap the settings-row
  glyph with ≥48dp target described `Choose icon for <app>`; no entry on
  Home app cards/pickers/preview. Pushed full-screen `Choose icon` route
  (existing 240/160 ms pushed-screen motion), Back + title + shortcut label,
  helper `The icon doesn't change the app this shortcut opens.`, `Default`
  first, `Search icons` field (normalized match over closed glyph labels,
  `No icons found` empty state), 4-column grid at 360dp with 48dp targets and
  list fallback at fontScale ≥1.5 or width <340dp, selected = white circle +
  black glyph + Ink Medium label. Tap saves via existing optimistic shortcuts
  setter and returns; duplicate taps ignored; Back writes nothing; missing
  slot on apply closes without saving; process-death/read recreate from
  persisted settings. Picker contents stay out of Settings search; no new
  permissions/queries or PackageManager calls; icons fixed-dp; one shared
  resolver/composable across rail, alignment preview, settings rows and cards;
  Menu and Weather glyphs excluded.
- **Copy/docs at implementation sign-off:** update `docs/strings-v2.md`,
  `strings.xml`, `GLOSSARY.md` (keep built-in-restoration ban wording, note
  intentional new glyph set), `docs/v2-persistence.md`; add codec/malformed/
  preserve-unknown/tests and fallback resolution tests. Cap resolved to **4**
  Right shortcuts (`MAX_SHORTCUTS = 4`; strings/docs updated from 3 → 4).
  Release matrix debt remains (add 320dp/200% picker, Back/process death,
  minSdk 28 tint); TalkBack labels are code hygiene, not a gate.
- **Assets:** 16 picker glyphs + Default reset converted from Phosphor
  Light (MIT, upstream commit `2b75f3ad12b420c9504ef05df8d2564a28f8500e`) to
  `res/drawable/ic_icon_*.xml`; `THIRD_PARTY_NOTICES.md` updated.
- **Mock:** `docs/design/shortcut-icon-picker.figcraft`,
  `docs/design/icon-picker.md`, `docs/design/icon-picker/01`–`04` (360dp
  grid Image selected, Default selected, 320dp/200% list, shortcut card;
  search field added after mock and noted in icon-picker.md).

### Verification — Right shortcut icon picker + cap 4 (2026-12-21)

- **Green gate:** `./gradlew --no-daemon testDebugUnitTest lintDebug
  assembleDebug` — BUILD SUCCESSFUL; **62 JVM tests, 0 failures**; lint
  **0 errors / 8 existing warnings** (same dependency/plurals warnings);
  debug APK assembled.
- **New JVM tests:** `ShortcutIconTest` — shortcut codec round-trip with
  optional `icon` and omitted Default; unknown/blank tokens preserved
  verbatim; non-string icon values fall back entry-locally; 16-token catalog
  order/uniqueness/lowercase; normalized label search.
- **Emulator check:** AVD `u35` (API 35, default `x86_64`, `-gpu software
  -no-window`), debug APK, 1080×1920 @420dpi, font scale 1.0 unless noted.
  Updated-over fresh install through Setup/Wallpaper → Home. Long-press
  shortcut → card shows `Remove shortcut`, `Replace shortcut`, `Choose icon`,
  `Change order`, `Cancel`; `Choose icon` opens full-screen picker with
  context `Camera` + helper + `Search icons`; selecting `Image` persists
  `"icon":"image"` with kind/action unchanged and renders the Image glyph on
  the Home rail; tapping `Default` omits `icon` and restores the built-in
  glyph; search `wea` filters to Weather only and selecting it persists
  `"icon":"weather"`. Settings › Right shortcuts row glyph tap opens the
  picker and Back returns to the Right shortcuts screen; Add shortcut adds a
  4th slot (Calendar, generic squares-four glyph), hides the Add action and
  shows `You can choose up to 4 shortcuts.`; stored shortcuts JSON has 4
  entries (Camera/Settings/Phone/Calendar). 360dp screenshots saved in
  `docs/design/verification-icon-picker-2026-12-21/`:
  `01-choose-icon-grid-360dp.png`, `02-choose-icon-search-mes.png` (matches
  Messages + Games with keyboard open), `03-choose-icon-320dp-200pct-list.png`
  (320dp via `wm size 840x1600` + system font scale 2.0: list fallback with
  Default selected, 48dp glyph circle, rows scroll), `04-shortcut-card-4-shortcuts.png`.
  Emulator size/font scale reset after; app force-stopped; emulator killed.
- **Not verified / remaining debt:** no physical phone pass (OEM keyboard
  IME, gesture-nav, touch feel, hardware legibility remain phone-only
  baseline debt); no TalkBack pass; no API 26/33/36 release matrix, signed
  release install-over-previous, storage fixture/corrupt/read-only release
  injection, rotation, 800dp landscape, or store screenshot refresh.
  Known residual layout observation from the 320dp/200% emulator pass: with
  the non-default-launcher role-hint banner visible at 200% font, the
  pre-existing Home bottom-area layout compresses/clips the taller 5-slot
  rail (4 shortcuts + Menu); dismissing the hint shows all five slots aligned.
  Logged as Home layout follow-up debt, not part of this picker change.
  Release/tag/store record not created (not requested).

## Parked — store channels (2026-12-26; superseded for Zapstore 2026-12-27)

Owner (2026-12-26): development-side work only for now; store submissions are
parked. Do not onboard or submit to Zapstore, Orion, F-Droid or Google Play
(write no `zapstore.yaml`/`.env`, open no store issues) until the owner
explicitly reopens store work. Existing channels stay as-is (GitHub releases
only; the website). For future reference: ChatSweep is the Zapstore tester,
playbook in `../zapstore.md`, keystore `~/.android/still.jks`.

**Update 2026-12-27:** owner reopened Zapstore and confirmed Done is live
there: `io.github.hammer1900.done`, 1.1.0 (versionCode 4), claimed under
publisher `npub1730u8pqhhdmyd6eu5nvmu38ukepqkvag86gcnwepce72fx3dyqaqjpm7d0`,
proof expires 2028-12-26, update mode "Let Zapstore publish them for you"
(indexer-managed); `zapstore.yaml` pushed to `main` (`f9f849f`), `zsp check`
reports listed and authorized. Do not re-run the wizard; new GitHub releases
reach Zapstore automatically. Open Source Play Store is live since 2026-12-27 at
<https://www.opensourceplaystore.com/app/done-launcher/>: manifest
`data/apps/done-launcher.json` added to `ForPublicOrg/opensourceplaystore` in
PR #43 (auto-merged 2026-12-27), stable with no `status: "testing"` and no
testing badge (latest release v1.1.0 is stable; historical `v0.5.0-beta.1` is
not latest). New GitHub releases are picked up by the site's sync; listing
edits need a PR (maintainer review) and an explicit owner ask. Playbook:
`../opensourceplaystore.md`. Orion submission #5556 was withdrawn and closed
2026-12-27 at owner request (no open Orion submission). F-Droid and Google
Play remain parked until an explicit owner ask.

## Decision — next-update plan after two web grills (2026-12-26)

Two web grills ran with repo links (Claude build grill, DeepSeek domain grill)
on the 2026-12-22 next-update plan. Locally reconciled against source/docs;
both reports' verified corrections are accepted (the first-pass FigCraft mock
wrongly used the superseded Atlas rail — Settings is implemented in
05 · Orion, rounded tonal groups with pill actions; AGENTS' stale v1.0.0
status was already corrected to v1.0.1). Store channels remain parked.

### Unused-app review — approved addition, opt-in, Settings-only

- **Scope and promise:** record the review as an explicit dated owner-approved
  addition to the feature-complete set (opt-in, Settings-only, no new
  permissions/deps/network/background service). Update README/AGENTS wording
  when it lands so "feature-complete, fixes and polish" stays truthful. Add a
  glossary term (`App review`). Privacy copy must tell the truth: with review
  on, as-of-last-opened records stay on this device; turning review off
  deletes them; only weather leaves the device. Update `privacy_text`,
  `usage_access_explanation`, README and website Usage access/privacy rows as
  part of implementation.
- **Data model (schema v7, additive):** `review_enabled` (default false),
  `review_enabled_at`, `review_tracking_since`, `review_last_sample_at`, and
  `review_state` JSON map `component → {lastUsedAt?, snoozeUntil?, hiddenAt?}`
  capped at 1,000 entries; never overload `hidden_apps`. Migration v6→v7
  preserves all existing keys and writes no review records. Malformed review
  JSON drops only the review key (never triggers the DataStore wipe); global
  corruption wipe leaves review empty (nothing flagged). Prune review records
  in the same `applyPackageCleanup` edit on uninstall/package absence.
  Opt-out (`Turn off`) deletes all review records/timestamps and never unhides
  or restores anything. Update `docs/v2-persistence.md` + codec/migration
  fixtures/tests.
- **Observation honesty:** sample only when review is enabled, Usage access is
  granted, and at most every 6 h on foreground/package refresh (IO thread, no
  background service). Result is `Unavailable | Events | NoEvents`; missing
  access or `SecurityException` writes nothing and hides stale rows. On enable,
  optionally seed from `queryUsageStats(INTERVAL_DAILY)` with a short
  incremental `queryEvents` lookback (≤7 days); never claim data older than
  actually observed. Event gap >72 h or access revoked/re-granted: re-baseline
  and never escalate from stale records. Exclude Done itself. Materialize
  changed records only, not every refresh. App updated keeps history; uninstall
  + reinstall resets; package-level events (any activity counts); custom labels
  shown; day counts use local calendar days and clock rollback/implausible age
  is clamped/skipped. `PackageResolver.loadLauncherApps` is current-user only;
  work-profile apps remain out of scope.
- **Thresholds:** 7-day global grace after enabling; never-observed app
  installed after enabling surfaces at 30 days (`Not opened since install ·
  N days`); everything else with no observed open surfaces at 60 days from the
  tracking baseline (`No opens seen · N days`); observed app surfaces at 60
  days since last open (`Not opened in N days`). Drop the "opened once" tier.
  Worst first (days descending). `Not now` snoozes review 30 days; hidden
  re-check is 30 days.
- **Actions and state:** card shows `Not now`, `Hide app`, `Uninstall`,
  muted `Cancel` — no `System app` label, no highlighted primary pill for
  destructive action, no hairlines, stacked scrollable rows with per-app
  content descriptions. `Hide app` reuses the existing indefinite cosmetic
  hide (placement warning/confirmation + hide toast unchanged; sets
  `hiddenAt`). 30 days after review-hide the still-hidden app returns to the
  review list (`Still hidden · Not opened in N days`; actions `Keep hidden`,
  `Show app` [existing restore, clears review state], `Uninstall`, `Cancel`).
  Manual Hide from the drawer never enters review. Observed use elsewhere
  clears review timer/snooze but never unhides or restores placements. Never
  auto-unhide. `Uninstall` only when `canUninstall`, else omit it and reuse
  `This app can't be uninstalled.`. M1 values: `Off`, `%1$d to review`,
  `None to review`, `Usage access off`. `Turn on` saves opt-in and lands on
  M6 when access is missing; review screen carries visible muted `Turn off`.
  On-state empties split: warm-up `Review is on` / "Apps will appear here once
  they've gone unopened long enough." vs true empty `Nothing to review` / "No
  apps have gone unopened long enough to review." M6 copy: `Usage access is
  off` / "Review can't see when apps were last opened, so no apps are listed.
  Nothing has been changed." + `Open usage access` (keeps existing
  `usage_access_manual_fallback` when Settings can't open) + `Turn off`.
  One static Settings-search item for the review row (keywords: review,
  unused, unopened, opened, last used, cleanup, snooze); app rows and live
  count stay out of search. Copy deck/strings/glossary updated in the same
  change.
- **Verification:** JVM `AppReviewLogicTest` / `AppReviewStateTest` /
  `V7DataTest` (thresholds, grace, snooze, hidden return, rollback, gaps,
  malformed/migration fixtures, cleanup); API 28 + API 36 emulator smoke;
  320dp/200% and 800dp landscape canaries for list/card; refresh affected
  screenshots. QA per tiered policy; no device coverage claims.

### Charging bolt removal — accepted behaviour reversal

Remove `ChargingBoltGlyph`, the inline charging placeholder, `charging`
string, `isBatteryCharging`/`batteryCharging` state and its FormattersTest
cases; the date/battery line is identical charging or not and percentage
stays. Because the status bar is hidden by default and the inline `Charging`
alternative text goes too, Done will show **no charging indication anywhere,
visual or spoken** — recorded owner reversal of the 2026-12-21 indicator.
Update GLOSSARY (Clock/Date), `docs/strings-v2.md` (delete charging rows, make
no-trailing-space unconditional), README bullet, AGENTS code map and affected
screenshots.

### Notes section repair — reproduce before touching code

No direct code change until reproduced on the test phone against the full
documented flow list (swipe entry, create/edit/delete, copy/copy-all order,
selection/Back chain, single-tap-after-timeout vs double-tap done, caps toasts,
corrupt/read-only notices, draft discard on close). Record exact flow, device,
version, logcat/exception, `notes.json` status/copy (never note text) as a
dated defect here; close only with dated screenshots on the reproducing
configuration plus targeted NotesStore/codec tests if implicated. Any fix that
changes documented Notes behaviour (recovery, reset/export/sync, caps) needs a
separate dated owner decision and glossary/persistence/copy-deck updates.

### FigCraft revision

`docs/design/unused-app-review.figcraft` + `docs/design/unused-app-review/`
rebuilt post-grill in 05 · Orion style with M1–M8 (entry, off/first run, list,
warm-up, empty, action card, usage access off, uninstall-unavailable card,
hidden-app return card); notes in `docs/design/unused-app-review.md`.

### Verification — app review + bolt removal implementation (2026-12-26)

- **Green gate:** `./gradlew --no-daemon testDebugUnitTest lintDebug
  assembleDebug` — BUILD SUCCESSFUL; 83 JVM tests, lint 0 errors / 10
  pre-existing warnings (no new lint ids). Added `AppReviewLogicTest`,
  `V7DataTest`; updated `FormattersTest`/`CategoriesDataTest`.
- **Emulator API 36 debug smoke (seeded schema v7 data):** Settings › Apps ›
  Review apps flows verified with uiautomator: Off → Turn on with Usage access
  missing → `Usage access is off` + `Turn off`; grant access → `None to review`
  / `Review is on` warm-up; seeded list shows `Not opened in 75 days` and
  `Still hidden · ...`; card `Not now` removes row, `Show app` restores Camera
  and clears review record, `Hide app` shows placement confirm (`Hide Phone?`
  / removes from Home apps and Right shortcuts) then persists hidden +
  hiddenAt/snoozeUntil, `Turn off` deletes all review keys; non-uninstallable
  card omits Uninstall and shows `This app can't be uninstalled.`. Home
  date/battery line has no charging bolt at 100% charging.
- **Layout canary API 36:** 840×1600 px (320dp @ 420dpi) + system font scale
  2.0 — review list/card scroll and fit, no clipping; restored display
  settings afterward. (The 800dp landscape canary and full API 28 review flow
  were not exercised; API 28 debug APK installed and launched Setup/Home,
  then emulator was stopped to free resources.)
- **Phone:** not touched for this build. Old phone app state was restored
  earlier; test builds handed to owner.
- **Builds ready for owner phone testing (not tagged/released):**
  debug `app/build/outputs/apk/debug/app-debug.apk` (rebuilt after Notes fix,
  SHA-256 `b581b0d2e89dcab03060a4130e93e55a2d3366d5fbb3e9090ce1d9ae5d2f37e1`),
  signed release `app/build/outputs/apk/release/app-release.apk` (rebuilt after
  Notes fix, SHA-256
  `91027680dbeff702505859063d9af3b77b56dfa74d2ba059bd862cb7838085ec`,
  versionCode 3 / 1.0.1; apksigner verified `CN=Done Launcher`, cert SHA-256
  `9c888749365e5c2751f9a7d993cba4ea5a8bc9d5a0164c1713554d1e14522141`,
  permissions unchanged). Debug and release are different signers — install
  one or uninstall the other first; release installs over v1.0.1 keeping
  data. No tag, release record or push yet.
- **Notes repair:** emulator checklist observed open via swipe, add
  (`Buy milk`), single-tap `Note` sheet, `Edit note` + Cancel; no defect
  reproduced in those steps. Owner's "broken in some parts" needs the exact
  failing flow/config before a fix is scoped (repro-first rule).

## Decision — Notes keyboard fix + display order (2026-12-26)

- **Keyboard/layout defect reproduced and fixed:** tapping `Write a note` on
  API 36 made the whole Notes screen pan/collapse because `MainActivity` used
  the default `adjustPan` under edge-to-edge; `safeDrawing` IME padding and the
  pan fought each other. Added `android:windowSoftInputMode="adjustResize"` to
  `MainActivity` in the manifest. Verified with LatinIME software keyboard on
  the API 36 emulator: header + note stay at top, composer sits above the
  keyboard, no pan/collapse. This also covers any other full-screen text field
  (Settings/drawer search); IME-aware dialogs already set adjustResize.
- **Display order changed (owner, 2026-12-26):** notes now display oldest-first
  within not-done, then oldest-first within done (previously newest-first).
  So adding `hi` then `bye` shows `hi` on top and `bye` below. Storage stays
  creation order newest-first (new notes prepend); `orderedNotes` reverses each
  group; `Copy all text`/multi-select copy follow displayed order. Updated
  `V4DataTest`, `docs/strings-v2.md` and `GLOSSARY.md`.
- **`Delete done notes` clarified:** double-tap marks a note done (dimmed,
  sorted to bottom); opening `⋯` → `Delete done notes` bulk-deletes all done
  notes. Kept as-is for now; owner can ask to rename or remove the done
  concept if it isn't useful.
- Rebuilt debug + signed release test APKs after this fix (not a release/tag).


## Decision — Drawer round: New chip, keyboard button, A–Z rail (2026-12-26)

Owner requested all three as drawer polish; **scope boundary (owner-settled,
grilled):** no new Settings rows/toggles, no search-registry/keyword entries,
no persisted keys (schema stays v7), no permissions/network/new dependency,
no Home presence, no badges/dots/counts. Copy tokens added: `New`,
`Open keyboard`, `Jump to %1$s`, `Numbers and symbols`,
`That name is reserved.` (strings.xml + docs/strings-v2.md + GLOSSARY; code
hygiene, no accessibility claim). **Superseded in part by the schema v8 round
below:** `#` description is `Other names`, the rail has a press-only letter
preview (the earlier no-bubble rule is reversed), equal spacing, Auto-keyboard
attempt/IME gating, and an `Alphabet index` toggle. Two web grills ran
2026-12-26: Claude build grill + Qwen domain grill; both reports verified
locally and reconciled below.

### New chip (implemented)

- `New` is a system chip fixed directly after `All apps` when ≥1 visible app
  is New; app stays in `All apps` and its category chip; **New** = visible apps
  with `firstInstallTime > 0`, `0 <= now - firstInstallTime < 48 h` (exactly
  48 h out, exactly now in) and **no `category_overrides` entry** (including
  an explicit Other override, regardless of which surface wrote it). Rows
  newest install first (stable sort of already label-sorted visible list;
  equal times keep label order). `now` taken once per
  (`drawerSession`, `launcherApps`) pair. Pure logic: `data/NewAppLogic.kt`.
- Session selection is typed (`DrawerChipSelection`: All / New /
  Category(id)); chip tap clears query, cancels pending auto-launch and
  scrolls the hoisted `LazyListState` to top; selection resets to All apps on
  drawer reopen, on switching to Category view None (returning to Chips starts
  on All apps), on category delete/empty or when New becomes empty (falls back
  to All apps + resets top). Search still matches all visible apps including
  New; rail hidden while searching. Long-press opens the standard action card.
- Category change removes from New immediately; reset to Automatic re-enters
  within 48 h; hidden/uninstalled excluded and recomputed live; category
  delete clears its overrides so those apps re-enter New within 48 h; uninstall
  pruning usually removes overrides on refresh so a reinstall is New again
  within 48 h (only a surviving override excludes it); pre-update installs
  inside 48 h appear as New; clock skew (`firstInstallTime > now` or ≤ 0) is
  not New; updates don't reset; bulk restore/new phone can mark many apps New;
  accepted limitation: Done not run as launcher for 48 h misses the window
  (no receiver/alarm/state). Distinct from Review apps (opt-in Settings-only
  30/60-day windows). Category name `New` reserved (`That name is reserved.`;
  case/diacritic-insensitive; pre-existing category named New remains).
- Accepted calm/no-badge tension: text-only chip, no count/dot/badge styling,
  no persistence, no "mark as seen".

### Keyboard button + A–Z rail (implemented)

- **Keyboard button:** bottom-right thin-line `KeyboardGlyph` (LineIcons),
  square `Void` backing, 48dp target, `Open keyboard` description, press
  feedback, `systemGestureExclusion()`; shown iff drawer open + Auto-keyboard
  first attempt finished (no 190 ms flash) + `!WindowInsets.isImeVisible` +
  no card/inline rename open (Chips and None alike). Tap focuses search +
  requests IME, leaving query/chip/scroll/autoLaunchBlocked untouched; opens
  only; hidden while IME up; after card dismissal it may appear but never
  re-shows the IME itself. Visibility follows IME, not focus. List gets 64dp
  bottom content padding; button sits 16dp from end/bottom above safeDrawing.
- **A–Z rail:** 48dp right-edge overlay band with `systemGestureExclusion()`,
  row end padding 48dp while visible (LazyColumn end 68dp), band ends above
  keyboard button when visible (bottom padding 76dp else 16dp). Shown iff
  alphabetical list (`All apps` or `None`, query empty, IME down, no card),
  list actually scrolls, ≥2 buckets, area height ≥96dp. `DrawerIndexLogic`:
  bucket first code point by NFKD + strip marks + uppercase ROOT → A–Z else
  `#`; `#` first and targets its first list index (non-contiguous groups keep
  first index; non-Latin locales may show only `#`). Fixed-dp letters
  (non-scaling); tight height draws every nth label while drag maps all
  buckets; per-letter content descriptions (`Jump to %1$s`, `Numbers and
  symbols`) + semantic click; active letter white; no bubble/headings; drag
  on touch-down using `rememberUpdatedState`, `scrollToItem` only on bucket
  change; active highlight state local to rail composable.

### Grill reconciliation (local fact-check)

- **Rejected as stale (already in working tree):** Claude #3 `adjustResize`
  is already set on MainActivity (Notes keyboard fix); Claude #5
  `firstInstallTime` is already in `LauncherApp`, read in PackageResolver and
  populated by LauncherController. Qwen's "public baseline lacks Review apps"
  is expected (unpushed schema v7 working tree).
- **Conflict resolved:** Claude #14 (allow a custom category named New with
  typed selection) vs Qwen #12 (reserve New) → **reserve New** with inline
  `That name is reserved.`; pre-existing New categories remain (two New chips
  possible only in that edge).
- **Accepted:** typed selection + None effective-All fix; boundary/skew/
  override-including-Other rule; live derived membership; stable sort;
  hoisted list + scroll top on chip/view change; IME-based button visibility
  with auto-attempt suppression; square backing + bottom padding; rail #
  first/non-contiguous, NFKD bucketing, fixed-dp, stride draw, 48dp overlay +
  gesture exclusion, non-scrolling/≥2-bucket/short-height hide, IME-down rail
  rule; semantic letters; new copy tokens and docs updated; schema v7
  unchanged; zero new keys/permissions/network.
- **Docs updated:** `docs/strings-v2.md`, `GLOSSARY.md`,
  `docs/design/new-app-chip.md`, this section.

**FigCraft:** `docs/design/new-app-chip.figcraft`
(+ `~/Documents/ArtCraft/Agents/FigCraft/still/new-app-chip.figcraft`) and
`docs/design/new-app-chip/00-board.png` (M1–M7 + settled rules).

**Green gate (2026-12-26):** `./gradlew --no-daemon testDebugUnitTest
lintDebug assembleDebug` passed: 92 JVM tests (9 new in
`NewAppAndIndexTest.kt`), lint 0 errors, debug APK built.

**Emulator check (2026-12-26, API 36 `u36` x86_64, debug APK, demo/system
apps):** observed drawer opens with Auto keyboard on (New chip second after All
apps; keyboard up hides rail + keyboard button); tapping New selects it and
lists install-new apps; tapping All apps returns; dismissing keyboard shows
rail (present letters C F G M P S T U W) + `Open keyboard` button; rail tap to
C jumps to top, tap/drag to W scrolls to end-clamped bottom; `Open keyboard`
focuses search + shows IME and hides rail/button; Category view None removes
chips row, keeps rail + button, selection resets to All apps and returning to
Chips selects All apps; Change category on a New app (Calendar → Games) removes
it from New immediately and adds the Games chip while the app stays in All
apps. Not exercised in this pass: 320dp/200% canary, 800dp landscape, API 28,
`zh-CN` locale, Auto keyboard Off explicit, card-dismissal button appearance,
physical-phone gesture-nav pass, refreshed screenshot assets.

**Signed test build + physical phone handoff (2026-12-26):** signed release
APK rebuilt with the release key (`CN=Done Launcher`, cert SHA-256
`9c888749…2141`, permissions unchanged), SHA-256
`4054ccdf56935be0ef450ffcf96b8ffdb483f264f10c3e8f7c03ff2a246bcf86`,
versionCode 3 / versionName 1.0.1 (not tagged/released). Phone pass hygiene:
recorded TECNO colour target `com.android.server.accessibility/Daltonizer` /
mode 1, cleared target, confirmed daltonizer 0, raised timeout `30000` →
`3600000`, restored both at session end (target/mode back, timeout 30000).
**Backup note:** attempted `adb backup` before install; Done has
`allowBackup=false`, so the archive was 47 bytes/empty (no settings exported —
misdescribed as a backup at the time; lesson: check before claiming). Safety
was in-place signed update over the prior release (same cert, data preserved)
plus saved old APK `/tmp/opencode/phone-done-base.apk` (SHA-256
`91027680dbeff702505859063d9af3b77b56dfa74d2ba059bd862cb7838085ec`) for
rollback. Installed `adb install -r` on the TECNO KJ6 (Android 13 / API 33)
with existing data intact; launched Done and opened the drawer: new build runs
and shows `All apps · New · Games · Chinese` chips (custom categories
preserved). Only the drawer/chip presence was observed on the phone; keyboard
button, rail tap/drag, cards and gesture-nav were not exercised there.

## Decision — schema v8 round: Review after, A–Z rail polish, Turn off confirm (2026-12-26)

Owner-approved polish after two web grills (Claude build + Qwen/DeepSeek
domain; reports reconciled locally below). **What we build:** (1) `Review
after` presets 30/60/90 days (default 60) in Review apps, shown only when
review is on with Usage access, re-evaluating stored data only; new-app
threshold stays 30 days, grace/snooze/hidden re-check/throttle/gap guard stay
fixed; `Turn off` keeps the threshold preference. (2) A–Z rail: slot-based
equal spacing with touch mapping to drawn letters and skipped buckets reachable
between them; 48dp tonal letter preview while pressing/dragging using existing
`OrionContainer` token inside the reserved gutter; rail waits for the
Auto-keyboard first attempt and hides while IME is visible (not gated on the
raw setting, so default users keep the rail when the keyboard is down); new
`Alphabet index` toggle (default on) in Settings › Apps and the drawer settings
card; `#` description becomes `Other names`; every bucket exposed semantically
and preview hidden from accessibility; fixed-dp rail/preview exception
documented. (3) `Turn off` confirmation dialog (`Turn off Review apps?` /
records and snoozes deleted, hidden apps stay hidden and won't be checked
again). Schema v8 additive keys `review_threshold_days` (guarded read,
whitelist `{30,60,90}` else 60) and `drawer_alphabet_index` (guarded read,
default true); v7→v8 migration writes only `schema_version=8`; eviction keeps
timer entries first then oldest `lastUsedAt`. **Deliberately left out:**
custom day values (presets only), changing the 62-day usage window, changing
the 72h gap guard, new colours/dependencies/instrumented tests, and FigCraft
board (metrics settled in code with existing tokens). **Overruled / adjusted:**
domain #1 + build #17 (hide rail on raw Auto keyboard setting would make it
invisible by default and break hardware-keyboard users) → attempt-window + IME
gating; build #3 (lazy schema stamp) → keep repo's existing eager migration
pattern; domain #14 (scale preview letter) → fixed-dp rail/preview exception to
avoid clipping at 200% × 1.4; domain #3 (usage copy) already updated in working
tree; build #6 cap eviction implemented as timer-first/oldest-lastUsed; build
#13 race already guarded by `if (!reviewEnabled) return@launch` after the IO
sample. **Docs updated:** `docs/v2-persistence.md`, `docs/strings-v2.md`,
`GLOSSARY.md`, `README.md`, this section. **Verification:** green gate passed
(102 JVM tests, lint 0 errors / 10 pre-existing warnings); signed release test
APK built (`CN=Done Launcher`, cert SHA-256 `9c888749…2141`, permissions
unchanged, SHA-256 `9df456b6193002733dc56815982b1db54c5e950d410f5871e9a07cca14609b3f`,
versionCode 3 / 1.0.1) and installed over the owner's phone build 2026-12-26
23:11 (data preserved: Home FlClash/ClevCalc/WeChat, review warm-up intact;
drawer rail shows `Other names` and equal 61px label top gaps; hygiene
recorded `Daltonizer`/mode 1, cleared/restored and timeout 30000→3600000→30000).
Remaining pending baseline debt: API 28/36 emulator smoke, 320dp/200% and 800dp
canaries, Y/Z before/after cropped screenshot kept, and refreshed drawer
screenshots; no release/tag/push.

## Open for next thread — proposal queue (2026-12-26)

### 1. Drawer round + schema v8 follow-up (New chip, keyboard button, A–Z rail)

Implemented 2026-12-26; signed test build pushed to owner's phone 2026-12-26
in place (data preserved; drawer chips observed; schema v8 build installed
23:11 / SHA-256 `9df456b6…09b3f`, phone rail shows `Other names` and equal
label gaps). See decision sections above. Pending release QA: keyboard pass at
1.0/2.0 (IME show/Back/re-show, Auto keyboard on/off, action and settings
cards), 320dp/200% canary on API 28+35 (chip row with New, rail letters,
letter preview, keyboard button, Review after/Turn off dialogs), 800dp
landscape, `zh-CN`/`en-US` locale check, insets API 35/36, physical-phone
gesture-nav pass for the bottom-right controls, cropped Y/Z before/after
screenshot, and refresh drawer store screenshots before any tag. No
tag/release without explicit owner ask.

### 2. Notes follow-ups (owner feedback 2026-12-26)

- Fixed: keyboard pan/collapse on `Write a note` (manifest `adjustResize`);
  display order now oldest-first active then oldest-first done.
- `Delete done notes` explained (double-tap marks done; overflow bulk-deletes
  done notes). Owner has not yet asked to rename/remove the done concept; do
  not change its contract without a dated owner decision.
- If more Notes "broken parts" are reported: reproduce on device first with
  exact flow/version/logcat, record dated defect, then targeted tests +
  screenshots per policy. No further unreproduced Notes changes queued.

### 3. Other outstanding items

- Final release QA for the unreleased source: API 28 full review-flow smoke,
  800dp landscape canary, owner phone pass on the rebuilt APKs, screenshot
  refresh for changed screens (including marketing/README if needed), then
  version bump + release record + tag/release only with explicit owner ask.
- Open logged item 4 (app-wide smoothness/transitions beyond Settings switch)
  still has no plan.
- Home 320dp/200% role-hint-banner 5-slot rail clipping is follow-up layout
  debt.
- Store channels: Zapstore is live (2026-12-27); Orion #5556 was withdrawn;
  F-Droid and Play remain parked until owner reopens.
- 2026-12-26 changes are committed locally only (see `git log`); origin/main
  is still behind (docs/plan/mockups + this release-candidate code not pushed)
  — push only with explicit owner permission.

## Decision — owner issues #1–#4 (2026-12-28, implemented)

Owner reported four problems logged as issues #1–#4 and ran two web grills
(Claude build + DeepSeek/Qwen domain); reports were fact-checked locally and
reconciled. **What we build:** (1) Home alignment previews use one shared
`HomeContent` layout with real `HomeScreen` (no duplicate mock): a live scaled
pure-black phone-proportioned canvas inside the existing 24dp `#111111` tile,
derived from the real window aspect, font scale and Home insets (no status-bar
icons, RoleHint, lock hint or star prompt drawn), non-interactive/decorative,
one accessible option node per alignment (`Left/Center/Right layout`, selected
state). (2) Drawer app long-press card gains `Add to Home screen` as the first
action: appends to the end of Home (max 5), disabled muted `On Home` when
already present, disabled + `Home is full (5 apps). Remove one to add this.`
when full, toasts `%1$s added to Home.` and stays in the drawer; controller
`addHomeApp` persists through existing home-apps cleanup. (3) New chip window
becomes configurable in Settings › Apps › `New apps window`: presets 6h/12h/
1d/2d/3d/7d + `Custom…` hours 1–168, default 48h, stored as `new_window_hours`
(schema v9), applies immediately/retroactively; drawer membership evaluates
live (ticker sleeps to next expiry boundary or 60s) instead of one-shot
`remember`; firstInstallTime bug to diagnose on the phone before changing
logic (the 48h constant is present in the shipped build; likely reinstall/
restore reset or stale build/misread). (4) Review `Review after` keeps
30/60/90 presets and gains `Custom…` days 7–365 (default 60, same key widened,
schema v9); custom value applies to last-used/no-opens-seen only — fixed
7-day grace, 30-day new-app tier, 30-day snooze/hidden re-check, 62-day usage
window, 72h gap guard and 6h throttle stay fixed. **Deliberately left out:**
bitmap/screenshot preview, removing fixed grace/new-app/snooze tiers, a
visible Review test button, new permissions/dependencies, drawer removal
action, store/release actions. **Overruled / adjusted:** domain fixed-dp
preview exception → preserve real font scale so wrapping/ellipsis are
truthful; domain status-bar-free → apply real inset padding but draw no OS
icons; domain New default 24h/presets only → keep 48h default and offer custom
hours (owner asked for any user value with a cap); domain Review custom below
7 days → min 7 days so the fixed grace cannot contradict the setting; build
already-on-Home `Remove from Home` → muted `On Home` (avoid duplicate removal
path); build `no toast` → `%1$s added to Home.` confirmation. **Reversals
recorded:** 2026-12-26 “no persisted keys/Settings rows” for the New chip and
schema v8 “presets only / no custom day values” for Review are superseded by
owner instruction; schema v9 carries both additive changes. **Docs/strings
updated:** strings.xml, docs/strings-v2.md, GLOSSARY.md, docs/v2-persistence.md
(this schema v9), this section. **Verification:** green gate passed 2026-12-28
(`./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`: 106 JVM
tests, 0 failures, lint 0 errors / 10 pre-existing warnings, debug APK built);
signed release APK built and verified (`CN=Done Launcher`, SHA-256
`1154ae99…b10df0`) and sideloaded by the owner. **Owner phone pass
2026-12-28:** all four fixes confirmed working on the phone. Review custom
interval could not be confirmed surfacing rows because the minimum is 7 days
and the fixed grace (enabled 2026-12-26 → ends ~2027-01-02) has not elapsed;
JVM injected-clock tests cover New/Review boundaries and schema v9 guards.
Follow-up: re-check Review surfacing after 2027-01-02 with `Review after` = 7
days. Issues #1–#4 closed as completed. Not tagged/released/pushed.
