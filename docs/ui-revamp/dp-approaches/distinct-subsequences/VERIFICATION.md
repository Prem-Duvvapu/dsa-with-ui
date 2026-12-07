# Distinct Subsequences three-form rollout — 2026-12-07

Implementation and local verification are complete. Independent final review and
exact-head CI govern publication; this is a pre-publication evidence snapshot.

Base: merged long-helper #244 / `0788ab9fa637f83bad3785cd977bb8962a057272`.
Exact-head push/PR CI46583640123/46583657739 and post-merge CI46583915208 passed.

## Intended contract

Preserve the existing long-valued full prefix-table canonical execution, complete Java
source, default `rabbbit`/`rabbit`→3, alternate `babgbag`/`bag`→5 and source12/target10
visualizer limits. New recursion and nullable memoization count source-position choices
using the same prefix recurrence: empty target1 (including both empty), empty source
with nonempty target0, always skip first, then add the take-diagonal child on a match.
A mismatch has only the skip child. There is no `i<j` pruning or fabricated excluded
state. Null is unknown; zero and one are genuine cached results.

All result/cache/source arithmetic remains Java `long`; instrumentation coordinates and
counters remain integers. Recursion has source6/target10 limits and its own fitting
`ababa`/`aba`→4 default and `aaaaaa`/`aaa`→20 alternate. Memoization has source10/target9
limits and preserves the two canonical examples. The asymmetric caps require explicit
validation; no draft, target or source is silently clipped to fit a selected form.

Canonical complexity changes from generic O(N*K)/O(N) prose to O(M*N) time and full-table
auxiliary space for the nonempty visualizer domain, explaining the actual base-inclusive
table, scalar output and excluded animation snapshots. New teaching/Tabulation metadata
describes the actual recurrence. Canonical runtime/source/spec/examples stay unchanged.

