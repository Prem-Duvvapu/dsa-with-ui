# Implementation log

## 2026-09-23 — reconcile the implementation baseline

Implementation started from local `6faea6f`, but fetching GitHub found five newer merged changes through `2b6b709`. They were incorporated before redesign code changes. This baseline update supersedes the earlier source observations wherever they conflict; the product goals and feature-preservation requirement remain unchanged.

Important changes in the current baseline:

- The README now reports 431 problems, not 433. The live API count is still to be measured in the browser audit.
- The home route is already a dashboard with Continue, today's pick, watched progress, streak, and a starred review queue. The new library must preserve those entry points.
- There are 17 renderer keys and 16 distinct renderer components/variants. String, Window, SearchSpace, and PriorityQueue now have dedicated renderers. Only Bits shares ArrayCanvas. Preserve these new renderers.
- Code already appears alongside the desktop canvas. The fixed viewport, narrow persistent sidebar, compact controls, and on-demand bottom-row height remain redesign targets. Mobile defaults were recently fixed; preserve that improvement.
- Theme selection, a command palette, problem statements, curriculum navigation, keyboard help, welcome/tour guidance, watched/starred progress, saved input presets, alternate-case execution, comparison, code anchor coverage, and shareable input/step URLs now exist.
- Input and step restoration from URLs is an existing capability. Earlier plan passages deferring custom-run sharing are superseded: preserve it and add the learning-view query without removing input/step parameters.
- The backend legacy controllers are retired. This frontend redesign must not restore or depend on them.

### Additional preservation obligations

| ID | Capability | Destination and acceptance |
| --- | --- | --- |
| F26 | Dashboard Continue, daily pick, watched count, streak, starred review | Compact library return-learning section; keep existing storage and daily-selection logic |
| F27 | Watched/starred progress | Library filters/indicators and problem header; opening a problem alone must not mark it watched |
| F28 | Curriculum previous/next navigation | Problem context section; preserve authored ordering and watched markers |
| F29 | Problem statement and examples | Readable disclosure above the workspace; retain all available content |
| F30 | Alternate case and saved input presets | Input editor; load-and-run still works, and displayed draft matches the loaded preset |
| F31 | Other-case comparison | Execution history/comparison section; preserve authoritative second trace and failure states |
| F32 | Shareable input/step URLs and copy link | Existing URL contract retained alongside the new view parameter; refresh restores the custom run and selected step |
| F33 | Source anchor coverage | Code walkthrough; covered and uncovered branches remain inspectable |
| F34 | Welcome, guided tour, shortcut help | Adapt guidance and tour targets to new layout; preserve replay/help access |
| F35 | Extended media-player shortcuts and persisted speed | Workspace controls; preserve J/K/L, comma/period, Home/End, speed keys without stealing tab/dialog interactions |

These features are already implemented upstream; they are not new scope or optional enhancements. Inventory/release references to F01–F25 now mean F01–F35.

### Delivery record

- Planning package committed and reconciled with current upstream. Only documentation changes relative to `2b6b709` are included in the first PR.
- Initial tests/build began against the older checkout; those results are not the current baseline. Current-baseline checks and browser audit are in progress and will be recorded separately.
- Further work proceeds in medium-sized PRs, one merged change at a time, as requested by the user.

## 2026-09-23 — library implementation batch

- Planning merged as PR #144 (`b57044f`). Implementation branch: `feat/algorithm-library`.
- Live API audit: 431 catalogued, 431 traced, zero duplicate IDs and zero orphaned tracers.
- Baseline frontend: 61 files / 467 tests passed; production build passed.
- Added a naturally scrolling library with URL-backed search, category/difficulty/progress/runnable filters, incremental results beyond 50, recent searches and return-scroll restoration.
- Preserved Continue, daily pick, watched progress, streak and starred review in a learning disclosure. Existing theme/progress storage remains compatible.
- Extracted shared catalogue loading, cancellation, deduplication and retry; navigation between library and problem no longer fetches the entire catalogue again. Offline samples remain explicitly labeled; no execution is fabricated.
- Added shared header/page styles. Existing problem workspace remains in place; this batch does not claim R2–R4 completion or a completed problem switcher.
- Initial implementation verification: 62 files / 472 frontend tests passed and production build passed. A later parallel local rerun under heavy CPU load had four App integration failures; focused rerun and PR CI must pass before merge. Local backend rerun was terminated (exit 143), so no successful backend result is claimed for that attempt.
- Real-backend browser checks: light/dark at 320, 390, 768, 1366 and 1440px; no horizontal page overflow or page errors. Load-more to 100, search, open and Back preserved query state. Browser artifacts are local in `/tmp/dsa-ui-review` (not permanent release assets).
- Visual review shortened the hero: first result moved from y840 to y703 at 1366×768. Small-screen filters still require scrolling; further mobile refinement belongs to the responsive pass.
- R1 catalogue/library work is implemented and awaiting PR checks/merge; comprehensive accessibility and renderer coverage remain pending.

## 2026-09-29 — P0 baseline and reference design

```text
Package / status: P0 — review (docs-only PR)
Base commit / branch / PR / merge commit: 82f2808 / docs/ui-revamp-p0-baseline / (this PR) / —
Learner outcome and exact behavior changed: none. No product code changes. Adds the authoritative
  handoff and tracker, records the fresh baseline, and adds REFERENCE_DESIGN.md with decisions D1–D10.
F-IDs and renderer/input cases covered: F01–F35 each have an owner package and destination in
  REVAMP_TRACKER.md; 17 registry keys and 7 input types have representatives chosen from the live
  catalogue.
Automated commands, results and failure investigation:
  npx vitest run  → 62 files / 472 tests passed (51s in the Linux worktree; 10m23s on /mnt/c, same result)
  npx vite build  → JS 347.59 kB (108.38 kB gzip), CSS 89.92 kB (16.17 kB gzip)
  mvn -B test     → 7,784 run, 0 failures, 0 errors, 511 skipped
  GET /api/problems/stats → 431 catalogued / 431 traced / 0 untraced / no duplicates / no orphans
Browser, viewport, theme, real backend vs fixture: Chromium (Playwright 1.63.0), 390×844 and 1366×768,
  light and dark, real Spring backend on 8923 and Vite on 5180.
Screenshots/artifacts and measurements: docs/ui-revamp/evidence/p0/*.jpg (6 of the 16 captures) and
  measurements.json. The library search is at y491 (1366) and y549 (390), against targets of ≤360 and
  ≤320. The desktop stage is 705×223 (Array) and 705×359 (Graph). There is no horizontal overflow and
  no console errors.
  A probe confirmed B1–B4: an unknown id redirects to Two Sum; the custom-run echo is stale; the draft
  is lost when the editor remounts; a rejected input is written into the URL.
Known limitations / blocked checks: the reference layouts are annotated wireframes, not code
  prototypes (the first real slice is P3). No second browser engine has been checked. Nothing about
  accessibility has been verified yet.
Rollback boundary: revert this docs-only commit.
Next unblocked package: P1 session/input/sharing correctness.
```

## 2026-09-29 — P1 session, input and sharing correctness

```text
Package / status: P1 — review
Base commit / branch / PR / merge commit: bc9829f / fix/ui-revamp-p1-session / (this PR) / —
Learner outcome and exact behavior changed:
  - What is on screen, the "Running on" line, the editor and the share link now describe the same
    run. A custom run updates the echo; the draft survives the editor closing; Load (preset) and
    Other case show what they ran; "Changes not run" marks a draft that differs from the run.
  - Only a successful run changes the link. A 400 keeps the run and the URL, lists the field
    errors in a focused summary, and keeps per-field messages. A network, malformed, empty,
    untraced or rate-limited rerun keeps the previous result, labelled "Previous result shown.
    The new run failed: …", with Retry (the failed submission) and Dismiss.
  - Shared links: the input runs before the step is restored, and nothing is mirrored into the
    URL until then. An out-of-range step and a rejected input are explained and removed from the
    URL. Inputs too large for a link are not encoded, and this is labelled.
  - An unknown /problem/:id shows "No algorithm called …" with a library link. Nothing else runs.
  - A truncated or offline-sample run no longer marks a problem watched. Unknown ids are no longer
    recorded as the last visited problem. A hidden tab pauses playback.
  - Architecture: useTrace commits a run atomically (tagged with its problem id) and returns an
    explicit outcome. useInputDraft and useProblemSession own the draft and restoration above the
    views. useShareableView is the single merging writer of step/input/view. InputPanel is
    controlled.
F-IDs and renderer/input cases covered: F06, F08, F09, F10, F11 (summary), F21, F22 (watched),
  F30, F32. No renderer changes.
Automated commands, results and failure investigation:
  RED first: the 39 new cases run against bc9829f → 29 failed (B1–B7 behaviours).
  npx vitest run → 64 files / 507 tests passed (baseline 472, +35).
  Seven existing integration tests opened /problem/two-sum against catalogues that do not contain
  it, and had passed only via the unknown-id redirect. They now open their own problem id; their
  assertions are unchanged. One useTrace assertion ("malformed rerun clears steps") now asserts
  the handoff's retained-and-labelled behaviour instead.
  npx vite build → JS 354.46 kB (110.98 kB gzip, +2.4% vs P0); CSS 91.53 kB (16.43 kB gzip).
Browser, viewport, theme, real backend vs fixture: Chromium (Playwright 1.63) at 1366×768 against
  the real backend, using docs/ui-revamp/evidence/p1/session-probe.cjs.
Screenshots/artifacts and measurements: evidence/p1/p1-notfound.jpg, p1-badlink.jpg; probe output
  recorded in REVAMP_TRACKER.md (browser evidence table).
Known limitations / blocked checks: the old fixed-height shell still squeezes the canvas when the
  editor and a notice are both open (baseline behaviour; P3 replaces the shell). The network-failure
  label was verified with fixtures only; the real backend was not taken down. `view` is carried in
  the URL but has no UI until P4.
Rollback boundary: revert the P1 squash commit; no storage keys or API contracts changed.
Next unblocked package: P2 foundations and library refinement.
```

## 2026-09-29 — P2 foundations and library refinement

```text
Package / status: P2 — review
Base commit / branch / PR / merge commit: 748b489 / feat/ui-revamp-p2-library / (this PR) / —
Learner outcome and exact behavior changed:
  - The library opens on a single heading and one sentence, then the progress line, which carries a
    visible "Continue: <title>" link when a last-visited problem exists. After that come the "Your
    learning" disclosure (with an explicit ▸ glyph) and the search. The illustration and the duplicate
    "Browse" jump are gone.
  - Phones: the search, the "Filters (N)" disclosure and the result count are visible without
    scrolling; the disclosure holds the same controls as desktop. Active filters show on every width
    as removable chips.
  - Scoped clearing: "Clear filters" keeps the query, the × clears only the search, and the empty
    state offers "Clear search and filters".
  - Load more announces "Showing X of Y" (role=status). When it removes itself, focus lands on the
    first new row instead of <body>.
  - Catalogue states: an offline sample says it is a sample ("browsing only"); a failed refresh of a
    live list keeps the list and says so; retry refetches only /api/problems.
  - Fixed: typing quickly into the search dropped characters ("binary search tree" became q=e).
    Cause: router navigations render in transitions, and URL state was being read during render.
    The new useLatestSearchParams keeps a synchronous copy and adopts only committed external
    navigation. useShareableView uses the same hook.
  - Foundations: spacing, width, type, target and focus tokens, plus the owner concept's chrome
    palette (paper, cards, forest-green accent) in all three theme declarations. Dashboard.module.css
    is deleted (no consumer).
  - The owner's playground-concept.png is committed and recorded in REFERENCE_DESIGN.md as the P3/P4
    visual target, with honesty adaptations.
F-IDs and renderer/input cases covered: F01, F02 (library), F03, F04, F07, F25 (tokens), F26, F27.
Automated commands, results and failure investigation:
  RED first: of the 14 new library/provider cases, 8 failed on 748b489 (chips, scoped clear,
  disclosure, load-more focus, Continue link, sample label, retained live list, source label). The
  other 6 guard behaviour that was already correct and are recorded as coverage, not as fixes.
  The palette guard failed on the first dark accent (too close to --settled); the accent was adjusted.
  npx vitest run → 65 files / 524 tests passed.
  npx vite build → JS 356.01 kB (111.39 kB gzip, +2.8% vs P0), CSS 93.22 kB.
Browser, viewport, theme, real backend vs fixture: Chromium 1.63 at 320×568, 390×844, 768×1024,
  1366×768 and 1440×900, light and dark, real backend.
Screenshots/artifacts and measurements: evidence/p2/*.jpg. Search top is y280 at 1366 (gate ≤360;
  P0 was y491) and y287 at 390 (gate ≤320; P0 was y549). The first result row (456–534) is fully
  visible at 1366×768. No horizontal overflow and 0 errors in any capture. The P1 session probe was
  re-run on the new adapter and passes.
Known limitations / blocked checks: no second browser engine; no screen-reader pass. The typing race
  cannot be reproduced in jsdom (act() flushes transitions), so the browser probe is the evidence and
  the unit tests cover the merge/adopt contract. The workspace (App) has not been restyled yet; it
  picks up the new page tokens only where it already used them.
Rollback boundary: revert the P2 squash commit; storage keys unchanged.
Next unblocked package: P3 session-backed shell and Playground reference slice, to playground-concept.png.
```

## 2026-09-29/30 — Independent review of P0–P2 and its fixes

```text
Package / status: P1/P2 hardening — #149 merged (de94c1c); follow-ups in review
Base commit / branch / PR / merge commit: 3db06a5 / fix/ui-revamp-session-review / #149 / de94c1c;
  de94c1c / fix/ui-revamp-review-followups / (this PR) / —
Learner outcome and exact behavior changed:
  #149 (review findings 1–8):
  - A shared link no longer leaks into the next problem: its input ran on the problem opened via
    Previous/Next.
  - A page left while its run was pending no longer navigates back when the run finishes.
  - Edits typed while a link restores are kept; the link's values are seeded into the draft first.
  - A newer submission cancels restoration cleanly.
  - A new link to the same problem restores its input and step, or reruns the defaults.
  - An unreadable input, or a step with no run to restore into, is explained.
  - The render that switches problems never shows the previous run.
  Follow-ups (findings 9–10):
  - Field, select and button borders use --control-border (≥3:1).
  - Filter chips and recent searches are 44px tall.
  - The tracker is reconciled.
F-IDs and renderer/input cases covered: F02–F04 (library controls), F06, F09, F21, F22, F32.
Automated commands, results and failure investigation:
  #149: 12 of 13 new cases failed on 3db06a5 (the #1 case POSTed {n:7} to the next problem, exactly as
  reported). 67 files / 537 tests passed. One lifecycle assertion waits for the router's URL transition.
  Follow-ups: the new palette guard and the 44px CSS guard fail with the stylesheets reverted and pass
  with the change. The disclosure-hide guard already passed; it is a guard, not a fix. The "starts at
  the top" test was renamed to what it actually proves.
Browser, viewport, theme, real backend vs fixture: Chromium 1.63, real backend.
  evidence/review-probe.cjs → review #1, #9 and #10 verified; library audit and session probe unchanged.
Screenshots/artifacts and measurements: see REVAMP_TRACKER.md browser table ("Review follow-ups").
Known limitations / blocked checks:
  - Review #2 (leave mid-run) and #3 (edit during restore) are verified in jsdom integration tests only.
  - No second engine and no screen reader.
  - The workspace (old App shell) controls do not yet use --control-border; that happens in P3.
Rollback boundary: revert this PR's squash commit, and/or #149's.
Next unblocked package: P3.
```

## 2026-09-30 — P3 session-backed workspace and Playground reference slice

```text
Package / status: P3 — review (behind the dsa-ui:workspace flag; the public page is unchanged)
Base commit / branch / PR / merge commit: b9f114e / feat/ui-revamp-p3-workspace / (this PR) / —
Learner outcome and exact behavior changed (flag on only):
  - A new problem page built to playground-concept.png: header with All algorithms · Switch problem
    (opens the existing palette) · Help · theme, and a labelled Menu on phones. Context: breadcrumb,
    title, one-line summary (first sentence of the real description; hidden on phones), difficulty,
    star, watched. "Problem & examples" holds the full statement and the original problem's
    constraints, labelled apart from visualizer limits. Previous/Next follow the authored section.
  - A sticky rail of manual-activation tabs (Playground / Code walkthrough / Analysis) with roving
    tabindex. The view lives in ?view and pauses playback on change.
  - Playground card: stage title by diagram family, Edit input (scrolls to and focuses the editor
    heading), Show code; run/link/offline/truncated notices; stage sized by family (360/440px desktop,
    300/340px phone); companions stack on phones; "Current step" narration panel; transport with
    Restart / Previous / Play / Next, seek and Speed. Then "Input used" with Changes-not-run and Copy
    link; the "Try your own input" card (InputPanel section variant: fields first, visible-text
    actions); Execution history (capture strip, same exclusions) and Compare other case.
  - Code walkthrough and Analysis are real panels reusing CodeViewer and MemoryComplexityCard, sharing
    the same narration and transport. The split and the analysis layout are P4.
  - Global player keys no longer act on keys a tab list or dialog already handled.
F-IDs and renderer/input cases covered: F12, F14, F15 (Array, Graph, DpTable), F16 (queue), F17 (capture in
  history), F18/F19/F20 (basic panels), F24 (views), F27, F28, F29, F32 (view param), F34 (help,
  welcome, tour reused). INT, INT_ARRAY, STRING and GRAPH editors exercised in the journey.
Automated commands, results and failure investigation:
  npx vitest run → 68 files / 553 tests passed. 14 new workspace tests (flag gating, context,
  titles, not-found, cross-view continuity with no extra execution, view link restore, tab keys
  not stepping, tabpanel labelling, Edit input focus, run-success/rejection focus, visible-text
  action names, spatial stage family, registry coverage of stage sizes, watched at the last step).
  One full run failed an App.lifecycle case while the browser audit ran concurrently; it passed 3/3
  in isolation and on a clean full rerun (load-related, as in RCA-053).
  npx vite build → JS 378.57 kB (117.74 kB gzip, +5.0% vs P2; both shells ship until P4 retires the old one).
Browser, viewport, theme, real backend vs fixture: Chromium 1.63, real backend, 320/390/1366, both themes.
Screenshots/artifacts and measurements: evidence/p3/*.jpg; REVAMP_TRACKER.md P3 row.
Known limitations / blocked checks:
  - The stage starts at y389 at 1366×768 (target ~280), a documented exception kept for the owner's
    hierarchy.
  - Legends are still the generic five keys; WindowCanvas cells are still small. Both are P7.
  - No Focus mode yet (P5); the tour still points at some old anchors (P5); no split view yet (P4).
  - No second engine and no screen reader.
Rollback boundary: revert the P3 squash commit, or clear the flag.
Next unblocked package: P4 (Code split, Analysis layout, activation as the default route).
```

## 2026-09-30 — P4a Code walkthrough and Analysis (behind the flag)

```text
Package / status: P4a — review; P4b (default route, retire the old shell) follows
Base commit / branch / PR / merge commit: b0da81f / feat/ui-revamp-p4a-code-analysis / (this PR) / —
Learner outcome and exact behavior changed (flag on):
  - Code walkthrough shows the diagram and the source side by side when the MEASURED container fits
    480px + 360px + 24px (not a viewport breakpoint). The separator (role=separator, aria-valuenow/
    valuetext) resizes by pointer or keyboard (←/→ 5%, Home/End bounds 45–70%, Enter or double-click
    resets to 60%). The ratio persists as dsa-ui:codeSplit {v:1, ratio}, clamped on read; an unknown
    version falls back.
  - Narrower containers get Diagram / Source subviews with the same narration, controls and step.
  - Source at 14px, scrolling on both axes inside its own pane. Follow execution keeps the active line
    in view; wheel, touch or scroll keys suspend it; "Return to active line" restores it. Scroll
    position and follow state survive view changes and reset per problem.
  - Analysis: reading columns. Variables are shown in full, with null and empty stated explicitly and
    long values behind a disclosure. The call stack shows its order and marks the current frame.
    Containers show Front/Back or Top. Complexity comes from the backend and reads "unavailable" when
    missing. Sections appear only if the run uses the structure. A Graph, Grid or Array run's
    container reads as its queue, matching canvas/companions.js.
F-IDs and renderer/input cases covered: F12 (shared transport), F18, F19, F20, F24, F33 (unreached badge
  kept in the source header).
Automated commands, results and failure investigation:
  11 new cases in CodeAnalysis.test.jsx. The first 10 FAILED against the P3 workspace (stashed) and
  pass now. The 11th (run-level presence and graph-queue semantics) came from browser evidence: BFS
  showed an empty call stack and an unlabelled queue.
  npx vitest run → 69 files / 564 tests passed. npx vite build → JS 387.74 kB (121.16 kB gzip).
Browser, viewport, theme, real backend vs fixture: Chromium 1.63, real backend, 1366×768 and 390×844.
Screenshots/artifacts and measurements: evidence/p4/*.jpg; REVAMP_TRACKER.md P4a row.
Known limitations / blocked checks:
  - In full-page Playwright captures the fixed skip link can appear. In the live page it is hidden
    (top −66px) until focused.
  - The split has not been checked with a second engine or at 200% zoom (P8).
Rollback boundary: revert the P4a squash commit; the flag keeps it off the public page.
Next unblocked package: P4b.
```

## 2026-09-30 — P4b the workspace becomes the problem page

```text
Package / status: P4b — review (P4 gate: see below)
Base commit / branch / PR / merge commit: ce99754 / feat/ui-revamp-p4b-activate / (this PR) / —
Learner outcome and exact behavior changed:
  - /problem/:id renders the new workspace for everyone. The dsa-ui:workspace flag, App.jsx and
    App.module.css are removed; two public interfaces are never kept.
  - Parity added for the retired shell:
    - a catalogue-failure notice with "Retry loading the catalogue" (the switcher and curriculum depend on it)
    - a guided tour rewritten for the new anchors (switcher, view rail, canvas, controls, input used,
      editor, history, theme), started from Help ("Take the guided tour", above 768px as before) or
      from the welcome screen
    - shortcut help reworded for the switcher
  - Robustness: the Edit input scroll no longer throws where scrollIntoView is unavailable.
P4 gate:
  all three views show one run/step (journey: 0 extra executions) · all seven input contracts reachable
  through the unchanged InputPanel editors · direct links, the view/step/input link and Back work ·
  nothing is stranded in the old shell. Old surfaces and their new homes:
    sidebar → library + switcher
    header badge → switcher search
    code toggle → Code walkthrough
    memory/complexity → Analysis
    mobile tab card → views
    breadcrumb/SectionNav/statement → context header
    Controls copy link → Input used row
    speed buttons → Speed menu
    LiveTraceTicker → narration live region
Automated commands, results and failure investigation:
  App.integration.test.jsx (≈60 cases) ported case by case to workspace/Workspace.integration.test.jsx
  (45 tests, parameterised where the old ones repeated). Every behavioural assertion is kept and reaches
  the feature at its new location; the retired UI's own mechanics (sidebar drawer, backdrop, header
  badge) are replaced by tests of their successors (phone Menu → switcher, switcher search).
  App.session and App.lifecycle moved to workspace/*.integration.test.jsx against the workspace; only
  selectors changed ("Run input"; editor remount via a view switch instead of "Done editing").
  AppRouter.test mocks the workspace instead of App.
  npx vitest run → 69 files / 560 tests passed.
  npx vite build → JS 337.29 kB (106.91 kB gzip), now BELOW the P0 baseline (108.38 kB) with the old
  shell gone.
Browser, viewport, theme, real backend vs fixture: Chromium 1.63, real backend, 320/390/1366, both themes, no flag.
Screenshots/artifacts and measurements: evidence/p4/p4b-*.jpg; REVAMP_TRACKER.md P4b row.
Known limitations / blocked checks:
  - Legacy leaf components are now unused except by their own unit tests, and are left for P9 cleanup:
    Header, Breadcrumb, SectionNav, ProblemStatement, Controls, LiveTraceTicker, Sidebar, SearchBox,
    MemoryComplexityCard, useLayoutPreferences, the InputPanel 'panel' variant, App.test.jsx.
  - README still describes the old layout (P9).
  - Focus mode and switcher upgrades are P5; history paging and completion are P6.
Rollback boundary: revert the P4b squash commit (restores App.jsx and the flag route).
Next unblocked package: P5 switching, focus and guidance.
```

## 2026-10-01 — Remediating docs/ui-revamp/INDEPENDENT_REVIEW_DB8683B.md

```text
Package / status: review remediation — #155 merged (d40b9cb: B1, B2, B3, S1, S2, S3, S4); this PR: S5, S6
  and a browser-found identity defect; S7, S8, migration-assertion restoration and N1–N3 dispositions
  remain
Learner outcome and exact behavior changed:
  #155:
    - A same-page navigation retires an in-flight submission.
    - A link that cannot be run keeps and re-points to the custom run on screen, and says so.
    - Every same-page navigation applies its own step.
    - No queue/stack claims for Graph, Grid or Array containers, in Analysis or in the companion pane.
    - Explicit shortcut ownership: dialogs, the source pane, the separator, defaultPrevented.
    - A subview change pauses.
    - Source memory keeps both axes and is tagged by problem.
  This PR:
    - The separator drags with pointer capture (no window listeners; release, cancel and lost capture
      all end it).
    - The separator applies and announces the ratio the pane minimums allow at the measured width.
    - The separator line uses --control-border, with a 44px hit area.
    - <main> stays the landmark; the tabs control the labelled tabpanel; the roving tab stop follows
      focus.
    - URL identity now includes path and query as well as location.key.
Automated commands, results and failure investigation:
  RED first: 16 cases on db8683b for #155; 5 for S5/S6 (separator listeners, cancel, geometry; main
  landmark/tabpanel; roving focus); 1 for the shared-key identity (low-level Router harness).
  Two older separator tests asserted 70% at a 1200px container, where the pane minimums allow only
  69%; they now use a 1500px container. The geometry case covers the cap.
  npx vitest run → 70 files / 586 tests passed; npx vite build passed.
Browser, viewport, theme, real backend vs fixture: Chromium 1.63, real backend, a POST held via a
  Playwright route, 1366/1000/390 px. Results are in REVAMP_TRACKER.md ("Review db8683b fixes").
  The first browser run of B1 FAILED although jsdom passed: the browser gives page-load history entries
  the key "default", so a navigation between two such entries was invisible. Fixed and re-verified (the
  POST is aborted and the default stays).
Known limitations / blocked checks: S7 and S8 open. Precise queue/stack labels need a backend
  containerKind field. Owner-requested full statements are scheduled after S5–S8. Owner-supplied DFS
  code for num-provinces is queued as its own tracer PR. No second engine; no screen reader.
Rollback boundary: revert this PR's squash commit.
```

## 2026-10-01 — Review db8683b: S7, S8, migration assertions, notes (remediation complete)

Historical disposition: the subsequent re-audit found R1 (horizontal source arrows) and
R2 (failed-link notices without a run). Their fixes and current evidence are recorded below.

```text
Package / status: review remediation — complete with this PR (after #155, #156)
Dispositions (INDEPENDENT_REVIEW_DB8683B.md):
  B1 fixed (#155, plus #156 for page-load key collisions)    B2 fixed (#155)    B3 fixed (#155)
  S1 fixed (#155)   S2 fixed (#155)   S3 fixed (#155)   S4 fixed (#155)   S5 fixed (#156)   S6 fixed (#156)
  S7 fixed (this PR): load failures are a session-level alert in every view; a rejection that arrives while
     the editor is unmounted shows "Your input could not run" with "Fix it in the editor".
  S8 fixed (this PR): the not-found page renders the shared dialogs, so Help and Switch problem work.
  Weakened tests restored (this PR):
    - DP/Graph/Tree full-stage case asserts the DP table, one legend and one shell again (proven: it
      fails when DpTable is routed to ArrayCanvas).
    - The phone case opens Code and Analysis and checks the editor.
    - Merged-catalogue cardinality is asserted through the tour's stated total.
    - The session test asserts URL mirroring.
    - The tab-panel and CodeAnalysis gaps are covered by the S3–S6 tests.
  N1 deferred: y389 recorded as an unmet target pending owner acceptance; P8 experiment.
  N2 documented: single-writer rule in useLatestSearchParams.
  N3 deferred to P9: groupBySection, normalizeCategory and SearchBox (via the dead Sidebar) added to the
     cleanup list.
  Flaky case: the Lifecycle review-#1 URL wait is raised to 4s (same assertion); it failed twice under load.
Automated: 5 new S7/S8 cases failed before the fix (the Playground case was already correct and is a
  guard). npx vitest run → 71 files / 593 tests, passed twice consecutively. npx vite build passed.
Browser: Chromium against the real backend; see the REVAMP_TRACKER.md rows "Review db8683b fixes" and
  "Review db8683b S7/S8".
Remaining limits: no second engine, no screen reader, no 200% zoom pass. Precise queue/stack labels need
  a backend containerKind field.
Next: Number of Provinces DFS tracer (owner's code), then per-topic batches aligning code to the owner's
  solutions with own-words statements, then P5.
```

## Dark mode: one neutral, layered palette (owner request, after #160)

```text
Package / status: owner-requested theme pass — complete with this PR
Problem (measured before the change, evidence/dark-mode/before-*.png):
  - Three dark families were in use at once: body on --bg-page #090d16 (navy), the redesigned
    surfaces on --surface-page #0b1012 (green-black), and the canvas on --bench-fill/--canvas-* navy-slate.
  - Page and card were about 2% apart in lightness, so cards barely lifted off the page.
  - Idle graph nodes and edges were drawn in --bench-rule (a decorative hairline), so a #333-ish rim sat on a
    near-identical fill and the nodes nearly vanished.
  - No color-scheme was declared, so native checkboxes, selects and scrollbars rendered light in dark mode.
  - The welcome and tour primary buttons and the .btn focus ring were still violet (a third chrome hue).
  - Four modal scrims each hardcoded a navy rgba.
Change (index.css dark :root only, unless stated):
  - Neutral layered greys, LeetCode-style: page #1a1a1a, card #262626, well #202020, hairlines #333/#444.
  - Ink #e8e8e8 / #a8a8a8 / #8f8f8f.
  - Legacy --bg-*, --text-*, --border-* and the --canvas-* roles now alias the same family.
  - color-scheme: dark on :root, and light in both light declarations.
  - .btn-primary uses the one chrome accent (--accent / --accent-ink); .btn:focus-visible uses --focus-ring.
  - A --scrim token is defined in all three theme blocks and used by the four dialogs.
  - GraphCanvas: idle node rim and idle edge are --canvas-edge, and the visited rim is --bench-ink-dim, so
    untouched, reached and current stay distinct in both themes.
  - Light values are unchanged apart from the scrim (one value, previously 0.62–0.68).
Automated: designTokens.test.js (15/15, including every 4.5:1 ink role, the 3:1 control edge and the
  accent/settled separation) passes on the new values. npx vitest run → 71 files / 594 tests. vite build OK.
Browser: Chromium against the real backend.
  - Dark at 1440 and 390, light at 1440: library, Graph (step 5), DP table, Code walkthrough, welcome dialog.
  - Body is rgb(26,26,26) with color-scheme dark (light: rgb(238,241,244) with light).
  - Horizontal overflow is 0 on every page; no console or page errors.
  - Evidence: docs/ui-revamp/evidence/dark-mode/.
Not done: syntax colouring in the source pane (a feature, not a palette fix — offered separately); no
  second engine; no 200% zoom pass for this change.
```

## Syntax colouring in the source pane (owner request, after #161)

