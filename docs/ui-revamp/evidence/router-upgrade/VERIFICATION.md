# Router security upgrade — 2026-12-15

Base: merged #247, `84d1c831d074328181f2c8a037a21bf55e415f6d`.

## Scope and compatibility

Upgrade the existing react-router-dom dependency from 6.30.6 to 7.18.7. Keep React 18,
the declarative BrowserRouter, existing routes/imports and the committed URL ownership
fix from #247. Remove obsolete v6 future props from 18 production/test wrapper files;
all existing assertions, timeouts and worker settings remain unchanged. No UI/style,
backend, algorithm, input-domain or trace-budget changes.

The selected Router packages require Node >=20 and React >=18. Local Node 20.19.4,
existing CI Node 20 and Docker node:20-alpine satisfy those engine requirements; this
is not a certification of OS/Node lifecycle or the broader release environment.
Router 7's default `useTransitions` is left undefined, retaining internal transitioned
state updates. No `useTransitions={false}` workaround or framework/data-router migration.
See [BrowserRouter API](https://api.reactrouter.com/v7/interfaces/react-router.BrowserRouterProps.html)
and the [upstream security support policy](https://github.com/remix-run/react-router/security).

The reviewed lock graph changes only the Router core/DOM versions, removes
@remix-run/router, adds cookie 1.1.1 and set-cookie-parser 2.7.3, and reclassifies three
optional peer type entries without changing their versions. All four #246 transitive
fixes remain exact. Original lock CRLF formatting is preserved.

## Automated and security evidence

- Clean npm ci and npm ls --omit=dev succeed; installed graph matches the reviewed candidate.
- Fresh production npm audit: 2 affected entries before (Router high, DOM moderate), 0 after.
- Same-day publication audit on 2026-12-16: full 8→6 affected entries. Remaining: esbuild,
  semver,tinypool,vite,vite-node,vitest (3 moderate, 1 high, 2 critical). The Dec 15 snapshot
  was 7→5; a newly reported existing semver finding affects both unchanged lockfiles.
  The older five-entry publication-watch expectation failed and was retained; fresh
  baseline/current reports establish 8→6. Remaining development repairs are separate.
- Actual audit exits:before production 1; candidate/installed production 0; full audit 1.
  These are dependency findings, not counts of demonstrated reachable exploits.
- Focused routing/session/library: 109 tests across 10 files pass, including all 7 URL hook
  tests under the Router 7 default transition behavior; baseline Router 6 hook tests 7/7 pass.
- Full frontend: 1,080 tests/94 files pass; 313 Node evidence tests pass; build succeeds.
- Backend: 8,439 cases/85 suites, 0 failures/errors, 500 unchanged skips. Golden regeneration:
  432 checks, 0 skips; all backend source/golden bytes unchanged. Launcher cleanup passes.
- Full commands record actual exits 0/no signal and unchanged source hashes, without
  weakened assertions, timeout changes, worker changes or discarded test failures.

Vite-reported build sizes: JS index-Ddci10QW.js 414.19 kB/132.65 kB gzip; CSS index-DL2roZqZ.css 99.09 kB/17.96 kB gzip.
Versus the merged #247 build, Vite reports JS growth of approximately 18.19 kB raw/6.40 kB gzip; CSS is unchanged.
Backend JAR SHA256 7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51;
all 1,118 runtime class/resource entries match the tested target. No Maven while it serves proof.

## Browser verification

All four accepted phases exit 0 with 1,743 frozen files/JAR unchanged and verified-owned
services stopped. The served preview JS/CSS hashes match the built artifact exactly.

| Accepted suite | Passed rows | Admitted execute attempts | Browser request events |
| --- | --- | --- | --- |
| Development, Chromium 1366 light + Firefox 390 dark |2|35|36|
| Production preview, same balanced rows |2|32|32|
| Production preview, shared-link/navigation (12 contexts) |4|64|64|
| Production preview, input recovery |8|40|40|
| Total |16|171|172|

One Firefox development unknown-id GET is visible only in the wire journal (request 59,
NS_BINDING_ABORTED, no response observed); it is excluded from admitted totals. Dev
admitted outcomes:35 upstream/fulfilled,30 browser-completed,5 canceled; preview:32/30/2.
Expected unknown-id 404s, rejected-input 400s and local-preview Vercel insights/speed script
404s/logs remain in raw journals; no console-clean claim is made. The observer also
records two initial localStorage SecurityErrors per new journey before application
requests, consistent with the external theme initialization on opaque initial pages;
the later app-scoped error array is empty. These initialization events are disclosed,
not erased or relabelled as an exception-free run. Denied-storage navigation checks pass.

Checks cover complete rapid search/query merging, scoped clears, load-more focus,
history scroll, storage denial, input-before-step restoration, stale carried URL tokens,
invalid/out-of-range links and later step mirroring, exact source/input/draft identity,
view/follow/resize continuity without executions, independent comparison steps, shortcut
ownership, switcher/curriculum/history navigation, and retired held-response ownership.
Reused current navigation/recovery scripts run against this exact production build,
including late real metadata/body release, later edits, rejected rerun focus and recovery.

Sixteen PNGs are directly inspected:12 new library/source/stage captures and4 selected
navigation/editor/source captures. Phone Target can be below the captured viewport;
source at End can crop its first line and uses local horizontal scrolling. Desktop Code
captures can leave the diagram root above the viewport; Playground captures show it.
DOM/value/source assertions establish the fields and run separately from those crops.
This is not a claim that every cell/node fits a phone or that physical devices were tested.

Prior attempts are preserved and excluded from complete-pass claims:

1. Wrapped-select exact-label locator timed out before any execution; corrected to its
   actual combobox role/name and expanded phone Filters before checking visible controls.
2. The probe confused the catalogue's section with its category, so the app correctly
   normalized the invalid category. Zero executions. A concurrent external probe edit also
   invalidated this attempt's freeze; all app/JAR/assets remained unchanged. Explicitly
   selecting canonical comparison fixes a separate default-partner assumption.
3. Chromium's complete row passed; Firefox reached the source/view checks but failed
   exact scroll retention after an early snapshot (5 expected versus 16 on return).
   Native End settlement is supported as the explanation by the separate diagnostic.
   A separate unchanged real-page diagnostic observed native scroll 0→17, stable 17 and
   exact restored 17; it did not reproduce the earlier 5 specifically. The final probe
   waits for the requested scroll end before recording, then keeps exact top/left
   equality. No application or browser-preference patch, tolerance relaxation or timeout
   increase was used. Following remains suspended and step unchanged in the diagnostic.

Raw receipts, phase exits, audit JSON, frozen hashes and prior attempts are external:
/home/prem/validation/dsa-router-upgrade-dec15/. Final probe SHA256
58d3b1c73deef0dbad5de98ee9ca670fb5f0fec5fdf14202b33f06f5acde9ac2.

## Limits and publication gate

No whole-project security, accessibility, physical-device, performance, public-deployment
or release acceptance is inferred from this package. Other DP/source/metadata work,
backend and toolchain dependency repairs, analytics dashboard confirmation and human
acceptance remain open. Independent six-gate review and exact-head push/PR CI must
pass before squash merge; verify post-merge main CI separately.