The omitted final-answer-fit constraint is restored from the
[official LeetCode115 statement](https://leetcode.com/problems/distinct-subsequences/),
re-read2026-12-07. This source-problem guarantee is separate from visualizer input caps
and does not narrow the project's public long return type. No arbitrary-precision,
modulus, arbitrary1000-character-input or all-table-cell-exactness claim is made.

## RED-first and independent source evidence

Registration and canonical metadata fail2/2 on the previous code, without compilation
errors. A separate detail-HTTP statement test fails1/1 on the actual old constraints
before that narrow JSON change. Final focused11 test methods pass; their internal
loops cover many independent executions, rather than just11 requests. They check
position-selection oracle answers, exact source compilation/long return types, real
skip/take child order, base precedence, cached zero/one, null cells, actual frames,
anchors, validation, nested metadata, both wire encodings and tiny-budget truncation.

Root independently compiles the exact complete standalone resources in Java17 without
helper or enclosing-class injection. Recursion passes1,107 position-combination cases;
memoization and canonical each pass1,143 such cases plus3 exact binomial arithmetic
stress cases. Empty source/target/both are included. Some public-source checks exceed
visualizer caps, and the three large nonrecursive stress cases exceed the official
final-result-fit domain. They establish bounded arithmetic/source behavior only and
do not authorize larger UI inputs or general overflow semantics.

## Full suites, preservation and package identity

Full clean backend:8,439 tests /85 suites, zero failures/errors,500 unchanged skips.
All432 golden checks pass and all431 golden-file bytes match the initial capture.
No timeout/worker/assertion/skip changes are used. [Backend handoff](backend-handoff.json)
records the accepted phases and [golden preservation](golden-preservation.json) records
the final independent hash comparison. The normal full frontend passes1,078 tests /
94 files and the Vite build, with no production frontend or test changes.
[Frontend receipt](frontend-status.json) records unchanged before/after named file hashes.
Assets remain `index-BW7qIb8i.js` / `index-DL2roZqZ.css` (396.01/99.09kB;
gzip126.25/17.96kB). All313 Node evidence guards pass before runtime;90 are owner guards.

Frozen JAR SHA256:
`7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51`.
All1,118 target entries (625 classes,493 resources) match packaged bytes. Compared with
merged #244, only the two new classes/two new source resources are added and
`DpService.class` plus the one authored statement resource change; no entry disappears.
[Target delta](target-delta.json), [package identity](packaged-identity.json) and
[startup receipt](startup-status.json) record startup431/431 traced/catalogued with no
duplicates/orphans and the owned ephemeral process stopped.

The actual registry now has487 approaches /431 owners. An external AFTER capture runs
974 default/declared-alternate executions and1,948 full/delta payloads. Compared with
#244's documented identical before/after baseline, all1,936 unrelated payload bytes
match. The four old canonical Distinct payloads differ only in response label/complexity
and summary label/summary/teaching/complexity. Steps, source, input, anchors, examples and
input spec stay exact. Eight actual new-form payloads are added. Object-key ordering
alone is normalized; arrays/values are preserved. [Comparison](registry-preservation.json),
[AFTER manifest](registry-after-manifest.json), [collector](ApproachSnapshot.java) and
[comparison script](compare-registry.py) record this bounded default/alternate check.
Raw gzip corpora stay outside Git; the baseline manifest is also checked into the prior
long-helper package. It is not an all-input or performance certificate.

## Live proof and actual evidence admission

All66 API executions pass:24 full/delta scenarios (48 requests), plus18 generated-input
requests. Actual rec6×10 maximum has127 calls/446 steps, answer0 and242,624/143,658 full/
delta bytes. Memo10×9 has109 calls/383 steps/65 computed states/44 cache hits, answer10
and1,576,703/910,314 bytes. Canonical12×10 has122 steps, answer66 and596,489/575,045 bytes.
The maximum measured full/delta sizes across the API matrix are1,576,703/910,314 bytes.
These measurements supplement the whole-domain shape/estimator bound; they do not
certify every possible input by observation alone or expand either global budget.

All60 browser rows pass:34 standard/native200%/maximum rows,4 comparison,8 recovery,
4 navigation,8 boundary and2 prior-Edit compatibility rows. Chromium standard covers
320/390/768/1366/1440px and both themes; Firefox standard covers390/1366px and both
themes. Native200% Chromium covers640/1366 raw widths; both engines exercise maximum
recursion/memoization at320/1366px in both themes. This is the recorded bounded matrix,
not every engine × theme × input × zoom combination or a physical-device certificate.

Recovery covers actual generated high inputs and successful sharing, retained original
canonical alternate, retained over-limit canonical12×10 draft on memo selection, actual
400 focus/prior-run/link/step retention and explicit-example recovery. Navigation spans
12 contexts/64 requests with held real bodies/metadata, later edits, requested defaults,
reverse empty-map canonical reset, Back/Forward and rejected links. Recovery40 and
boundary16 execution requests are recorded. The comparison probe does not persist a
numeric request count; its absence is not evidence of zero requests. View-switch
nonexecution and comparison/main-session retention have separate explicit assertions.

Canonical full-table maximum, memo known-zero reuse, longer-target zero and invalid
step4000→first-step notice/link reset pass in both engines. Boundary evidence is now
mandatory for this owner's admission. Meaningful pre-change writer/status tests fail
10/18 with8 controls, including a competing legacy-true/own-false path. All313 Node
guards pass before runtime; a boundary-call-removal mutation fails15/65 with50 controls.
The actual completed API/sampler/recovery/navigation/boundary documents pass the own
validator and final audit, rather than borrowing prior-owner proof or only fixture tests.

All14 planned PNGs are directly viewed and hash-checked, then the10 navigation/boundary
inspection flags are set. [Maximum review](maximum-visual-review.json) and
[navigation/boundary review](navigation-boundary-visual-review.json) state the limits:
large phone trees/tables need local panning and vertical scrolling, and the later Target
edit is below the phone editor capture. The cropped desktop source image hides the
diagram root behind the45px rail at scroll376. A [supplemental geometry check](manual-code-geometry.json)
and [clean viewed image](manual-code-diagram-visible.png) show that root after scrolling
its stage into view. Source images alone are not diagram-visibility proof.

[All13 phase exits](phase-exits.json) are zero, with identical source/JAR hashes before
and after each phase. The [final audit](manifest-audit.json) checks current served source,
packaging time, production assets and required complete evidence. The actual inventory
refresh changes only Distinct's canonicalComplexity, alternativeStatus and
alternativeSafetyBounds fields:27 locally verified,28 planned,1 different formulation;
previous26 are merged. [Inventory comparison](inventory-comparison.json) also confirms
all137 prior LCS/LPS/Edit/long-helper evidence files remain byte-identical.

External raw logs, collectors, scripts and receipts are retained at
`/home/prem/validation/dsa-distinct-subsequences-dec07/`. Original local service handles
are later absent; actual PIDs/ports and frozen hashes are checked before restarting the
same build for supplemental diagnosis/final audit. The [observation](services-ended-observation.json)
does not invent a shutdown cause. [Final cleanup](cleanup.json) verifies owned replacement
process commands/cwds, stops those groups and rechecks both free ports, all1,118 JAR
entries and source/prior-evidence identities. No Maven/rebuild occurs during live proof.
Local proof does not certify public backend deployment.

## Excluded supplemental attempts and remaining gates

A root comparison initially used repository-path keys against a filename-keyed golden
map; matching filename keys proves all431 hashes equal with no app/golden change. An
incomplete supplementary geometry attempt has no result, a plain-JSON sharing probe
times out because that diagnostic uses the wrong encoding, and a subsequent geometry
image has the first-visit Welcome overlay. Those attempts remain external and are
excluded from unobscured workspace proof. The accepted diagnostic uses actual base64url
sharing and dismisses Welcome; it adds two recorded requests, separately from the main
66-request/60-row counts. [Supplemental attempts](supplemental-attempts.json) records
the distinction. No application or frozen probe change is made for these corrections.

Final independent review and exact-head push/PR/main CI remain publication gates.
Broader DP D6/D7, source/dependency repairs, device/screen-reader/learner, performance,
project acceptance and release/rollback gates remain open. No whole-project completion,
arbitrary-precision or public deployment claim follows from this package.
