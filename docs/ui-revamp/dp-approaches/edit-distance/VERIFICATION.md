# Edit Distance — verification record

2026-11-30 · base `1e4636f` (#242) · `feat/edit-distance-approaches`.

## Scope

Real recursion and nullable memoization evaluate this owner's existing source/target
prefix edit distance. An empty source costs j insertions; an empty target costs i
deletions. A match evaluates only the diagonal with no edit. A mismatch evaluates
replace, delete and insert in that order, then returns one plus the smallest cost.
The output is a distance, not a reconstructed edit script.

Canonical execution, displayed method, input spec, defaults (`horse`/`ros`), alternate
(`intention`/`execution`) and goldens are preservation controls. Its generic metadata
is corrected to O(M*N) time and space for the full table over nonempty visualizer inputs,
with the exact base-inclusive bound stated separately. No dependency, endpoint, global
budget, canvas or frontend production changes are planned.

Recursion accepts 1–3 lowercase letters per word, with `cat`/`cut` and `abc`/`xyz` examples.
Memoization accepts 1–7, keeping `horse`/`ros` and a fitting `kitten`/`sitting` alternate.
Canonical remains 1–14; longer preserved drafts are explained and rejected, never clipped.

## Regression and independent source proof

- Missing registration and incorrect canonical metadata fail before implementation:
  two intended failures, no errors/skips. The accepted focused run passes 10 tests with
  identical before/after source hashes. Its witnesses measure recursion 94 / 315 and
  memo148/495, including64 computed states and84 hits, with both byte caps/encodings.
  An earlier focused compilation placed metadata in the wrong switch; that attempt is
  retained/excluded. The declaration is corrected before the accepted stable-source run.
- A separate source check compiles and executes 1,080 recursion, 1,086 memoization and
  1,186 canonical cases. Expected answers use exhaustive ordered-index alignments,
  cross-checked with shortest paths; binary inputs through length 3 also use actual
  string-edit BFS. Larger canonical controls use shortest paths.
- Both new resources are complete standalone Java classes. The unchanged canonical
  display is a complete method: its independent compile adds only an enclosing Solution
  class, with no helper injection. It is not claimed to be a standalone displayed class.
- Public-source empty cases are distinct from the unchanged nonempty visualizer domain.
  Source checks beyond a form's visual cap do not authorize larger traced inputs.
- `bounds/` preserves arithmetic-only proposed-shape provenance. Three-way mismatch
  maxima are 94 calls / 315 events at 3×3, and memo 148 calls / 495 events at 7×7.
  Its conservative proposed all-event estimate is below 2 MB; runtime and full/delta
  measurements must verify the actual implementation. Global budgets are unchanged.

## Evidence regression checks

All 219 Node evidence tests pass after the final routing hardening. The profile and actual inventory-writer callsite fail
before own-proof wiring. Session guards fail without the required validator/reverse reset.
Independent review finds that a generated-input sharing flag needs a direct URL assertion;
that checker fails before implementation, then its rejection controls and the full suite
pass. Runtime must still execute the assertions before any proof is accepted. No frontend
production change is presumed from these probe corrections.

A second independent review finds that a true generic legacy gate could short-circuit
the mandatory owner gate in the actual status OR expression. No such legacy files exist
for these owners, so no current false promotion is claimed. Six new actual-routing
checks fail/25 controls pass before the fix; LCS/LPS/Edit Distance now use exclusively
their own required profile gate, with IDs derived from profile cases. Unrelated/pilot
behavior remains intact. All 219 guards pass and independent re-review accepts the fix.
Only inventory routing/tests change during runtime, outside active probe freeze lists;
application, probe, JAR and dist bytes stay fixed. See RCA-075.

## Completed backend gates

Full clean backend passes 8,417 cases with zero failures/errors and 500 unchanged skips.
All 432 golden checks pass; all 431 fixture files plus canonical owner/helper/statement
remain byte-identical. Package and owned ephemeral-port startup pass. All 1,114 packaged
files (623 classes, 491 resources) equal the tested target files. Frozen JAR:
`9b622bcfdfdba9cae382fccdb2a95a9b98adf741bf9be87dd26ef2a0033650f0`.
No Maven runs while this JAR serves live API/browser proof.

## Frontend attempt record

The first normal full run passes 1,054 tests and fails two existing initial-restoration
waits in Lifecycle/Sharing, under observed host load around 22 on four CPUs. No frontend
source/test changes exist from the merged baseline. Raw failure logs/status are retained
externally and excluded from final proof. Both unchanged files then pass all 15 cases in
isolation after load falls; no timeout, worker or assertion changes. The subsequent normal
full run passes all 1,056 cases across 93 files, followed by Vite build; no application bug is
declared fixed from these timing observations. Final assets are BW7/DL2, with exact
hashes in packaged-identity.json. No settings/assertions/workers change.

## Completed API gates

All 24 authored scenarios pass in full and delta encodings (48 requests); nine actual
frontend sampler profiles add 18 requests. All 66 agree on independent answers, known
prefix values, source/identity and decoded traces; accepted runs finish untruncated.
Canonical 14×14 reaches 1,500,511 / 1,465,622 full/delta bytes; new memo 7×7 reaches
1,318,638 / 793,700 bytes, below unchanged 2 MB. Its 148 calls / 495 events / 64 computed states / 84 hits and
recursion 94 / 315 agree with independent shape checks. API ran against the frozen JAR
before preview startup, reading frozen decoder/sampler source rather than mutable dist.
Browser phases start only after the accepted full frontend run/build and fixed preview.

## Completed browser, inventory and review gates

All 52 browser journeys pass: 34 standard/stress/native-zoom rows, four comparisons,
eight recovery rows, four navigation rows and two prior-LPS compatibility rows. Chromium
covers 320/390/768/1366/1440 widths and native 200% zoom; Firefox and both themes are
covered. Recovery executes 40 requests, including explicit successful generated-input
sharing and retention of the unchanged nine-character canonical alternate under memo's
seven-character limit. Navigation executes 64 real requests across 12 contexts, with
partial defaults in both directions, dirty-draft canonical reset, Back/Forward, late
metadata, unchanged held actual response bodies, later edits and rejection retention.

All 12 selected screenshots are directly inspected and hash-recorded. Phone trees need
local panning; every actual node is rendered and the root reachable, rather than all
nodes fitting simultaneously. Phone editor captures require vertical scrolling for the
second input; desktop source captures can scroll past the graph root. Code remains
readable with local horizontal scroll, and input echo versus edited draft stays distinct.
Automated checks observe no whole-page overflow or runtime errors in their scenarios.
All 40 existing LPS evidence files remain byte-identical through compatibility.

All 12 phase exits are zero. The final metadata-only audit checks current source hashes,
post-JAR timestamps, matching assets and mandatory actual proofs. The refreshed inventory
changes only Edit Distance's alternative status/specs/safety and intentionally corrected
canonical complexity; its canonical digest/spec and all other rows remain exact. The
pre-publication ledger has 26 verified candidates, 29 planned and one requiring a
different formulation. The post-refresh backend ledger test passes. Owned services stop
before Maven; the JAR and all 1,114 target files still match afterward.

Independent implementation/evidence review finds no remaining blocker after the
mandatory-routing correction. Exact-head CI gates publication; GitHub records the merge
outcome. This does not certify every input, an exact public binary, real devices/virtual
keyboards, human screen readers/learners, broad performance or final release/rollback.
Broader source/dependency, D6/D7 and project acceptance requirements remain open.