```text
Package / status: owner-requested — complete with this PR
Change:
  - code/highlightJava.js: a dependency-free Java tokenizer. It reads the whole source before splitting
    into lines, so block comments and text blocks spanning lines are coloured correctly.
  - CodeViewer renders keyword / type / string / number / comment tokens as spans. Plain runs stay text.
  - Five --syntax-* tokens are defined in all three theme blocks. Amber and green are deliberately not
    used: they mean "running now" and "resolved", and a coloured string or comment would compete with the
    execution highlight.
Guards:
  - highlightJava.test.js: the tokens re-join to the exact source. It also covers spanning comments and
    text blocks, a "//" inside a string, classification, and termination on unterminated input.
  - CodeViewer.test.jsx: rendered line text equals the source, and tokens carry their classes. Proven RED
    against the old CodeViewer.
  - designTokens.test.js: each syntax colour is ≥4.5:1 on the code ground (--bg-page) and on the active
    line (--probe-wash), in both themes. It caught the light comment colour at 4.08:1, which is now its
    own #5c6672.
  - The phone integration case asserts the source region's text (the line is now several spans).
Automated: npx vitest run → 72 files / 601 tests. vite build OK.
Browser: Chromium with the real backend; num-provinces and rotting-oranges code views; dark and light at
  1440, dark at 390. Keyword colour resolves per theme (rgb(130,170,255) / rgb(29,78,216)). Overflow 0, no
  errors. Evidence: docs/ui-revamp/evidence/syntax/.
```

## 2026-10-03 — Re-audit R1/R2 and test-strengthening follow-ups

```text
Package / status: implemented and verified in the fix/ui-revamp-reaudit change set
Base: ea5e579 (latest origin/main at start). Separate worktree: /home/prem/dsa-ui-audit-fixes.
R1: the focused source owns ArrowLeft/ArrowRight, preserves native horizontal scrolling,
  suspends following, and does not seek, change the shared URL, move focus or re-execute.
  The same arrows still step playback outside the source.
R2: link refusal describes an explicit committed-run state: custom, default, offline or none.
  No default-input claim for missing runs or unknown-input offline samples. A requested step
  with no run reports that it cannot be shown; it does not announce playback at step 1.
  The Analysis validation alert also makes no previous-run claim when no steps exist.
  Retained custom runs still restore their share identity; oversized inputs get the existing
  length notice rather than falsely claiming that the link identifies the retained run.
Test gaps: cancellation first proves a positive drag, then checks later moves are ignored;
  editor recovery now asserts focus. Existing migration assertions remain intact.
RED: 11/11 new R1/R2 cases fail against ea5e579 (two source directions; rejected/unreadable
  input with/without step, no run/offline sample; no-run Analysis validation alert).
GREEN: targeted 48/48; full frontend 72 files / 616 tests; production build passes.
Build: JS 343.74 kB / 109.23 kB gzip; CSS 97.75 kB / 17.65 kB gzip.
Browser: cached Playwright/Chromium, fixture API, light/dark, 1366x844 and 390x844, reduced
  motion. 40 checks pass; 0 page errors. Real native left/right scroll changes scrollLeft
  with step 3 and URL unchanged, focus retained and no extra GET/POST. Invalid links clear
  input/step parameters and show truthful no-run or offline notices. Recovery returns focus
  to the editor (StrictMode focuses its validation summary). Four source screenshots saved.
Evidence: docs/ui-revamp/evidence/reaudit/r1-r2-journey.cjs, results.json, source-*.png.
Limits: browser API fixtures, not real Java execution; backend unchanged and tests not rerun.
  No second browser engine, screen reader or 200% zoom pass. Stage y389, single URL writer
  enforcement and dead-code retirement remain the previously disclosed P8/P5/P9 work.
```

## Problem statements: Linked List and Stack & Queue (57 problems)

