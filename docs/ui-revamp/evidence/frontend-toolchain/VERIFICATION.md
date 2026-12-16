# Frontend tooling security — 2026-12-16

Base: merged #248, `7f9b7bd1d0133e04ee2bd6881cf8e93c5162e7f8`.

## Change and support policy

Use Node 24 LTS throughout the declared project runtime (`engines:24.x`, `.nvmrc`,
CI and Docker). The isolated local Node 24.24.0 archive matches its official SHA256
manifest; no global system runtime is replaced. Upgrade Vite to 7.3.8, Vitest to 5.1.2
and the reachable semver 6 line to6.3.2. React 18, Router 7 and production dependency
objects stay unchanged. Remove the old tinypool/vite-node/execa graph; no overrides.

[Node release policy](https://nodejs.org/en/about/previous-releases),
[Vite support policy](https://vite.dev/releases),
[Vitest support policy](https://vitest.dev/releases) and versioned registry metadata
support this selection. Vite 7.3 receives important/security fixes and accepts the
existing React plugin 4.7; Vitest 5.1 receives regular fixes. Vite 7's default build target
moves to Chrome 107/Firefox 104/Safari 16. Legacy browsers and Safari are not certified.

## Automated evidence

- Actual baseline full npm audit:6 findings, production 0. Candidate and installed full 0,
  production 0, npm ci 0 and npm ls 0. Selected package integrities match primary metadata.
- Focused 69 cases/6 files pass; full 1,080 cases/94 files pass ;313 Node guards pass.
- Full backend 8,439 cases/85 suites,0 failures/errors,500 unchanged skips;432 unchanged
  golden checks and launcher cleanup pass. All seven accepted phase exits are0.
- Vite-reported JS401.17kB/131.21kB gzip, CSS98.87kB/17.91kB gzip; not a benchmark.
- Backend source and all 1,118 tested runtime JAR entries are unchanged; no Maven while
  the frozen JAR serves verification. Jar SHA256:
  7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51.

The first full run passes1,079 tests and hits the unchanged 5s deadline in a synchronous
4,999-step history case. The unchanged isolated case also fails. Cache its stable Next
button to avoid 99 full-document accessibility queries, keep 99 real clicks and every
old final-step/count/seek assertion, add attachment/enabled/final-disabled checks.
The targeted seven cases and then the full suite pass. No timeout, worker, isolation,
clearMocks or application-behavior workaround. This changes test query mechanics only.
Failed receipts remain in automated-attempt1 and history-before logs. A brief README
spacing edit in that failed run is byte-exact restored; accepted rerun starts with final
README/test bytes and records unchanged hashes.

## Browser evidence and interrupted orchestration

Four individual accepted phases pass on the same Node 24/Vite 7 build:

| Suite | Passing rows | Admitted attempts | Browser request events |
| --- | --- | --- | --- |
| Development, Chromium1366light/Firefox390dark |2|35|37|
| Production preview, same pair |2|32|32|
| Navigation, both engines320dark/1366light (12contexts) |4|64|64|
| Recovery, both engines320/1366 and both themes |8|40|40|
| Accepted total |16|171|173|

The original development/preview phase exits0 and hashes remain valid. The overall
wrapper later receives SIG15; the first resume is also interrupted during navigation.
Those incomplete wrappers/partial rows are preserved and excluded from complete-suite
claims. Signal cause is unknown. Actual absent PIDs/free ports and all 1,743 matching
frozen files are verified before retries. A detached supervisor records child exit0
for the remaining-only runner, with fresh navigation-attempt2/recovery phase exits0,
unchanged JAR/source and verified-owned service cleanup. No phase is relabelled or reused
from the earlier Router upgrade; these are new build-specific executions.

Two additional Firefox development GETs (default/unknown-id, canceled with no observed
response) occur only in the wire journal. Preview observer records 29 completed,2failed
and1unspecified outcome for 32 admitted; the unspecified unknown-id GET has a real404
upstream response and fulfillment. Do not infer an unrecorded browser completion.
Raw journals also retain initial external theme-init localStorage errors before app
requests and expected local-preview Vercel script/unknown-id404 diagnostics. No blanket
error-free-journal claim. Denied-storage interaction and all application assertions pass.

Eight current PNGs are directly inspected: six production library/source/stage captures
and two selected navigation editor/source captures. Served JS/CSS match the frozen build
bytes. Tests cover search/filter/focus/history, exact run/draft/source/step sharing,
late metadata/body ownership, external tokens, rejected-run retention and recovery,
view/comparison/shortcut independence and retired-request navigation.

All1,743 frozen identities match at verification close. After that close, only a CI
frontend image-build step is added to the workflow and a new frontend/.dockerignore
excludes host dependencies/generated output. App/test/dependency/build/JAR files remain
exact. Local Docker is unavailable because WSL integration is disabled; actual Node 24
Alpine image build is required in CI before merge. Compose runtime is not certified.

No frozen app/test/config/artifact is edited during browser verification. Raw journals
retain local-preview Vercel script 404s and external theme-init storage observations;
no blanket clean-console claim is made. Source lines can scroll horizontally locally,
phone crops do not show every field at once, and Code captures may leave the diagram
above the viewport. Playground captures show the root. Physical devices, human testing,
accessibility/performance acceptance and a public deployment remain separate gates.

Raw evidence: `/home/prem/validation/dsa-toolchain-dec16/`. Final review, exact-commit
push/PR CI and post-merge main CI are publication gates. Backend dependency repairs,
remaining DP/source/metadata work, analytics dashboard confirmation and full release
acceptance remain open. This package does not establish whole-project completion.
