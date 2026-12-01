# Long-valued recursive DP instrumentation — 2026-12-01

This prerequisite extends the request-local `RecursiveDpExecution` helper with named
`evaluateLong` / `doneLong` methods and a nullable `Long` cache. Existing `IntSupplier`
callers retain their signatures and arithmetic; the adapter checks narrowing with
`Math.toIntExact`. It does not add a problem, approach registration, input domain,
dependency, frontend production change or increased response/step budget. The separate
Rod Cutting long helper remains unchanged. Distinct Subsequences remains planned.

Base: merged Edit Distance #243 / `b18eed616a84463b4f97cf5bf9a171c8d8964a29`.
Its exact-head push/PR CI46579878948/46579964701 and post-merge CI46580206014 passed.
The inventory stays26 verified and merged,29 planned,1 requiring another formulation.

## Backend contract and preservation

Meaningful reflective API RED:9 failures of10 cases, with the existing int control
passing and no compilation errors. Final focused11 cases pass. They exercise real
3/4/7-billion intermediates, cached zero/one/negative values, both signed-long extrema,
adjacent integers beyond JavaScript's exact range, uncached recomputation, exclusions,
layers/slices, exception identity, frame cleanup and every step/byte truncation cutoff.
A mixed long-cache/int read emits its truthful long return and unwinds, then rejects
narrowing rather than wrapping or publishing a done/answer step.

Full clean backend:8,428 tests across84 suites, zero failures/errors and500 unchanged
skips. All432 golden checks pass and all431 fixture files are byte-identical.
The actual registry has431 owners /485 available approaches. Before/after snapshots
execute defaults and declared alternates:970 executions,1,940 full/delta payloads.
Normalized JSON preserves every array/value and sorts object keys only. It includes
the actual response and summary view (input spec, alternate, source, complexity and
teaching metadata). All bytes, lengths and hashes match; no missing/extra records.

[Preserved manifest](preserved-payload-manifest.json), [comparison](preservation.json),
[backend handoff](backend-handoff.json), [collector](ApproachSnapshot.java) and
[comparison script](compare-snapshots.py) record this bounded check. Both raw gzip
corpora and logs are retained outside Git at
`/home/prem/validation/dsa-long-tracing-dec01/{before,after}`. The checked-in manifest
is their identical manifest, not a claim that raw payloads are stored in this repository.
The collector deliberately restricts output to that external validation directory.
To reproduce, compile it against each revision's packaged classes/dependencies, capture
distinct BEFORE/AFTER directories, then invoke the comparison script with those paths.
Never capture while Maven is rebuilding its class directory.

Frozen JAR SHA256:
`1f33231836a25d2266855b3ca261b848b316f74338e04084a47c333aecd7b3b5`.
All1,114 target files (623 classes,491 resources) match packaged entries. Only the helper
and its nested `State` class bytes change relative to the base target. Ephemeral startup
reports431 traced/catalogued,0 untraced,0 duplicates/orphans, then stops its owned process.

## Frontend seam coverage

No production frontend file changes. The22 new contract tests consume genuine synthetic
full/delta helper exports. They preserve decimal strings through decoding, memo cells,
the table, inspector, summary and comparison, including `9007199254740993`, its neighbour
and long extrema. JSON fixture content independently matches the actual backend exports.
This is synthetic seam coverage, not a registered catalogue algorithm or a new frontend
bug fix. An external Vite-alias mutation coercing through `Number` fails the unsafe-value
assertion (rounded9007199254740992); production source remains unchanged.

Normal full frontend:1,078 tests /94 files pass; Vite build passes. Production assets
remain `index-BW7qIb8i.js` / `index-DL2roZqZ.css` (396.01/99.09kB; gzip126.25/17.96kB).
All223 Node evidence guards pass, including4 registry-derived profile guards. Backend
verification finishes before the full frontend run. Standard workers/timeouts/assertions
remain unchanged. [Frontend receipt](frontend-status.json) hashes the four named test/
session files before and after; fixture identities are separately in
[source identity](source-identity.json).

## Live compatibility and limits

The compatibility probe selects representatives from the actual registry/class manifest
and baseline snapshots for six generic-helper features. It requires both forms' actual
default/alternate records and fails closed on missing features. Its expected budget is
36 executions:12 canonical controls and24 recursion/memoization restores, with40 as a
hard admission ceiling. Chromium uses declared defaults; Firefox uses declared alternates,
balanced across320/1366px and dark/light. This is representative coverage rather than
the full input × engine × theme product. View changes must execute nothing.

The accepted [runtime receipt](compatibility.json) records exit0,24 helper cases and12
canonical controls,36 attempted/admitted executions, unchanged scripts/JAR/served assets,
zero extra view-change executions and three verified cached-zero reads. Actual steps,
source/anchors, metadata, input and answers match the baseline. A parity/reduction early
return truthfully draws no fabricated call tree/table and clamps its shared step.
All [six selected PNGs were directly viewed](visual-review.json): memo values/results and
controls are visible; phone tables require local panning. These cropped viewports do not
certify the entire page, every state, every theme/engine combination or real devices.
Owned-service cleanup is recorded separately before publication. Local verification does
not establish deployment of this JAR.

Signed-long arithmetic has its ordinary Java range; no overflow policy or arbitrary
precision is added. Existing int lambdas still compute int arithmetic before widening.
Byte/response equality does not prove allocation or performance equivalence: boxed cache
allocation may change. Synthetic long coverage and existing-int browser compatibility
do not certify future Distinct Subsequences limits or all-input correctness.

## Excluded attempts

An early AFTER harness overlapped Maven's class-directory rebuild and exited with
`NoClassDefFoundError: DsaApplication` before context/payload capture. It is retained in
[the exclusion receipt](preliminary-exclusion.json); the accepted sequential capture
fully passes. A verification script initially expected only the outer helper class to
change; it was corrected to include the nested `State` debug/line output. Neither event
is an application fix or accepted partial proof. Raw failed/mutation logs remain in the
external folder; successful reruns did not overwrite them.