```text
Package / status: statements rollout, topic 1 of 8. Pilot: #159 (num-provinces).
Method:
  - Own-words statements. LeetCode, GfG and the owner's solutions-repo READMEs were used only as fact sources.
  - Every example is a real tracer run, and its answer was checked independently (by hand or by brute force).
  - Constraints are the original problem's, and only where certain; otherwise omitted.
  - Every GfG/takeUforward link was fetched or found by search. LeetCode numbers are public ids (the
    solutions-repo folder numbers are internal ids and differ).
Coverage: 57 of 61. Skipped because the tracer's final step holds no answer: intro-doubly-ll,
  clone-ll-random-pointer, min-stack, queue-stack-impl. A tracer change is needed before they can carry
  checked examples.
Defects found, not in any example:
  - InfixToPostfixTracer and InfixToPrefixTracer treat ^ as left-associative. A^B^C gives AB^C^ and ^^ABC,
    where ABC^^ and ^A^BC are correct. Fix to follow in its own PR.
  - flattening-ll is titled as GfG "Flattening a Linked List" but traces LeetCode 430 (multilevel doubly
    linked list). The statement describes what the tracer does; the catalogue/tracer mismatch is open
    for an owner decision.
Automated: StatementContractTest passes, re-running every example through TraceRunner.

## Problem statements: Binary Trees, BST and Tries (49 problems)

```text
Package / status: statements rollout, topic 2 of 8 (after #163). Same method and checks as #163.
Coverage: 49 of 56. Skipped because the final step holds no answer: construct-bt-pre-in, construct-bt-post-in,
  construct-bst-preorder (only a node count), bst-insert, bst-delete, correct-bst-swap (no final variables),
  implement-trie (only the last word inserted).
Notes:
  - Tree tracers read `tree` heap-indexed (children of i at 2i+1, 2i+2), not LeetCode's level-order format.
    Every statement says so. In 8 examples the two formats would build different trees.
  - Five ids return a multi-part answer. Each example shows one part, and its explanation says which.
Defects found, not in any example:
  - bst-validate's final narration claims a parent-vs-child check would miss [5,1,4,null,null,3,6]. It would
    not: 4 is the root's direct right child.
  - BinaryTreeLayout draws a grandchild of a missing node, e.g. node 4 in [1,null,2,3,null,null,null,4],
    though no traversal can reach it.
Automated: StatementContractTest passes (107 statements).

## Problem statements: Binary Search, Sliding Window and Greedy (56 problems)

```text
Package / status: statements rollout, topic 3 of 8 (after #164). Same method and checks.
Coverage: 56 of 58. Skipped: jump-game-1 (no true/false result variable) and floor-ceil-sorted-array
  (the answer is split across floor and ceil).
Source links: every source in the repo was re-verified mechanically. LeetCode links were checked through
  LeetCode's GraphQL API (scripted page fetches get 403), including that each "LeetCode N" label is that
  problem's real number; every other link must return HTTP 200. 168/168 pass. One dead takeUforward
  link (first-last-occurrence) was removed; that statement keeps its verified LeetCode 34 source.
Tracer defects found here (book-allocation, row-max-ones, lower/upper-bound) are fixed separately, with
  the others, under RCA-055. No example here uses an affected input.
Automated: StatementContractTest passes (163 statements).

## Problem statements: Graphs (48 problems, plus the num-provinces pilot)

```text
Package / status: statements rollout, topic 4 of 8 (after #165). Same method; links verified (45/45).
Coverage: 48 of 57 (num-provinces from #159 makes 49 graph statements). Skipped because no final variable
  holds the answer: bipartite-graph-dfs, cycle-directed-dfs, undirected-cycle-bfs, undirected-cycle-dfs,
  directed-cycle-dfs (no true/false result), distance-nearest-1, nearest-cell-1 (no distance grid),
  flood-fill, surrounded-regions (counts only, not the image/board). These are the ones the owner-code
  alignment of the grid problems will emit properly.
No wrong answers found; the earlier "null variables" skips were a probe artifact (delta encoding), now fixed.
Automated: StatementContractTest passes (211 statements).

## Problem statements: Dynamic Programming (55 problems)

```text
Package / status: statements rollout, topic 5 of 8 (after #166). Same method; links verified (68/68).
Coverage: 55 of 55. Each tracer was also fuzzed (~10 random inputs) against an independent reference.
Defect found (fixed separately under RCA-055): subset-sum, partition-equal, partition-min-diff and
  target-sum returned HTTP 500 on any zero-valued item. No example uses a zero.
Notes: mcm-cost-eval is titled "Mining Diamonds / MCM Cost Eval" but traces plain matrix-chain cost - its
  statement describes the tracer; the title is an open catalogue question.
Automated: StatementContractTest passes (266 statements).

## Problem statements: Arrays, Learn the Basics and Sorting (49 problems)

```text
Package / status: statements rollout, topic 6 of 8 (after #167). Same method; links verified (58/58).
Coverage: 49 of 59. Skipped because no final variable holds the answer: set-matrix-zeroes,
  rotate-matrix-90, merge-two-sorted-arrays, reverse-array-recursion (no final variables), pascals-triangle,
  print-1-to-n, print-n-to-1 (input echoed only), left-rotate-one, move-zeros-end (a helper only),
  repeating-missing-number (answer split in two).
Defects found (fixed separately under RCA-055): max-product-subarray "-0", second-largest-element's -1
  sentinel colliding with negative input, leaders-in-array using > instead of >=. These examples were
  also checked against the fixed tracers: all 315 statements pass on that branch too.
Automated: StatementContractTest passes (315 statements).

## Problem statements: Recursion & Backtracking and Strings (37 problems)

```text
Package / status: statements rollout, topic 7 of 8 (after #168). Same method; links verified (41/41).
  Full backend suite run locally before the PR (the #168 lesson: StatementContractTest alone missed
  ProblemConstraintsTest).
Coverage: 37 of 49. Skipped: sudoku-solver and eleven generators (subsets, permutations, combination sums,
  parentheses, binary strings, power set, phone letters, palindrome partitioning) - their final step
  carries only a count or a flag, not the generated list. n-queens reports a count, so it is written as
  LeetCode 52 (N-Queens II), which asks for exactly that.
Defect found (fixed separately under RCA-055): count-good-numbers swapped its exponents for odd n.
  Examples here use even n only.
Automated: full backend suite passes (352 statements).

## Problem statements: Bit Manipulation and Heaps (31 problems) - rollout complete

```text
Package / status: statements rollout, topic 8 of 8 (after #169). Same method; links verified (32/32);
  full backend suite run locally.
Coverage: 31 of 35. Skipped: single-number-3 and swap-two-numbers (answer split across two variables),
  power-set-bitwise (only a count), min-to-max-heap (only the root).
Rollout total: 383 of 431 problems have full statements (#159, #163-#170). The 48 without one are the
  tracers whose final step never states the answer; each is listed in its batch entry above, and each
  becomes writable when its tracer emits the result. Ten wrong-answer/crash defects found along the way
  are fixed under RCA-055.

## 2026-10-05 — Order 0 reconciliation and P5a switcher

**Order 0.** Started from `dad2640` (#191) and landed the doc cleanup (#193, `06e30c8`): six superseded September 23 planning files removed, the P5–P9 execution plan added. P4's ledger status was still "Review" though its gate journeys and both reviews' fixes are merged; it is now Done. Baseline on `06e30c8` + P5a: 631 frontend tests, `vite build` 347.14 kB / 110.43 kB gzip (+1.2% gzip over #189's 109.11 kB).

**P5a — the switcher.** The existing CommandPalette is the single switcher; no second modal.
- It is a modal combobox: the query keeps focus, `aria-activedescendant` names the active option, and that option is scrolled into view. Enter chooses, and Escape is handled by the dialog itself (preventDefault, so the page's shortcuts stand down).
- Results use the library's ranking and `<mark>` highlighting, bounded to 8. "View all N results in the library" carries the query to `/?q=…`.
- An empty query offers the library's recent searches (same `dsa:recentSearches` key), followed by the existing commands. Choosing a problem from a query records it as recent.
- The open problem is tagged "Current"; choosing it closes without a rerun, as before.
- Loading, catalogue failure and no-match each get their own status line instead of one "No matches".
- New `useModalDialog` gives the switcher and the shortcut list one shared modal contract:
  - initial focus, Tab containment, and `inert` on everything outside the dialog;
  - release on close and on unmount (route change, StrictMode double effects);
  - focus returned to the opener, or to a closed Menu's summary or the main region when the opener has gone.
- Help previously had no trap and no inert page. `useFocusTrap` had no other users and is deleted; its guards moved into `useModalDialog.test.jsx`.

**Red first.** The 8 new `CommandPalette.test.jsx` tests fail on `06e30c8`'s palette (no combobox, no bounding, no View all, no recents, no own Escape, no loading or no-match status). The 10 `useModalDialog` tests cover the old trap's 5 guards plus inert, unmount release, already-inert elements, closed-menu and missing-opener fallbacks, and StrictMode. There are 2 new workspace integration tests: page inert while open with focus back on the trigger, and View all → library with no execution. Existing switcher tests changed only their role queries (`textbox` → `combobox`, command `button` → `option`), because those semantics changed deliberately.

**Browser.** `evidence/p5/switcher-journey.cjs` passes 18/18 against the real backend at 1366×768 dark and 390×844 light (tracker row). A probe pitfall: Playwright's role queries still see the inert speed `<select>` options behind the dialog, so the journey scopes its locators to the dialog.

**Pending in P5.** Focus mode (P5b). One shortcut-ownership policy, and help/welcome/tour adapted to the current views (P5c). Welcome and Tour keep their own focus handling until then. A screen-reader pass of the combobox stays pending (no screen reader in this environment).

## 2026-10-05 — P5b Focus mode

- **Focus** sits in the Playground stage's header.
  - It hides the site header, the context block (title, statement, curriculum), the view rail, the input echo, the editor, history/compare and the footer.
  - They are hidden with the `hidden` attribute, so they stay mounted: an editor mid-edit keeps its local state.
  - A global `[hidden] { display: none !important }` makes that win over a card's own `display: grid`.
- What stays: the stage card, now headed with the problem title and diagram family, its notices (truncation, offline, failure, pending), the diagram and companions, the narration with its step counter, and playback.
- **Exit focus** replaces Edit input / Show code, because those would leave the view.
- **Behaviour.**
  - Entering and leaving both pause. Focus moves to Exit focus on entry and back to Focus on exit.
  - Another problem, or any view change (including Back), ends Focus.
  - Escape leaves Focus only after the switcher, the welcome, help or any other modal dialog has taken its own Escape.
  - Focus is presentation only: no URL writer, no execution, nothing persisted.
- **Room.** The stage takes what the hidden panels freed: `max(360px, 100dvh − 340px)` (phones `max(300px, 100dvh − 520px)`), so the whole card still fits the viewport at 1366×768 and 390×844.
- **Not done here.** Focus is offered from the Playground only. The Code walkthrough already gives the diagram half the screen, and its split/subview state is untouched by Focus. The help line for Esc now mentions Focus; the full help/tour update is P5c.
- **Tests.** 4 integration tests, all red on `175e3d7` (no Focus control): run, step and draft kept, with the editor hidden but mounted; pause on entry and exit; Escape priority behind help; problem change ends Focus. Full suite 635/635; build 349.42 kB / 111.03 kB gzip.
- **Browser.** `evidence/p5/focus-journey.cjs` passes 22/22 on the real backend (tracker row).

## 2026-10-05 — P5c guidance and keyboard ownership (P5 complete)

- **Keyboard ownership** was already one policy in `useKeyboardShortcuts` (#191: handled events, then an open modal, then composite widgets and the source pane, then the player). P5 adds two rules:
  - Escape reaches Focus last: any modal dialog, including the tour, takes its own Escape first.
  - The switcher handles its own Escape and marks it handled.
- The help list's Esc line now says it also leaves Focus.
- **Welcome.**
  - The copy described the retired shell: "the list on the left", `/` focusing a search box, "the panel on the right". It now names Switch problem (Ctrl/⌘ K or /), the Playground and Code walkthrough.
  - It uses `useModalDialog`: focus trap, an inert page, and focus return.
  - Dismissal storage (`dsa-ui:seenWelcome`) and replay from help are unchanged.
- **Tour.**
  - A step is kept only if its target is actually shown: not hidden, not inert, not inside a closed `<details>`, and passing `checkVisibility()` where the browser has it.
  - Each target is scrolled into view (centre; instant, or auto under reduced motion) before it is measured.
  - The page is inert while the tour is up, and focus is returned when it ends.
  - Starting the tour pauses, leaves Focus and returns to the Playground.
  - New step: Focus.
  - The phone restriction (`innerWidth > 768`) is gone: on a phone the steps whose targets are in the closed Menu are skipped, and the rest scroll into view.
- **Tests.** 7 new tests, all red on `e6faaee`'s components:
  - the tour skips hidden or closed-menu targets, scrolls each target into view, and makes the page inert then returns focus;
  - welcome copy is current and the page is inert behind it;
  - the tour started from Focus leaves Focus first;
  - the tour is offered on a phone.
  Full suite 642/642; build 350.44 kB / 111.30 kB gzip (+2.0% over the 109.11 kB recorded before P5).
- **Browser.** `evidence/p5/tour-journey.cjs` passes 40/40 (tracker row). Its first run found the phone tour spotlighting a CSS-hidden desktop link; that is fixed, and the probe now requires an exact box match.
- **P5 disposition.** Done, apart from a screen-reader pass of the combobox and tour, which stays pending because no screen reader is available here.

## 2026-10-05 — P6a textual execution history for every family

- **What it adds.** `StepHistory` (new, `workspace/`) lists the run's steps as text: the step number and the backend's own narration, 50 per page.
  - The pager has "Steps a–b of N", Previous/Next page and Jump to current step (which also moves focus to the current entry).
  - When the current step is on another page, the list says which page it is on.
  - The selected entry carries `aria-current="step"`.
- **Seeking.** Choosing an entry calls the session's one `seek` (which pauses), so the diagram, source, Analysis and URL follow. Paging only changes which entries are listed.
- **Bounded.** No diagram per entry, at most 50 buttons, and the list scrolls inside the disclosure. It renders only while "Execution history" is open: closed, it costs nothing and does not duplicate narration in the DOM.
- **Scope.**
  - "Execution history" now appears for every family with steps. Graph/Tree/DP previously had none, because the disclosure existed only for the capture strip. The capture strip keeps its exclusions and sits above the list where it applies.
  - Keyed by problem and run id, so a new run reopens on its current step's page.
  - The open/closed state survives view changes.
- **Tests.**
  - 6 `StepHistory` tests: bounded page; paging without seek; final step of a 4,999-step run reachable and seekable; current-step marking and "on page N"; Jump to current; opening on the current page; no run.
  - 1 integration test on a Graph-tagged run: the list appears without a capture strip, and seeking updates the narration with no execution. It is red on `158e55d`, where Graph runs had no history disclosure.
  - Full suite 649/649; build 352.56 kB / 112.01 kB gzip.
- **Flaky under load.** One `Lifecycle.integration` test times out at 5 s when the host is saturated. It does so on `158e55d` too, so it is load-related, not this change.
- **Browser.** `evidence/p6/history-journey.cjs` passes 22/22 (tracker row).

## 2026-10-05 — P6b comparison for every family, and truthful end-of-run actions (P6 complete)

**Comparison** (`CompareStrip`, `useComparisonTrace`):
- Offered for every problem with a declared alternate input; it used to be withheld from Graph/Tree/DP.
- Each side (Default input / Other case) is its own labelled region showing:
  - its resolved input;
  - its own Previous/slider/Next, with "Step i of N";
  - that step's narration.
- Families with a capture strip keep it on each side. The others are compared as text rather than not at all.
- A scope line states what is compared, says that step numbers are positions within each run (not matching algorithm moments), and, when the main run was submitted (`run.submittedInput`), says that run is not part of the comparison.
- The panel still fetches only when opened, and never touches the main run, its draft or its URL.
- **Stale requests.** Each load has a request id and an `AbortController`. A retry, a problem change or closing the panel aborts what was in flight, and a late answer can no longer overwrite a newer one.
  - Hook test: red on `26ed24a`, where the late answer won.
  - In the dev build, StrictMode's double mount was sending the comparison pair twice. The first pair is now aborted.

**End of the run:**
- An "End of the run" group appears below the narration in all three views and in Focus, with:
  - **Replay** (seek to step 1 and play);
  - **Run the other case** (fills the draft and runs it once);
  - **Next: ⟨title⟩**, or **Browse all algorithms** at the end of a curriculum section.
- It appears only for a genuine finish: a live, untruncated run of this problem at its last step, with nothing pending or loading. It is a row, not an overlay.
- Watched semantics are unchanged (the same `completable` rule).

**Tests:**
- 2 new component tests (labelled independent sides with a text-only graph comparison; scope line) and 1 hook test (late answer dropped).
- 4 integration tests: 3 red on `26ed24a`. The truncated-run test passes on both, and guards that no row appears.
- Existing comparison tests changed only to find the sides by heading, because the scope line now also mentions "default input".
- Full suite 657/657; build 356.46 kB / 113.15 kB gzip.

**Browser:** `evidence/p6/compare-completion-journey.cjs` passes 13/13 (tracker row).

**P6 disposition:** done.

## 2026-10-05 — Fix: the end-of-run row pushed phones sideways (regression from P6b, #199)

- **Found by** the P7 renderer sweep (`evidence/p7/renderer-sweep.cjs`). On `3373c48` at 390×844, the final step of 8 runs overflowed the page by 1–78 px: DP table, bits, window and tree problems, both inputs.
- **Cause.** Each of those final steps shows the new "End of the run" row. Its "Next: ⟨problem title⟩" button inherits `.control`'s `white-space: nowrap`, so a long title could not wrap. The P6b journey had run at desktop width only.
- **Fix.** Buttons in that row may wrap (`white-space: normal`, `max-width: 100%`).
- **Check.** `evidence/p7/completion-overflow-recheck.cjs` re-runs the 8 failing rows: all 8 at 0 px. Layout cannot be measured in jsdom, so the browser re-check is the regression proof and the full sweep is the guard.
## 2026-10-05 — P7 input contracts: no invented numbers, fields tied to their help and errors

- **Defect: invented numbers.** Three editors turned an empty or half-typed number into a value nobody entered:
  - INT: `'' → 0`;
  - array/list/tree chips: `'' → 0`;
  - graph endpoints and weights: `|| 0`, and vertex count: `|| 1`.
  So a minus sign could not be typed from an empty field, and clearing a field showed a valid-looking 0. In a real browser on `3373c48`: clear → "0", then typing `-5` → "05".
- **Fix.** All of them now keep an empty value empty. Submitted empty, the server's validator answers with a field error ("Expected a whole number.", "Position N is not a whole number.", "The vertex count must be a whole number…"), and the previous run stays on screen.
- **Fields tied to their text.** Each field's label is now its input's `<label for>` (INT/STRING). Composite editors (array, list, tree, grid, graph) are a `role="group"` labelled by the field label. Help and server error are linked with `aria-describedby`, and an erroring field gets `aria-invalid`.
- **Tests.** 4 InputPanel tests and 2 editor tests. 5 are red on `3373c48`. The negative-typing test passes on both, because jsdom cannot reproduce a browser's partial `-`; the browser probe above is that proof.
- **Browser.** `evidence/p7/inputs-journey.cjs` passes 14/14 on a phone viewport with touch emulation (tracker row). A real virtual keyboard on a device is not available here and stays pending.
- **Backend wording defect found (separate PR).** Validation messages number positions and edges from 0 ("Position 1 is not a whole number." for the second chip; "Edge 0 refers to…"), while the editors label them from 1.
## 2026-10-05 — Backend: validation messages number elements as the editors do

A backend contract defect found by the P7 input journey, fixed as its own change, as the plan requires.

- **Defect.** `InputValidator` numbered list positions, grid rows/cells and graph edges from 0, while every editor labels them from 1. Clearing the second chip produced "Position 1 is not a whole number."; a bad second edge produced "Edge 1…"; a short second grid row produced "row 1".
- **Fix.** Messages now count from 1. Grid cells read "Row R, column C" (the grid editor's own words). Vertex ids are unchanged, because they are 0-based ids the reader types, not positions.
- **Tests.** The `InputValidatorTest.Numbering` tests (array, grid cell, edge) and the updated ragged-grid assertion ("row 2" for the second row) are 4 failures on `3373c48`. Full backend suite green.

## 2026-10-05 — P7 renderer coverage sweep (all 17 registry keys)

- **Method.** `evidence/p7/renderer-sweep.cjs` reads the live catalogue (no document counts). For each of the 17 `dsType`s it takes the first, middle and last catalogued problem: 50 problems, structurally different within each family. Each problem runs with its default input and its declared alternate input (as a shared `?input=` link), at 1366×768 dark and 390×844 light. Every run is inspected at the first, middle and final step for:
  - a drawn stage (the canvas frame holds a drawing or text, so an honestly empty structure counts; "No visualization" / "Nothing to draw" fails);
  - no page-wide horizontal overflow;
  - no page errors.
  The full result is in `renderer-manifest.json`.
- **Result on `3373c48`: 192/200.**
  - All 17 families draw at every inspected step with 0 page errors.
  - 7 rows overflowed at the phone's final step. That was the end-of-run row added in P6b, fixed in #200 and re-checked at 0 px.
  - 1 row was a page-load timeout while the host ran unrelated builds (load average ~30).
- **Probe correction.** The first run flagged Matrix and Queue frames as "nothing drawn". Their screenshots showed a correct grid and a correctly empty queue: the check guessed CSS class names. It was replaced before the recorded run.
- **Still open for P7.**
  - A full re-sweep on merged main.
  - A second browser engine and real devices (virtual keyboard), which are not available here.
  - Unknown-`dsType` and unsupported states are covered by the existing registry tests, not by this sweep.

## 2026-10-05 — DP verification, fix 1: inputs outside the problem are refused

**How the problems were checked.** All 56 DP problems were verified independently, in four groups. For each problem a reviewer:
- wrote a brute-force Python reference from the problem definition (not from the tracer);
- checked all 114 statement examples and their explanations;
- compared the tracer with the reference on 60–80 random and edge-case valid inputs, about 5,000 runs in total.

**What was found.**
- 0 wrong answers for inputs the statements allow, 0 wrong example outputs, 0 false explanation claims.
- 13 problems where valid inputs exceed the 2 MB trace budget, so the run stops before the answer (fixed separately).
- Server errors and unchecked inputs, fixed here:
  - **ninjas-training** declared `minCols(3)`, but `InputValidator` never implemented `minCols`. A grid narrower than 3 reached `points[day][2]` and returned a 500. `minCols` is now enforced, which also activates celebrity-problem's declared minimum.
  - **knapsack-01, unbounded-knapsack:** unequal weight and value lists returned a 500 (more weights) or silently dropped values (more values). They are now refused with "Needs exactly one value per weight".
  - **coin-change-2** accepted repeated coins and counted each copy as a different coin: `[2,2]`, amount 4 gave 3, but the right answer is 1. Coins must now be distinct.
  - **largest-divisible-subset** accepted repeats, so `[2,2,4]` came back as a "subset". Values must now be distinct.
- Tests: `TracerAnswerRegressionTest.dpInputsOutsideTheProblemAreRefused` and `InputValidatorTest.rejectsTooNarrow` are both red on `5c4e027`. Full backend suite green.

## 2026-10-05 — DP verification, fix 2: every allowed DP input reaches its answer

- **Problem.** 13 DP problems accepted inputs whose trace exceeded the 2 MB response budget (`InputSpec.DEFAULT_MAX_BYTES`). The run stopped, honestly marked "cut short", but before the answer step, so a learner with a legal input never saw the result.
  - Table problems: count-subsets-with-sum-k, subset-sum-equal-target, count-partitions-given-diff, partition-equal-subset-sum, partition-set-min-abs-diff, target-sum-dp, knapsack-01, unbounded-knapsack, coin-change-2, minimum-coins-dp.
  - Length problems: edit-distance, wildcard-matching, print-lis.
- **Cause.** Every step carries the whole DP table, and the number of steps grows with the number of cells, so the payload grows with cells². 98% of a failing knapsack trace was `dpTable`. The budget is deliberate (it protects the browser), so it stays.
- **Fix.**
  - `DpTraceSupport.requireTableFits` refuses, as a field error, any input whose table would exceed 225 cells (15 × 15, measured as the largest that finishes). The message names the table and what to shrink.
  - The limit is on the table, not on each field, so a few large values and many small ones both remain usable.
  - edit-distance and wildcard-matching max length 15 → 14; print-lis 30 → 22.
- **Tests.** `DpTableBudgetTest` runs each problem's largest allowed input; it must finish with the brute-force answer. One step over the limit must be refused: those 13 rows are red on `c5d39f2`.
- **Test change.** `TracerContractTest.stepCountGrowsWithInput` pads with the smallest allowed value when max-value padding is refused, since a sum-bounded table is a legitimate limit. Full backend suite green.

## 2026-10-05 — DP verification, fix 3: stronger examples

- **Why.** The verification found every DP example correct, but some sets missed the case that defines the problem.
- **Added examples (18).** Each uses our own inputs (not LeetCode's or GfG's), and every output was checked both against the tracer (`StatementContractTest`) and by hand or brute force.
  - zero answers: LCS, longest common substring, and min insertions/deletions with nothing in common; a palindrome needing no insertion or cut;
  - strictness: `[7,7,7,7]` → 1, and equal values in the tails list;
  - ties: two LCSs of length 2;
  - negatives: falling path −3 then −6 = −9;
  - an even total with no equal split: `[2,3,7]`;
  - order mattering: cookies `[2,1]` against greed `[1,2]`; a matrix chain costing 396 left to right but 180 at best;
  - an unsorted divisible subset;
  - words one letter apart that still don't chain;
  - two non-adjacent 9s;
  - two maximal 2×2 rectangles;
  - three single-letter palindromes;
  - a 0 that doubles the sign count.
- **Text fixes.** shortest-common-supersequence now notes that "geeke" is equally correct. mcm-cost-eval drops an internal-commentary sentence; its title stays an open owner decision.

## 2026-10-07 — P8 bounded accessibility and chrome iteration (phase remains open)

Branch: `feat/p8-workspace-polish`, based on merged main `46d98fb` (#207).
The original checkout's untracked handoff documents were left untouched; work is in a
separate worktree. The owner authorized publishing this bounded package through a PR;
the remaining P8 phase gates below are not waived by publishing it.

### Reproduced friction and implemented fixes

- At 320px, keyboard focus could reach an Analysis tab whose right edge was outside
  the rail (370px versus 304px). Focused tabs now reveal locally, and a linked/selected
  tab is revealed on entry and resize without changing selection or moving focus.
  The focus ring is inset so the scrolling rail does not clip it.
- Narration remained a live region on every autoplay tick. It now stays visually
  current but uses `aria-busy` during playback, releasing the atomic current narration
  on pause/end. History announces deliberate page-range changes, not an off-page
  current-step hint on every tick. Actual speech behavior still needs a screen reader.
- An explicitly labelled stress fixture (112-character variable name, 175-character
  value) produced 609px of page overflow at 320px and a zero-width value disclosure.
  The variable-name column is bounded, names and values wrap, disclosures remain
  reachable, and their summary targets are at least 44px. This is layout evidence,
  not a claim about an algorithm's output.
- Space on a native phone Menu summary also reached the player. End on a focused
  link inside the open Menu sought to the final trace step. Native summaries now own
  Space; open disclosures own navigation keys without cancelling the browser's
  action. Escape closes the disclosure and returns focus; blur/outside pointer close
  it without trapping Tab. Both menus clean up their document listeners.
- The problem context and canvas chrome no longer appear as additional page banners.
- Array values above bars used the bar-border color: default values were nearly
  invisible on the light canvas. Values now use `--text-primary`; role colors still
  identify bars. A regression test fails on the old border-ink implementation.

### Compact header and measurements

The five native, same-tab learning-network links are preserved in a labelled
disclosure inside the shared header instead of a separate strip. The phone theme
and network controls are labelled 44px icons. Context/card spacing is reduced; an
empty canvas chrome row is removed, while the DP legend remains visible.

At 1366×768, Two Sum/BFS's drawing frame starts at **y358.39**, versus **y464.39** on
the fresh main baseline: 106px earlier. The stage/card starts at **y357.39/y288.39**.
The DP drawing frame starts at **y391.39**, because its legend is retained. Desktop
minimum drawing heights remain 360px (Array) / 440px (spatial families), and phone
minimum heights are unchanged. **The ~y280 drawing-frame gate is still not met**;
this is progress, not a waiver or a redefinition of the frame as the outer card.
The historical P3 y389 measurement predates the later learning-network strip.

`evidence/p8/chrome-journey.cjs` captures three default runs from the real backend,
then replays those responses for repeatable native-menu/geometry checks. Its final
`chrome-results.json` has **50/50 passing rows**: three problem routes plus library
and not-found, five viewport widths (320/390/768/1366/1440), both themes. All 50 rows
check page overflow. The 30 problem rows additionally check one banner,
closed network navigation absent from the
browser accessibility tree, five network links, Escape/focus return, native phone
Menu Space, 44px theme/network controls, and no executions caused by disclosures.
Representative before/after and stress screenshots accompany the manifest.

### Verification and remaining gates

Fresh main baseline: 75 frontend files / 663 tests pass; production JS 356.99kB
(gzip 113.33), CSS 102.73kB (gzip 18.46). The unchanged backend suite passes:
7,910 tests, zero failures/errors, 500 skipped. API stats remain 431 traced/catalogued,
zero untraced, no duplicate/orphan ids. Startup smoke passes. No dependencies added.

Current production build passes: JS 359.48kB (gzip 114.08), CSS 103.99kB (gzip 18.64).
Compared with the refreshed main baseline, that is +2.49kB JS / +0.75kB compressed
and +1.26kB CSS / +0.18kB compressed; it is a bundle measurement, not a latency claim.

Final candidate frontend suite: **75 files / 675 tests passed** (663 on main).
The added guards cover autoplay narration (all three views and final release),
focused/linked tab reveal, quiet history pagination, native Menu Space/navigation-key
ownership, a single page banner, network disclosure dismissal, and array value ink.
The narration/tab/history/Menu/array-ink regressions were checked red before their
fixes; the exact-link test retains its original five href and same-tab assertions.

The real-backend renderer re-sweep completes **200/200 passing rows**, all 17 dsTypes,
50 problems, default+alternate inputs, desktop dark/phone light, first/middle/final
steps. `evidence/p8/renderer-manifest.json` records this run without replacing the
historical P7 manifest. The reusable probe now checkpoints incomplete runs, closes
the browser in `finally`, and paces executions under the server's normal 60/minute
limit. Aborted requests count toward pacing too. This certifies drawing/overflow/
page errors for those rows, not independent answer correctness or all legal inputs.

The final `accessibility-journey.cjs` run passes **40/40 rows**, across the same five
widths and both themes: three real-backend problems plus the explicitly labelled
long-variable/container fixture. It checks manual tab activation and focus/selected
tab visibility, narration busy/atomic state in all three views, reachable 44px value
disclosures, and no page overflow before/after expansion. The retained baseline
subset (`accessibility-before.json`, 320/1366, both themes) fails 16/16 rows on main;
it is not represented as a full five-width baseline matrix. Final results/screenshots
are in `evidence/p8/accessibility-results.json` and the accompanying PNGs.

Still open: an actual screen-reader speech pass; second-engine and real-device/virtual
keyboard coverage; 200% zoom and the broader browser/state matrix; measured long-trace
playback/seek/history performance; independent learner/owner feedback and the ~y280
frame target. These automated expert checks are not user research. P8 remains in
progress; P9 cleanup/preservation-ledger reconciliation/release work has not begun.

## Complete DP solution source repair — 2026-10-07

Owner-reported placeholder Java was traced to `RemainingDpTracer` and its two shared
sketch constants. All 27 affected IDs now own complete Java 17 source resources,
including real transitions, helpers and reconstruction. Missing resources fail clearly;
no sketch fallback remains. Stock buy/sell, bitonic forward/reverse and palindrome/cuts
events highlight distinct statements. No frontend production changes or dependencies.

Review gates:

1. **Backend:** full suite passes, 7,967 tests / zero failures or errors / 500 skipped.
   All 27 resources compile without app classes and match default/alternate traces and
   66 published examples. HTTP detail and both trace encodings serve matching source.
   Existing validators, budgets and data contracts are unchanged.
2. **Frontend:** 75 files / 675 tests pass; production build passes (JS 359.47kB, gzip
   114.08; CSS 103.99kB, gzip 18.63). An earlier concurrent run hit one existing
   lifecycle timeout; isolated 8/8 and full 675/675 reruns passed without weakening tests.
3. **UI/UX:** real-backend Chromium journeys pass 24/24 across six representative
   problems, phone/desktop and both themes. First/middle/final source highlighting,
   keyboard ownership, view continuity and page overflow are checked; representative
   source screenshots were inspected. Custom LCS and rejected rerun preserve source,
   step and shared input, with HTTP 400 focus on the error summary.
4. **Product:** source now teaches the algorithm that runs. API stats remain 431/431,
   zero untraced/duplicates/orphans. Three-approach DP and P8/P9 outstanding gates are
   not claimed complete; this repair is separate.
5. **Architecture:** strict per-ID immutable source resources; ownership derived from
   the tracer registry in tests. Both shared placeholders and all overrides removed.
6. **QA:** initial 28 source tests failed before the fix; final source suite has 57
   cases. Only 27 goldens regenerated. Parsed old/new comparison proves only source,
   anchors and highlighted lines changed, not any narration, result or snapshot data.

Plan/results: `COMPLETE_SOLUTION_CODE_REPAIR_PLAN.md`; root cause: RCA-057;
reproducible browser and snapshot probes/results: `evidence/source-code/`.
This certifies these 27 displayed sources, not every source in the catalogue. The
owner authorized commit, push and merge; the linked PR records publication and CI.

## DP solution approaches D0/D1 — 2026-10-07

Following PR #210 (Speed Insights, merged with production URL redaction), refreshed the
DP feature baseline to `10ed4fc`. Classified all 56 candidates in the generated coverage
ledger with actual state/recurrence, reconstruction, canonical bounds/complexity/source
digests and applicability. The ledger distinguishes histogram stacks, binary-search
tails, rolling DP and in-place Matrix DP. Print LIS's omitted display helpers are recorded
as a later source-repair prerequisite. Alternatives' safety caps remain unmeasured.

D1 introduces an immutable provider registry separate from the canonical tracer registry.
The pilot's existing Climbing Stairs executable is identified as `tabulation`; other
canonical algorithms retain an honest “Current solution” identity. No new alternatives
or selector are advertised in this package. Optional `approach` is served by detail,
input-spec and GET/POST execute. Responses carry source, approach ID/label, type and
complexity from the selected executable. Unknown approaches are refused, not substituted.
Default trace cache keys now include approach and normalized supported encoding. Custom
input is uncached; unknown encoding is a documented 400. RCA-058 records the previous
unbounded raw-encoding key defect.

Six review gates: HTTP metadata/dispatch/input validation checked; frontend full suite
and real workspace checked; canonical UX unchanged and both themes inspected; inventory
stats remain 431/431 with no false coverage claim; alternatives do not become canonical
Spring tracer beans and source ownership is explicit; seven API regressions and the typed
array-ceiling guard were proved red, all goldens stay unchanged. Final verification:
7,999 backend tests / zero failures or errors / 500 skipped; 76 frontend files / 678 tests;
production build and startup process cleanup passed. Live probe inspected 431 details,
full/delta/custom/refusal API responses and four phone/desktop × light/dark browser rows.
No new dependency. The frontend approach session/selector and genuine pilot forms remain
D2/D3 work. See `DP_SOLUTION_APPROACHES_PLAN.md` and `dp-approaches/d1-results.json`.

## DP approaches D2 — real Climbing Stairs backend pilot — 2026-10-07

Added actual recursive and memoized executables alongside unchanged canonical tabulation.
All use the same base cases/recurrence, with per-request state, genuine cache hits/stores,
distinct invocation IDs, and empty-stack returns. The listings are standalone Java 17
classes, not sketches. Recursion caps n at 10; memoization at 30; canonical n<=30 remains.

Six review gates:

1. Backend: all advertised n agree with an independent combinatorial oracle; isolated
   compiled displayed classes agree. API serves matching selected source/type/complexity.
   Max+1 rejects, and a 3-step cap halts expansion without an answer. Full suite:
   8,007 tests, zero failures/errors, unchanged 500 skips.
2. Frontend: production JS decoder round-trips nine live full/delta pairs, including
   clearing call stacks and immutable memo snapshots. Existing 76 files/678 tests pass;
   build unchanged (JS364.60kB/gzip116.09, CSS103.99kB/gzip18.63).
3. UI/UX: canonical UI preserves tabulation; four real Chromium phone/desktop × both
   themes rows check complete source, Code/Analysis step continuity and no overflow/errors.
   Selector and recursive/cache UI are D3, not certified here.
4. Product: 431/431 canonical coverage remains; only one of 56 candidates gains alternatives.
   Measured largest full payloads: recursion358,446 bytes; memoization435,653 bytes;
   tabulation57,391 bytes. All finish without truncation at advertised maxima.
5. Architecture: alternatives are non-bean tracers owned by the approach provider; no
   duplicate canonical registration, endpoint or dependency. Source resources fail strictly.
6. QA: corrected initial pilot tests failed 6/7 against D1; eight final pilot tests pass.
   Only one canonical golden changes; parsed comparison proves source/highlights only.
   Existing API assertions retain their behavioral checks while recognizing all three IDs.

Reproducible evidence: `dp-approaches/d2-journey.cjs`, `d2-results.json`,
`d2-golden-check.cjs`, `d2-golden-results.json`. D1's recorded one-option probe is historical.
D3–D7 and the existing P8/P9 human/performance/release gates remain open.

## DP approaches D3 — committed approach session and pilot UX — 2026-10-07

Climbing Stairs now has a labelled Recursion / Memoization / Tabulation selector. Selection
prepares and pauses; only a successful explicit run commits the approach together with
input, source, anchors, renderer and complexity. Preparation and rejected runs retain the
prior displayed result/link. Shared links restore approach/input before step; old links
remain canonical. Retry owns its original approach and input. Code/Analysis, source
follow/scroll, presets and the existing input comparison respect the committed/candidate
boundary. This is not D4's two-approach comparison.

Memo cache cells and recursive text alternatives come from actual step snapshots. Empty
call stacks finish all tree frames; unrelated canonical demo arrays/trees are not inherited.
Screenshot inspection caught a wide SVG squeezed into the workspace's generic max-width
rule despite passing page-overflow checks. Native tree widths are now retained inside a
keyboard-accessible scrolling region capped at 480px high, with both ends reachable.

Six review gates:

1. Backend: selected summaries now publish their own alternate input. The strengthened
   API case failed before this seam. Isolated full suite: 8,007 tests, zero failures/errors,
   unchanged 500 skips. No algorithm, source listing or golden changes in D3.
2. Frontend: 78 files / 706 tests pass. Production build JS371.55kB/gzip118.32,
   CSS104.90kB/gzip18.77. Session tests cover StrictMode, decode races, late detail,
   navigation, refused/partial/wrong-identity responses and restoration after default failure.
3. UI/UX: ten real-backend Chromium rows (320/390/768/1366/1440px, both themes) pass;
   all three answers, source/complexity, 400 focus/retained draft/link, shared restoration,
   presentation-only changes, 44px selector and no page overflow/errors checked. Four
   max-tree checks verify native SVG width and local scrolling. Screenshots inspected.
4. Product: one of 56 candidates has a verified three-form user journey; default tabulation
   and canonical coverage remain unchanged. Missing complexity stays unavailable; absent
   cache values are not zero. D4–D7 and original P8/P9 gaps remain explicitly open.
5. Architecture: one shared URL writer, atomic run metadata and existing stage pipeline;
   one primary canvas at a time. No dependency added. Inventory refresh preserves prior
   JSON key order without preserving stale values; only date and pilot status changed.
6. QA: 14/15 original session cases and all six original UI cases failed against D2;
   summary, empty-stack, demo-inheritance, native-key ownership and missing-metadata
   regressions also failed before fixes. The geometry probe failed before the SVG fix.
   Existing tests were not weakened; two URL callback expectations add approachId:null.

Verification incident: the first backend attempt overlapped our dev-server Maven compile,
which removed DsaApplication while a Spring test scanned classes (one setup error). Stopped
the dev compile and reran the full suite isolated: all 8,007 pass. No tests were changed to
hide that failure. Backend was started only after verification for the final live matrix.

Evidence: `dp-approaches/d3-journey.cjs`, `d3-results.json`, `d3-390-dark.png`,
`d3-1366-light.png`; plan: `DP_SOLUTION_APPROACHES_PLAN.md`; RCA-054 follow-up.
The matrix's viewport height is 900px, not proof of the original 768px stage-position gate.
Cross-engine, real-device, human learning and broader-family certification remain pending.

## DP approaches D4 — teaching and isolated comparison — 2026-10-08

Implemented on `feat/dp-approach-teaching` from merged `fb96744`; publication awaits owner
approval. Audited optional teaching metadata belongs to each executable definition and is
served by detail/approach summaries. Current-step explanations bind to actual event values
or source anchors. No recurrence is invented for canonical adapters. The disclosure follows
the main transport/inspector, not the top of the canvas; no blank row on unrelated problems.

Compare approaches is a separate, explicitly requested same-input comparison. It snapshots
the displayed resolved input, not draft/candidate state; each side has independent controls,
returned metadata, counters and outcomes. Refused/truncated/malformed/substituted results
cannot become completed answers. A successful side remains visible beside a refused one.
View changes retain the comparison; pair changes clear old results without fetching; a new
main run retires its comparison. No main-session/progress/URL writes or additional canvas.

Six review gates:

1. Backend: API teaching case proves metadata is served, event names actually emit, anchors
   exist, and canonical adapters stay honest. Full 8,008 tests, zero failures/errors,
   unchanged 500 skips. Algorithms, sources and goldens unchanged.
2. Frontend: final 80 files / 753 tests, no skips. Release build JS381.28kB/gzip121.58,
   CSS106.81kB/gzip19.07. Versus D3: JS+9.73kB/gzip+3.26, CSS+1.91kB/gzip+0.30.
   Explicit requests, immutable input snapshots, identity/truncation checks, partial failure,
   decode races, clear/unmount/problem retirement and UTF-8 byte measurement are tested.
3. UI/UX: ten real-backend Chromium rows at five widths in both themes; independent
   positions, modifier/local keyboard ownership, safe limits/refusal, same-input/draft/link
   boundaries, 44px targets, stacked phone summaries and no overflow/errors. Screenshots
   inspected. Three production-preview rows add short landscape, reduced motion, real
   cache-hit notes, visible keyboard focus and denied local/session storage.
   The ten-row pilot journey also passes in Firefox155 (before the final early-open guard),
   with separate results/screenshots. Four final-build input-comparison rows verify real
   canonical/memoized identity, held-pending initial-load safety, isolated keyboard/steps
   and explicit warnings/errors for injected truncated/empty responses.
   Four additional final-build Firefox rows at 320/1366px in both themes pass; the earlier
   ten-row result is retained separately. Evidence: `d4-firefox-release-results.json`.
4. Product: answer21 at n7 for both forms, recursion41 calls vs memo13 calls/5 hits/8
   distinct computed states. These are recorded counters, not latency/runtime guesses.
   Tabulation's uninstrumented counters are unavailable. Only one of 56 candidates ships
   three forms; D5–D7 and original P8/P9 accessibility/human/performance gaps remain open.
5. Architecture: optional immutable registry metadata; existing validated execute API;
   isolated comparison generation/abort ownership; one URL writer and primary canvas.
   No dependency. The inventory refresh changes date/pilot status only and its guard passes.
6. QA: four UI cases and one API case failed against D3. Two decode-race cases fail with
   the generation guard removed; blank-row and Ctrl+K regressions proved red. No existing
   assertion weakened. A missing aria-controls target regression proved red; the closed
   target now remains present without mounting comparison requests. Query-safe browser
   pacing has a meaningful Node RED/green guard. The ten-row sweep also runs on production.

Continuation hardening: Compare inputs now commits one problem/approach-owned pair, checks
encoding, numbered/nonblank events, truncation and submitted input echoes, and labels partial
traces as incomplete. Playback keys stay local; modifier switcher shortcuts stay global.
Input comparisons cannot start without a committed, non-offline executable. Closing or
replacing a main run aborts pending approach comparisons after decoding, without reopening
old results. Initial nine integrity cases, cut-short UI and main-key ownership cases proved
RED; four stricter comparison-envelope cases also failed before the fix. Removing the
main-run comparison key makes the pending-body/new-run integration fail. The early-open
guard also proved RED. Fixtures were brought to the real API contract, including explicit
canonical query handling and waits for live commit; no behavioural assertion was dropped.

Verification notes: an early browser sweep was interrupted by the local backend process's
SIGTERM exit and is not counted as passing. The restarted ten-row matrix passes. The first
production preview used unapproved origin port5181 and correctly got HTTP403; reran on the
configured port5180 without relaxing CORS. An early frontend sweep overlapped unfinished
feature edits; the stable final suite, recorded in the plan, is the release result. Native-focus checks
use keyboard traversal rather than expecting a focus-visible ring after a pointer click.
The continuation's early-open guard exposed incomplete comparison-test fixtures and a
missing canonical query matcher; intermediate 751/753 runs are not passing release runs.
Local backend processes also exited143 during browser retries; cause unverified. Those
interrupted/early-start retries are excluded. Concurrent Maven startup/test compilation
caused an intermediate testCompile failure; subsequent serial inventory guard passed.
Startup process-tree smoke and the Node pacing guard pass. No dependency/golden change.

Evidence: `dp-approaches/d4-*`; plan: `DP_SOLUTION_APPROACHES_PLAN.md`; RCA-054 follow-up.
Viewport height900 is not certification of the original 768px stage-position target.
Real-device, broader-family cross-engine, screen-reader, real-browser-zoom and human-learning gates remain.

## DP approaches D4 continuation — 2026-10-09

Still unpublished on `feat/dp-approach-teaching` from D3 `fb96744`; owner publishing
approval and CI remain required. No D5 implementation is stacked on this package.
The October8 results above are historical; the following are the current release checks.

Six review gates:

1. Backend: immutable teaching definitions reject blank required copy/notes; registry
   startup rejects notes naming nonexistent source anchors. API tests verify served
   teaching and real emitted events. Full suite: **8,014 tests, 0 failures/errors,
   unchanged 500 skips**. Displayed algorithm listings, tracer computations and goldens
   are unchanged. The live inventory refresh changes only date and Climbing Stairs status;
   canonical source/spec digests and the other55 candidate statuses stay unchanged.
2. Frontend: **81 files / 788 tests**, no skips; production build JS382.11kB/gzip121.84,
   CSS106.95kB/gzip19.10. Comparison callbacks and alternate-input snapshots adopt only
   committed identities, with synchronous layout cleanup and post-decode retirement.
   Both comparison paths reject malformed debug maps; invalid optional teaching cannot
   crash a valid trace or leave an empty disclosure row. Own-property event notes and
   unambiguous source-line notes only. CSS tokens resolve in both themes.
3. UI/UX: the final production bundle has **99 completed real-browser rows** across twelve
   result files: Chromium10, Firefox10, native Chromium200%8, keyboard4+4, reduced-motion/
   storage3, existing input comparison4, boundary12+12+12, and exact handoff sizes10+10.
   The latter cover 320×568, 390×844, 768×1024, 1366×768 and 1440×900 in both themes,
   separately in Chromium and Firefox; the common-height900 sweeps remain separate.
   These are repeated pilot scenario rows, not99 unique problems. All twelve record the same
   actually served assets (`index-D9b0gbod.js`, `index-DkVb_nYT.css`). Keyboard checks use
   native Enter/Tab/Shift+Tab/arrows, including upward focus under the sticky rail and
   switcher focus return. Initial focus setup is programmatic; these are not a manual
   screen-reader or completely keyboard-only task certification. The 200% sweep uses real
   tab zoom, disposable profiles and DPR/reflow checks, not CSS or scale emulation.
4. Product: independent answer references cover n1/n10/n30. Real zero cache hits remain
   visible; recursive refusal is not a shortened input. Actual n31 HTTP400 leaves the
   memoized n30 run, main step/link and rejected draft/error intact even after comparison.
   Step ordinals, JSON bytes and counters are not latency measurements. Only Climbing
   Stairs (1/56 candidates) has three forms; D5–D7 and original P8/P9 remain open.
5. Architecture: no runtime dependency, endpoint, URL owner or primary canvas added.
   Teaching remains definition-owned; on-demand comparison requests are isolated from
   the main session. Busy comparison submission preserves focus via aria-disabled/busy
   and an explicit duplicate-request guard. Shared step validation keeps the two existing
   comparison paths consistent. Temporary source-map analysis does not modify the served
   release. No publishing or modification of the owner's original Windows worktree.
6. QA: six retained-callback retirement cases, three suspended-transition cases, eight
   malformed-debug cases, three invalid-teaching-definition cases, the missing-anchor
   case, inherited/aliased-note regressions and malformed optional-metadata cases proved
   RED before their fixes. Native-browser checks reproduced busy-button focus loss and
   backward-tab rail occlusion before the fixes. Defensive-copy/valid-anchor positives
   are not claimed as RED regressions. Existing behavioral assertions are preserved;
   changed fixtures now carry actual executable identity/encoding/truncation/input echoes.
   Launcher smoke and three Node evidence-tool checks pass.

Bundle growth review (§verification): JS gzip+12.4% / CSS gzip+18.1% versus P0 triggers
review; this D4 package adds JS+3.0% / CSS+1.8% versus D3. A separate temporary source-map
build confirms the existing vendor set, with no new library. Four new feature/validation
modules contain12,031 unminified source bytes, which are not emitted/gzip attribution.
Teaching and explicit comparison account for intentional feature growth; optional-panel
splitting is a future profiling candidate with focus/lifecycle constraints. No long-trace
timing improvement or P8 performance certification is claimed. npm audit reports nine
inherited advisories (4 moderate/3 high/2 critical); manifests/lockfile match D3. No forced
major dependency upgrade is included in this UI package.

Evidence limitations and exclusions: `noOverflowOrErrors` measures page-wide overflow and
uncaught Playwright page errors, not every console/network message. Injected truncated/
empty input-comparison responses are fault checks, not actual budget-exhaustion claims.
An ordinary full-page capture clipped the native-zoom surface; the corrected capture
verifies actual pixel dimensions and unchanged viewport metrics, and was inspected.
One closed-browser retry, a worker-module failure during dependency reinstall, and a
partial exact-size sweep interrupted by local backend exit143 are excluded. Server exit
cause is unverified; completed earlier sweeps remain separate from interrupted retries.
The restarted exact-size sweep subsequently passes20/20 on the unchanged final bundle,
with inspected phone/dark and desktop/light screenshots.
Original stage-position, real-device, screen-reader, broad-family, human-learning and
production performance/release gates remain open. Pilot native zoom is now checked.

Evidence: `dp-approaches/d4-*`; reproducible commands and next-package preflight live in
`DP_SOLUTION_APPROACHES_PLAN.md`. The tracker distinguishes merged D0–D3, local D4 and
pending D5–D7, and does not mark P8/P9 complete.

Publication update — 2026-10-09: the owner explicitly approved commit, push and merge
after the local checks above. Package commits are grouped by backend metadata, frontend
teaching/comparison safety, and reproducible evidence/docs. Publication goes through a
PR and passing CI, not a direct main commit. D5 remains a separate next package.

Publication result — 2026-10-09: D4 merged as #215 / `2709d8b` after passing PR checks.
Post-merge CI also passed. The previous local/unpublished descriptions above are historical.

## DP approaches D5 first candidate — Frog Jump, 2026-10-09

Local only on `feat/dp-frog-jump`, cut from the D4 merge `2709d8b`. No commit, push or PR
is made by this continuation. Frog Jump alone gains genuine recursion and memoization;
the existing canonical tabulation and its public `canonical` ID are preserved. Its label
is Tabulation, so existing explicit canonical links remain supported without an alias.

Six review gates (not all complete):

1. Backend: full Maven suite **8,023 tests, 0 failures/errors, unchanged 500 skips**.
   Nine new tests cover independent forward-path oracles for360 small inputs per form,
   named cases, every accepted length, strict input refusals, cached zero, actual call IDs,
   budget retirement, complete displayed Java17 compilation, API wiring and source anchors.
   All nine failed/errored before alternatives existed (one failure/eight errors).
   Canonical source/tracer/spec/goldens are unchanged; no fixture regeneration is needed.
2. Frontend: clean npm install, **83 files / 795 tests**, production build JS382.31kB /
   gzip121.90; CSS106.95kB / gzip19.10. Seven added frontend tests cover array bounds
   (including zero), legacy links, an eleven-element rejected draft, shared memoized input
   before step restoration, full source and isolated comparison. Real complete API
   responses generate the fixtures; custom successful traces are not invented by mocks.
   Two bounds tests proved RED before the presentation fix; the absent-bounds positive
   and integration seam checks are not claimed as independently proven RED regressions.
3. UI/UX: comparison copy now shows declared array length and element-value bounds rather
   than hiding them behind a generic constraints message. The existing one-canvas shell
   and approach-session controls are reused. **Frog Jump real-browser desktop/phone,
   both-theme, keyboard, native-zoom and screenshot gates remain pending.** Previous
   Climbing Stairs browser evidence does not certify this new input/trace combination.
4. Product:19 complete real-API measurement rows /38 paced execution requests prove
   full/delta agreement through the real frontend decoder, independent answers, recorded
   calls/events/depth and derived tree completeness. Recursion length10 has143 calls /
   573 events /313,271 full JSON bytes; memoization length20 has38 calls /154 events /
   217,782 bytes, both within unchanged budgets. Length11 recursion would exceed the
   renderer's220 nodes (232 calls), so its separate maximum is10. Equal-height length7
   memoization records answer0 with5 cache hits; null remains unknown. These are measured
   shapes and counters, not latency or exhaustive worst-byte/performance certification.
5. Architecture: no new dependency, endpoint, session owner, primary canvas or catalogue
   problem. The immutable provider owns the alternative source/spec/teaching; default
   execution still uses the unchanged registered tracer. Live inventory stays431/431,
   no duplicates/orphans. All56 canonical digests/specs/complexities remain unchanged;
   only Frog Jump's alternative status moves to backend-pilot/UI-pending. Generic safety
   wording no longer cites Climbing Stairs measurements as if they certify every problem.
6. QA: full suites/build pass; API fixtures are regenerated reproducibly, not hand-authored
   answer snapshots. An initial equivalence probe normalized explicit nulls on only one
   side and failed; the corrected probe normalizes absent/null empty fields on both sides
   while retaining all actual state values/frames. Its19 completed rows are the evidence.
   One frontend assertion incorrectly expected no POST for an explicit canonical link;
   the session intentionally restores that executable with `{}`. The corrected test
   asserts the exact canonical request and no custom shared input; production restoration
   logic was not changed. No existing behavioral assertion was weakened.

Evidence: `dp-approaches/frog-jump-measurements.cjs` / `.json`; detailed bounds and
remaining pre-publication gates: `DP_SOLUTION_APPROACHES_PLAN.md` D5 first candidate.
Both full suites ran after stopping our backend server to avoid Maven target contention.
The final build remains `index-QrVyrIy2.js` / `index-DkVb_nYT.css`. npm's nine inherited
advisories remain outside this package; dependency manifests/lockfile are unchanged.
One merged UI-verified three-form pilot and one local candidate are not a family rollout.
Frog Jump UI verification/publication,54 other candidates, D6/D7 and original P8/P9 remain
open. Do not start the next candidate until this package's gates pass and it merges.

## DP D5 continuation — docs, viewport and browser gates, 2026-10-09

The preceding D5 entry is an initial snapshot, not the final verification result.
Current package: `feat/dp-frog-jump`, based on `2709d8b`. The owner requested a stop
after the current changes, then explicitly requested merging the required pending PRs.
No PR was open; publication of this existing package is authorized, gated by PR CI.
No next candidate, cleanup package or other development is started.

Documentation and the feature ledger now describe the live workspace, renderer registry
and evidence. Historical measurements remain dated; P7 acceptance, P8/P9, human/device
checks and the known Print LIS source-helper gap are not falsely marked complete.

Browser inspection found a derived recursion tree whose root moved outside the visible
stage as the tree widened. Four viewport tests proved RED before the fix. Stage-owned
anchoring compensates layout movement while preserving manual pan, vertical scroll and
focus; new runs center their own root. Resize listeners/observers clean up. Tracers with
their own tree keep their existing layout; no extra canvas or session owner was added.

Final frontend: **83 files / 799 passing tests**. Production build: JS383.15kB/gzip122.13,
CSS106.95kB/gzip19.10; served assets `index-B8pL5v5E.js` / `index-DkVb_nYT.css`.
Backend code is unchanged since this package's passing full run: **8,023 tests,
0 failures/errors, unchanged 500 skips**. It was not rerun for the frontend-only follow-up.

Final real-backend production-browser matrices contain **28 passing scenario rows**:
Chromium10, Firefox10 and native Chromium200%8, both themes, matching final assets.
They cover actual maximum trees/root visibility, local scrolling, comparison isolation
and keyboard/focus, rejected drafts/old links, and input-before-step restoration.
Phone/dark and desktop/light screenshots were inspected. Sizes, scenarios, commands
and limitations are recorded in `DP_SOLUTION_APPROACHES_PLAN.md`.

Three Node evidence-tool tests pass. Eight pure validator checks accept complete matrices
and reject missing/mismatched evidence; synthetic metadata is not algorithm evidence.
Inventory refresh preserves all56 canonical contracts and other candidate statuses;
only Frog Jump's alternative status advances to locally UI-verified. Live stats remain
431/431 traced, zero duplicates/orphans. No dependency or golden changes.

Early smoke/viewport captures are separate, not part of28 final rows. Interrupted server
restarts, old-bundle probes and premature body-decode failures are excluded. Firefox's
headless browser-chrome Tab boundary was replaced with within-document ShiftTab/Tab,
not a production keyboard change. Existing behavioral assertions were not weakened.
These are automated scenario checks, not screen-reader, physical-device, latency or
learner-study certification.54 other DP candidates and D6/D7 remain open.

## 2026-10-10 — Early P9 slice: retire the unused shell, preserve live seams

Publication follow-up: merged #218 / `089cdd9` on 2026-10-10. PR checks, post-merge
CI and Vercel deployment passed. The local/unpublished preflight below is historical.
The owner stopped work after merging, then subsequently resumed the full completion goal.

Historical pre-merge status: local `chore/retire-legacy-ui`, based on #217 / `9de01cd`; unpublished at that point.
The owner subsequently authorized commit/push/PR/merge on 2026-10-10, conditional on
clean verification. Publication remains gated on the exact PR head's CI.
Frog Jump previously merged as #216 / `4ad9fc3`, followed by MIT licensing #217.
The DP plan, tracker and remaining execution plan now distinguish those merged packages
from this local cleanup. This is owner-directed easy-to-hard step4, not all of P9.

### Production scope and reachability proof

`evidence/p9/production-reachability.mjs` uses the actual installed Vite/Rollup
production loader, including CSS, renderer-registry and lazy imports. Test imports
do not establish reachability. It builds with `write:false`, so checks cannot silently
replace the production bundle served by browser probes. The audit is deliberately
conservative: production-loaded modules count as reachable even if tree-shaken;
unused exports and arbitrary CSS selectors are not certified.

At the clean baseline:134 source/style files,115 production-loaded modules,19 orphans.
After cleanup:115 source/style files, the same115 loaded modules, zero orphans.
The before/after JSON manifests retain the exact inventory and production import graph.
`CanvasShell`, `CaptureStrip`, `CompareStrip`, shared layout utilities and the live
search hook remain. The standalone old `ProblemStatement` was genuinely unreachable:
the current workspace renders the authored statement inline.

Removed: Header, Breadcrumb, SectionNav, old ProblemStatement, Controls, LiveTraceTicker,
Sidebar, SearchBox, MemoryComplexityCard, useLayoutPreferences, groupBySection,
normalizeCategory and their seven exclusive CSS modules. Removed their global search,
sidebar, pulse and transport styles, retaining `.ip-input`, spinner/reduced-motion,
canvas, capture and every live token. Eleven unused shared layout utilities also retire.
The input editor now has only its existing normal-flow workspace layout; labels,
action order, presets, controlled draft and field/error behavior remain. `/` opens
the switcher directly, without the old permanently-false mobile-sidebar branch.
No production backend, dependency, lockfile, golden or persisted-key deletion.

### Retired tests and live successors

The suite count is accounted for:799 baseline −64 retired +49 additions =784.
All existing tests of live behavior keep their assertions; the InputPanel harness now
targets the visible workspace labels instead of the unreachable panel's alternate names.

| Retired suite | Cases | Live successor / explicit retirement |
| --- | ---: | --- |
| App.test.jsx | 6 | Real Workspace/Session integrations: context, playback, narration, empty/unavailable states; mocked old-shell rendering retires |
| Controls.test.jsx | 4 | Sharing.integration: actual restored address/input/approach/step, all-view copy entry points, success/timeout, clipboard denial/absence and exact timer cleanup |
| MemoryComplexityCard.test.jsx | 7 | CodeAnalysis + StateInspector: frames, singleton Front/Back, missing costs and run-level emptiness. Old internal Memory/Complexity tabs and step-only section hiding retire |
| ProblemStatement.test.jsx | 7 | ProblemWorkspace: full authored paragraphs/examples/constraints/safe source links; description fallback, absent metadata and native disclosure/no execution |
| SearchBox.test.jsx | 17 | CommandPalette/library/search seams: ranking, selection/arrows/Escape, recent searches, runnable filters, loading/empty states; new valid combobox IDs and selector-character ID guards. Sidebar section-group headings/full-section progress and its scoped empty-state mechanics retire |
| Sidebar.categories.test.js | 2 |18 live library cases derived from contracts/categories.json: every exact backend category, no duplicate/alias options, real filtered links |
| SectionNav.test.jsx | 10 |5 curriculum helper cases + existing integrated header/navigation/completion: authored order, boundaries, no section/singleton/unknown. Old neighbour watched badge was already absent from the new workspace; not claimed as migrated |
| useLayoutPreferences.test.js | 6 | Obsolete sidebar/mobile/statement/old code-panel toggle preferences retire. Current Code split/Focus/session/storage tests remain; old keys are not erased |
| groupBySection.test.js | 5 | Current curriculum/order tests and flat library/switcher tests; old sidebar grouping is not a live feature |

### RED proof and harness corrections

The new build-graph assertion first named all19 actual orphans. The global-style guard
failed on the old sidebar/search/transport CSS; the normal-flow default-editor guard
failed on the old panel default. After live successor checks passed, surgical temporary
mutations broke category filtering, actual-address copying, curriculum order, singleton
queue markers, editor action order, statement fallback and slash opening, and added an
orphan module.27 cases failed across seven suites. All mutations were restored before
the final clean suite/build. These are selective mutation proofs, not a claim that all49
new cases failed on main.

Excluded as test-harness mistakes: initially running Node's build check through DOM-only
storage setup; selecting a Playground-only copy button in Analysis; counting unrelated
fake timers; an incorrect switcher accessible name. The Node setup guard preserves DOM
storage isolation. Sharing now checks the exact2500ms timer and restores timer spies
in safe order. None of those initial failures is counted as a production defect.

### Checks, measurements and boundaries

- Fresh `npm ci`; frontend final:79 files /784 tests passed. Backend baseline:8,023
  tests,0 failures/errors,500 existing skips; backend/goldens unchanged.
- Production build: JS382.54kB /gzip121.90; CSS95.79kB /gzip17.43. Baseline:
  JS383.15/gzip122.13; CSS106.95/gzip19.10. The old modules were already tree-shaken;
  the material bundle reduction comes from retiring shipped global CSS, not deleting tests.
- Served final assets: `index-hqbHudI4.js` / `index-DuiaNkhD.css`.
- Chromium editor parity:40/40 cases, four genuine fresh backend default responses
  replayed unchanged × five widths × both themes. Computed editor/form/field/label/button
  geometry/styles and field-before-action order match exactly; view switches preserve
  input, step and URL and do not execute. These are replayed defaults, not custom-run proof.
- Chromium chrome journey:50/50 checks, same five widths/both themes;30 workspace
  geometry records match exactly, plus20 library/not-found overflow checks. Native Menu
  and learning-network disclosure/focus/keyboard behavior,44px chrome targets and errors checked.
- Real-backend phone input journey:14/14 checks across all seven field types;10 POST
  responses settle before navigation (seven200, three400), with field errors and URL
  preservation. The reusable probe now respects normal execution pacing, waits for the
  actual decoded response and writes a matching-build JSON report instead of only stdout.
- 14 Node evidence-helper tests pass (11 cleanup checks, two served-identity checks,
  one pacing check). The consolidator rejects incomplete/duplicate matrices, missing
  editor measurements, changed layout, changed production reachability and mixed bundles.
- Renderer sweep: clean baseline Chromium200/200; final Firefox200/200 and a fresh
  complete final Chromium200/200 over the same
  17 families/50 catalogue-derived picks, default/alternate, first/middle/final at1366 dark/
  390 light (600 position checks per sweep). These are drawing/overflow/error checks, not
  proof of every answer/input or pixel parity across engines. Two incomplete final Chromium
  attempts are excluded: one lost the backend; another lost the browser mid-sweep. The
  isolated Chromium heap alternate at the interruption point passes; no cause for the
  closure is claimed. The fresh full Chromium rerun closed the earlier incomplete-sweep
  gap without production changes. Its90 editor/chrome and14 input checks also pass.
  `evidence/p9/verification.json` records both complete final engines,
  exact retired-test counts, selective mutations, matching assets and excluded attempts.

The reusable evidence consolidator also needed to distinguish completed Vitest suite
lines from earlier stderr headers when accounting for retired tests. Its new parser
regression test fails if that distinction is removed; this is tooling, not an app defect.

Read-only saved-input target check (`evidence/p9/preset-targets.json`): at320 and1366,
Load is104×36px and Remove24×36px. This pre-existing gap follows the old workspace
section's same36px preset rule; no preset sizing change is made here. Fix and verify it
in step5/P8 target polish. The40-case editor parity matrix used defaults without saved
presets; it is not a claim to have measured every populated editor state.

The two inspected final screenshots (320 light,1366 dark) agree with unchanged chrome
geometry. The desktop stage-top exception remains unchanged: Two Sum/BFS frame y358.39,
LCS y391.39 at1366, not the target~280. No new layout/DP/performance package is stacked.
The output is not screen-reader, real-device/virtual-keyboard, human-learner or performance
certification. P7 acceptance, P8 and final P9 release/rollback/sign-off remain open.
Next safe step: review/publish this medium cleanup package under that owner approval;
only after it lands, continue step5 layout polish and the separately verified DP batches.

Publication preflight (2026-10-10): main is still `9de01cd`; the owner authorized
commit/push/PR/merge conditional on clean checks. All local gates for this bounded slice
are clean, including the final Chromium200-row rerun. Required frontend/backend CI
must pass on the exact PR head before merge. Rollback base is #217 / `9de01cd`;
revert the focused cleanup squash through a reviewed PR if a regression is found.

## 2026-10-10 — Step5 / bounded P8: workspace layout and saved-input accessibility

Status: local `fix/workspace-layout-polish`, based on merged #218 / `089cdd9`.
The owner subsequently authorized commit/push/PR/merge on 2026-10-10, conditional on
the exact PR head's required checks. This section records the pre-publication evidence;
do not stack the next implementation package before this package merges.

### What changed

- The laptop context uses two columns while preserving the full title, overview,
  statement, difficulty/star, curriculum and DOM reading order. Expanded statements
  return to full-width normal flow. A compact default approach toolbar keeps its
  selector, showing/selected notice and explanation; an open explanation gets full width.
- On phones, the three stage setup actions keep full visible labels, readable 14px
  text and 44px targets. Only their decorative icons are hidden so the actions fit one
  row at 320/390px. Diagram height floors, narration and playback are not reduced.
- Save input wraps instead of overflowing. Both saved-input actions use the shared
  44px floor and meaningful border/ink tokens, including one-letter names. A specific
  inset keyboard ring remains inside the rounded preset group. The remove icon is
  decorative and 16px. Long names retain complete accessible names and titles.
- The tracker now distinguishes merged cleanup from its historical local preflight,
  completed bounded Firefox renderer checks from wider acceptance gaps, and the P0
  gap table from current coverage. No additional Markdown roadmap was created.

Production changes are confined to InputPanel JSX/styles and workspace styles. No
session/hook/backend/dependency/lockfile/golden changes, fabricated metadata or answers.
RCA-059 records why default-editor parity missed populated presets and open save forms.

### Reproduction and regression evidence

Fresh main baseline: `npm ci`, 79 files /784 tests, production build. The paired browser
baseline is a detached `089cdd9` worktree using those installed dependencies; its
production files are unchanged. Its separately built assets are recorded in the report
(CSS module hashes differ from the native-worktree baseline). Do not substitute one
build's identity for the other.

The complete baseline has 60 failing geometry rows: six representatives × five widths
(320/390/768/1366/1440) × both themes. One-letter preset Load/Remove measured 23×36 and
24×36px. Opening Save input widened 320/390px pages by 153/83px. With keyboard modality,
the 3px outward ring was clipped by the preset group's overflow. Phone setup actions
wrapped; expanded desktop statements were constrained to the context side column.

Four new frontend cases cover shared preset floors, save-form wrapping/inset focus,
readable phone setup and full-width expanded reading. Selective RED proofs: reverting
the preset floor/wrapping makes two cases fail; reverting the inset ring makes one fail
(the same wrapping/focus case); the two workspace guards fail against main's old styles.
All mutations were restored. Existing assertions were retained; the token contrast
guard now also checks control borders against the preset's `--bench-fill` surface.
This is selective mutation proof, not a claim that every pre-existing test failed.

Excluded attempts: an initial CSS `?raw` test import was mocked by the test harness;
mouse-only programmatic focus did not establish keyboard modality; immediate sampling
observed an intermediate reduced-motion outline transition; one browser attempt spanned
a production rebuild. None is counted as an app defect or final acceptance evidence.
The final probe establishes keyboard modality, waits two animation frames for settled
paint and rejects changed served assets. The baseline predates the final probe's extra
draft/explanation continuity assertions; those are additional final guards, not claimed
baseline defects. All paired geometry/target assertions are present in the baseline.

### Final browser evidence and measurements

`evidence/p8/layout-journey.cjs` is reproducible with Chromium or Firefox and the two
local services. It captures six fresh genuine backend defaults, then replays them
unchanged. This is presentation evidence, not a claim of new custom execution or every
tracer answer. The sixth problem is derived from the live catalogue's longest title.

- Chromium 60/60 and Firefox 60/60 pass on matching final assets. No page-wide overflow
  in Playground, Code or Analysis; useful frame floors retained; phone actions in one
  row; open save forms, short/long saved names and 44px targets checked. Settled keyboard
  rings are 3px with a -4px offset and not hidden by the sticky rail.
- An unsubmitted draft edit, selected step and committed input URL survive view switches.
  Opening explanations/editing/saving/removing does not execute. The heading focus and
  expanded full-width statements/explanations are checked. No page errors.
- Four additional real-backend preset screenshot cases (320/1366, both themes) pass,
  with no POSTs/overflow/errors. Screenshots were inspected in both themes; the inset
  ring remains visible inside the 44px remove button.
- The unchanged P5 tour probe passes 39 checks at 1366 dark/390 light: nine/eight visible
  targets, keyboard welcome/help/replay/Escape, focus return, no leftover inertness,
  extra custom execution or page errors. Its two screenshots are retained.

At 1366×768 with statement closed, Chromium measurements are:

| Problem | Baseline card / frame y | New card / frame y | Useful frame height |
| --- | ---: | ---: | ---: |
| Two Sum | 288.39 /358.39 | 220.39 /282.39 | 360px |
| BFS | 288.39 /358.39 | 245.98 /307.98 | 440px |
| LCS | 288.39 /391.39 | 220.39 /315.39 | 440px |
| Longest substring | 288.39 /358.39 | 254.58 /316.58 | 360px |
| Frog Jump | 396.39 /499.39 | 276.39 /371.39 | 440px |

Two Sum's phone frame moves y517.59→465.59 at 320px and y517.59→421.59 at 390px;
its 300px useful height stays intact. Raw reports retain the longest-title case too.
The card milestone is **not** the handoff's useful-frame target: remaining frame positions
above ~280 and larger phone examples remain explicit acceptance exceptions. No stage
target, full P8 gate, real-device/virtual-keyboard, screen-reader, learner or performance
certification is claimed. Owner review/acceptance of those limits remains pending.

### Six review gates and handoff

1. Backend: no source/contract/golden edits. Live stats were freshly checked: 431 catalogued,
   431 traced, zero untraced/duplicates/orphans. Full backend rerun: 8,023 tests,
   zero failures/errors and 500 existing skips; build success. The live backend was stopped
   before this run, avoiding shared-target compilation while serving browser checks.
2. Frontend: 79 files /788 tests pass (784 +four guards). Final build passes with the
   same browser-tested assets: `index-DbmbKZMa.js` / `index-CfkLxyUw.css`.
   JS382.56kB/gzip121.89; CSS97.71kB/gzip17.75. Native baseline: JS382.54/gzip121.90,
   CSS95.79/gzip17.43. This is not a runtime performance result; the broader P0 bundle
   growth/performance review stays open.
3. UI/UX: both engines/themes/five widths; complete labels/targets, unclipped inset
   focus, normal-flow expanded reading, retained diagram floors; live tour targets checked.
4. Product: truthful baseline/final identities and counts; remaining visual/human gates
   disclosed. The 54 remaining DP candidates and broader source-completeness work are
   unaffected and unimplemented by this slice.
5. Architecture: no new owner, dependency, data fallback or canvas; scoped styles and
   existing tokens only. Existing semantic DOM order and data-tour anchors stay intact.
6. QA: selective RED proofs, two complete matching-build engine matrices, stronger
   contrast guard and explicit excluded harness attempts. Launcher process-tree smoke
   passes. Raw reports, screenshots, RED logs and tour output live in
   `evidence/p8/layout-polish/`; no old P9 evidence was overwritten.

Next safe step: obtain publication approval, then publish this medium package and merge
only after required checks pass. Only after it lands, begin the next separately scoped
source-completeness/DP package. Final release, performance and human acceptance remain open.

## 2026-10-10 — Read-only continuation while publication approval is pending

Historical status at inventory time: the layout package was local and uncommitted;
GitHub had no open PR and publication approval was pending. No next production
implementation was started.

The broader source-completeness check uses all 431 exact default-source goldens, whose
equality to the current registry was verified by the fresh 432-case GoldenTraceTest.
JavaCompiler runs with release 17, an isolated case classpath, no annotation processors,
only JDK util/math imports and an outer class for method snippets; it supplies no missing
helper or node/application definition. Result: 300 compile, 77 report only unresolved
platform node types, 53 have other unresolved helpers/state/constants/support types.
One intentionally C++ listing compiles with g++ C++17/vector/utility includes, but the
UI's SourcePane/CodeViewer always label it Java. Its Java rejection is not counted among
the 53 Java omissions. One helper-class-plus-method context error resolves in the outer
wrapper (`tree-rep-java`) and is excluded from the final failure count.

`evidence/source-code/compile-inventory.json` retains per-listing hashes, diagnostics,
classifications and limits; the existing source-repair/execution plans record the queue.
No trace/source/golden/backend/frontend implementation was changed. Compilation alone
does not prove answer agreement; platform-only diagnostics may hide more missing helpers;
method wrappers/imports do not establish standalone source completeness. This is a
default-listing diagnostic, not fresh HTTP source certification or an all-approach audit.
The separately tested DP repair and pilots retain their bounded execution certificates.

Next action still requires owner input: authorize publishing the verified layout package;
after it merges, take the source/DP repairs one medium package at a time. No project
completion, accessibility/performance/human sign-off or publishing authority is inferred.

Publication authorization follow-up (2026-10-10): the owner explicitly approved committing,
pushing, opening the PR and merging after required checks pass, then continuing the source
repairs. Publish the verified layout/evidence package first. The source repair work remains
separate; this approval does not assert that outstanding source/DP/human gates are complete.
Saved test-output text artifacts were normalized for trailing whitespace and terminal
blank lines only so the staged diff passes the repository's whitespace gate; test results
and diagnostics were not changed.

## 2026-10-10 — layout publication and complete-source helper batch 1

The owner answered "yes" to publication of the verified layout package, then separate
source repairs. The layout committed as `5b9e413`, PR #219, and squash-merged as
`e68e6f9` at 12:00 UTC. Push/PR backend and frontend CI, GitGuardian, Vercel preview,
post-merge CI and production Vercel status were all successful. No checks were bypassed.
The next implementation branch was cut directly from that merged main; no edits on main
or the owner's original Windows worktree. No approval for publishing this next package
is inferred from the bounded layout authorization.

### What changed

`fix/complete-source-helpers-batch1` repairs five of the read-only inventory's omissions:
Print LIS, Balanced Parentheses, Asteroid Collision, Next Permutation and Quick Sort.
Complete annotated Java 17 resources are owned by the registered `CompleteSourceTracer`
family, strictly loaded through the existing loader and cached only as immutable source.
There is no generic sketch, fabricated helper, ID dispatch list or new dependency.
Each source has imports where required, a standalone `Solution`, typed input/result,
actual algorithm and helpers; no import/outer-class/application scaffolding is supplied
by the executable contract. Sorting/permutation are in-place; survivor order and LIS
parent ties match the trace; first-element Quick Sort partitioning is retained.

Five existing tracer files change only their source ownership and remove incomplete
inline listings. Actual `run` methods, input specifications, narration, results and state
are untouched. Exactly five goldens change. Parsed comparison and representative reads
prove only `code`, `anchors` and `steps[].activeLine` differ. Shared phase anchors now
point at real reconstruction/return/base-case operations, not undefined calls or braces.

### Verification and exclusions

- Initial regression:17 cases ran with the original annotated listings;12 failed.
  Compilation/execution, ownership and phase assertions caught the defect. Five HTTP
  identity cases passed, since delivering the same incomplete source is not completeness.
- Final source contract:17/17 passed, including exact Java 17 compilation in an isolated
  classpath, default/alternate runs, all12 published expected examples, bounded negative,
  duplicate, tie, single-element, collision and seeded sorting cases; typed input binding,
  in-place identity, ownership and HTTP detail/full/delta source/anchor agreement.
- Two compiling mutations (reversed survivors and an unsorted sorting result) failed2/2
  selected cases. Both were restored before final suites and live services.
- The first full backend run had one failure: the intentionally stale Print LIS audit
  digest. Re-audit preserved recurrence, limits, reconstruction and planned alternatives;
  only its source hash and obsolete omission note were reconciled in both ledger inputs.
  No tests were weakened. Final rerun:8,040 tests,0 failures/errors,500 existing skips.
- Fresh npm ci, full frontend79 files/788 tests, production build and launcher smoke passed.
  Build unchanged:JS382.56kB/gzip121.89,CSS97.71kB/gzip17.75;
  `index-DbmbKZMa.js` / `index-CfkLxyUw.css`. Existing React act/router warnings remain.
- Live API:431 catalogued/traced,0 untraced/duplicates/orphans. All five detail-source
  hashes match the updated goldens. Chromium153 production preview:20/20 source journeys
  (all five resource-derived problems ×320/1366 ×both themes), exact first/middle/final
  live highlights, source keyboard ownership, retained step across Analysis/Code switches,
  no page-wide overflow or page errors. Both script/CSS assets stayed fixed per page.
- Real custom Balanced Parentheses input `[]{}()` and rejected `abc` rerun passed:
  correct input/source echo, successful sharing,400 error-summary focus, prior source,
  step and shared input retained. The 400 is expected validation, not a failed green run.
- Phone-dark and desktop-light Print LIS screenshots were inspected; complete reconstruction
  is readable in the existing internally scrollable source pane. The other theme captures
  are retained. Screenshots are bounded visual checks, not device/screen-reader certification.

Reused source probes now accept an explicit core resource family/output directory, while
their DP defaults remain unchanged. The baseline inventory and original DP evidence are
not overwritten. `evidence/source-code/core-batch1/` retains selected RED diagnostics,
final suite outputs, golden comparison, browser reports and screenshots. Saved text outputs
have trailing-whitespace/terminal-blank-line normalization only; RED excerpts are labelled
as excerpts, not byte-identical full logs. Initial ledger failure and mutations are not
counted as final GREEN runs. Separate locked dependency audit reports9 findings (4 moderate,
3 high,2 critical); no force-fix or upgrade was made, and release-security review stays open.

### Six review roles and remaining scope

Backend:exact delivered source compiles/runs;HTTP/input/budget suites unchanged and green.
Frontend:source delivery uses the existing atomic run path;no UI/hook/token/dependency change.
UI/UX:complete source and real highlights survive phone/desktop, themes, keys and view switches.
Product:12 independent examples and bounded edge cases,not a claim that all431 sources are solved.
Architecture:strict resource ownership discovered through the registry;no app helper dependency,
no source fallback,no dead tracer helpers removed if still used by actual execution.
QA:RED and semantic-mutation proof,full suites,read/parsed goldens and live browser checks.

This package is implemented locally and **awaits fresh publication approval**. Remaining
source work:48 other known non-platform omissions,77 authoritative platform contexts,C++
labelling and semantic certification of compiler successes. The five repaired listings
are not new recursion/memoization/tabulation options.54 DP candidate rows,D6/D7,frame-position
exceptions,real device/zoom/screen-reader/performance/learner review and release gates remain.

Publication authorization follow-up (2026-10-10): the owner answered "yes" to committing,
pushing, opening a PR and merging this five-source package after CI passes. Publication
is now in progress; the earlier awaiting-approval status above records the initial handoff.
The DP plan's obsolete Print LIS omission note and F30's already-merged layout disposition
were reconciled. No production code, test result or outstanding acceptance gate changed.

Publication outcome (2026-10-10): #220 merged as `7a5120e` after all PR checks passed.
Post-merge CI run38052279928 and Vercel frontend deployment passed. The public API
source probe timed out after45s; production backend source remains unverified. The
pre-publication status above is historical, not an outstanding PR. The owner subsequently
authorized continuation and parallel read-only audits; this is not publication approval
for the next package.

## 2026-10-10 — complete-source helpers, batch2 (local, awaiting publication approval)

Started from merged #220 / `7a5120e` on `fix/complete-source-helpers-batch2`.
The owner authorized continuation and parallel agents. Two agents performed independent
read-only candidate/contract reviews and final diff/oracle/probe checks; implementation
remained one coherent package. No work on main or the original dirty Windows worktree.

### Change set

Book Allocation, Painter's Partition, Shipping Within D Days and Minimum Days for
Bouquets now own standalone annotated Java17 `Solution` resources using the existing
strict `CompleteSourceTracer`. Missing max/min/sum helpers are included. Typed entry
parameters match authoritative fields; source midpoint arithmetic is equivalent within
caps and overflow-safe. Four old inline listings are removed. Tracer `run` methods,
input specifications, alternate cases, narration and state/results remain untouched.
No new dependency, frontend production change, generic source fallback or DP form.

The existing core source contract now covers nine owners. New edge tests enumerate
all cut patterns for selected seeded arrays (not every possible array) and independently
select disjoint bloomed intervals by DP. Books require exactly the available students;
painters and shipping allow idle capacity. Impossible/singleton/maximum-cap cases are
checked. Parameter types as well as names are verified. Semantic anchors target actual
increments, resets, branches and returns.

The golden comparison now discovers resources changed/new since its supplied baseline,
including untracked new files, instead of treating retained previous owners as new
repairs. Its exact non-source equality guard remains. Browser probes accept an explicit
screenshot representative and numeric chip-editor custom case; arrays and decoded shared
input are compared structurally. Existing core and default DP probe modes remain tested.

### Actual verification

- RED on old listings:21 source cases,4 failures; all17 previous cases remain green.
- Final core contract:29/29, all21 published examples, exact isolated Java17 compilation,
  default/alternate and independent edge executions, typed bindings, owned resource and
  HTTP detail/full/delta/source/anchor agreement. Compiling constant-answer and overlapping-
  bouquet mutations fail2/2 selected cases; restored before the final full suite.
- Full backend:8,052 tests,0 failures/errors,500 existing skips. Full frontend:79 files/
  788 tests, fresh npm ci and production build pass. Existing React act/router warnings
  remain. Concurrent suite timings were169s backend/178s frontend, not a performance
  acceptance benchmark. Launcher process-tree smoke passes.
- Build assets unchanged from #220: `index-DbmbKZMa.js` / `index-CfkLxyUw.css`;
  JS382.56kB/gzip121.89,CSS97.71kB/gzip17.75. No dependency-manifest changes; locked install
  still reports9 findings (4 moderate,3 high,2 critical), not fixed by this package.
- Exactly four goldens change only code/anchors/activeLine. The old comparison rejects
  this valid incremental batch; the new comparison passes without staging. Intentional
  resolvedInput.m mutation is rejected as non-source data, then restored and rechecked.
- Live API:431 catalogued/traced,0 untraced/duplicates/orphans. Authored statements remain
  390/431:41 missing, not silently counted as complete.
- Chromium153 production preview:36/36 real-backend Code-view rows, all nine core owners,
  320/1366px,both themes, first/middle/final exact highlights, source keyboard ownership,
  Analysis/Code step continuity, no page overflow/errors. Every served-source hash matches
  its current golden; identified script/CSS assets remain fixed on every page.
- Book Allocation custom [1,2,3,4],m=2 independently returns6. Rejected m=13 returns400,
  focuses the error summary and preserves source/step/shared input and shared step.
  Strengthened Balanced Parentheses and default DP/LCS custom compatibility probes pass.
- Phone-dark/desktop-light Book Allocation screenshots were inspected; other theme
  captures retained. Source overflow is internal to its existing scrollable pane.

Evidence: `evidence/source-code/core-batch2/`. Text contains explicitly labelled selected
log summaries/RED excerpts, not complete byte-identical logs. The original compile
inventory and batch1 evidence remain historical. A local backend terminated before
later ad-hoc diagnostics; body-read failures were excluded from passing evidence. A
fresh healthy server/real browser diagnostic reproduced the stale diagram below.

### Discovered existing defects and six review gates

Smallest Divisor accepts nums=[1,2],threshold=1 and falsely returns2; Matrix Median accepts
unsorted [[9,1,2]] and returns9 instead of2, with a separate even-default/odd-statement
contract mismatch. Main-agent TraceRunner probes reproduced both. Neither was silently
certified by copying its behavior into complete source. Visual inspection and a fresh
live browser confirm SearchSpaceCanvas shows answers[112,112]/probing112 at Book
Allocation's final answer113: it ignores the preceding low-only113 update. Parsed golden
comparison proves trace content unchanged from main. These corrections remain separately
pending; source browser checks do not certify every canvas label's mathematical truth.

Backend:exact source/input/HTTP/budget suites green. Frontend:unchanged production/session
path and full suite/build green. UI/UX:bounded source/keys/view/error-focus evidence,
with the existing diagram defect explicitly open. Product:independent examples/oracles,
real caps and no all431 correctness claim. Architecture:strict resource ownership,
no fallback/ID dispatch list/dependency addition. QA:RED/mutant proof, parsed/read goldens,
full suites and actual browser journeys. Independent reviewers found no introduced
blocking issue within this source-only scope.

No commit/push/PR/merge was performed; fresh publication approval is required. Next work
should prioritize the three diagnosed correctness paths after this medium package lands.
Remaining:44 historical non-platform omissions,77 platform contexts,C++ label and compiler-
success semantics,41 statements,54 DP candidate rows,D6/D7,layout-frame/device/zoom/screen-
reader/performance/learner/security/deployment/release gates. P7/P8/P9 are not complete.

Publication authorization follow-up: the owner answered "continue" to the explicit
commit/push/merge request. Publication of this verified batch is approved after CI passes;
the initial awaiting-approval status above is historical. No broader publishing approval
is inferred for the next correctness package.

Publication outcome: #221 squash-merged as `3a83671` on2026-10-10 after the exact branch
head passed PR CI, GitGuardian and Vercel preview checks. Post-merge CI run38057484886
and Vercel frontend deployment passed. The initial local/approval statuses above are
historical; batch2 is no longer an outstanding PR. Public backend-source verification
remains open. The next correctness package started only after this merge.

## 2026-10-10 — parametric input/search correctness (local, publication pending)

Base #221 / `3a83671`; branch `fix/parametric-search-contracts`. The owner approved
continuation and parallel agents, not publication of this new package. Two agents owned
disjoint backend changes; the main agent implemented the canvas, integration/probe guards,
goldens and evidence. Independent read-only review found no introduced blocking issue.
The original dirty Windows worktree and main were not edited.

### Implemented scope

Smallest Divisor rejects threshold<nums.length before any steps; Matrix Median rejects
unsorted rows rather than sorting user input. Both return field-specificHTTP400, preserving
the prior run through the existing session path. Valid even grids retain the lower median,
explicitly described as a visualizer extension of the original odd-cell task. Defaults,
valid answers and narration are not swapped. Both incomplete listings are replaced by
strict standalone Java17 Solution resources with real helpers and equivalent guards.

Book Allocation, Painter's Partition, Shipping Within D Days, Bouquets and Smallest Divisor
emit actual paired low/high on every search step. Feasibility scans carry the active mid;
updates/done omit it. Done states the exhausted interval; impossible early exits invent
no interval. SearchSpaceCanvas reads complete alias pairs, refuses null/blank/nonfinite
bounds, no longer treats students/exponents named m as probes, prefers current input
highlights and shows zero live candidates for exhaustion. Result comes only from the
current explicit answer, not ans or the last step. No hooks, routes, dependencies or new
DP form were introduced. Five owners—not all27 SearchSpace owners—receive full snapshots.

### Verification and deliberately rejected regressions

- Valid input/source RED:10 selected cases,9 assertion failures. Snapshot RED:16 cases,
  14 failures; two existing impossible alternates correctly pass. Canvas RED:26 cases,
  11 failures. Preliminary test-compilation failures during parallel test development
  were excluded from assertion-RED evidence; old-hierarchy-compatible harnesses were fixed
  before the recorded runs. Supplemental truncated-workspace protection is not claimed
  to fail on the old workspace, which already guarded finish/watched.
- Combined focused GREEN64 cases:36 exact-source,8 input contracts,20 snapshots.
  Eleven core owners/all26 published examples compile in isolation with typed bindings
  (including int[][]), run defaults/alternates and agree with HTTP source delivery.
  New oracles cover426 exhaustive small divisor input/threshold combinations and66
  flattened-order matrix cases, plus caps and invalid standalone contracts.
- Compiling constant-divisor/upper-median mutations fail2/2. Stale input-highlight and
  ans-as-final-result canvas mutations fail separately. A resolvedInput.m golden mutation
  is rejected. All mutations are restored, with selected GREEN/full checks afterwards.
- Existing registry growth RED:431 cases,2 validation errors,151 unchanged skips.
  Its generated eight-element divisor input retained threshold6, and cyclic matrix rows
  became unsorted. Class-based fixture adaptations grow a feasible capped threshold and
  sorted bounded upper tails, increasing real probes. No ID-dispatch list, growth assertion
  removal or added skip. GREEN431 cases/0 failures/errors/151 skips; final suite repeats it.
- Final backend8,087 tests,0 failures/errors,500 existing skips; frontend79 files/807 tests,
  fresh npm ci, production build and launcher process-tree smoke pass. JS382.91kB/gzip121.97,
  CSS97.71kB/gzip17.75; assets index-Cl9l6aq6.js/index-CfkLxyUw.css. Existing act/router warnings
  remain; suite timings are not a performance acceptance result. The locked install still
  reports9 dependency findings (4 moderate,3 high,2 critical); no force-fix or manifest edit.
- Exactly six goldens were regenerated and read. The new scoped comparator allows source/
  anchors/activeLine for two resource owners and low/high/mid additions for five searches.
  Every pre-existing bound, other variable, answer, input, narration, structure and step
  count stays identical. The original source-only comparator is not weakened or misused.
- Real API stats431 catalogued/traced,0 untraced/duplicates/orphans; authored statements
  remain390/431. Chromium153 production preview:44/44 Code-view rows (11 owners,320/1366px,
  both themes), exact highlights, source keys, view/step continuity,0 overflow/page errors;
  every served-source hash equals its current golden and build assets are fixed per page.
- Range journey30/30 (5 owners ×320/390/1366px ×both themes): first/middle/final paired
  range/probe, zero remaining candidates, no stale terminal probe/live marker, explicit
  correct result and completion,0 page overflow/errors. Book final now states [113,112],
  0 left of114, Result113. Two phone shared-link journeys restore input before step3,
  verify Divisor [1,2]/threshold2→2 and Matrix [[1,2]]→lower1, then reject threshold1/
  unsorted [[3,2]] with field errors, error focus and prior source/step/shared input retained.

Evidence: `evidence/source-code/parametric-contracts/`. Test text is explicitly labelled
selected summaries/excerpts, not full byte-identical logs. Source and range probes use the
real backend, production preview, reduced motion and the normal execution rate limit;
the new range probe decodes actual delta responses before examining snapshots. An initial
phone capture showed playback after seeking; the final capture scrolls to the range/result.

### Six review gates and remaining work

Backend: normal input validation/caps plus algorithm preconditions, HTTP errors, independent
answers and complete source tested. Frontend: existing atomic session preserved; missing/
invalid state stays absent, no false completion, CSS tokens/dependencies unchanged. UI/UX:
both themes/phone/desktop checked, textual range/result state and error focus; no new keys
or focus theft. Product: honest lower-median extension and bounded certification, not a
claim all431 algorithms are complete. Architecture: strict resources, coherent snapshots,
no fallback/ID-dispatch list/dead inline sources. QA: actual RED/mutation/full-suite/read-
golden/browser evidence; existing tests and skip counts are preserved.

No commit/push/PR/merge for this new package. Fresh publication approval is required.
Remaining:42 historical non-platform source omissions,77 platform contexts,C++ labels,
compiler-success semantic review,41 statements,54 DP candidates/D6/D7,broader renderer
acceptance, useful-frame/device/zoom/screen-reader/performance/learner/security/deployment/
release gates. Local browser checks do not certify production backend source. P7/P8/P9
and the full project remain incomplete.

Publication authorization follow-up: the owner answered "continue" to the explicit
commit/push/merge request for this verified batch. Publication is now approved, with merge
conditional on passing CI. The initial awaiting-approval statements above are historical;
no publication approval is inferred for subsequent packages.

## 2026-10-10 — Owner-requested five-problem DP batch

Branch `feat/dp-requested-approaches`, cut from merged #222 / `cb56b83`. The owner
prioritized exactly LIS, Stock with Transaction Fee, Minimum Insertions to Palindrome,
Count Partitions with Given Difference and Ninja and His Friends, then explicitly
requested “commit, push and merge after done”. No unrelated next phase was started.

### Implementation and regression proof

- Twelve new executable alternatives provide genuine recursion, memoization and
  tabulation paths, seventeen offered executions total. All five retain the exact
  canonical tracer/default/source and old links. Palindrome's LCS-with-reverse and
  Ninja's rolling slices remain named existing fourth options; direct interval/full3D
  tables really implement the memo recurrence bottom-up, not renamed optimized code.
- Request-local instrumentation receives each owning tracer's actual recurrence.
  Call IDs are distinct, frames enter/leave honestly, the budget is checked before
  descent, full state keys cache known zero, and hit events expand no children.
  Unknown cells stay unknown. Ninja memo shows the current labelled row; full tabulation
  retains all slices and explains next-row reads without fabricated same-slice arrows.
- Safe alternative bounds and joint partition-table limits are served and enforced.
  Existing positive-only partition and nonnegative-grid contracts remain unchanged.
  Comparison now displays declared row/column ceilings without invented minima.
- RCA-062: differing defaults exposed that untouched LIS input drifted from eight to
  six values on selection. The new RED hook case failed before the fix. A first
  rendered-value snapshot then failed the existing same-tick replace/select case;
  functional preservation now retains queued edits. Selecting pauses, preserves the
  draft and never executes/shares. Explicit defaults replacement remains available.
- Memo-store glyphs were also checked: a new assertion failed5/5 before restricting
  the glyph to actual base/store events. Return/enter/done no longer suggest another
  write. Initial discovery was RED before registration; constant-zero displayed
  recursive-source mutations fail5/5 independent oracle cases, and treating cached
  zero as unknown fails5/5 memo-reuse cases. Slice/grid UI assertions give2 valid RED
  cases. All mutations are restored; no existing assertion or timeout was weakened.

### Final local verification

- Fresh locked npm install; `npx vitest run --maxWorkers=2 --minWorkers=1`:80 files /
  811 tests pass; `npx vite build` passes. An earlier default-worker rerun competed
  with compilation and hit existing5-second test deadlines; it was interrupted and
  excluded, not passed or “fixed” by relaxing timeouts. The final full suite includes
  all the same tests. Existing act/router warnings remain.
- `mvn -B test`:8,131 cases,0 failures/errors,500 unchanged skips;44 new requested-DP
  cases. `mvn -B package -DskipTests` and `bash start-smoke-test.sh` pass.
  `mvn -B test -Dtest=GoldenTraceTest -Dgolden.regenerate=true`:432 cases pass; the
  resulting canonical content diff is empty (only line-ending/index refresh needed).
  No golden, manifest, lockfile, dependency or canonical source content changes.
- All17 exact displayed solutions compile independently and agree with independently
  enumerated references on51 deterministic cases per problem:867 executions for each
  of the tracer and source paths, not867 unique inputs. Only two preserved canonical
  method snippets receive an outer Solution class, never missing-helper scaffolding.
  Oracles enumerate LIS subsequences, completed stock trades, palindromic subsequences,
  indexed subset assignments and pairs of complete robot paths. All12 authored
  examples are checked, with explicit refusal of oversized recursive examples.
- Real packaged backend, normal execution rate limits, fixed production-preview assets:
  29 API cases compare decoded full/delta snapshots and served source/type/complexity/
  input identity. Defaults and all12 alternative maximum cases finish without truncation;
  largest measured full response1,474,328 bytes, maximum199 actual calls (renderer cap220).
- Final browser rows168:50 Chromium journeys at320/390/768/1366/1440px ×both themes;
  48 largest tree/memo/new-table rows at320/1366px;20 Firefox155 journeys;20 native
  200% Chrome zoom journeys (effective320/683px);30 preserved-default rows across
  five widths/both themes. View changes execute nothing; explicit runs pair source,
  input, answer and share identity; comparison retains the main run; shared links
  restore input before step;400 keeps the prior link and focuses the summary.
  All ten LIS default rows preserve the eight-element draft and explicitly reject
  recursion. No page-wide overflow, browser errors or duplicate primary tree canvases.
- All final browser manifests name `index-CEI0RuNU.js` / `index-CfkLxyUw.css`.
  JS383.34kB/gzip122.14; CSS97.71kB/gzip17.75. Live stats431/431,0 untraced/duplicates/
  orphans. Updated per-problem inventory credits7/56 verified,49 pending, never another
  problem's evidence. The locked audit still reports9 existing findings; none resolved.

Evidence: `dp-approaches/requested-five/verification.json`, five browser manifests,
`api-results.json` and nine captures; reproducing probes are adjacent `.cjs` files.
Desktop LIS/palindrome tables, maximum Ninja full3D and the phone memo caption were
visually inspected. Screenshot “recursion” in standard names is the initial shared
entry; those stage captures are the subsequently selected table. Maximum captures
name the displayed form. The native zoom wrapper lacked `version()`; its first completed
interaction sweep failed metadata saving and is excluded. CDP obtains its actual version,
contexts now close per page, and the full20-row sweep was repeated successfully.
Earlier old-build/interrupted/harness runs are not final acceptance evidence.

### Six review gates and boundaries

Backend: actual served discovery/identity, all field limits and joint budget, invalid
inputs/approach refusal, strict registry defaults, per-request state and both trace
budgets verified. Frontend: one session/URL owner, preserved draft and failed run,
late-request guards retained, truthful absence and no dependency/CSS-token changes.
UI/UX: one primary canvas, closed optional memo companion, compact existing selector,
actual slice labels and limits, both themes/phone/keyboard focus/zoom checked. Product:
three real transformations, existing optimized formulations preserved, visualizer caps
not platform rules and no claim all DP candidates are complete. Architecture: non-bean
alternative tracers through providers, real request-local recurrence instrumentation,
strict source resources, unchanged canonical registry/goldens, no fallback. QA: valid
RED/mutation/oracle/source/full-suite/golden and real browser seam checks as recorded.

The publishing PR/merge and its CI are recorded in GitHub after this verified snapshot;
owner authorization is explicit and merge remains conditional on passing checks. This
is not production backend deployment certification, a real-device/virtual-keyboard or
human screen-reader/learner sign-off, or a broad performance result. D6/D7,49 remaining
DP candidates,42 historical source omissions,77 platform contexts,41 statements,
language/security/device/performance/deployment/release gaps and P7/P8/P9 remain open.

## 2026-10-12 — continuation: actionable preserved-input guidance (local, not published)

Authoritative starting state: clean native worktree `/home/prem/dsa-p8`, merged main
`b3a3497` (#223), no open PRs, successful post-merge CI38072295837. The original
Windows worktree remains untouched. The active completion goal resumes implementation;
publication of this new package is requested separately, not inferred from approval
of the previous five-problem batch. Working branch: `fix/approach-input-guidance`.

### The reported LIS journey

The canonical eight-value example is correctly preserved when recursion is prepared,
but recursion allows at most6 values. A400 kept the old run; Code/Analysis told the
learner only that some fields were rejected. This package improves that recovery,
not the algorithm or its safe limits:

- The selector explains mismatches using the selected approach's declared size/value
  bounds, including actual INT_GRID row/column limits. It does not invent a problem-id
  rule, act as a second InputValidator, or declare an input valid when hints are absent.
- Adjust input preserves all values, pauses, returns to Playground when necessary,
  scrolls below the sticky rail and focuses the editor heading.
- Replace input with this approach's example is an explicit replacement of the draft.
  It never runs or shares; the old source, trace, selected step and input echo remain.
  Both recovery actions are disabled during loading, pending execution and restoration.
- Code/Analysis show the server's actual field-specific reasons, with the old-result
  label and editor action. Server validation remains authoritative. Grammar/joint
  constraints and missing/malformed input are not duplicated in these hints.
- Validation failures capture submitted input, problem and executable together. Only
  a structurally matching current draft/selected executable receives field errors;
  edited or replaced drafts instead retain a separately labelled earlier rejection.
  That disclosure renders exact JSON, not a summary that assumes validated values.
- Partial drafts seeded before a spec arrives receive omitted authoritative defaults;
  explicit null/empty/zero and same-tick edits remain intact. Preparing another approach
  freezes the old visible defaults before adopting the new schema.
- Only a newly observed rejection focuses the error summary. A stable workspace tracker
  survives editor remounts, so editing back to rejected values or switching views does
  not steal focus. Rejections stay visible in Focus mode; Fix reveals the editor first.
- Empty/malformed grid input is preserved as raw JSON with an explicit repair message,
  never fabricated as [[0]] or passed to unsafe row.map calls. Restore defaults remains
  an explicit draft-only replacement; backend validation is unchanged.

### Verification and review

- Seven final UI regressions fail against `b3a3497`'s selector/workspace;22 pre-existing
  approach integration cases pass there. The fix is restored after the bounded check.
  Initial tests without jest-dom setup are excluded; the final baseline run has actual
  missing guidance/actions and missing field-message assertions, not harness failures.
- 42 new frontend cases cover those journeys, genuine scalar/string/array/grid types,
  zero/null/absent limits, no mutation, selected-spec changes and all three busy states.
  Further RED proofs:5 validation-identity failures,4 partial-default failures,
  2 malformed captured-JSON failures,1 focus-identity mutation failure,2 remount/Focus
  failures and5 invalid-grid failures. These staged proofs overlap and are not summed
  as distinct regressions. All production mutations were restored before acceptance.
  Clean `npm ci`; final full suite83 files/853 tests passes without weakening assertions.
  One redundant pre-submit URL snapshot assertion was removed; live successful sharing
  and failure-retention assertions remain. Production build: JS388.79kB/gzip123.80;
  CSS98.74kB/gzip17.92, identified by `index-CsVZSNeu.js` / `index-DwejRBy7.css`.
- Unchanged backend:8,131 reported cases,0 failures/errors,500 existing skips. Maven
  package and launcher process-tree smoke pass. No backend/golden/dependency change.
- Final real-backend production-browser sweep:36 rows, Chromium153 and Firefox155.
  LIS:five widths320/390/768/1366/1440 ×both themes ×both engines (20). Ninja:grid
  width hints at320/1366 ×both themes ×both engines (8). Climbing Stairs focus journeys
  at320/1366 light in both engines (4), and malformed shared Ninja rows at320 light
  in both engines, once with a null row and once with a numeric row (4).
  Four LIS rows hold a genuine server400 while the learner edits; late errors preserve
  that draft and its focus. Climbing verifies error reappearance, editor remount and
  Focus recovery. Malformed-grid journeys verify exact JSON, no crash/fabricated cells
  and explicit Restore defaults edits only. Normal execution rate limits remain active.
  Checks include actual400
  reasons in Code/Analysis, old-run/link retention, explicit example-only editing,
  real six-value recursive answer3, native Tab/Enter recovery, visible focus outline,
  unobscured editor heading,44px actions and no page-wide overflow. Final manifest dated
  2026-10-12T16:21:14.317Z names the final build above and supersedes earlier28/32-row
  snapshots. The optional late-response flag is true only in its four scheduled LIS rows;
  false elsewhere means not scheduled, not a failed assertion.
  Phone guidance and rejection viewport captures were visually inspected; full-page
  screenshots can capture off-viewport fixed elements and are not the final captures.
- Parallel independent review found and corrected an initial GRID/INT_GRID seam
  mistake and reviewed the added validation/draft/focus/raw-grid boundaries. The final
  reviewer found no additional must-fix. Native keyboard activation/traversal
  is covered in the browser rather than claimed from a unit-test click.
- The first public LIS detail probe timed out; a later retry returned200 and advertised
  Recursion6/Memoization9/Tabulation16. The follow-up production verification script
  checks exact deployed source/spec/identity, full/delta and recorded answers against
  current local source and previously independently verified default cases. Its final
  manifest passes all17 offered default executions for the requested five and all11
  repaired core canonical source listings, with hashes. This closes those earlier
  scoped deployment observations; it is not an all-input/all-catalogue load test,
  public browser verification of this unpublished UI fix or rollback certification.

Evidence/probes: `dp-approaches/input-guidance/`, `input-guidance-journey.cjs`,
`verify-public-requested-five.cjs`. No PR is created by this local evidence snapshot.

Publication follow-up (2026-10-12): the owner explicitly requested “commit, push and
merge the changes”. Approval is now granted for this package. A final frontend suite
and production build are rerun before publishing; PR/merge and CI outcomes are recorded
in GitHub. Earlier approval-requested/local-only wording describes the verification
snapshot, not a continuing approval blocker. No next implementation package is stacked.

### Next work and unchanged boundaries

Parallel read-only source audit recommends a four-owner string package: Reverse Every
Word, Rabin–Karp, Infix to Postfix and Infix to Prefix. Their current listings omit real
helpers/constants. Reuse standalone source ownership and `DisplayedCoreSolutionTest`;
preserve actual hash constants, final-window/longer-pattern handling, spacing and both
infix associativity rules. Expression grammar is a separate diagnosed input-contract
gap: allowed characters alone admit unmatched parentheses. Do not silently combine a
source-only golden update with altered trace semantics or call compilation certification
of all431 solutions. Historical source omissions remain42 until verified repair.

The fresh locked dependency audit still has9 vulnerable package entries (4moderate,
3high,2critical), not nine distinct advisory records. Two moderate production entries
are Router/Router DOM; seven are development tooling. Compatible nanoid/source-map-js
patches and explicit Vite/Vitest and Router migrations are separate reviewable packages;
do not run forced audit fixes or dismiss critical development-worker risks. Nothing in
this UI package resolves them.

The full completion objective stays active:49 DP candidates, D6/D7,42 historical source
omissions,77 platform contexts,41 statements, language honesty, broad renderer/device/
virtual-keyboard/zoom/screen-reader/learner/performance/security/release and rollback
work remains. This fix does not close P7/P8/P9 or certify the whole public catalogue.

## 2026-10-13 — complete string sources, batch3 (local, publication pending)

Starting authority: merged main `3a570c7` (#224), successful PR/post-merge CI and
production frontend deployment, no open PRs and a clean native worktree. The original
Windows worktree remains untouched. The owner resumed the full completion goal and
requested two hours of work. Branch: `fix/complete-string-source-batch3`. Publishing
approval for this new package was requested separately; it is not inferred from the
prior package's commit/push/merge instruction. No later implementation package is stacked.

### Source repair and invariants

- Reverse Every Word now owns a complete typed Solution with its actual in-place
  character-swap helper. All original spaces, including repeated/leading/trailing/all
  spaces, stay in place. The visualizer's existing extension beyond the authored
  platform statement is preserved, not silently tightened or normalized.
- Rabin–Karp now owns a complete typed Solution using actual BASE256/MOD101, a real
  hash helper, exact comparison after hash equality, negative-remainder normalization
  and a final-window guard. The first substring is formed only inside a valid window;
  a longer pattern safely visits no windows. The existing window anchor now highlights
  the actual window-bound loop, not an unexecuted comparison for a no-window case.
- Only these two owners migrate from StringTracerSupport to CompleteSourceTracer,
  retain explicit String dsType and use the same package-visible field helper.
  Their run methods, alternates and following siblings compare byte-for-byte with
  the merged baseline; input fields retain identical values/constraints/defaults.
  No frontend production, dependency, lockfile, registry-ID or trace-data changes.

### Regression and independent review

- Two new source tests fail against the original listings. A separate Java17 compiler
  diagnostic adds only a class wrapper and JDK imports to the old snippets; both still
  fail on missing reverse or hash/roll helpers, so the defect is not just missing wrappers.
- Independent reversal fixtures:1,364 exhaustive strings over letters/apostrophe/space
  plus7 explicit boundaries. Independent naive-match fixtures:868 exhaustive pairs,
  9 explicit edge cases and80 seeded30/12-cap pairs. These2,328 fixtures execute both
  tracer and compiled-source paths, not2,328 unique inputs. The13 core owners' default/
  alternate cases and all30 published examples remain covered by the generic contract.
- The compiled hash helper and each live window's hash are checked against independent
  expanded polynomial arithmetic. Literal constants alone cannot hide a bogus helper.
  Typed return declarations and actual Integer indices are checked; printed list equality
  alone cannot distinguish numeric strings from integer answers.
- Compiling no-op reversal and hash-only matching mutants fail2/2 selected cases;
  a compiling zero-hash helper fails1/1 even with the correct constants present.
  A raw-list numeric-string mutant fails the runtime element-type guard. Wrong String/
  List<Integer> declaration mutations fail2/2 declaration checks; the raw-element mutation
  fails1/1 despite identical printed indices. These6 compiling mutation checks are separate;
  their final outcomes and the
  restored full-suite result are recorded in `core-batch3/verification.json`.
  Staged proof counts overlap and must not be summed as distinct new tests. A first
  implementation compile caught a missing DsType import; corrected, and excluded from
  acceptance. No assertion, timeout, growth fixture or skip was weakened.
- Independent read-only review found no new production must-fix. It proposed the typed
  result guard and precise no-added-wrapper README wording; both were adopted. It also
  verified completed manifests, source hashes, input identities and three-request counts.

### Browser and scope evidence

Real packaged backend with normal60/minute execution limits; fixed production-preview
assets `index-CsVZSNeu.js` / `index-DwejRBy7.css`.104 default-source rows pass:13 core
owners ×320/1366px ×both themes ×Chromium153/Firefox155. Exact source hashes agree with
current goldens; first/middle/final highlights, source End ownership, retained view/step,
no page errors or horizontal overflow and identical served assets are checked.

Sixteen custom journeys pass: two widths/two engines for preserved mixed spacing,
60 spaces, a rejected hash collision followed by a genuine final match, and a longer
pattern with no matches. A400 focuses the summary and retains prior source/step/shared
input. Every journey observes exactly3 executions; view changes execute nothing.
The one-step all-space run intentionally omits default step1 from its shared URL.
Two older Balanced Parentheses and LCS custom compatibility journeys also pass.
Chromium phone-light and Firefox desktop-dark viewport captures were visually inspected.

Golden regeneration passes432 cases. Exactly two parsed goldens change only code,
anchors and highlighted lines. Full frontend83 files/853 tests and build pass after
fresh npm ci; JS388.79kB/gzip123.80, CSS98.74kB/gzip17.92. Full backend, final source
contract, packaging and launcher results are reconciled in the final verification
manifest:8,137 reported backend cases,0 failures/errors,500 unchanged skips;42 source
contracts across13 owners,0 failures; final package and launcher smoke pass. The full
suite includes the final helper/type guards after all six mutations were restored.
Probe-helper tests pass3/3. Existing nine vulnerable dependency entries remain.

Evidence: `evidence/source-code/core-batch3/`, the existing now dual-engine source probe
and extended custom probe. Server processes started for these journeys were stopped
after completion, before later Maven mutation/verification runs. This is not deployed
backend-source verification of these unpublished repairs or human/device/learner/
performance/release sign-off, and it does not close P7/P8/P9 or D6/D7.

### Newly confirmed, separately scoped metadata work

Rabin–Karp's live metadata says graph O(V+E), visited arrays and recursion; Reverse
Every Word's metadata incorrectly says O(1) auxiliary despite its char[]. These values
originate in provider bulk templates and are snapshotted into canonical approaches,
then served on detail/selector/executions. A separate provider-owned correction must
precede registry snapshots and test independently expected bounds across all seams.
The audit also found identical graph text on all nine advanced-string rows and generic
linear text on nested-loop palindrome/beauty owners; broader metadata is not certified.
No generic replacement or silent metadata change is included in this source-only package.

Merged main still has42 historical non-platform omissions; this verified package prepares
40 remaining after publication.77 platform contexts,41 statements,49 DP candidates,
C++ language honesty, infix grammar/full sources, metadata, broader source semantics,
dependency/security, device/accessibility/zoom/performance/learner/release and rollback
gates remain. The full completion objective stays active, not redefined around this batch.

Publication follow-up (2026-10-14): after the request to commit/push/merge this verified
package and then continue, the owner instructed “continue working for next 2 hours”.
This normal user response is the go-ahead for the proposed publication workflow, not an
automatic goal continuation. The42 source-contract cases pass again on2026-10-14; the
package is published through a PR with both CI tiers required before merge. Final
publication/CI state is the GitHub record. No next implementation package begins until
this package lands.

## 2026-10-14 — batch3 published; infix grammar and complete sources

The owner resumed with “continue working for next 2 hours” after the explicit request
to publish verified batch3. That real user response authorized the proposed publication,
not an automatic goal continuation. Batch3 committed as `3f1c3b4`, merged through #225
as `bec487c` after backend/frontend CI, GitGuardian and Vercel passed. Post-merge CI also
passed. Only then was `fix/infix-source-validation` cut from merged main. The original
dirty Windows worktree remains untouched.

A bounded public check confirms both batch3 detail sources and8 full/delta executions
of4 independently known cases: Rabin–Karp collision/final match, longer pattern with no
window, mixed spacing/apostrophe reversal and60 spaces. Inputs/source/identity/known
answers and normalized full/delta states agree;431 traced/0 duplicates. The first Node
fetch attempt timed out; curl succeeded. `infix-contracts/public-merged-string-225.json`
records the precise scope and source baseline, not proof of the whole deployed commit,
every catalogue answer, metadata or release/rollback readiness.

### Local infix package

Both converters accepted allowed-character strings that were not valid binary infix:
`(A+B`, `A+B)`, `A++B`, `AB`, `()`. They returned HTTP200 and successful completion,
including literal parentheses or an empty answer. A character whitelist was not a
grammar. The displayed Java omitted precedence, and Prefix also omitted reverse-and-swap.

Each input spec now declares `requireInfixExpression`. InputValidator enforces operand/
operator order and balanced nonempty groups before source parsing or execution; errors
belong to `expression`. Served help names binary operators, A-Z operands, grouping,
and the exclusions (unary operators, spaces, implicit multiplication). The bounds,
defaults, alternate inputs, canonical identities and Stack renderer are unchanged.

Both owners use the existing strict core-source family with complete standalone Java17,
typed `String solve(String expression)`, real helper bodies and independent validation.
The standalone solver is not artificially capped at the UI's40 characters. Source
anchors still describe each actual operation; no fallback or new dependency is added.
Randomize gains a bounded grammar-aware generator only for flagged strings, rather than
the prior lowercase output. It edits the draft and requires explicit Run. Other regex/
string generation and broader randomizer contracts remain outside this package.

Critical review also found Prefix's equal-`^` pop narrated as `3 < 3`. Its answer and
state were already correct. The custom-run message now explains reverse-scan associativity;
strictly-higher pops keep their existing message. No valid algorithm/answer/state changes.

### Proof and local verification

- All39 initial selective backend cases fail on the original listings/validation:
  two source cases plus37 independent converter grammar/API/spec checks. Even a class
  and JDK-import wrapper leaves the original helpers undefined.
- Each source is compared with a recursive-descent expression tree on233 valid unique
  expressions;4,673 invalid unique expressions are rejected by both compiled source
  and InputValidator. The sets include exhaustive short strings, explicit grouping/
  associativity/cap cases and seeded constructions. Defaults/alternates and35 authored
  examples across15 core owners are additional, not duplicate-counted as new fixtures.
- Shared-validator removal fails36/38 selective checks; two served-declaration cases
  still pass as expected. Compiling flipped-associativity sources fail2/2, and removed
  standalone guards fail2/2. All restored.
- Two initial frontend grammar regressions fail before implementation; disabling the
  finished generator branch fails all4 new tests across36 selected cases. Existing
  tests are not weakened. The unavailable Vitest matcher was replaced by equivalent
  call-count and exact-argument checks; that failed attempt is excluded.
- The new narration test and browser guard are RED on the original false message.
  An intermediate test overclassified a popped `^` with incoming `*`; its one failing
  full run is excluded. The final test uses the actual incoming highlighted character,
  adds a strict-greater negative guard, and is re-proved RED on the original `3 < 3`.
- Final backend passes8,183 reported cases,0 failures/errors,500 unchanged skips;
  core-source contracts48, infix-specific cases38. Packaging and launcher smoke pass.
  Frontend83 files/857 tests and build pass; JS389.24kB/gzip124.01, CSS98.74kB/gzip17.92.
  Dependencies/lockfile are unchanged; nine existing vulnerable package entries remain.
- Golden regeneration passes432 cases. Exactly two default goldens differ, and parsed
  comparison permits only source, anchors and highlighted lines. Default narration and
  state are unchanged. The custom equal-exponent narration correction is explicitly scoped.

Final browser checks on the packaged post-narration backend pass170 completed journeys:
120 default-source rows,16 link/Randomize/Focus/reload sessions,32 custom-run/rejected-run
cases and2 older-family compatibility journeys. The16 cap cases genuinely render19 DOM
items but still require vertical scrolling; they are included in the32 custom cases.
Both engines,320/1366, both themes, source hashes, served build identity and package
timestamps are reconciled in `evidence/source-code/infix-contracts/manifest-audit.json`.
No page errors or horizontal overflow; the existing phone useful-source-height limitation
remains open. Earlier pre-narration manifests are superseded,
not counted twice. No Maven command runs while the same worktree serves a journey.
An optional publication question has been sent; the infix package remains local until
the owner approves commit/push/merge. No subsequent implementation package has started.

Remaining:40 historical non-platform omissions on merged #225,38 after infix lands;
77 platform contexts,41 statements,49 DP candidates, canonical string complexity defects,
C++ honesty, broader source/randomizer semantics, dependency security, D6/D7 and P7/P8/P9.
Phone useful-frame exceptions, human/device/virtual-keyboard/screen-reader/zoom/performance/
learner acceptance and release/rollback remain open. This is not project completion.

### Read-only preflight while awaiting infix publication approval

No next implementation package was started.89 paced local API cases check four possible
source candidates independently: Count Good Numbers passes every allowed n=1..60 using
iterative BigInteger choices;12 SPF cases (1, primes, prime powers, cap100000) match trial
division. Phone `777777` truncates at2,367 steps/2 MB after1,014 of4,096 captures; the
five-digit four-letter case and six-digit three-letter case finish. Gas Stations has4/9
sampled two-decimal disagreements with independent rational-candidate enumeration,
including `[0,1000],k=2`:333.34351 versus1000/3. These are not source-only repair candidates
until their input/precision/result contracts are corrected. Generic complexity text is
also inaccurate for all four; Phone still lacks an authored statement.

Inspection found a higher-priority, pre-existing trust-boundary defect: INT, INT_ARRAY,
INT_GRID, BINARY_TREE and LINKED_LIST convert `Number.intValue()` before checking bounds.
Ten real requests show9 accepted aliases, including positive/negative Long and BigInteger
overflow. Graph payload conversion is checked, but graph scalar start is not. A real
Chromium UI reproduction accepts n4294967297, keeps it in the draft/share link and shows
actual input1/answer5 without a field error. Canonical spec inventory identifies478 numeric
field declarations across340 problems using the unchecked paths; not every endpoint was
individually reproduced. Numeric code is unchanged in this branch. RCA-066 is open.

Read-only npm audit confirms9 vulnerable entries/11 unique advisories, including2
production-only Router entries. Registry-suggested major Vite/Vitest/Router versions and
plugin/Node peer metadata are recorded, not installed or declared validated. No dependency
or lockfile changed. This is not a backend dependency audit or an exploitability sign-off.

Reports: `infix-contracts/next-candidate-preflight.json`, `numeric-boundary-preflight.json`,
`numeric-boundary-browser.json`/PNG, `numeric-field-inventory.json`, `dependency-preflight.json`.
They are explicitly separate from the170 passing infix browser journeys and do not
constitute fixes or permanent RED-first regression suites for the newly found defects.

### Publication authorization and next implementation sequence

The owner explicitly requested “do 1,2 and 3”: publish and CI-gated merge the
verified infix package, then implement numeric exactness, Gas Stations precision and
Phone Letter Combinations budget correctness. The infix verification above records
the pre-publication snapshot; GitHub remains authoritative for its eventual merge.
The following correctness packages remain separate and land in sequence.

1. **Exact numeric validation, one correctness PR.** Reuse the checked-conversion idea
   already present for graph values at the shared InputValidator boundary, before any
   narrowing. Add RED-first Long/BigInteger positive/negative overflow and valid32-bit
   boundary tests for every numeric field kind. Preserve null tree slots, element/row
   numbering, all existing schema checks and Graph refusals. Assert field-specific400
   with no trace, and a real rejected-run UI preserving prior source/step/link. Valid
   goldens should not change. Do not rely on disabled buttons or client-only validation.
2. **Precision and input-budget correctness, separately scoped PRs.** For Gas Stations,
   establish a defensible epsilon/iteration/display contract, independent rational oracle,
   current paired continuous bounds and largest accepted trace budget, with source and
   authored examples updated together. For Phone, justify the branching/cap budget,
   preserve rejected input identity, add complete source and a genuine enumeration-result
   contract/statement; do not replace the algorithm's List result with a count-only solver.
3. **Authored per-owner complexity, a bounded metadata PR.** Correct provider-owned
   values before SolutionApproachRegistry takes immutable canonical snapshots. Test exact
   independently expected values on detail, approach summaries and full/delta default/
   custom executions. Do not patch only a late controller view or replace one generic
   template with another. Keep trace instrumentation distinct from algorithm cost.
4. **Next simple source batch.** Count Good Numbers and SPF are the cleaner candidates:
   missing constants/helpers, correct measured runtime answers. Retain exact algorithms,
   typed results, independent oracles, real operation anchors and strict resource ownership;
   fix stale even/odd comments and actual preprocessing documentation. Establish RED on
   old code, then full compiler/API/budget/golden/browser gates. Phone and Gas need the
   correctness seams above, not just KEYPAD/max helper bodies.
5. **Security migration PR sequence.** Review current official migration/peer requirements;
   upgrade compatible existing packages without force/legacy-peer bypass. Preserve all
   lifecycle/URL/concurrent-router assertions and compare production output/browser parity.
   Re-run full and production-only audits; do not declare release ready from dev-only
   mitigations or a partial transitive patch. Backend dependency review remains separate.

Continue the38 remaining historical omissions after infix,77 authoritative platform
contexts,41 statements,49 DP candidate reviews/implementations and D6/D7; then complete
the still-open P7/P8/P9 human/device/accessibility/performance/release gates. Source
compilation alone is not mathematical, metadata, UI or project-completion certification.

## 2026-10-14 — Infix publication and exact numeric validation

The owner explicitly requested items1–3. Infix published as #226, squash
`be91011964587e3dfe8317e0813714fe82eeb6ab`, after both branch/PR backend and frontend,
GitGuardian and Vercel checks passed. Post-merge CI38616913383 also passed.

The next separate branch, `fix/exact-integer-validation`, fixes RCA-066 at the shared
InputValidator boundary. Exact conversion precedes all scalar/array/list/tree/grid
bounds; the existing graph conversion delegates to the same helper. BigInteger uses
intValueExact, integral JSON wrappers must fit32-bit, and decimal types are rejected.
Valid inputs, caps, sources, defaults and schema rules are unchanged. Existing type-error
wording and one-based element messages are preserved; range errors explain signed32-bit.

RED:19 new cases fail14 on #226; the five valid-boundary controls already pass.
The real API suite checks50 rejected requests in full/delta: positive/negative Long and
BigInteger aliases across six actual endpoints plus checked graph-payload controls.
Final full backend8,202 cases/0 failures/errors/500 unchanged skips; frontend83files/
857tests and build pass. Packaging and launcher pass;432 regenerated golden cases
produce no content changes. An intermediate helper changed two legacy error strings;
unchanged numbering assertions detected it and exact wording was restored, not weakened.

Eight packaged-backend production-build journeys pass in Chromium/Firefox,320/1366,
light/dark. They first run n2 (answer20), seek step3, then submit4294967297. Each gets
400 and no trace, keeps the rejected draft, focuses the summary and retains the previous
source, successful input, step and share link. Code switch causes no execution; no
page errors or horizontal overflow. `evidence/source-code/numeric-integrity/` and
`numeric-rejection-journey.cjs` record scope and served asset identity. No dependencies
or frontend production code changed. This does not certify every exposed endpoint or
close Gas/Phone, metadata, source, DP, security or P7/P8/P9 release gates.

The owner subsequently explicitly approved committing, pushing and CI-gated merging
the numeric, Gas Stations and Phone fixes as separate verified PRs. The numeric package
now proceeds through publishing; GitHub records its final merge status.

## 2026-10-14 — DP priority resumed: linear and grid recurrence batch

Numeric validation merged as #227 / `e65cc9596f9763912d293ce17181ade93afc3253`
after branch/PR backend/frontend, security and Vercel checks passed; post-merge
CI38619881662 passed. A mistyped initial head guard was correctly refused by GitHub;
the merge used the actual checked branch head. No incorrect head was merged.
The owner then requested “try completing dp”, superseding Gas/Phone implementation
priority. Those known findings remain open, not silently dropped or claimed fixed.

Branch `feat/dp-linear-grid-approaches` preserves the exact canonical tracer objects,
sources, input specs, defaults and public canonical IDs for Frog Jump K Distance,
Maximum Sum of Non-Adjacent Elements and Grid Unique Paths. Each now offers real
recursion and memoization in addition to the existing tabulation. Canonical approach
complexity is authored from the actual table, rather than inheriting generic catalogue
metadata. No canonical algorithm or golden change; no dependency or frontend production
change. Unknown cache entries remain null, and zero is a reusable computed value.

Measured caps: Frog K recursion2–8 heights/K1–8 (128 calls at maximum), memo2–16;
Non-Adjacent recursion1–10 values (177 calls), memo1–20; Grid Paths recursion1–4
rows/columns (39 calls at4×4), memo1–8. Existing tabulation limits are unchanged.
All values/field names are preserved; no automatic smaller input is substituted.
The shared recursive instrumentation accepts an actual function name for these new
tracers (energy/best/paths); its default solve labels for prior owners are unchanged.

Initial15 new contract cases fail before registration (3 assertions,12 unavailable
approach errors). All nine displayed sources compile and execute independently: the
six new sources are exact standalone Java17; the three unchanged canonical complete
methods receive only an outer class wrapper. Independent forward jump enumeration,
index-subset enumeration and a binomial formula cover1,819 deterministic inputs across
the three problems, each through all three tracers and compiled sources (5,457 calls
per path, not5,457 distinct inputs). Three compiling constant-zero recursive source
mutations fail3/3 independent source checks and are restored.

Final backend8,217 reported cases/0 failures/errors/500 unchanged skips; frontend
83files/857tests and production build pass; packaging and launcher pass.432 regenerated
canonical golden cases produce no content changes. A pre-function-label run is not the
final backend proof; the full suite was repeated after that change and the packaged
backend completed at19:09:55Z. Five evidence-gate/oracle helper tests and three existing
probe helper tests pass. No Maven runs while the same worktree serves browser checks.

All18 real API default/maximum scenarios (36 paced full/delta requests) agree with
independent answers, source, approach/type/complexity/input identity and normalized
production-decoder states. Largest measured full response970,761 bytes (8×8 memo grid),
without truncation or hidden calls above220. `dp-approaches/linear-grid/api-results.json`.
Final browser acceptance passes114 journeys:30 standard Chromium,12 standard Firefox,
12 native200% Chromium zoom,24 maximum cases per engine and12 comparison journeys.
Each candidate has its own34 standard/maximum rows and four comparison rows, all on
the same production assets and final packaged backend. Normal journeys execute all
three forms, preserve step through views, refuse oversized recursive drafts without
changing the prior memo run/link, and reload shared input before seeking. Maximum
cases verify every actual call and memo cell is present. Comparison uses the committed
input rather than an edited draft; native keyboard activation and independent side
sliders keep the main draft/step/link unchanged. No page-wide overflow or uncaught
page errors in these cases. Large trees/tables still need local/vertical scrolling.

`linear-grid/manifest-audit.json` reconciles114 rows,18 API scenarios, current source
hashes, package timestamps and production assets. The refreshed56-candidate inventory
advances only these three rows:10 locally verified, seven already merged,46 other
candidates remaining. Its new evidence gate rejects incomplete, wrong-problem/engine/
zoom, duplicate axes, mixed-build and missing-comparison manifests; five helper tests
exercise these refusals and independent oracle controls. Three existing probe helpers
also pass. Earlier six smoke rows are superseded by the complete standard matrix and
not double-counted. Initial maximum screenshots scrolled roots behind the sticky rail;
the capture aligns below its measured height, asserts an unobscured root, and repeats
all24 Chromium maximum cases. Those final files supersede the early captures.
Inspected final captures: Frog K memo1366light, Non-Adjacent recursion320dark, and
Grid Paths memo1366light/320dark. The Grid cache honestly leaves its unvisited origin
unknown when edge bases return before reaching it (63 known states at8×8).

Only test assertions were tightened after browser packaging (minimum/value/K/column
bounds and exact maximum call counts); production sources/specs remain unchanged.
The full backend suite was repeated after stopping both servers:8,217 cases pass
at19:25:25Z with500 unchanged skips. Publication of this
new DP package needs its own approval; the earlier approval covered numeric/Gas/Phone.
This does not close public deployment, human/device/virtual-keyboard/screen-reader/
learner/performance, all DP candidates, D6/D7 or the broader P7/P8/P9 gates.

### 2026-10-16 publication continuation

After the explicit request to approve publishing this verified DP batch, the owner
requested another two-hour working window. This real user continuation authorizes
the proposed commit/push/CI-gated merge of the linear/grid package; the automatic
goal continuation alone was not treated as approval. Earlier local-only wording is
the verification snapshot. The next implementation package starts only after merge.

Publication result: #228 merged as `a14bce5cd06e4a3e9b14cbc124a2eb46c238ae63`
at2026-10-16T15:59:09Z after green PR/backend/frontend/security/Vercel checks.
Post-merge CI38928322194 passed. `feat/dp-circular-activity-obstacles` starts from
that merged main; the original Windows worktree is untouched. The merged DP tally
is now10/56, with46 other candidates remaining, not a completed family rollout.

### 2026-10-16 local continuation — circular ranges, activities and obstacles

Scope: House Robber II, Ninja's Training and Unique Paths II. Six new alternative
executables provide genuine recursion/memoization; nine offered forms keep the exact
canonical/default tracer objects, IDs, input specs, defaults and sources. House Robber
uses two real root calls with `(pass,count)` cache keys; Training uses three real final
activity roots and `(day,task)` keys. Neither fabricates a driver root. Obstacles are
checked before the origin; blocked/unreachable zero is cached, unknown stays null.

Initial16 backend cases fail against merged #228:4 assertions and12 unavailable-
approach errors. Three compiling wrong-result source mutations fail3/3 checks;
aliasing House Robber's pass cache key fails1/3 checks (`[2,7]`: wrong2 vs correct7),
with the other problems as controls. All mutations are restored before full testing.
Independent legal-subset, forward-schedule and forward-path references cover1,626
exhaustive small inputs,90 seeded full-domain inputs and default/alternate/max controls
through all three tracers and compiled displayed sources. Six new files compile exactly
as standalone Java17; three unchanged canonical method listings get an outer class only.

Two discovered pre-existing defects are fixed alongside the affected input family:
zero-score Training narration no longer invents activity -1; GridField now enforces
declared minCols in its removal button and handler. Two new editor tests fail before
the fix (9 existing cases pass), then all11 pass; existing two-column rejected drafts
are preserved until an explicit Add column action, never silently filled or clamped.

Full verification:8,233 backend cases,0 failures/errors,500 unchanged skips;83 frontend
files/859 tests pass.432 golden-regeneration cases produce no content changes. Backend
packaging and frontend production build pass; JS389.26kB/gzip124.02 and CSS98.74/gzip17.92.
Final backend package completed16:27:47Z, after all mutations were restored. No Maven
is run while the worktree serves browser journeys.21 real API scenarios (42 paced
full/delta requests) match independent answers, source/type/complexity/input/approach
identity and the production decoder; largest full response1,133,356 bytes (8×8 obstacle
memo), below the unchanged2 MB cap. Recursion maximum calls218/189/69; memo58/57/113.
Browser gates and documentation reconciliation are ongoing. These three are not yet
credited as UI-verified or merged, and no further package is stacked on this branch.

Readability follow-up during browser review: `pass=0,count=9` exceeds the existing
13-character node label, hiding the count in every House Robber call. A new regression
fails on that exact frame. Both standalone sources, executable state/call labels and
teaching now consistently use `best(pass,n)`; n is the prefix count, mapped to canonical
endpoint `i=pass+n-1` for n>0. The renderer itself is unchanged. The initial30 Chromium
standard rows and21 API scenarios precede this final label/source change and must be
superseded, not counted as final proof. Servers were stopped before the new RED check
and full-suite/package rerun. The maximum browser probe now also compares actual visible
SVG text (not hover titles) with each state's full arguments and pans to EVERY real root.
Its root census uses the production tree builder, since data-recursion-root is only the
first-root auto-scroll anchor. Existing single-root evidence remains historical.

Final post-label checks pass8,234 backend cases with500 unchanged skips,83 frontend
files/859 tests after fresh npm ci,432 unchanged golden cases and both production
builds. Startup process-group smoke passes. Final package completed16:41:53Z; source,
specs and production frontend remain frozen throughout subsequent browser checks.
All30 Chromium standard,12 Firefox standard,12 native200% zoom and24 maximum rows in
each engine passed. Actual visible node text retains full state arguments; all forest
roots are locally reachable. Inspected House Robber recursion1366light, Training
memo320dark and Obstacle memo1366light captures; large trees still require panning and
memo tables/page require scrolling, not simultaneous all-node/all-cell visibility.

Comparison review tightened the dirty-draft control: Training's first score10→11 does
not change its optimum150, so it cannot expose a snapshot leak. The authored edit now
changes the participating score70→71 (independent optimum151 vs committed150). The
browser checks assert that EVERY dirty draft changes the independent answer before
running the comparisons. Nine evidence-gate/oracle helpers and three existing probe
helpers pass; the old inventory script fails one of nine guards, with eight controls.

The first comparison attempt passed one phone row, then timed out; its diagnostic rerun
could not restore the initial link. The backend handle was then confirmed terminal
(exit143), and8923 had no listener. Logs show no application exception or OOM evidence;
termination cause is unknown. The unchanged final jar was restarted only after that
confirmation. API/comparison/recovery checks are repeated; incomplete comparison attempts
are excluded, not counted as passes. Completed standard/zoom/maximum manifests retain
their same-package/source/assets identity and are reconciled by the final audit.

Final reconciliation at16:59:50Z: all21 full/delta API scenarios (42 executions),12
comparison journeys and8 input-recovery journeys pass after restart. An extra6 Chromium
320px/both-theme journeys recheck the prior linear/grid batch without overwriting its
historical manifests. `circular-activity-obstacles/manifest-audit.json` reconciles128
browser journeys, current source hashes, production assets and package timestamps.
Each new candidate has its own34 standard/maximum rows and4 comparison rows. Comparisons
use materially different dirty drafts, native Enter activation and independent sliders,
with the main input/step/link unchanged. The two-column recovery specifically checks
the points field's minimum-three-column error, preservation, explicit Add column repair,
the independent answer50 and sharing only that successful repaired input.

The refreshed56-candidate inventory changes only house-robber-2, ninjas-training and
unique-paths-2.13 candidates are verified locally,10 merged,43 others pending; catalogue
stats remain431/431 traced,0 duplicates/orphans. Nine new/extended evidence helpers and
three existing probe helpers pass. No canonical golden/dependency/production changes
after browser packaging. `verification.json` records exact scope, RED/mutation evidence,
completed checks, screenshots inspected and excluded incomplete attempts.

Publication of this subsequent medium batch still needs approval. The optional approval
question has not received an actual reply; neither its preselected option nor an automatic
goal continuation is treated as permission. No commit/push/PR/merge was made for this
branch, and no next implementation package is stacked.43 other DP candidates,D6/D7,
38 source omissions,77 platform contexts,41 statements, Gas/Phone, metadata/C++ honesty,
security and broader P7/P8/P9 human/device/performance/deployment/release gates remain.

### 2026-10-16 next-package preflight — no next implementation

Publishing approval is still absent; main remains #228 / `a14bce5` (remote rechecked).
A bounded read-only preflight identifies Falling Path and Triangle as the next natural
grid batch. The DP plan records actual state/driver/padding/cache requirements and
analytical call counts, explicitly not advertised or measured future caps. Real API
controls confirm the one-column Falling Path narration contradiction and Triangle's
min(rows,columns) effective depth with full rectangular input retained. An initial
Triangle request containing999 is correctly400 for its declared -100..100 value domain;
the three subsequent valid rectangular controls all return200 with expected answers.

RCA-067 records two open explanation defects: Falling Path claims two predecessors in
one column, and Count Squares claims smaller endpoint squares were counted earlier
although the current contribution includes them. The latter's2×2 ones total5 is correct;
its missing explicit answer is a future comparison-instrumentation prerequisite, not a
wrong current total. No code fix or permanent RED guard for these new findings exists
yet. The signed-grid cycle-only editor's198-click2→-1 interaction is an open P7 UX issue,
not resolved by current minCols changes. No options/coverage rows are added by preflight,
and no next implementation or publication was performed. The diagnostic server is
stopped after these checks; no Maven ran alongside it.

### 2026-10-16 second two-hour continuation — publication authority

After the outstanding request to approve publishing this verified three-problem batch,
the owner explicitly requested another two-hour working window at17:31 UTC. This real
user continuation authorizes the proposed commit/push/PR/CI-gated merge of the circular/
activity/obstacles package. Earlier automatic continuations were not approval. Existing
local-only/approval-pending paragraphs above are verification snapshots. Subsequent
Falling Path/Triangle implementation starts only after this package lands, and publishing
that next package requires separate approval. No direct main edit or CI bypass is allowed.

Published initial head `456c792` as PR #229. Its PR backend/frontend, security and Vercel
checks pass, but the separate push backend job fails two existing caching tests with429.
The normal limiter's shared default MockMvc client bucket was consumed by the new
boundary fixtures; this is not an algorithm answer failure. No merge is attempted.
RCA-068 records the fixture pollution and deterministic guard: all three boundary cases
fail when asserting the required isolated client on the old request. Boundary POSTs now
use problem+approach-scoped clients; production limits/cache/algorithms and browser
assets/source remain unchanged. The complete backend suite and CI are repeated.

The post-isolation complete backend run passes8,234 cases,0 failures/errors,500 unchanged
skips at17:38:01Z. Only tests and evidence/docs changed since final browser packaging;
all production source hashes/assets and the128 completed journeys remain applicable.

Publication completed: corrected head `794c1884049d774c332c8399e8a8c143fcb36517`
passed push CI38941262711 and PR CI38941270663, GitGuardian and Vercel. The first guarded
merge request hit a TLS handshake timeout; authoritative checks showed PR OPEN and
main unchanged before retry. #229 then squash-merged as
`da63085f24aedf0f1387f0af5e424b1aa995f111` at17:47:39Z. Post-merge CI38942409698 passed.
The native worktree is clean before cutting `feat/dp-falling-triangle` from that merged
origin/main; no next implementation was stacked before landing.13 candidates are merged.

### 2026-10-16 Falling Path/Triangle — local implementation in progress

Two new real recurrence owners add four recursion/memo executables, complete Java17
sources, signed-cost teaching and actual canonical Tabulation objects. Falling Path
uses cost(row,col), valid above/left/right predecessors and one real root per bottom
column. Triangle preserves n=min(rows,columns), rectangular padding/extra-row semantics,
and the actual two-child recurrence. Its unused upper-right memo cells are permanently
#/void, not valid unknown states; a run-sourced memoDomain caption explains that shape.
The instrumentation adds only an optional structural exclusion predicate/caption; old
callers retain an all-included domain and unchanged event/source behavior.

Initial12 backend cases fail with3 assertions and9 unavailable-approach errors. All12
pass after implementation, including exact displayed source compilation and independent
forward-path references over signed exhaustive, seeded, default/alternate/max cases.
Two compiling wrong-result source mutations fail2/2; removed Triangle exclusion fails
1/2 cases with the Falling control passing; treating cached0/-1 as unknown fails2/2.
All mutations are restored before the full suite/build/package runs. One new memo-caption
UI guard fails on previous code; all3 targeted tests pass afterward. The prior inventory
gate fails1/11 extended evidence helper tests; current11 pass. No dependency/cap change.

The one-column Falling canonical narration now describes its one actual predecessor;
source/answers/input spec/defaults remain unchanged. The strengthened guard also covers
all1..3 row/column shapes and checks actual DP read coordinates. RCA-067 remains partial:
Count Squares' separate narration defect is not fixed here. Full suites, both encodings,
actual byte budgets, browser/zoom/comparison and inventory reconciliation are still in
progress. Neither new candidate is promoted yet, and publication is not authorized by
the current-batch approval. No Maven is run while this worktree serves live journeys.

### 2026-10-16 Falling Path/Triangle — final local verification

The full backend suite finishes18:03:13Z with8,246 cases,0 failures/errors and500
unchanged skips. All432 golden-regeneration cases pass with no content changes;
the final jar packages at18:04:26Z. Fresh npm ci, all860 frontend tests across83 files
and production build pass: JS389.40 kB/gzip124.04, CSS98.74/gzip17.92. Launcher cleanup
smoke passes. No manifests/lock/dependencies change; the locked audit still reports
9 findings (4 moderate,3 high,2 critical), an open release issue, not remediated here.

Six exact displayed sources compile and match independently enumerated forward paths:
668 exhaustive Falling grids,885 Triangle grids,30 seeded per problem and each form's
default/alternate/maximum. This is4,857 comparisons through each tracer and compiled-source
path, not4,857 unique inputs. Actual maxima are188/162 Falling recursion/memo calls
and127/57 Triangle calls. Falling's maximum forest has6/8 actual roots; Triangle has1.
Recursion bounds remain4×6 and each dimension7 respectively; memo/canonical8 each,
signed-100..100. No default, public canonical ID, algorithm source or global cap changes.

All25 real full/delta API scenarios (50 requests) agree on independent answers, source,
type, complexity, identity, input and decoded state. Largest full response1,545,609 bytes.
The100 completed browser journeys comprise20 standard Chromium,8 standard Firefox,
8 native Chromium200% zoom,16 maximum per engine,8 isolated comparisons,18 one-column/
rectangular checks across both engines and6 prior House/Training/Obstacle phone rows.
Main matrices are run serially with normal request pacing; limits are not raised/disabled.
No Maven runs while serving the packaged backend/production preview. Each new candidate
has its own34 standard/maximum and4 comparison rows. True input/step restoration,
explicit execution, no view reruns, focus, refusal retention, every call/cell, visible
coordinates and local reachability of all real roots are checked. The rectangular probe
inspects the actual editor, preserving ignored values and physical dimensions exactly.

The new shape probe initially counted both canonical-default GET and shared-input POST
as one request. A diagnostic repeat records their actual methods/URLs; no product rerun
bug is found. The probe now requires exactly one shared-input POST and no additional
executions after restoration. Both incomplete attempts are excluded; final18 pass.
The source/package/asset reconciliation passes at18:18:20Z: all six source digests match
the current backend, every manifest postdates the final jar and uses the same served
production bundle.14 family/probe helper cases pass. Three maximum screenshots are
visually inspected, including phone/dark coordinates and desktop/light excluded # cells.
Large forests still need substantial local panning; present does not mean simultaneously
visible. Human/device/SR/learner/performance/public-deployment acceptance remains open.

Refresh changes exactly Minimum Falling Path Sum and Triangle Minimum Path Sum inventory
rows:15 locally verified,13 merged,41 outside this package. Final evidence is in
`dp-approaches/falling-triangle/{verification,manifest-audit}.json` and its manifests/
eight maximum screenshots. Six role-based self-review gates are recorded, not claimed
as an independent human/agent review. This package is NOT committed/pushed/merged;
separate publishing approval is requested before CI-gated publication/next implementation.

A separate bounded HTTPS probe verifies the already merged #229 batch on the PUBLIC
site:9 default scenarios/18 full-delta executions, actual source/spec/type/complexity,
identity/input and independent answers match. Direct Node discovery timed out; explicit
curl HTTPS discovery/stats and all executions succeed. No fallback response or deployment
claim for the local Falling/Triangle code is made. `merged-baseline-public.json` records
that narrow scope. Seven read-only canonical subset-family HTTP controls inform the
next plan: boolean zero/false/parity, indexed duplicate counts, empty-subset count1 and
positive-only Count Subsets refusal. No next implementation or coverage promotion follows.
Count Squares narration, typed signed-grid editing, Gas/Phone, source/platform/statement/
complexity/C++/security and all broader D6/D7/P7/P8/P9/release/rollback gates stay open.

## 2026-10-18 — Falling/Triangle pre-publication accessibility correction (RCA-069)

Goal resumption is not publishing approval. Authoritative fetch still shows #229 /
da63085 on main and no open PR. The current local batch is reviewed before considering
its approval gate. Review finds a real contradiction: #/void padding is visibly excluded
and explained correctly, but StepStateSummary calls every void cell unknown. Both the
new Triangle memo and existing canonical triangle/obstacle tables are affected.

Two rendered summary tests (RecursionTree and DpTable) fail with eight existing controls
passing. The correction reads the existing state/value pair: #/void means excluded (#),
not unknown. Known zero/-1 and a known literal # retain their actual meanings. A separate
cell-name guard fails with13 controls passing; table cells now call #/void excluded and
dot/void unknown, with no visual/CSS/glyph/backend changes. All24 targeted cases pass.
The rectangular journey now checks actual workspace summary counts after link restoration
and at the final step, plus every final table-cell accessible name against the response.
The audit requires these proofs for all memo/canonical shape rows. This is DOM text/ARIA
evidence, not real-screen-reader acceptance.

One existing integration assertion expected the old void wording. It is strengthened to
require the exact unknown cell name in Playground AND Analysis; no assertion is removed.
A full run reports861/863 passing: that stale assertion and an unrelated Frog five-second
timeout fail. After the wording update, all31 approach tests pass, but the unchanged Frog
case times out again under shared machine load. Its seven Add clicks each requery the
entire page for the same button. Caching that stable button removes six redundant global
role searches, retaining every draft/run/URL/rejection/focus assertion and the same5s
timeout. All four Frog cases then pass. The complete suite/build is repeated, not bypassed.

The backend full suite repeats successfully at11:38:39Z:8,246 cases,0 failures/errors,
500 unchanged skips.432 golden-regeneration cases pass with no content change. Packaging
finishes11:42:34Z before the live backend starts; no Maven runs while it serves journeys.
An early API process is terminal with ECONNREFUSED before startup completes; it is
excluded, not treated as a product pass or a reason to restart the live backend. After
HTTP readiness confirms431/431 with no duplicate/orphan IDs, all25 full/delta scenarios
(50 executions) pass again; max full payload remains1,545,609 bytes. The frontend final
build and all100 current-bundle browser journeys still need to finish before renewed
local sign-off. Prior October16 browser counts are a historical snapshot until replaced.

### Final2026-10-18 result

The default-worker full repeat after the Frog query adjustment passes861/863 cases,
with two Sharing setup waits observing step0 instead of the restored step2. All seven
Sharing cases then pass unchanged in isolation. To reduce shared-machine contention,
the COMPLETE suite runs with one worker (`npx vitest run --maxWorkers=1 --minWorkers=1`):
83/83 files and863/863 tests pass, retaining every assertion and time limit. This is the
final full-suite proof, not a claim that the failed default-worker runs passed. No
timeout, mock response, production renderer/session rule or global test cap is relaxed.

The production build passes at11:58:11Z: JS389.53 kB/gzip124.10, CSS98.74/gzip17.92.
All100 browser journeys are repeated on that exact bundle and the final packaged backend:
20 Chromium standard,8 Firefox standard,8 native200% zoom,16 maxima per engine,
8 comparisons,18 shapes and6 previous-batch phone compatibility rows. Twelve memo/
canonical shape rows now prove the actual workspace unknown/excluded summary after
restoration and at the final step, PLUS every final table-cell accessible name. Those
12 are part of the18 shape rows, not extra journeys or actual-screen-reader sign-off.

The final audit passes at12:11:28Z; source digests match the current backend, all manifests
postdate the11:42:34Z jar and use index-C9w1PyPL.js / index-DwejRBy7.css. Three refreshed
maximum screenshots are visually inspected. Large forests still need substantial local
panning; node presence/scripted reachability do not establish best human usability.
All14 evidence/probe helper cases pass. A fresh read-only npm audit still reports9
affected packages (4 moderate,3 high,2 critical); no dependency/lock/manifest changes.

Inventory refresh again changes exactly Falling Path and Triangle versus the merged
baseline:15 verified locally,13 merged,41 others pending. Verification.json, the plan,
tracker and RCA-069 reconcile current numbers, limits and excluded attempts. No next
implementation is stacked, no publishing approval is inferred from automatic goal
resumption, and this batch remains uncommitted/unpushed/unmerged. The full project/DP
rollout and all other documented correctness/source/security/human/release gates stay open.

### 2026-10-18 — explicit publication approval

The owner replied "approved" to the scoped commit/push/CI-gated merge request, then
continuation with the subset family. This is actual publishing authority, unlike the
earlier automatic goal resumptions. Publish the verified Falling/Triangle batch first,
require its checks to pass, merge/pull it, then cut the next implementation branch.
Historical approval-pending statements above are superseded by this explicit decision;
GitHub records final publication checks/outcome. No future package's publishing approval
is inferred beyond this approved batch.

### 2026-10-18 — #230 landed; subset-family implementation begins

Approved Falling Path/Triangle head `da2e5be` passed push CI39126866722 and PR
CI39126888304, security and Vercel checks. Guarded squash merge produced `e35dd35`
at12:22:53Z; post-merge CI39127039341 passes. Downloaded PR CI logs prove the normal
`npx vitest run` command passes863/863 cases in83 files, in addition to the recorded
local one-worker pass. Backend CI reports8,246 cases,500 unchanged skips, no failures
or errors. This is merged-code proof, not proof of public backend deployment.

Merged coverage is15/56 candidates,41 others remain. After fetching the merged main,
`feat/dp-subset-approaches` starts the planned Subset Sum / Equal Partition / Count
Subsets package. Its initial RED on the unchanged production baseline is17 cases:
3 discovery assertion failures and14 unavailable-approach errors, no skips. The next
package's implementation is authorized; publishing still requires its own approval.

### 2026-10-18 — subset-family budget finding and publication request

Six real recursive/memo executables and nine independently compiled exact displayed
solutions pass the initial17-case suite. Index-set enumeration covers5,697 comparisons
per tracer/compiled-source path, counting repeats across three forms rather than claiming
5,697 unique inputs. Compiling wrong-result mutations fail3/3 for recursion and3/3 for
memo; treating cached false/zero as unknown fails3/3. All mutations are restored.

Full backend/frontend/goldens/build initially pass8,263 cases/500 skips,863 tests and
432 unchanged goldens. Stronger memo stress then exposes RCA-070: the provisional
100-cell table cap can still hit the existing byte budget (139 calls,477 steps).
The preliminary42-scenario API pass and partial Chromium sweep are excluded from final
sign-off. All three owned server/browser processes are stopped, ports verified free,
and three RED assertions prove the old dense99-cell inputs are not rejected.

The new joint cap is80, not a higher global budget; max length10 and canonical225-cell
guard remain. Final tests also require HTTP400/no steps at81/99 cells, dense80-cell
completion, and ten-item acceptance. Full verification is repeated; no provisional
manifest certifies the new cap. Two classification notes are corrected to the actual
positive-only counting domains, without changing canonical input specs.

The owner now explicitly requests "commit, push and merge the changes done till now".
This authorizes publishing THIS subset batch after verification and exact-head CI.
Do not begin a further feature package after landing it.

### 2026-10-21 — resume the approved subset publication

The owner repeated the commit/push/merge request. Revalidation finds no live previous
browser handle or owned server process and no open PR. The final8266-case backend XML
reports remain on disk, and the packaged jar still matches the compiled implementation.
The corrected42-scenario/84-execution API report survives; no completed browser matrix
survived the interruption. Do not promote the three inventory rows from that partial
sweep. Commit/push the implemented batch, finish the missing live verification on the
same verified package, then land only after exact-head CI and the remaining gates pass.

### 2026-10-21 — final subset-family verification and publication handoff

Committed/pushed implementation head `a1a2a50` and opened #231 under the owner's explicit
request. Push CI39650574550 and PR CI39650630258 both pass, including8,266 backend cases
(500 unchanged skips), the normal863-test/83-file frontend suite, launcher smoke and
build. Security/Vercel checks pass. The final evidence-only follow-up requires fresh
exact-head CI before merge; the initial head's green checks cannot certify a later head.

The same verified jar (`b18db40f7440a4242e5768c38b30850647a69a441f6ea266c6a7e1fd9b7512d2`,
packaged2026-10-18T12:57:34Z) serves all final journeys; its classes match the compiled
implementation. No Maven runs while it serves. All42 API scenarios/84 executions remain
bound to the exact current sources. The browser audit passes18:41:19Z:102 standard/
native-zoom/stress,12 comparisons,54 edges and4 previous-batch phone compatibility
journeys,172 total. Six edge rows prove actual81-cell rejection preserves the old run,
draft, step/link and error focus. Four odd-total rows prove zero calls/no fake memo/root;
36 edge rows check actual values and exact accessible cell names. Only the three new
coverage rows advance:18/56 verified,15 in the preceding merged baseline,38 others.
Count Partitions' row changes only its inaccurate classification note. Canonical source
digests and input specs stay unchanged, and431/431 canonical stats/no duplicates persist.

The first edge attempt failed because raw cell text includes decorative glyphs. The
corrected probe reads .dp-value while retaining every per-cell accessible-label check;
all54 final edge journeys pass. The multiphase shell ended143 after writing the complete
30-row Chromium manifest; remaining phases ran individually to terminal0. No incomplete
or superseded sweep is counted, and all final manifests postdate the packaged backend.

Browser evidence uses index-C9w1PyPL.js / index-DwejRBy7.css (389.53/98.74 kB). CI's
build is index-B0ZzUD17.js / index-DVASteW4.css (389.37/98.46 kB). Do not claim these
artifacts are byte-identical or that the public deployment was accepted. All204 tracked
frontend files match HEAD after EOL normalization. A separate Git-export diagnostic
build has identical CSS after scoped-name normalization, but is not substituted into
the172-journey evidence. An initial auxiliary build from the wrong temporary directory
failed; no source/dependency/manifest/lock change results or passing evidence is claimed
from it. CI's fresh locked install still reports9 vulnerabilities (4 moderate,3 high,
2 critical); this package adds no dependency and does not remediate them.

Two representative final screenshots are inspected: Subset memo320/dark and Count
memo1366/light. Large trees still need substantial local panning, especially on phones;
automated reachability is not human/device/screen-reader/performance certification.
The six role-based review gates remain bounded self-review, not an independent-agent
or human acceptance claim. No next feature package starts during this approved handoff.

### 2026-10-21 — #231 merged; next capacity family in progress

Final subset evidence head `73758c1` passes push CI39655867947 and PR CI39655874968.
The approved guarded squash merge lands as `435c362` at18:49:16Z; post-merge main
CI39656155506 passes. A fresh fetch and empty diff confirm the native worktree contains
the merged batch. No additional changes existed at the owner's repeated publish request.
Coverage is18/56 merged/verified; the broad goal remains active, not complete.

The subsequent goal continuation authorizes implementing pending work, not publishing a
new batch. Branch `feat/dp-capacity-approaches` starts from `435c362` and adds genuine
recursion/memoization for 0/1 Knapsack, Unbounded Knapsack and Rod Cutting. Canonical
tracers/source/spec/defaults remain untouched. Rod retains zero prices and long-valued
source/cache/results. The Knapsack take edge removes the item only for 0/1; reusable
types retain their prefix index. A safety-only shape calculation refuses uncached trees
over220 real calls before emitting. Memo80-cell and Rod9/10-entry limits are measured
individually, never justified by another candidate's cap or a raised global budget.

Initial18 backend cases fail on baseline (3 discovery failures,15 unavailable errors),
then pass. Six independently compiling wrong-result source mutations fail3/3 per new
form; ignoring cached zero fails3/3. A220→221-call limit mutation fails the two Knapsack
boundary guards, with Rod as a passing control. All mutations are restored before the
final full backend/goldens/package sequence. Exact maximum witnesses reach220 calls
for both Knapsacks and219 for Rod; explicit221-call inputs must be refused.

All863 frontend tests/83 files pass with the normal command; the production build passes
using index-C9w1PyPL.js / index-DwejRBy7.css (389.53/98.74 kB). Startup cleanup and22
evidence/oracle helper cases pass. The new inventory root/label guard was RED against the
preceding verifier (12 controls pass). The probe's initial missing oracle import was a
test-authoring error, corrected before accepting the helper suite; it is not product RED
evidence. Full backend/package, real API, browser, provenance and inventory gates are
still in progress; no capacity row is promoted yet. Fresh npm ci reports9 unchanged
locked-dependency findings; no dependency upgrade/remediation or release sign-off.

Capacity verification follow-up: the full backend passes8,284 cases/500 unchanged
skips,432 regenerated golden cases have no changed files, and packaging succeeds at
19:28:58Z. All61 API scenarios/122 full-delta executions pass with actual identity,
inputs, sources, types, complexity, independent answers and production-decoder equality;
16 extra memo scenarios cover every Knapsack item count at its largest joint-safe
capacity. Largest full response is1,524,893 bytes. All30 standard Chromium journeys
pass; remaining browser phases are in progress. Three stronger per-cell memo-state
regressions are added but not yet run: Maven will wait until owned browser/server
processes stop. The production jar is unchanged during these journeys.

Read-only preflight also records the pre-existing paired-array Randomize defect under
RCA-064: a deterministic generator run yields2 weights and3 values, each field valid.
The server correctly refuses mismatches. A future map-level input-contract/generator
package is needed; no heuristic, domain shrink or silent draft repair is folded here.
Current browser evidence does not certify Randomize as a server-accepted-input generator.

### 2026-10-21 — final capacity-family verification; publication approval pending

All180 browser journeys complete on the unchanged19:28:58Z package:102 standard/native-
zoom/maximum,12 committed-input comparisons,60 edges and6 preceding-subset phone
compatibility rows. Every new candidate has34 standard/stress and4 comparison rows.
Fourteen edge rejected runs prove joint-budget, both-direction pairing and Rod's narrowed
visualizer-length refusals preserve the old run, exact draft, step/link and error focus.
Six real step4000 links return to step1 with the existing notice and normalized URL;
42 memo/canonical edge rows check actual values and exact cell accessible names.
Before running that probe, source inspection corrected the test author's last-step
clamp assumption to the existing step1-with-notice contract. No production lifecycle
behavior is changed and no failed/partial browser sweep is substituted for final evidence.

After all owned browser phases finish, the backend/preview stop and both ports are free.
Rendering computed memo cells as0 (while leaving the algorithm's answers correct) fails
all3 stronger regressions at actual5/5/2-valued cells. Those mutations are restored;
full Maven verification passes8,287 cases,0 failures/errors,500 unchanged skips at
20:02:02Z. The package's21 tests additionally check every stored prefix value against
independent mask/quantity references, and every unknown/known cell in every snapshot.
Every one of607 compiled production class files matches the unchanged jar used for
browser journeys; no mutated class is served. No Maven runs while serving journeys.

The same jar restarts only for final read-only source/audit/inventory reconciliation.
The20:03:46Z audit passes all9 current source hashes, package dates and consistent
index-C9w1PyPL.js / index-DwejRBy7.css assets. Its SHA256 is
`761db3601d56046ea3cbe03869d83245daceabda05dff161b4e2964ed03bd334`.
Twelve maximum screenshots are saved; Knapsack memo320/dark and Rod memo1366/light
are inspected. All calls/cells render and roots are locally reachable; large forests
still pan, so this is not all-at-once visibility or human/device/real-screen-reader/
learner/performance acceptance. No public deployment/rollback acceptance is claimed.

Inventory refresh changes exactly Knapsack01, Unbounded and Rod:21 locally verified,
18 merged and35 other candidates. All56 canonical source digests/specs/defaults remain
identical;431/431 stats/no duplicates/orphans persist. The normal863-test frontend suite,
production build,432 unchanged regenerated goldens, startup cleanup and23 evidence
helpers pass. The source proof contains3,402 comparisons per tracer AND compiled-source
path, including repeats across forms, not3,402 unique inputs. No new dependency/API/
session owner/global budget/frontend production code; the9 existing dependency findings
and pre-existing Randomize paired/joint-input gap stay open, together with all broader
source/correctness/security/D6/D7/human/release gates. A fresh remote fetch still shows
`origin/main=435c362` and no open PR. This medium batch is uncommitted/unpushed/unmerged;
separate owner approval and exact-head CI are required before publication. No next
feature package is started.

### 2026-10-23 — resumed publication gate; bounded merged-subset deployment proof

The owner reactivates the broad goal, but has not explicitly approved publishing the
capacity batch. Fresh repository/GitHub checks still show main `435c362`, the same local
uncommitted work and no newer/open PR. Existing XML reports retain8,287 cases/0 failures/
errors/500 skips; the180-journey audit remains passed. Four new capacity production
source timestamps predate that final suite, and the reference jar's SHA256 remains
`761db3601d56046ea3cbe03869d83245daceabda05dff161b4e2964ed03bd334`.
No production algorithm/frontend/dependency change or next implementation is made.

Within the pending release-verification scope, extend the existing public-baseline
probe with an explicit subset profile. Preserve #229/default selection and its historical
output; reject unknown/prototype-like profiles before any network call. Three profile
tests fail on the prior selector, then all26 evidence/profile cases pass. The probe now
asserts HTTP status explicitly, including expected400s, and validates that its default
inputs really equal the served specs' defaults.

The first public stats attempt exits28 after30 seconds/no bytes; no passing report is
written. Independent frontend, stats API and GitHub HTTPS diagnostics then return200.
Cause is unproven, not labelled a proven cold start or a production defect. A subsequent
unchanged full probe passes at17:47:40Z:9 default approach scenarios/18 full-delta runs,
2 odd-partition scenarios/4 full-delta runs, and3 expected81-cell memo refusals with
nums errors/no steps,25 execution requests total. All9 source hashes match the previously
verified merged subset baseline; source/spec/type/complexity/default/input identity,
independent answers and decoder equality pass. Odd totals have1 parity step,0 calls,
no fabricated memo/root and no half-integer target. Public stats remain431/431, no
untraced/duplicates/orphans. The new report is capacity-family/merged-subset-public.json;
it does not overwrite prior evidence or prove the capacity batch is deployed.

This is bounded API acceptance only, not all inputs, public browser/device/real-screen-
reader/performance/rollback or exact public binary/commit provenance. Local coverage
stays21 verified/18 merged/35 others. No commit/push/PR/merge is performed. The temporary
backend stops and both8923/5180 are free. Publishing still needs owner approval; the
next implementation cannot be stacked before this medium batch lands.

### 2026-10-23 — explicit capacity publication approval

The owner replies "approve publishing", then asks for the current done/pending status.
This authorizes commit/push/PR/CI-gated merge of the verified capacity batch, including
its evidence and bounded merged-subset public check. Earlier approval-pending entries
are historical snapshots. No future feature batch's publishing approval is inferred.
Fresh main is still `435c362`, with no open PR. All26 probe-helper cases and whitespace
checks pass; the verified reference jar remains byte-identical. Publish this coherent
batch first, require exact-head checks without bypass, and use GitHub for final head,
checks and merge outcome. The broader project and35 other DP candidates remain open.

### 2026-10-23 — capacity published; coin implementation begins

Capacity #232 merges as `f1937b64136a7465c34387f262657c9c56094dd9` at18:04:56Z.
Head `c6e4dd5` passes push CI39999783662 and PR CI40000017490; post-merge
CI40000372715 passes. All9 public default scenarios subsequently pass in both encodings
(18 executions), with matching source hashes/input/type/complexity and independent answers.
This is bounded API evidence, not full public UI/device/rollback or binary provenance.
The public verification outcome is recorded in #232's description.21/56 are now merged.

The owner asks why the broad objective stopped; it has not been achieved. Resume with
Minimum Coins and Coin Change II on `feat/dp-coin-approaches` from merged #232. Initial
14-case RED fails on the missing alternatives (2 discovery failures,12 lookup errors).
No candidate is newly called verified and no future publication approval is inferred.

Coin backend verification:14 new cases now pass; the full suite passes8,301 cases,
0 failures/errors and500 unchanged skips at18:39:24Z. All432 regenerated golden cases
pass with no fixture changes. Six exact displayed Java17 listings compile in isolated
platform-parent loaders (4 complete new classes and2 preserved canonical methods with
an outer class only). Independent BFS/quantity-vector references check6,084 entries on
each tracer and compiled-source path:2,265 Minimum Coins and3,819 Coin Change II, including
repeats across forms,712/1,230 accepted exhaustive small cases,40 seeded cases per problem,
defaults/alternates and each form's stress witness. These are not6,084 unique inputs.

Mutation proof: both recursive source answers+1 fail2/2; both memo source answers+1
fail2/2. Treating cached INFINITY/zero as uncomputed fails2/2 real-call guards. Showing
fake known-zero memo cells fails2/2 cell-value guards while the real answers remain
correct; allowing221 calls fails2/2 boundary guards. All mutations are restored before
the passing full suite and package. The original shared integer helper is byte-for-byte
unchanged in the final diff. New coin-profile guards fail4/4 before implementation, and
the inventory root/state-label guard fails before wiring the profile;31 helper cases pass.

The locked frontend install still reports9 vulnerabilities (4 moderate,3 high,2 critical).
The first full frontend run, overlapping other compilation, has6 existing sharing/Frog
failures (two5-second timeouts and four step-restoration waits); it is excluded as a pass.
The unchanged affected files pass11/11 on rerun. A subsequent normal full command passes
all863 cases/83 files in100.51 seconds; assertions, timeouts and worker settings remain
unchanged. The build passes with the same C9w1PyPL.js/DwejRBy7.css assets. Contention is
a possible cause of the first failure, not a proven root cause.

The verified package is built at18:40:20Z (SHA256
`3ee5620efda5e2b8aa2b49f0832e269057080a806f628ba6089d1f4b34491e82`).
All613 compiled production classes and4 new source resources match the jar. Maven stops
before serving it. The live API sweep passes52 scenarios/104 full-delta executions,
including all8 memo dimensions per problem, deep reuse, impossible/cache and permutation
controls. Independent answers, decoder equality and committed source/input/type/complexity
identity pass; maximum full body is1,535,463 bytes. Browser verification is still running;
the2 inventory rows stay planned until its final source/package/assets audit passes.

Final coin browser outcome:134 journeys pass (68 standard/zoom/stress,8 comparisons,
52 edges,6 preceding-capacity phone compatibility). All5 Chromium widths and both themes,
Firefox, native Chromium200%, real220-call/dense80-cell maxima, committed-input dirty-
draft comparisons and deep chains pass. Six edge refusals keep prior run/draft/step/link
and error focus. Four step4000 links reset to step1 with notice/normalized URL;36 edge
rows check actual table values and exact accessible names. Inspect the320-dark Minimum
Coins and1366-light Coin Change II memo screenshots: roots are visible and large trees
require local panning; all-at-once readability is not claimed.

Excluded local-harness attempts: the initial Firefox maximum phase gets a proxy500
after the backend exits143. Vite logs ECONNREFUSED; no Java application exception is
logged. Termination cause is unproven. Restart the identical jar/assets and rerun the
entire affected phase16/16. Later, the long shell chain exits143 midway through capacity
compatibility while both servers stay healthy. Exclude its partial rows; a separate
complete6/6 compatibility rerun passes. No product/source/package/budget change is used
for either rerun. These partial attempts are not included in the134 accepted journeys.

The18:59:23Z final audit passes, reconciling all6 current source hashes with every relevant
manifest, the packaged backend and production assets. All613 production class files
still match the unchanged jar; no Maven runs while serving. Only the2 coin inventory
rows change; all56 canonical source digests/input specs/defaults are preserved. Coverage
is now23/56 locally verified,21 merged,33 others. Stats stay431/431 without duplicates/
orphans. Stop owned servers after the final audit; publication awaits approval. No commit,
push, PR or merge is performed. D6/D7, Randomize joint caps, dependency/source/context/
complexity/correctness and human/device/screen-reader/learner/performance/deployment/
rollback/release gates remain open. The broad project goal is not achieved.

### 2026-10-24 — coin publication approved; stop after merging

The owner explicitly replies "approve", then instructs commit/push/merge of the work
done so far and no new changes. This authorizes the verified coin batch's publication,
not another implementation. Fresh origin/main remains `f1937b6`; no open PR exists.
All31 evidence helpers and whitespace checks pass again, and the reference jar remains
hash-identical. Publish this coherent batch, require exact-head CI without bypass, and
stop after merge. GitHub records final head/checks/merge; earlier approval-pending text
and21-merged counts are historical pre-publication snapshots. No future approval inferred.

### 2026-10-27 — completion resumed; repair analytics platform routing

The owner resumes the broad completion goal and permits parallel agents, then requests
Vercel Analytics setup including deployment/visiting the site. Start from merged #233 /
`49a6bf6` (23 verified/merged DP candidates,33 outside verification), with clean native
worktree and no open PR. Three independent read-only agents audit Gas precision,
runtime/source/continuous-range seams, Phone budgeting, Count Squares and dependencies.
Those findings remain pending; no next algorithm implementation is stacked here.

Analytics is already pinned at2.0.1 and mounted production-only in main.jsx using the
React entry and redactAnalyticsUrl. A real production Chromium visit finds the Analytics
script returning200 HTML/index.html and throwing Unexpected token '<'; Speed Insights
returns JavaScript. Do not mistake SDK installation or HTTP200 for collection. The SPA
fallback masks absent platform routes; project enablement/generated-route availability
is a separate unverified requirement. Preserve the existing integration, exclude exact
/_vercel and descendants from SPA fallback, and retain API/normal/deceptively similar
SPA paths. Six reserved-path guards start RED; seven controls pass. All13 routing and
3 existing URL-redaction cases then pass. See RCA-071 and evidence/analytics/.

Earlier test processes/handles disappear across the environment interruption and their
temporary logs are lost; these attempts are excluded. Persistent replacements complete:
backend8,301 cases/0 failures/errors/500 unchanged skips,432 regenerated golden cases
with no fixture changes, normal876-test/84-file frontend suite in154.90 seconds, build
and startup cleanup. No assertion/timeout/worker/trace-budget change or new dependency.
The same C9w1PyPL.js/DwejRBy7.css production assets remain. Fresh audits retain9 affected
entries (4moderate/3high/2critical); production-only has2moderate Router entries. No
dependency remediation is included. Exact-head CI gates this deployment request, and
production JS delivery plus actual collection must be checked after deployment. A
dashboard-enablement question is pending; no answer or authenticated totals are inferred.
No overall project, algorithm, accessibility, performance or release completion is claimed.

### 2026-10-27 — analytics published; production script delivered

PR #234 merged as `3399213` at19:18:48Z after exact-head push/PR CI passed.
Post-merge CI40568269370 also passes at that merge SHA. The production observation
at19:27:50Z confirms /_vercel/insights/script.js returns200 JavaScript, no page errors,
and library-to-problem client navigation works. The served SDK deliberately exits for
webdriver/headless visitors; the automated visit therefore sends no pageview event.
Do not treat this as accepted events, live-payload redaction proof, or dashboard totals.
A normal visitor and authenticated Vercel dashboard confirmation remain pending. No bot
filter bypass or synthetic visitor events were used. Existing redaction unit tests pass
separately. The owner has not answered the dashboard questions, and no answer is inferred.

### 2026-10-27 — Gas precision, displayed source and continuous-range seam

Continue from merged analytics #234 / `3399213` on `fix/gas-station-precision`.
RCA-065 is implemented locally: runtime and standalone source use40 justified halvings,
raw paired continuous snapshots, locale-independent five-decimal output, accurate examples
and O(N*I)/O(N) metadata before catalogue/approach snapshots are built. Input limits,
defaults and global budgets remain unchanged. SearchSpaceCanvas measures real interval
width while preserving legacy integer searches and explicitly refusing unknown domains.
Raw values wrap on phones. No dependency, endpoint or unrelated algorithm changes.

Permanent backend guards start8/10 RED, continuous guards13/15 RED; controls pass.
Three source/snapshot/iteration mutations fail and are restored. The first complete
suite catches a core-resource ownership guard limited to one base class; it now checks
actual registered source identity while retaining reverse resource coverage. Final normal
backend8,311 cases/0 failures/errors/500 unchanged skips, frontend891/85 in161.81s, build,
launcher cleanup and432 regenerated golden cases pass. Only the expected Gas golden
changes:77→202 default steps,4.00012→4.00000, complete source/anchors/raw snapshots.

Package at20:08:30Z matches all613 compiled production classes and its exact source
resource. Real API verifies8 full/delta scenarios plus4 refusals; maximum examples finish
in642 steps, largest measured full664,165 bytes, delta529,661, unchanged2MB cap. Live stats
431/431, no untraced/duplicates/orphans. API and all40 complete production-preview browser
rows share the same frozen JAR/source/assets:24 Gas journeys plus16 discrete regression
rows, both engines,320/1366 widths, both themes. Four screenshots are inspected. Early
probe-only CSSOM precision failures are excluded and corrected with normalized CSS checks;
both complete matrices pass. Temporary owned services stop and ports are free.

See [Gas verification](evidence/gas-precision/VERIFICATION.md) for exact hashes, scope,
commands, manifests and limits. Publication is pending owner approval; no Git write or
new PR was performed for this package. DP remains23/56 verified/merged,33 outside.
Phone budgeting, Count Squares narration, random-input contracts, remaining source and
metadata repairs, dependency remediation and P7–P9 human/device/release gates remain open.

### 2026-10-28 — resumed status reconciliation

Fresh GitHub reads confirm main remains `3399213`, no PR is open, coin #233 is merged
as `49a6bf6`, its exact head `75d196d` passes push CI40057369898/PR CI40057376910,
and post-merge CI40057529626 passes at that merge. The56-row inventory contains23
verified rows,32 planned and1 requiring a different formulation. Correct the stale
current DP header that still said21 merged/two awaiting publication; add explicit current
checkpoints to the tracker and execution plan while retaining dated historical evidence.

The Gas implementation/test/evidence package remains locally verified and unmerged;
its publication approval is still pending. Only documentation changes in this continuation.
Product code, input limits, dependencies, inventory digests, goldens and verification
artifacts are unchanged. Markdown/link/coverage consistency checks apply to this update;
the previous product suites/browser evidence are not represented as newly rerun today.
Analytics collection and broader human/device/performance/release gates remain open.

### 2026-10-28 — Gas publication authorized; continue afterward

After the completion status and explicit Gas publication gate are explained, the owner
says "then continue". Publish the concrete verified Gas package: commit/push, open its PR,
require passing exact-head CI, merge without bypasses, then continue Phone implementation
from merged main. Main is freshly rechecked at `3399213`, no PR is open, the tested source
is unchanged and the ports are free. Earlier approval-pending entries are historical.

### 2026-10-28 — Gas merged; Phone implementation begins

Gas #235 head `3d8a9b7` passes push CI40734687948, PR CI40734704437 and Vercel; squash
merge `00ffc24` completes at17:23:00Z and post-merge CI40735187978 passes. A bounded public
check matches the verified source hash and corrected complexity, then checks actual default
202-step answer4.00000 and custom stations[0,1000]/K2,122-step answer333.33333, both complete
with raw forty-halving brackets. This is not all-input/public-browser/rollback or exact
deployed-binary proof. Earlier local/approval-pending Gas entries are historical snapshots.

Continue Phone from fetched merged main on `fix/phone-combinations-contract`. Independent
Cartesian/source/API guards start RED (8 failures,1 missing-statement error,1 control).
Generator hints start19/37 RED; character labels start2/3 RED. Typed fields/defaults,
length1–6 and global budgets remain; owner-specific shape preflight follows the existing
capacity-tracer pattern before its first event, using shared emitter byte accounting.
No broad input-validation framework is introduced. A mutable source/runtime path makes
O(N) auxiliary space accurate; final real results supplement the existing count. Source
keeps letterCombinations as its public entry, with dedicated isolated compilation and
registry-wide ownership guards; the existing solve-entry source suite stays unchanged.
Focused61 backend and51 frontend cases pass. Both source-return and omitted-stack-cost
mutations fail, are restored, and the final complete suites/API/browser gates are in progress.

### 2026-10-28 — Phone final verification and visual contrast correction

Final backend8,324 cases/0 failures/errors/500 unchanged skips,432 regenerated golden
cases and launcher cleanup pass. The only golden change is Phone:22 existing events,
descriptions, call stacks and path/capture data retained; complete source/line anchors
and actual final results added. All615 compiled production classes and exact source
resource match the packaged JAR; no Maven runs during the actual API/browser phases.
API18 requests pass; maximum-five returns1,024 combinations/2,389 steps, safe six-digit
cases finish, and bad shapes/digits/unknown fields return400. Largest full1,797,480 bytes,
delta1,134,281, under the unchanged2MB cap. Live stats431/431 without duplicates/orphans.

A preliminary frontend run fails one existing sharing-restoration wait; no hook/test/
assertion/timeout changes are made. The isolated7 sharing cases and a complete normal
suite subsequently pass. Another process terminates143 before totals; it is confirmed
terminal with no surviving worktree test process before the unchanged command restarts.
Cause is unproven. Persistent runners complete final commands. Two initial browser
probes expect Playground-only controls from Analysis; those attempts are excluded and
the corrected complete phase passes. No product change was needed for those probe errors.

Visual review then finds real path text at1.22:1 dark contrast. An added quantitative
guard also catches completed text at3.77:1 light. Both strip text styles use normal theme
ink, preserving state bars and global role colours (RCA-072). Earlier complete bundle
artifacts are archived outside the repo. Final normal frontend915 tests/86 files passes
in93.43s and build passes; final26 engine journeys,4 contrast and4 visual rows repeat on
the corrected bundle. All8 screenshots are inspected. Measured actual text contrast is
12.81:1 dark/18.20:1 light in both engines. Every final manifest matches the frozen JAR,
source and actual served index-BfO8d-Ww.js/index-D4rQyCzb.css assets.

See evidence/phone-contract/VERIFICATION.md for commands, exclusions and scope. DP stays
23/56 verified/merged,33 outside verification; this is one owner correctness/source/UX
package, not broad device/screen-reader/learner/performance/public/release acceptance.

### 2026-10-28 — Phone merged; Count Squares narration and owner metadata

Phone #236 head `6ca0d74` passes push CI40745695300 and PR CI40745711138; squash merge
`eae15a4` completes at18:33:15Z and post-merge CI40746203161 passes. A bounded public
API observation confirms KEYPAD source, corrected metadata, default nine actual results
and an unsafe722222 digits400. This does not certify exact deployed binaries or broad
public/browser/analytics behavior. Count Squares starts from fetched merged main on
`fix/count-squares-explanation`, without stacked production work.

Count Squares' count sentence falsely says smaller ending squares were counted earlier;
on2×2 ones, the last cell adds a new1×1 and2×2. Generic O(N*K)/O(N) metadata also does
not describe this owner. Corrected RED has3 intended failures/5 controls; an earlier
Jackson numeric-node representation mismatch is excluded after wire normalization.
Minimal copy and owner metadata fixes pass9 focused cases including inventory. Source,
spec, bounds, anchors, recurrence, events and answers remain unchanged. Inventory changes
only this owner's canonical complexity; its alternative status remains planned.

Full backend8,332 cases/0 failures/errors/500 unchanged skips,432 regenerated golden cases,
production build and startup cleanup pass. Only10 Count Squares descriptions differ;
all other golden data is structurally identical. Frontend source is unchanged from the
previous915/86 local pass; fresh exact-head CI remains a publication requirement.

All615 compiled classes byte-match one frozen JAR. No Maven runs during real API/browser
proof:14 requests check six cases in both encodings and binary-field400s. Independent
top-left/side enumeration checks each actual contribution and snapshot; largest full
response59,239 bytes. Eight final Chromium/Firefox journeys at320/1366 and both themes
verify step6/7, rewritten grid, corrected narration, exact source/highlight, Analysis
metadata/caveats and preserved step/no reexecution across views. No page overflow/errors.

Initial full-page screenshots misleadingly stitch fixed controls into content at nonzero
scroll positions. A normal-viewport probe confirms the unfocused skip link is offscreen;
no product CSS changes. Both complete phases repeat with true viewport captures of actual
narration/space text. All8 final screenshots are inspected; original stitched artifacts
are archived outside the repo and excluded. Evidence: `evidence/count-squares/VERIFICATION.md`.
DP remains23/56 verified and merged; broader human/device/performance/release gates stay open.

### 2026-10-28 — Count Squares merged; declared pairing and readable phone echoes

Count Squares #237 head `ab06f24` passes push CI40748751024 and PR CI40748764960;
squash merge `03abc79` completes at18:52:08Z and post-merge CI40749101387 passes.
The actual public API2×2 input returns7 complete steps, answer5, new ending-square copy
and corrected owner metadata. This bounded observation is recorded in
`evidence/count-squares/public-oct28.json`, not exact deployed-binary/public-browser proof.

`fix/paired-input-contract` starts from fetched merged main. Read-only seam analysis
separates equal-length pairing from table-area/recursive-call budgets and other owners'
semantics. Three canonical Knapsack owners and four capacity approaches now declare
immutable equalLengthGroups. Shared InputValidator checks normalized lists before the
tracer; duplicate run-local pairing guards are removed. Existing field paths/domains,
defaults, pair index order, algorithms, source and all budget guards remain unchanged.
Only two canonical/four alternative inventory specs gain the relation; DP stays23/56.

Backend RED7 failures/3 controls exercises actual wire and validator seams; generator
RED29 failures/39 controls includes the previous37 cases unchanged. Group-aware generation
samples a common length before own-field values. The actual controlled editor preserves
manual unequal drafts and submits the visible map; ignoring groups breaks its intended
test, and the generator is restored byte-for-byte. Focused192 backend cases pass.
Independent review then finds malformed length metadata can narrow/ignore raw numbers;
an extra RED fails before exact nonnegative32-bit conversion is added. Final backend
8,343 cases/0 failures/errors/500 unchanged skips and432 unchanged goldens pass.

The first full948 frontend tests/build and8 engine journeys pass, but screenshot review
exposes a real320px echo problem: short values have0/5.19/7.16px instead of9/27/27px.
No-page-overflow/title checks miss it. Two comfortable-only CSS rules wrap field entries
and bound their width (RCA-074). Initial frontend/browser artifacts are excluded and
archived outside the repo. Final normal948 tests/88 files passes in146.95s; build uses
index-DGacmtMX.js/index-DL2roZqZ.css. All8 final engine journeys and8 inspected screenshots
repeat on that bundle with actual text-range/ancestor-clipping guards. Four independent
visibility rows confirm full text width in both phone themes and desktop controls.

The frozen JAR byte-matches all615 production classes;48 actual API executions check
7 specs, independent capacity oracles, full/delta parity, pair refusals and unchanged
budget controls. Largest full/delta87,098/50,770 bytes. The later layout correction is
frontend-only; the API/JAR proof remains unchanged. No Maven runs during live phases.
Browser20 executions include phone manual400/recovery per engine: error-summary focus,
unmodified rejected draft and preserved prior source/input/step/URL, draft-only Randomize,
then successful execution/focus/sharing. No page overflow/errors in final journeys.

A first post-restart visibility probe starts before backend readiness, records connection
refusal then times out; it is excluded. A readiness check precedes the successful repeat;
no product/timeout/worker changes conceal it. Owned service groups are stopped and ports
are free. Evidence: `evidence/paired-input/VERIFICATION.md`. This closes only paired lengths
for these owners, not all Randomize budgets, D6, source/DP or broader release acceptance.

### 2026-10-28 — Pairing merged; Knapsack work limits verified; owner requests stop

Pairing #238 head `cac634e` passes push CI40754015496 and PR CI40754229303; squash merge
`6548b87` completes at19:27:57Z, post-merge CI40754541772 passes. Bounded public API checks
confirm the three declared groups and a no-step values400 on unequal Knapsack input.
`evidence/paired-input/public-oct28.json` records this limited observation, not exact binary
or public-browser proof. The next package starts on `fix/knapsack-work-limits` from that
fetched merge, with no stacked implementation.

Both Knapsack DP owners' canonical/memo/recursion specs expose their existing225/80-cell
or220-call limits. Shared validation follows fields and pairing; duplicate owner guards
and their private tree counter are removed. Other families' guards remain. A saturated
iterative counter counts real uncached shape without O(capacity) allocation or emitted
work. The generator defers capacity until ordered weights exist, then samples directly
within the table formula or monotone-call feasible interval. Field ranges/defaults,
accepted data/source and all limits remain unchanged; cheap full-domain recursion stays legal.

Initial backend8 cases has7 failures/1 control; generator112 has37 failures/75 controls.
Independent review catches missing explicit minLength metadata; its regression fails1/1,
the narrow alignment is applied, and101 focused cases pass. Final full backend8,351
cases/0 failures/errors/500 unchanged skips,432 byte-identical regenerated goldens and
startup cleanup pass. One prior pairing assertion is strengthened to require the same
invalid table's capacity error at the earlier shared boundary; its run refusal, cheap
recursion acceptance and other checks remain.

The normal frontend992 tests/89 files passes in137.67s and build passes. Final review
then catches mislabeled seeded fixtures using225 for memo and80 for single-use recursion.
They are corrected to actual80/220 policies; corrected112 generator cases pass. Production
code/build is unchanged by this test-only correction; fresh exact-head CI remains the merge
gate. This chronology is explicit in the verification record rather than claiming that
the earlier full run included those corrected fixture values.

All618 compiled production classes byte-match one frozen JAR. No Maven runs during live
proof. Actual specs and the actual frontend generator drive60 paced API executions:
generated low/high/seeded maps and accepted/refused boundaries in full/delta, independent
answer/work oracles, plus18 pre-RNG malformed frontend metadata controls. Largest full /
delta responses1,580,966/1,545,626 bytes. All accepted samples complete. Six inventory
specs match the actual API; only their workLimits metadata changes, not source/status.

Chromium/Firefox complete24 journeys/72 executions:6 forms ×320dark/1366light per engine.
High RNG yields8 weights20/values100 and capacity24canonical/7memo/30recursion. Randomize
is draft-only; real Run/focus/echo/share/source/step/view continuity and readable capacity
are verified without overflow/runtime errors. All8 selected viewport screenshots are
inspected. Actual served index-DnePTFKv.js/index-DL2roZqZ.css and JAR identities agree.
Owned groups stop; both ports are free. Evidence: `evidence/knapsack-work-limits/VERIFICATION.md`.

During verification the owner says to commit, push and merge current changes, then stop
making new changes. Complete only this concrete package's verification/publication;
development pauses afterward. No further feature package is started. DP remains23/56
verified/merged,33 outside verification; broader source/dependency/human/release work remains.

## 2026-11-19 — coin/subset generated-input correctness

The owner resumes the completion goal and requests another hour of work. Knapsack #239
is merged as `a5c31d7`, with exact-head/post-merge CI green. The next medium branch,
`fix/coin-subset-work-limits`, starts from that fetched main; no original OneDrive edits
are used. The requested earlier pause is superseded by this resumption.

Four direct amount/target canonical owners and their memo forms declare existing225/80-cell
limits; both coin recursions declare the existing220-call reusable skip/take limit.
Shared validation replaces equivalent duplicate guards; CoinTraceBounds is removed.
Subset recursion stays capped at6 items; zero-valued feasibility and positive indexed
subset counts remain distinct contracts. Partition parity/impossibility shortcuts and
derived limits are untouched. Only10 workLimits additions change the inventory.

Repeated RNG exposes a separate declared-distinct defect: after20 retries the old sampler
emits duplicates. Sparse partial sampling without replacement fixes numeric lists in
O(selected length) memory, including signed32-bit domains and paired-length feasibility.
Manual drafts/defaults/domains and sparse-tree generation remain unchanged. Initial
distinct RED19/21 plus2 independently added edge-case RED checks lead to23 final cases;
23 coin/subset fixture controls exercise existing generic work-limit support. Backend
RED20/41 independently proves missing served metadata and shared refusal behavior.

Focused checks pass111 backend and158 frontend cases. Clean full backend passes8,392
cases/500 unchanged skips; all432 golden checks pass and431 fixture files stay byte-identical.
Final normal frontend passes1,038/91 files in246.04 seconds. Two earlier failed full
attempts are retained/excluded, including unchanged restoration/sharing cases that pass
in the final full run. No assertions, workers, timeouts or lifecycle code are weakened.
Build/startup pass; JS395.86kB/126.21gzip, CSS99.09kB/17.96gzip.

Independent freeze verifies617 class files and93 Java solution resources against JAR
`e244fc2a8c3ab7fa8e1edb64bd776fa3e64a07c894d08bc42ea823be7bb9af25`, with no retired helper.
No Maven runs during live proof. Real API124 executions cover generated/semantic/boundary
maps, both encodings, independent BFS/quantity/subset answers and parity-order controls.
Largest full/delta responses1,566,704/1,531,008 bytes; accepted runs finish untruncated.
Chromium/Firefox each pass20 journeys, with actual editor/Run/share/source/focus/view and
400 recovery checks. All8 viewport screenshots are inspected; no overflow/page errors.
Both engines agree on frozen index-CAbCzZ8l.js/index-DL2roZqZ.css and sampler/JAR hashes.
All10 actual specs match inventory; stats remain431/431,0 duplicates/orphans. Owned
services stop and both ports are free. See `evidence/coin-subset-work-limits/VERIFICATION.md`.

Read-only source refresh captures479 actual listings:365 compile with documented JDK
context,36 other Java failures,77 node-only unresolved contexts and1 C++/Java-label mismatch.
Only Phone's source differs from the Oct28 audit; compiler success is not algorithm or
standalone certification. The locked npm audit still reports9 affected entries, without
lock changes. LCS's next-candidate preflight is ready; no new candidate status advances.
DP remains23/56 verified/merged with33 outside verification. Broader D6/D7, source,
dependency, device/human, performance and release gates remain open. Exact-head CI governs
publication of this concrete package.

### Subsequent LCS work — implementation and local verification complete

The coin/subset package merges as #240 / `f3490b5` at17:38:20Z, with exact-head push/PR
CI44578839668/44578898212 and post-merge CI44579335922 passing. A bounded public check
confirms all10 declared work limits at the production input-spec endpoints; this is
metadata evidence, not an exact public binary or browser certificate.

The next branch `feat/lcs-solution-approaches` starts from that merged main. It adds real
prefix recursion and nullable memoization, complete standalone Java sources and teaching,
preserving the canonical implementation/source/defaults/alternate/12-character domain.
Recursion uses at most4 characters per string; memo at most8. Registration is RED1/1
before the new provider. Focused40 backend cases pass, including independent subsequence
answers/source invocation, empty public-source bases, exact139-call/488-event recursion,
129-call/453-event memoization, cached zero, unknown states and bounded full/delta payloads.

Two-string defaults also expose an existing restoration seam: omitted fields were seeded
from the previous approach. New hook contracts are RED6/9 before the requested-definition
lookup fix, with raw server submissions and late user edits preserved. That initial59
focused/full1,052-test pass and index-DeOY8670 build are preliminary. Independent review
then finds real-summary/late-definition and bare-reset variants. Permanent actual-summary
fixtures fail4/14 before the additional candidate-spec guard and ownership reset. Final63
focused and normal full1,056/93 frontend cases/build pass; no standard worker, timeout or
assertion is weakened. Final assets are index-BW7qIb8i.js/index-DL2roZqZ.css.

Full clean backend8,398 cases/500 unchanged skips,432 golden checks and all431 fixture
bytes pass/preserve; the canonical source and owner stay exact. Package/startup pass,
and all1,106 class/resource files match frozen JAR63bde9ec. Independent Java-source review
checks739 cases per alternative with a separate oracle. All86 Node evidence-contract
tests pass and now run in CI; missing/mismatched navigation, recovery, sampler, source
or artifact evidence blocks LCS inventory verification.

Actual standard/sampler API64 requests pass, maximum full1,465,450 bytes. All54 browser
journeys pass across Chromium/Firefox, both themes, phone/desktop, native200% zoom,
maximum trees, comparison, input recovery, independent navigation and legacy coin-family
compatibility. The latter's historical evidence stays byte-identical. Navigation covers
12 contexts/56 real upstream requests, including unchanged held actual responses and
late metadata/edits. All12 selected screenshots are inspected; big trees/source lines
scroll locally, without claiming every node fits simultaneously on a phone. Final audit
captures exit0 with matching sources/assets/package timing. Owned services are stopped.

The refreshed inventory changes only LCS's alternative specs/safety/status:24/56 locally
verified,31 planned and1 different formulation. A post-refresh backend inventory check
passes. Publication requires exact-head CI; the previous23 candidates are merged at this
checkpoint. See dp-approaches/lcs/VERIFICATION.md. The active project goal remains
unfinished; broader source, human/device, performance and release gates stay open.


### LCS publication and next LPS package — 2026-11-19

LCS merges as #241 / `dc1c04a` at 19:30:26Z. Exact-head push/PR CI
44598668412/44598729230 and post-merge CI44599018212 pass; security and Vercel checks
also succeed. Two independent final reviewers find no blockers in the bounded package.
The previous local verification record now has a completed publication outcome.
DP is 24/56 verified and merged, with 31 planned and one requiring a different formulation.

A fresh branch `feat/lps-solution-approaches` starts from that merged main. Backend,
browser-profile and session-recovery work are delegated with separate file ownership.
LPS retains the actual prefix LCS(text, reverse(text)) formulation and returns a length;
it does not promise palindrome reconstruction or silently change to interval DP.
The missing-registration and canonical-complexity tests fail 2/2 before production edits.
Canonical source/runtime/spec/examples and all 431 golden hashes are frozen as controls.
This next candidate remains planned until its own complete gates pass. The active project
goal and the broader human/device, source, performance and release gates remain open.


### LPS local gates complete; publication and stop requested — 2026-11-20

Real recursion and nullable memoization preserve this owner's prefix-LCS-with-reversal
formulation, canonical source/runtime/spec/examples and all431 golden files. Only its
previously generic canonical complexity intentionally changes to O(N²) time/space.
Caps5/8/12 retain bbbab/cbbd on all forms. Registration/metadata are RED2/2 before the fix;
all9 focused and8,407 full backend cases pass, with500 unchanged skips. All432 golden
checks pass; package/startup and1,110 class/resource identities match frozen JAR16ae9ad0.
Independent Java-source checks cover6,282 recursion and6,382 memo/canonical cases each
using interval LPS as a separate oracle. Finite cap arithmetic is preserved separately.

The normal frontend full rerun passes1,056/93 files and build. One earlier unchanged
reachability test times out under shared-host contention; raw failure is retained and
excluded, isolated9-case check and final full/build pass. No workers/timeouts/assertions
or dependencies change. Long wall-clock gaps in logs are not performance measurements.

All143 Node evidence guards pass. Independent review catches an overstated reverse-default
navigation claim before runtime; the strengthened actual canonical{} reset is RED2/48
before guard changes and then executes successfully. Navigation covers4rows/12contexts/
64real executions including late metadata, held real bodies, edits, Back/Forward and
refusals. Recovery adds8rows/40requests. Standard/sampler API66requests pass; maximum
full/delta1,236,792/801,690 bytes. All52 browser journeys pass across engines/themes,
phone/desktop, native200% zoom, maximum trees, comparison and prior-LCS compatibility.
All12 selected screenshots are directly inspected; large trees/source lines scroll
locally, without claiming all nodes fit simultaneously. All33 historical LCS files stay
byte-identical. Metadata-only audit captures exit0 with matching current sources/assets.

Inventory changes only LPS's alternative status/specs/safety and corrected canonical
complexity, preserving its canonical digest/spec and every other row:25 locally verified,
30 planned,1 different formulation. Owned services stop before the final ledger check.
The owner now requests committing, pushing and merging these existing changes, then
stopping new work. Exact-head CI gates publication; GitHub records its final outcome.
No next feature package is started. The broader completion goal remains unfinished.


### Goal resumed; Edit Distance package started — 2026-11-30

The previous LPS publication/stop completed in #242 / `1e4636f` at05:13:18Z Nov20.
Exact-head push/PR CI44679325189/44679342269 and post-merge CI44679571531 passed.
The owner now reactivates the completion goal. A fresh Edit Distance branch starts from
that merged main; no open PR or uncommitted baseline work exists in the native worktree.

The next owner retains its actual prefix edit-distance tabulation/source/spec/examples.
New forms must evaluate one match dependency or three ordered mismatch dependencies,
with insertion/deletion costs on empty prefixes and nullable memo cells. Recursion3 and
memo7 examples fit their declared caps; canonical14 and its9-character alternate remain
unchanged. The existing generic canonical complexity also needs an owner-specific
full-table correction. Backend, browser-profile and session-proof work have separate
agent ownership; only the backend agent runs Maven. The candidate remains planned
until all gates pass. This is progress toward the full objective, not project completion.


### Edit Distance local gates complete; next long prerequisite identified — 2026-11-30

Real prefix recursion and nullable memoization add nonzero empty-prefix costs and three
ordered replace/delete/insert children on mismatches, one diagonal on matches. Caps3/7
have their own fitting examples; canonical14, source method, execution, spec/examples,
all431 goldens and helper bytes stay exact. Only canonical complexity intentionally changes
to O(M*N) time/full-table space, with base-inclusive and nonempty-domain scope explicit.

Registration/metadata are RED2/2. A preliminary metadata-switch placement compile error
is preserved/excluded; accepted10 focused tests and full8,417 cases/500 unchanged skips
pass on stable source. All432 golden checks, package/startup and1,114 class/resource
identity checks pass. Independent Java-source proofs cover1,080/1,086/1,186 cases; the
canonical complete method receives only an enclosing class, not hidden helpers.

The initial normal frontend full run passes1,054/fails2 initial-restoration waits under
host load22 on4CPUs. No frontend/test source changes; isolated15 pass after load falls,
then complete1,056/93 and build pass with unchanged settings. No app bug is declared fixed
from timing observations. Backend API proof runs independently while this gate resolves,
using frozen decoder/sampler source; browser starts only after accepted build/preview.

Independent review also catches a real admission weakness: generic legacy proof can
short-circuit mandatory own evidence. Six actual-writer tests fail/25 controls before
exclusive profile-derived LCS/LPS/Edit Distance routing; all219 Node tests then pass.
No current false row promotion is claimed, and active probe/artifact bytes stay fixed.
RCA-075 records the finding. A separate generated-sharing assertion gap is fixed before
runtime and the actual explicit address assertion runs successfully.

All66 API requests and52 browser journeys pass; max full/delta1,500,511/1,465,622bytes.
All12 selected PNGs are directly inspected; phones use local tree/source scrolling and
vertical input scrolling. Recovery8rows/40requests and navigation4rows/12contexts/64execs
cover retained drafts, real held responses, partial defaults, reset, Back/Forward and
rejection recovery. All40 prior LPS evidence files stay byte-identical. Final audit/12
phase exits pass current-source/asset/timestamp/mandatory-proof checks. Owned services
stop before the passing final ledger test; JAR9b622bcf and all1,114 files remain exact.
Inventory changes only Edit Distance's intended four fields:26 locally verified,
29 planned,1 different formulation. Exact-head CI governs publication.

Parallel read-only preflight identifies Distinct Subsequences' authored long contract.
A separately reviewed long-evaluator prerequisite must preserve existing int traces;
no narrowing, BigInteger or modulus semantics are invented. The official linked problem's
answer-fit condition is verified for later statement reconciliation. The full objective
remains open; no next implementation begins before this package's verified merge.

### Edit Distance published; long helper locally verified — 2026-12-01

Edit Distance #243 merged as `b18eed616a84463b4f97cf5bf9a171c8d8964a29` after exact-head
push/PR CI46579878948/46579964701; post-merge CI46580206014 passes. The next medium
branch `feat/long-dp-instrumentation` changes one production helper source only. Named
long APIs and nullable Long memo values retain old int signatures with checked narrowing;
existing Rod Cutting long instrumentation stays untouched. No new catalogue registration,
source listing, input bound, dependency, budget change or candidate promotion is included.

Reflective API RED9/10 (old int control passes) precedes11 focused GREEN. Full clean
backend8,428/84suites/500 unchanged skips and432 unchanged golden checks pass. Actual
431-owner/485-approach registry captures execute both examples:970 runs /1,940 full-delta
normalized payloads, all byte-identical before/after. All1,114 target/JAR files match;
only the helper and nested State class outputs change. Frozen JAR `1f33231836a25d2266855b3ca261b848b316f74338e04084a47c333aecd7b3b5`.

No production frontend change.22 new synthetic contract tests use real helper full/delta
exports to prove decimal-string preservation including beyond2^53 and signed-long extrema.
External Number-coercion mutation fails as expected without touching production source.
Normal full frontend1,078/94files plus build and223 Node guards pass.36 actual browser
executions (12 canonical controls/24 restored rec-memo cases) cover six registry-derived
helper shapes in Chromium/Firefox, declared examples, balanced themes/phone-desktop.
No execution on view changes; sources, anchors, inputs, results and trace steps match the
baseline. Six selected PNGs are directly viewed; phone tables use local panning. This is
bounded compatibility, not every input×engine×theme or real-device acceptance.

The early external AFTER capture overlapping Maven compilation is excluded/retained;
a class-delta script expectation is corrected for the nested State output. Neither is an
application defect/fix. Long arithmetic is bounded Java long, int suppliers retain int
arithmetic, and output equality does not establish memory/performance neutrality.
[Verification](dp-approaches/long-tracing/VERIFICATION.md) records reproducible evidence.
Inventory remains26 verified/merged,29 planned,1 different formulation. Distinct preflight
continues read-only; no owner implementation begins before the helper's verified merge.
Full project completion remains open.

### Distinct Subsequences resumed after long-helper publication — 2026-12-07

The owner reactivated the completion goal. #244 is merged as `0788ab9`, with exact-head
push/PR CI46583640123/46583657739 and post-merge CI46583915208 passing. A fresh owner
branch starts from that main. This is progress toward the full project, not completion.
Distinct retains its existing long prefix-table canonical/source/spec/examples while
adding real recursion and memoization. Missing registration and wrong canonical metadata
fail meaningful RED first; the detail HTTP seam also fails on the omitted signed32-bit
final-answer condition. The official LeetCode115 page is re-read today before restoring
that condition alone, preserving examples and long return types. Agent roles separate
backend/Maven, browser/evidence and independent review; root owns exact-source oracle,
frontend full validation, docs and publication. Proposed limits and inventory status
remain unaccepted until actual complete runtime/source/API/UI proof passes.

### Distinct local gates completed — 2026-12-07

Actual long-valued skip-first recursion and nullable memoization preserve canonical
runtime/source/spec/examples. Registration/metadata RED2/2 and detail-statement RED1/1
precede11 focused GREEN; normal full backend8,439/85suites/500 unchanged skips,432
unchanged golden checks,1,078 frontend tests/94files plus build,313 Node guards pass.
Standalone exact Java17 resources pass1,107 recursive combination-oracle cases and1,143
plus3 explicitly out-of-domain binomial stress cases each for memo/canonical, with no
helper/class injection. Shared instrumentation and production frontend are unchanged.

Registry capture has487 approaches/431 owners,974 example executions/1,948 full-delta
payloads. All1,936 unrelated payloads remain byte-identical; four old canonical payloads
change only intended presentation/complexity/teaching fields. Source/runtime/spec/input/
anchors/examples remain exact. Frozen JAR `7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51` matches all1,118target entries; only2classes/2source resources are new,
with DpService.class and the authored statement resource changed. Stats stay431/431.

All66 standalone API executions pass, max full/delta1,576,703/910,314bytes.60 browser
rows comprise34 standard/native200%/maximum,4 comparison,8 recovery,4 navigation,
8 boundary and2 prior-Edit compatibility rows. Navigation spans12 contexts/64 requests;
recovery40 and boundaries16 actual requests are recorded. Comparison has no persisted
numeric request tally; do not infer zero requests from that absence.14 selected PNGs are
directly inspected. Phone trees/tables use local panning/vertical scrolling; no claim
that every node/cell or later Target edit fits a single screenshot is made.

All12 runtime phases and the final audit exit0 with frozen source/JAR/assets. The local
service PIDs later disappear before the incomplete supplemental geometry diagnostic
has a receipt; actual process absence/portsfree and unchanged JAR/source hashes are
verified before restarting the same frozen build for diagnosis/audit. No Maven/rebuild
or app/probe change is made. A misencoded supplemental URL times out and a Welcome-
overlaid diagnostic image is excluded; the corrected base64url/dismissed-Welcome check
proves the Code-view root was behind the45px rail at capture scroll376, and is visible
after scrolling its stage. A root golden map-key mismatch is likewise an external
verification correction, not an app/golden defect. Failed/incomplete attempts remain
external. Main phase evidence is not relabelled or overwritten.

Only Distinct's canonicalComplexity, alternativeStatus and alternativeSafetyBounds
inventory fields change;27 locally verified,28 planned,1 different formulation. All137
prior LCS/LPS/Edit/long-helper evidence files stay byte-identical. Final independent
review and exact-head CI govern publication; full project acceptance remains open.

### Distinct published; targeted dependency repair starts — 2026-12-07

#245 merged `2f59601` after exact-head push/PR CI47870599264/47870748796; post-main
CI47871452451 passes. Public metadata initially times out and later serves oldcanonical
only, then exposes all3 forms/caps/newcondition. Three default executions at16:56UTC
match source/input/answers4/3/3 and complete without truncation. This bounded public API
check does not certify a deployed binary or full public browser/custom-input matrix.
Inventory27verified/merged,28planned,1different; full project remains unfinished.

The next branch starts from that merged main. Isolated npm resolution updates exactly
cross-spawn7.0.6→7.1.2,nanoid3.3.16→3.3.20,source-map-js1.2.1→1.3.0,ws8.21.1→8.23.1.
All parent ranges remain valid, no root dependency/node/BOM/application source changes.
A strict expectation of older preflight minimum versions rejects the first candidate
before copying; current primary metadata/integrity/fresh audits justify the newer actual
versions. Fresh actual all audit11→7, production2unchanged; scoped old-report guard
fails for all4 target entries and passes against the resolved report. Remaining findings
are explicit release work; version matches do not establish an exploit/incident.

npm ci succeeds with lock bytes unchanged. Normal full backend8,439/500 unchanged skips,
432 unchanged golden checks and launcher cleanup pass, preserving all1,118 target/JAR
entries. The first frontend wrapper exits143 after a pass footer with no command exit/
build receipt; its actual missing parent/children are verified before another attempt.
Cause is unknown. A signal-observing external recorder keeps identical CLI/test settings
and records a complete test0/build0/wrapper0/no-signal run:1,078/94files. New JS/CSS is
byte-identical to base;313 Node guards pass. Original CRLF lock formatting is retained,
with usual whitespace checks recognizing CR-at-EOL. Dev/WebSocket/preview/browser,
independent review, cleanup and exact-head CI remain gates for this medium package.

### Targeted lock runtime gates complete — 2026-12-07

Accepted external dev smoke observes canceled StrictMode GET1/netERR_ABORTED, canonical
GET2/default3 and one intended recursion POST/default4, with exact source/input checks;
view switches/context close add no executions. Full library typing/q retention, browser
HMR connection and installed ws8.23.1 control ping/pong,14px source and Code/Analysis/
Playground step/answer retention pass. First smoke expects2 attempts instead of3, fails
and cleans up; raw exact harness/freeze/log/receipt are preserved separately. A reviewed
correction classifies only exact paths/methods/approaches and requires the extra GET to
be canceled/notfinished; it does not blindly accept extra calls or arbitrary failures.

Preview24helper cases+12canonical controls=36actual executions cover six registry-derived
shapes, including the now-published long-valued Distinct owner;4zero-cache checks pass.
The reusable probe's old int-only scope caption is corrected before this accepted run,
without execution/app changes. Root directly views/hashes all6 PNGs, documenting phone
panning/cropping limits. Both actual phases exit0; all21 frozen files, JAR and assets
stay exact. Only verified owned dev/preview/backend groups are stopped; ports free.
No new app source/input/budget/candidate changes. Independent final review and exact-head
CI govern this package's publication; seven npm findings and broader release work remain.

### Committed URL ownership publication package — 2026-12-07

#246 merged `b2b27e2` after push/PR CI47880995139/47881178068; post-main
CI47881875712 passes. Its prior local-only tracker status is reconciled here.

During Router migration preparation, two real React18 Suspense/startTransition cases
expose a separate defect on the currently installed Router6.30.6: a destination renders
and suspends, publishing its setter/state refs during render; typing on the still-visible
library then copies speculative state or navigates to the speculative pathname.
The existing layout effect now publishes both refs only after commit, before its
identity early-return. Token identity, pending bounds, one-writer ownership, query
semantics, replace navigation and unmount guards are unchanged. See RCA-054 follow-up.

The owner requests merging the changes already made and stopping new changes. This
package therefore contains the existing hook repair and its two regression cases,
with verification notes. The isolated Router7 candidate and browser harness preparation
remain external and uninstalled. No manifests, lockfile, transition flags, backend,
styles or UI structures change; Router's two production audit entries remain pending.

Final exact tests: fixed7/7 exit0; HEAD's old hook2failed/5passed exit1 on the state/path
assertions; byte-exact restoration7/7 exit0. They also cover t→ty→typed, unrelated query
parameters, release retention and external push/Back/Forward through retired own tokens.
All5 earlier tests remain unchanged. Independent six-gate review finds no code blockers.

A sequential, signal-observing local run records actual exits0 for mvn -B test
(8,439 cases/85 suites,0 failures/errors,500 unchanged skips), launcher cleanup, npm ci,
npx vitest run (1,080/94 files),313 Node evidence tests and npx vite build. Hook/test,
manifest, lock and POM hashes stay unchanged across the run; Router/core are6.30.6.
New JS is index-Bsts8iNQ.js (396.00kB/126.25kB gzip), CSS index-DL2roZqZ.css
(99.09kB/17.96kB gzip). No new real-backend browser or public-deployment certification
is claimed for this logic-only package. External raw receipts are in
/home/prem/validation/dsa-router-security-dec07/url-final-router6-* and merge-*.
Exact-head push/PR and post-merge CI remain publication gates. Full completion is open;
no next implementation package starts in this publication-only turn.

### Supported Router package resumed — 2026-12-15

#247 merged84d1c83, exact-head push/PR CI47886860037/47886896622 and post-main
CI47887262085 passed. The owner resumes the active completion goal and requests merging
current work. Fresh baseline remains production npm audit2 and full7; versioned primary
metadata still selects Router7.18.7 (Node>=20, React>=18). The isolated graph changes only
core/DOM versions, removes @remix-run/router, adds cookie1.1.1/set-cookie-parser2.7.3,
and reclassifies optional type-peer flags. All four#246 fixes remain exact; npm ci and
installed npm ls succeed. Installed production audit0, full5 (2moderate/1high/2critical)
leave the Vite/Vitest toolchain repair explicitly pending.

Only18 production/test wrapper files lose obsolete future props/shared constant; all
assertions/settings remain. React18, declarative routes/imports, default transitions and
#247's hook implementation are preserved. Actual109 focused tests, full1,080/94files,
313 Node tests,8,439 backend cases/500 unchanged skips,432 unchanged golden checks,
launcher cleanup and build pass. Full source hashes remain unchanged across the run.
The unchanged7ae5cc0a... JAR's1,118 runtime entries match tested target/classes. New JS
index-Ddci10QW.js414.19kB/132.65kB gzip adds18.19kB/6.40kB; CSS is unchanged.

Browser proof is recorded separately against a frozen source/JAR/build. Earlier external
harness attempts are preserved, not overwritten or promoted. No application edits follow
the passing automated run. See evidence/router-upgrade/VERIFICATION.md for exact attempt
limits, accepted runtime results once complete, and publication gates. The DP inventory
is unchanged; whole-project completion and broader release acceptance remain open.

### Router runtime gates completed; publication refresh — 2026-12-16

All four accepted browser phases exit0:2development +2preview rows,4navigation rows
across12contexts,8recovery rows. Actual admitted counts35+32+64+40=171; raw browser
execute events36+32+64+40=172 include one extra canceled Firefox unknown-id GET with
no response observed. Do not count that wire-only event as an admitted execution.
Sixteen PNGs are directly viewed (12new +4selected navigation); screenshot crops and
local source scrolling are recorded explicitly. All1,743 frozen files, tested JAR and
served assets remain exact; only verified owned service groups stop and ports are free.
Expected unknown404/rejected400/local-preview analytics logs and two external theme-init
storage errors per new journey remain disclosed; no console/whole-journal-error-free claim.

Publication refresh still reports production audit0. Its full audit now reports6;
the same-day original lock reports8. Newly reported semver affects both unchanged
lockfiles; the older five-entry expectation fails before the fresh baseline comparison
reconciles8→6. Production2→0 remains the package's objective. Next development dependency
and backend security repairs remain open. Final six-gate review and exact-head push/PR
CI govern publishing; mainCI is checked after squash merge. Full project remains open.

### Frontend toolchain security package — 2026-12-16

Router#248 merged7f9b7bd after push/PR CI49683292552/49683340045; post-main
CI49683608019 passes. The active completion goal continues with the remaining six
development dependency findings and EOL Node20 runtime. Fresh primary release policies
support Node24LTS, Vite7.3 and Vitest5.1; selected24.24.0/7.3.8/5.1.2 with semver6.3.2.
The local official Node archive matches its SHA256 manifest; global Node is untouched.
Project24.x, .nvmrc, CI, Docker and README align. Candidate/installed full and production
npm audits return0, npm ci/ls0; production package objects stay exact.

The first full suite fails only the synchronous4,999-step history test's unchanged5s
budget; an unchanged isolated run reproduces it. Reusing the stable Next button avoids
99 repeated document-wide role scans while keeping99 clicks and all original final
assertions; attachment/enabled/final-disabled checks are added. Targeted7/7 then full
1,080/94 pass with default runner settings. No app-performance claim or assertion,
timeout, worker, isolation or clearMocks relaxation. Failed receipts remain external.
The accepted sequential run also passes69 focused,313 Node,8,439 backend cases/500 skips,
432 unchanged goldens, build and launcher, source hashes unchanged. All1,118 JAR entries
match the tested target; browser runs use the same frozen Jar without Maven/rebuilds.

Both original browser journeys pass individually, but their wrapper later receives
SIG15 between phases. PIDs are authoritatively absent, ports free and all1,743 frozen files
verified before continuing only missing suites. The first resume also receivesSIG15
mid-navigation; incomplete rows are not a completed suite. A detached supervisor isolates
the remaining-only runner, records actual child exit, and preserves previous receipts.
Cause of termination is unknown; no test settings or app artifacts change. Exact final
browser counts, visual inspection, served identity and publication are recorded in
evidence/frontend-toolchain/VERIFICATION.md once terminal. Broader project remains open.

### Frontend tooling runtime complete — 2026-12-16

Accepted phase exits are0 for2development +2preview +4navigation +8recovery rows;
35+32+64+40=171 admitted attempts,37+32+64+40=173 browser request events. Two extra
Firefox canceled GETs have no observed response; one preview unknown-id browser outcome
is unspecified despite upstream404/fulfillment. Raw counts/initial storage/analytics
observations remain disclosed. Eight current PNGs directly viewed; served assets exact.

Both SIG15 interruptions are preserved with unknown cause and their incomplete phases
excluded. Actual absent processes/free ports and frozen hashes are checked before retries.
Detached supervisor records remaining runner0, source/JAR unchanged and owned cleanup.
All1,743 frozen identities match at close. Subsequent changes only add CI frontend image
build and a .dockerignore excluding host modules/dist, because local Docker lacks WSL
integration. Actual container build must pass in CI; no local Docker/Compose claim.
Final review, exact-head push/PR and post-mainCI remain publication gates. Full goal open.
