# Root-cause ledger

This file records defects that could recur across tracing, visualization, and local tooling.
It is an incident ledger, not a blame log. Before changing those areas, search this file for
the symptom and preserve the listed regression guard.

For a new incident, add: date discovered, status, symptom/impact, root cause, resolution,
and the test or operational check that prevents recurrence. Record the introducing commit
only when Git history proves it. Use **Open** when the safe fix belongs to a later scoped
phase; do not describe unfinished work as resolved.

## RCA-001 — Unknown work silently displayed another visualization

- **Discovered:** historical audit; guard completed 2026-08-29
- **Status:** Resolved
- **Symptom and impact:** hundreds of catalogue ids could return or render a different
  algorithm's trace. An unknown `dsType` also fell through to `ArrayCanvas`.
- **Root cause:** step-returning service `default:` branches, delegate generators, and a
  frontend default canvas optimized for non-empty output instead of truthful output.
- **Resolution:** unknown problem ids now return 404/501, `DsType` is a closed backend enum,
  startup validates tracer ids/types, and `CANVAS_BY_DSTYPE` renders an explicit unsupported
  state for an unknown type.
- **Regression guard:** `ApiContractTest`, `TracerContractTest`, `TracerRegistryTest`, and
  the cross-tier `frontend/src/canvas/registry.test.js` fixture. The registry test was proved RED
  with a temporary enum-only value before the value was removed.

## RCA-002 — LIS table was wrapped in duplicate canvas chrome

- **Discovered:** 2026-08-30, after `c15e142` (PR #27)
- **Status:** Resolved
- **Symptom and impact:** the DP table rendered a second header/legend inside the application
  shell, reducing the table's usable area. The execution capture also dominated the LIS view.
- **Root cause:** `DpTableCanvas` owned a `CanvasShell` even though `App` already supplied it;
  the capture strip was shown without considering the DP-table teaching goal.
- **Resolution:** the DP component renders only its stage, with one shell owned by `App`;
  `DpTable` traces omit the capture strip.
- **Regression guard:** `App.integration.test.jsx` asserts one shell header and one current-
  action region for LIS.

## RCA-003 — Malformed DP payloads were presented as real tables

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** labels-only, ragged, or non-cell-object payloads could fabricate a
  plausible-looking DP grid.
- **Root cause:** rendering validation checked presence rather than the complete rectangular
  cell contract.
- **Resolution:** `DpTableCanvas` accepts only a non-empty rectangular matrix of cell objects;
  invalid payloads render an explicit empty state.
- **Regression guard:** malformed-payload cases in `DpTableCanvas.test.jsx`.

## RCA-004 — Tracer and catalogue metadata disagreed

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** seven traced catalogue entries advertised a canvas type different
  from the tracer, and all three LIS entries advertised `Array` plus inaccurate complexity.
- **Root cause:** the catalogue and tracer registries evolved independently without a join
  assertion.
- **Resolution:** align the seven entries, mark the three LIS problems `DpTable`, and publish
  each LIS implementation's actual time/space complexity.
- **Regression guard:** `CatalogTracerMetadataTest` joins every live tracer to its winning
  catalogue entry and pins the three LIS complexity records.

## RCA-005 — Shell launcher failed on Linux/WSL

- **Discovered:** 2026-08-31, after `201f35b` (PR #28)
- **Status:** Resolved
- **Symptom and impact:** `bash start.sh` stopped at the function declaration with a syntax
  error.
- **Root cause:** the checked-in shell script used CRLF line endings.
- **Resolution:** normalize shell scripts to LF and enforce `*.sh text eol=lf`.
- **Regression guard:** `.gitattributes`, `bash -n`, and the CI startup smoke test.

## RCA-006 — Shell launcher left backend/frontend descendants running

- **Discovered:** 2026-08-31, after `201f35b` (PR #28)
- **Status:** Resolved
- **Symptom and impact:** stopping the launcher could terminate Maven/npm while leaving the
  Java or Vite child alive, causing occupied ports and confusing later starts.
- **Root cause:** cleanup targeted only the two immediate parent PIDs.
- **Resolution:** run each service in its own process group; terminate the groups, wait with a
  bounded grace period, then force only surviving groups.
- **Regression guard:** `start-smoke-test.sh` creates child process trees and asserts that
  both groups and the launcher exit after SIGTERM; CI runs it.

## RCA-007 — Duplicate catalogue ids reached React

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** the sidebar counted and rendered duplicate problem ids, producing a
  React duplicate-key warning and ambiguous selection.
- **Root cause:** a test named as a de-duplication check actually asserted the duplicated
  count, while `App` accepted the backend list verbatim.
- **Resolution:** keep the first valid catalogue entry per id and discard empty/duplicate ids
  at the UI boundary.
- **Regression guard:** the catalogue integration test expects 18 unique rows from a
  19-entry duplicate fixture and fails on the old React warning/count.

## RCA-008 — Recursive frames and algorithm queues shared one wire field

- **Discovered:** specified in `PROMPT-E-canvases.md`; completed 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** recursive frames appeared as queue/stack contents, and a trace could
  not represent a call stack alongside the algorithm's own queue, stack, or heap.
- **Root cause:** both meanings were stored in `ExecutionStep.queueOrStackState`; the legacy
  `TraceEvent` contract carried the same ambiguity.
- **Resolution:** add independent `callStack` transport, named queue/stack emitter helpers,
  and a named legacy factory for data-structure state.
- **Regression guard:** `StructurePayloadWireTest`, `TraceEncoderTest`, decoder tests, and
  `ListTraceRecorderStateSeparationTest` cover recursion, BFS/rotting queues, and a heap.

## RCA-009 — Mutable structured input changed earlier snapshots

- **Discovered:** 2026-08-31 during Phase 2 review
- **Status:** Resolved
- **Symptom and impact:** mutating a trie or graph object after one step rewrote that earlier
  step. Conversely, rebuilding equal graph/trie content as new objects forced redundant
  deltas because model equality was identity-based.
- **Root cause:** emitter helpers copied only outer lists, retained mutable nodes/maps, and
  graph models had no content equality.
- **Resolution:** snapshot every trie/graph node and edge at emission time, freeze child maps,
  and give graph models content equality.
- **Regression guard:** `StepEmitterStructurePayloadTest` mutates source objects after emission
  and rebuilds equal graph content; `StructurePayloadWireTest` does the same equality check for
  trie content.

## RCA-010 — Fetch failures invented a successful trace

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** rejected, non-OK, empty, or malformed execution responses could be
  replaced with a one-step Array animation; controls then reported `1 of 1`, and unrelated
  sample narration, complexity, and LeetCode-3 Java code looked authoritative.
- **Root cause:** `useTrace` treated failed `Promise.allSettled` results as null and then
  constructed a generic step; dependent components also defaulted missing facts.
- **Resolution:** only checked-in offline problem steps may act as an offline trace. Network,
  empty, and malformed results stay explicit errors with zero steps; controls disable,
  narration stays neutral, unknown complexity is shown as unavailable, and missing code gets
  a code-unavailable state with no active-line badge.
- **Regression guard:** RED-first cases in `useTrace.test.js`, `App.test.jsx`,
  `App.integration.test.jsx`, `MemoryComplexityCard.test.jsx`, and `CodeViewer.test.jsx`.

## RCA-011 — Weighted-graph input allowed an invalid Dijkstra domain

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** Dijkstra accepted negative edge weights; in the undirected graph
  representation, a negative edge permits repeated lowering and can exhaust the trace budget
  or overflow. Separately, weight `0` was not drawn because the UI used a truthiness check.
- **Root cause:** graph-field validation had no weight bounds; it also narrowed arbitrary
  JSON numbers with `intValue()`, allowing fractional/out-of-range values to wrap or truncate.
  Rendering separately conflated zero with absence.
- **Resolution:** graph input fields can declare weight bounds, Dijkstra declares a
  non-negative range, validation parses integers exactly and reports out-of-range edges, and
  the canvas renders any non-null weight including zero.
- **Regression guard:** graph input-validator/Dijkstra rejection tests and the zero-weight
  `GraphCanvas` rendering test.

## RCA-012 — Trie canvas and backend node shapes do not yet agree

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** activating a real trie trace would not connect/render nodes
  correctly: the canvas expects `char`, `isEnd`, and child-id arrays, while the backend emits
  `character`, `endOfWord`, and character-to-id child maps.
- **Root cause:** the canvas was created before live trie transport was wired and has never
  been exercised by a tracer.
- **Resolution:** the backend's real `TrieNodeModel` serialization is now the one canonical
  shape at the decoder/canvas boundary: `{ id, character, endOfWord, x, y, children: {char:
  childId}, state }`. `TrieCanvas` derives its edge list from each node's `children` map
  (rather than an id array) and renders the backend-supplied `x`/`y` directly — the same
  convention `TreeCanvas` already uses for `treeNodes` — instead of computing its own
  recursive layout from a shape the backend never sent. The speculative `treeNodes`
  fallback path is removed; `trieState` is the only accepted input.
- **Regression guard:** `TrieCanvas.test.jsx` renders a fixture shaped exactly like the
  backend serializer (character/endOfWord/children-map), proves it round-trips through
  `decodeTrace`'s delta carry-forward, and covers the empty and absent-`trieState` cases.

## RCA-013 — New wire helpers still need activation conventions

- **Discovered:** 2026-08-31 Phase 2 audit
- **Status:** Open — resolve before the corresponding Phase 3/4 activation
- **Symptom and impact:** `chars` indexes Unicode code points while Java algorithms often hold
  UTF-16 offsets; `stack(Iterable)` accepts whatever iteration order a collection exposes
  while the UI labels the last item “Top.” Some direct legacy `ExecutionStep` producers also
  still place recursive frames in the historical queue field.
- **Root cause:** transport helpers were added before a live string/stack tracer fixed their
  caller conventions; compatibility services predate the separated `callStack` field.
- **Resolution required:** document/test code-point index conversion for real string tracers,
  define one bottom-to-top stack order, and migrate remaining direct legacy recursion producers
  before their responses are presented as separated memory state.
- **Regression guard required:** emoji-index and deque-order fixtures plus a scan/test covering
  direct `ExecutionStep` recursion producers.
- **Partial progress (2026-09-05):** `kmp-lps-algo` and `z-function-algo` are the first
  tracers to call `chars()`, confirming the helper's `arrayState` shape renders correctly
  through the existing `ArrayCanvas` with no frontend change needed. The codepoint/UTF-16
  divergence itself is still open — both tracers sidestep it rather than resolve it, by
  constraining their `STRING` `InputField`s to lowercase ASCII (`[a-z]+`), where every
  character is one code point and one UTF-16 unit by construction. The general case
  (astral characters / surrogate pairs) is untouched; do not read this as RCA-013 closed.

## RCA-014 — New compact tabs failed contrast in the dark theme

- **Discovered:** 2026-08-31
- **Status:** Resolved
- **Symptom and impact:** the small active Memory/Complexity tab label measured 3.77:1 against
  its violet background, below WCAG AA's 4.5:1 requirement for normal-sized text.
- **Root cause:** `--text-primary` was reused as an on-accent color without measuring that
  foreground/background pair.
- **Resolution:** introduce `--text-on-accent` and use the measured 4.62:1 pair.
- **Regression guard:** `designTokens.test.js` calculates the contrast in both theme token
  resolutions and fails below 4.5:1.

## RCA-015 — New payload byte costs undercounted escaped Unicode

- **Discovered:** 2026-08-31 Phase 2 audit
- **Status:** Resolved
- **Symptom and impact:** a synthetic label/trie/queue/call-stack step estimated 14,221 bytes
  for 23,812 serialized bytes, so the 2 MB budget could be exceeded before truncation.
- **Root cause:** string costs used UTF-16 length and did not conservatively charge JSON escaping
  and UTF-8 expansion; no registered tracer exercised the new helper mix yet.
- **Resolution:** charge the worst relevant JSON/UTF-8 representation for user-visible strings.
- **Regression guard:** `StepEmitterStructurePayloadTest` calibrates the estimate against a
  serialized payload containing emoji, control characters, labels, trie state, queue state,
  and call frames.

## RCA-016 — Narrated queue/heap had nowhere to render

- **Discovered:** 2026-09-02, PROMPT-F-visual-fidelity.md review against a running backend
- **Status:** Resolved (bfs-traversal, dijkstra-min-heap only — see below)
- **Symptom and impact:** bfs-traversal's steps said "Seed the queue", "Dequeue 0", "enqueue
  it behind nothing"; dijkstra-min-heap's said "Pop the smallest entry in the queue" — but
  neither step carried a queue payload, and both routed to `GraphCanvas`, which has no
  queue to draw. The min-heap in Dijkstra's own name was invisible; its animation was
  pixel-identical to plain BFS.
- **Root cause:** `AlgorithmTracer.dsType()` picks exactly one hero canvas per problem, but
  `ExecutionStep` can carry several populated structure fields on the same step (a graph
  AND a queue, here). The one-canvas-per-dsType frontend model had no way to render the
  second structure even once a tracer emitted it — and neither tracer was emitting it.
- **Resolution:** a companion-pane layer (`frontend/src/canvas/companions.js`,
  `.stage-with-companions`/`.canvas-hero`/`.companion-pane` in index.css) renders any OTHER
  populated structure beside the hero, derived from the payload alone — never from problem
  id or title. `BfsTraversalTracer` and `DijkstraTracer` now call `.queue(...)` every step;
  `bfs-traversal`'s dsType moved `Queue` → `Graph` since the graph topology is the point and
  the queue is auxiliary (catalogue metadata updated to match, see `CatalogTracerMetadataTest`).
  Companion **presence** is decided from the whole run (`allSteps.some(...)`), not the
  current step alone — bfs-traversal's queue is empty on its init and done steps and
  non-empty on nearly everything between, so a per-step presence check made the pane pop in
  and out on almost every click.
- **Regression guard:** `QueueCompanionTraceTest` (backend, proved RED against the tracers
  with `.queue(...)` reverted before the fix landed), `companions.test.js` and
  `QueueCanvas.test.jsx` (frontend). Golden files for both tracers regenerated and diffed —
  only `dsType` and `queueOrStackState` changed, nothing else.
- **Not yet resolved:** no other tracer emits `.stack()`, `.bits()`, `.chars()` or `.trie()`
  — those wire methods still sit unused, same as before this fix, just narrower now. See
  `PROMPT-F-visual-fidelity.md` slices F4–F7.

## RCA-017 — A child's layout effect ran before its parent's ref attached

- **Discovered:** 2026-09-03, building DP provenance arrows (PROMPT-F-visual-fidelity.md,
  design D4)
- **Status:** Resolved
- **Symptom and impact:** `DpTableCanvas`'s new provenance-arrow overlay never rendered.
  Debug logging showed its `useLayoutEffect` DID run on mount, but `wrapRef.current` — a
  ref owned by the parent, pointing at the parent's own `.dp-table-wrap` div — was `null`
  inside it, so the effect bailed out before ever attaching its `resize` listener. Every
  later recompute attempt was silently a no-op for the rest of the component's life.
- **Root cause:** React commits refs and layout effects bottom-up (children before
  parents). A component can read `ref.current` on its OWN DOM node reliably inside its own
  `useLayoutEffect`, but not on an ANCESTOR's ref passed down as a prop — the child's
  layout effect fires before the parent's own commit step, which is where the parent's ref
  actually gets attached. `ProvenanceArrows` held the `useLayoutEffect` while `DpTableCanvas`
  held the ref, so the guarantee didn't hold. No compiler or lint rule catches this; it only
  showed up as "the feature silently does nothing."
- **Resolution:** the ref, the `arrows`/`size` state, and the `useLayoutEffect` all moved
  into `DpTableCanvas`, the component that owns the DOM node. `ProvenanceArrows` became a
  pure presentational component taking `{ arrows, size }` as props — no ref, no effect.
  General rule for this codebase: a ref and the layout effect that reads it belong in the
  same component, never split across a parent/child boundary.
- **Regression guard:** `DpTableCanvas.test.jsx`'s `provenance arrows` block mocks
  `getBoundingClientRect` per cell (jsdom has no real layout engine) and asserts exact
  arrow endpoint coordinates — proved RED against the broken parent/child split before the
  fix landed, green after. A weaker test (just "an `.dp-arrow` element exists") would not
  have caught this, since the broken version rendered zero arrows outright rather than
  wrong ones — existence alone was already a meaningful assertion here, but the exact-
  coordinate version is what would catch a *regression* to the same bug later.

## RCA-018 — Guarding a null-safe byte estimator against null undercounted it

- **Discovered:** 2026-09-03, adding `DpTable.formula`/`substitution` (design D3) — caught
  by `TracerContractTest.byteEstimateTracksActualPayload` before it ever reached a commit.
- **Status:** Resolved
- **Symptom and impact:** `climbing-stairs` estimated 4759 bytes for a payload that
  actually serialised to 5307 (ratio 0.90, below the test's floor). `frog-jump` failed the
  same way. Both were **regressions on tracers the new fields didn't even touch yet** —
  the two new `DpTable` fields are null on every tracer except the six that later adopted
  D3, so this would have undercounted the byte budget on every `DP_TABLE` trace in the
  catalogue, not just the ones being changed.
- **Root cause:** `StepEmitter.estimateBytes` wrote
  `if (table.formula() != null) { bytes += jsonStringBytes(table.formula()) + 4L; }` — but
  `jsonStringBytes` already returns `4` (the length of the JSON `null` token) when passed
  `null`; it exists specifically to be called unconditionally. The `if` guard *skipped the
  call entirely* on the common (null) case, so the estimate charged nothing for a field
  Jackson still serialises as `"formula":null` on every step. Every other optional-field
  estimate in this method already calls `jsonStringBytes` unconditionally (see
  `getDescription()`); this one broke the pattern by re-deriving a null check the helper
  had already solved.
- **Resolution:** removed the guard; both lines now call `jsonStringBytes(...)` directly,
  matching the rest of the method. General rule: when adding an estimate for a new
  optional field, check whether `jsonStringBytes` (or an equivalent null-aware helper)
  already exists before writing a new null check around it — a second null check on top of
  one that already returns the right answer is the bug, not a safety margin.
- **Regression guard:** `TracerContractTest.byteEstimateTracksActualPayload`, which already
  existed for this exact purpose (see `RCA-015`) — it caught this on the very first test
  run after adding the fields, before any golden file was touched or any tracer adopted
  D3. No new test was needed; this entry exists so the next optional-field addition does
  not repeat the mistake the existing guard already knows how to catch.

## RCA-019 — Partition-search tracers can fail stepCountGrowsWithInput on a lucky default

- **Discovered:** 2026-09-05, tracing `median-2-sorted-arrays` and
  `kth-element-2-sorted-arrays` (Binary Search batch 5) — caught by
  `TracerContractTest.stepCountGrowsWithInput` before either tracer was committed.
- **Status:** Resolved (per-tracer default choice), pattern documented for future
  partition-search tracers.
- **Symptom and impact:** Both tracers' first-draft defaults (their own LeetCode examples)
  emitted *fewer* steps on `stepCountGrowsWithInput`'s auto-scaled "larger" input than on
  the plain default — the opposite of what the test requires. This is not the canned-
  narration bug the test exists to catch; both tracers already passed
  `traceRespondsToItsInput` and `noTwoTracersProduceIdenticalTraces` at the time.
- **Root cause:** every other `INT_ARRAY`-driven tracer that passes this test does real
  *per-element* work inside its search loop (`aggressive-cows`' `canPlace` scans every
  stall, `koko-eating-bananas`' feasibility check scans every pile), so a longer array
  directly means more steps per binary-search round. Partition-based binary search across
  two arrays has no such inner scan — each round does exactly four boundary lookups
  regardless of array length, so total steps are `O(log(min(n1,n2)))` rounds, not
  `O(n)`. `stepCountGrowsWithInput`'s auto-grower (`TracerContractTest.growList`) always
  prepends smaller values below the existing first element for a `.sorted()` field, and
  for a partition search that specific reshaping can converge in *fewer* rounds than the
  original values did — round count here depends on where the correct cut falls, not
  simply on array length, so growing the array is not guaranteed to add rounds the way it
  would for a per-element scan.
- **Resolution:** chose each tracer's default input by hand-simulating `growList`'s exact
  transformation in Python first and picking a default whose auto-grown counterpart
  provably takes more rounds (not just a larger array) — see
  `MedianTwoSortedArraysTracer`/`KthElementTwoSortedArraysTracer`'s defaults, verified
  against a Python port of `growList` before writing any Java. The chosen defaults no
  longer double as the cleanest LeetCode examples; a code comment was not enough context,
  so this entry carries the reasoning instead.
- **Regression guard:** `TracerContractTest.stepCountGrowsWithInput` already existed and
  caught this before either tracer was committed — no new test was needed. The guidance
  for the next partition-based tracer (e.g. `matrix-median`, still untraced): hand-simulate
  `growList`'s transformation against candidate defaults *before* committing to one, the
  same way anchor coverage is hand-verified — round count for this algorithm shape is a
  property of the specific values, not the array length alone.

### Recurrence, 2026-09-13 — `next-permutation`, and a case where the two goals are mutually exclusive

The Arrays audit found `next-permutation`'s default `[3,2,1]` was the *last* permutation: no
pivot exists, so the algorithm skipped its entire body — 4 steps and 4 of its 7 anchors dead.
Replacing it with `[1,3,5,4,2]` (7 steps, 0 dead anchors) failed `stepCountGrowsWithInput`
immediately: 7 steps grown, 7 steps at defaults.

Hand-simulating `growList` the way this entry prescribes explains why, and the answer is
stronger than "pick a better default":

| candidate | pivot? | scan steps, default → grown |
| --- | --- | --- |
| `[1,3,5,4,2]` | yes | 2 → 2 |
| `[1,5,4,3,2]` | yes | 3 → 3 |
| `[5,4,3,2,1]` | no | 4 → 9 |

The scan length is the length of the **trailing descending run**, and `growList`'s general
branch *prepends* filler at or above `maxValue`. Prepending above every existing value cannot
lengthen a trailing run that already terminates at a pivot, so for this algorithm shape
*every* default containing a pivot is flat under growth, and only a pivot-less one grows. The
two goals — exercise the whole algorithm, and grow with input — are not both reachable here.

- **Resolution:** kept a growable default but made it `[5,4,3,2,1]` rather than `[3,2,1]`, so
  the wrap-around case at least shows the scan running its full length (4 narrated steps
  instead of 2). `alternateInput()` carries `[2,3,1]`, which exercises the pivot, the swap
  and the suffix reverse; between the two, all 7 anchors are reached, which is what
  `anchorsAreAllReachable` checks. The reasoning lives in a comment at the `defaultValue`
  call, because the next person to read `[5,4,3,2,1]` will otherwise "fix" it.
- **Widened guidance:** hand-simulate before committing, as above — but also ask whether the
  step count is a function of input *length* at all. When it is a function of input *shape*
  (where a pivot, cut or breakpoint falls), no default satisfies both goals, and the honest
  move is a growable default plus an alternate that covers the rest, not a contorted default
  that games the ratio.

## RCA-020 — Adding nullable ListNode fields undercounted every LINKED_LIST tracer's byte estimate

- **Discovered:** 2026-09-05, adding `childId`/`randomId` to `ListNode` for `flattening-ll`
  and `clone-ll-random-pointer` — caught before commit by re-running
  `TracerContractTest.byteEstimateTracksActualPayload` across all `LINKED_LIST` tracers.
- **Status:** Resolved
- **Symptom and impact:** `StepEmitter.estimateBytes` charged a flat `88` bytes per
  `ListNode`, calibrated against the original five-field shape. Adding two more nullable
  `Integer` fields means Jackson now serialises `"childId":null,"randomId":null` on every
  step of every pre-existing `LINKED_LIST` tracer too, not just the two new ones — the same
  shape of bug as RCA-018 (a fixed per-element constant silently drifting low the moment a
  model field is added), just on the linked-list byte estimator instead of the DP one.
- **Root cause:** the estimator's per-node constant was never revisited when the model
  gained fields; nothing forces the two to change together.
- **Resolution:** bumped the per-node constant from 88 to 130, covering the worst case
  (both new fields absent, `,"childId":null,"randomId":null` ≈ 33 bytes) with margin.
- **Regression guard:** `TracerContractTest.byteEstimateTracksActualPayload`, parameterized
  over every tracer including `reverse-linked-list`, `find-starting-point-loop`, and
  `reverse-ll-group-k` — none of which populate the new fields, which is exactly what makes
  them the tracers that would have caught a re-introduction of this bug first.

## RCA-021 — `TracerContractTest`'s BINARY_TREE auto-grower never produces a valid BST

- **Discovered:** 2026-09-06, tracing `bst-validate`, `bst-lca`, `bst-kth-smallest`
- **Status:** Resolved 2026-09-07 by path (a); the three held-back tracers now ship
- **Symptom and impact:** `stepCountGrowsWithInput`'s `growTree` helper builds its "larger"
  input as a level-order array `[1, 2, ..., target]` — a complete binary tree whose value at
  index `i` is always `i + 1`. This is provably **never a valid BST** for any `target >= 3`:
  the deepest-left leaf always holds a *larger* value than its ancestors (level-order fills
  breadth-first, so depth and value both increase together), which is the opposite of what
  an inorder walk requires. Feeding this to a tracer whose algorithm exploits the BST
  ordering property to skip work — `bst-validate`'s inorder-strictly-increasing check,
  `bst-lca`'s left/right descent, `bst-kth-smallest`'s early stop at the kth visit — makes
  it terminate *early* on the "larger" input, the same class of tension `RCA-019` documents
  for partition-search binary search, just triggered by tree shape instead of array values.
  Hand-simulation confirmed this is not a matter of picking better defaults: the violation
  `bst-validate` needs to detect appears at the second inorder-visited node for *any*
  `target >= 3`, so no choice of default tree size changes the outcome.
- **Root cause:** `growTree` optimizes for "produces a structurally valid level-order array
  of the right size" and has no concept of BST-ordering, because every other `BINARY_TREE`
  tracer traced so far (`tree-lca`, `correct-bst-swap`, `morris-inorder`, ...) treats the
  tree as a plain binary tree, where level-order shape is all that matters and ordering is
  irrelevant.
- **A real bug found and fixed while investigating this:** `BstDeleteTracer.delete()` had no
  `node == null` base case before this — deleting a key genuinely absent from the tree (not
  just via `growTree`'s malformed input) threw a `NullPointerException` in real use.
  `bst-delete` itself passes `stepCountGrowsWithInput` cleanly once fixed, since a longer
  search path before hitting the (now-handled) "not found" case is itself more real work.
- **Resolution:** path (a). `InputField.Builder.bstOrdered()` sets a `bstOrdered` constraint
  and `TracerContractTest.growBst` reads it: same complete shape as before, but the values
  are handed out in INORDER position order, which is precisely the definition of a BST. No
  BST-insert sequence was needed — a binary tree is a BST exactly when its values increase
  in inorder, so one in-order walk over the complete shape assigning consecutive integers
  produces a valid BST of any size. Plain-binary-tree tracers do not opt in and keep today's
  shape-only growth unchanged.
  Path (b) was rejected on two grounds. First, count: the ordering-sensitive BST ids are a
  group, not a special case, so it would have meant a growing list of named exemptions where
  one growth mode does. Second, there was no exemption mechanism in the test to extend — its
  only skip path is the `assumeTrue` for "declares no growable field" — so (b) meant building
  a new opt-out as well, and an opt-out reads as "this tracer is excused from proving it
  reads its input", which is exactly the shape of hole this suite exists to close.
  `bstOrdered()` is deliberately a GROWTH HINT rather than a validation rule: `InputValidator`
  does not read it and a caller may still POST any tree. `bst-validate` declares it *because*
  its job is to detect a non-BST — the flag says "the meaningful large input for this
  algorithm is a real BST", not "reject anything else".
- **Not every BST id was affected, and they were checked individually rather than as a
  class:** `bst-min-max` walks one side following child pointers, so a deeper tree of ANY
  shape already meant a longer walk — verified it passes both with and without the flag.
  `construct-bst-preorder` takes a single preorder `INT_ARRAY`, so `growTree` never applies
  to it. `merge-two-bsts` and `largest-bst-in-bt` traverse every node unconditionally.
  `largest-bst-in-bt` in particular must NOT declare the flag: it searches for an embedded
  valid BST inside a possibly-invalid general tree, so a tree that is not a BST is exactly
  the input worth growing it with.
- **Proved RED before the fix was accepted:** with `growBst` disabled and every other line of
  the batch in place, `stepCountGrowsWithInput` fails on exactly three ids and passes on the
  rest — `bst-validate` (8 steps on its defaults, 3 on the "larger" input), `bst-lca` (3 vs
  2) and `bst-floor` (4 vs 4). Re-enabling it turns all three green. Three of the ids that
  declare the flag do NOT need it — `bst-intro` never exits early, `bst-search`'s default
  target is deliberately absent so the walk runs the full depth either way, and
  `bst-min-max` only follows child pointers — they declare it because the flag states an
  input contract, not because the test forced it.
- **Regression guard:** `TracerContractTest.stepCountGrowsWithInput`, unchanged in intent and
  now actually exercised by the ordering-sensitive tracers. `bst-validate` is the clearest
  case: its default is deliberately LeetCode 98's invalid `[5,1,4,null,null,3,6]`, so the
  early-exit path is still exactly what its golden file pins, while the grown input is a real
  BST that has to be walked in full.

## RCA-022 — The per-step envelope constant was 50 bytes light on every step ever emitted

- **Discovered:** 2026-09-06, tracing the Stack & Queue Learning cluster — `stack-queue-impl`
  failed `TracerContractTest.byteEstimateTracksActualPayload` at ratio 0.896 against a 0.9
  floor.
- **Status:** Resolved
- **Symptom and impact:** `StepEmitter.estimateBytes` opens with a flat constant for the step
  envelope — the field names, the numbers, the `dsType`, and the `"field":null` Jackson
  writes for every structure a step does NOT carry. It was `190`. Measured, an
  `ExecutionStep` with an empty description, no variables and no structure at all serialises
  to **239** bytes. Every step ever estimated, by every tracer, was therefore ~50 bytes
  light. The byte budget exists to stop a trace before it becomes a response the browser
  cannot use, and the estimator's own doc says it must lean HIGH because under-estimating
  lets a trace past the ceiling it exists to enforce — so this was the failure direction that
  matters, on every tracer, silently.
- **Root cause:** the constant was calibrated against real responses whose steps all carried
  an `arrayState` or a graph. Those per-element constants lean generously high (52 bytes per
  `ArrayElement`, 96 per `GraphNode`), and on a step with a dozen elements that surplus more
  than covered a 50-byte envelope shortfall. The shortfall only becomes visible on a step
  whose *only* payload is `queueOrStackState`, which no tracer emitted until the Stack &
  Queue "implement X using Y" problems — they have no array to show, only the structure being
  implemented. `task-scheduler`, already live, was sitting at 0.901: one existing tracer was
  already within 0.001 of the same failure and nobody had cause to look.
- **Resolution:** bumped the envelope constant from 190 to 240, one byte above the measured
  239. Ratios across the whole registry now sit between ~1.0 and ~1.31, against a permitted
  band of 0.9–2.5, so the estimate leans high everywhere with wide margin at both ends.
- **Regression guard:** `TracerContractTest.byteEstimateTracksActualPayload`, which is what
  caught this. It is parameterized over every registered tracer, and the tracers that will
  catch a re-introduction first are the structure-light ones — `stack-queue-impl`,
  `queue-stack-impl`, `stack-array-impl`, `task-scheduler` — because they have no array
  payload whose own constant can absorb the error. Note the guard is a *ratio* band, so it
  cannot be satisfied by inflating the constant without limit either.

## RCA-023 — Two tracers declared a dsType whose canvas reads a field they never emit

- **Discovered:** 2026-09-06, reviewing the completed Stack & Queue category against the
  live API — `celebrity-problem` and `number-greater-elements-right` both reported
  `dsType: Stack` while their traces carried no `queueOrStackState` at all.
- **Status:** Resolved
- **Symptom and impact:** `dsType` decides which canvas renders a trace
  (`frontend/src/canvas/registry.js`), and each canvas reads one particular field off the
  step. Both tracers declared `STACK`, so the UI routed them to `StackCanvas` — which reads
  `queueOrStackState` and renders its explicit "empty" state when that field is absent.
  Neither tracer ever called `emit.stack(...)`: `celebrity-problem` emits only `gridState`
  (the knows-matrix) and `number-greater-elements-right` only `arrayState`. So both problems
  animated as a permanently empty stack panel beside narration describing an elimination or
  a sweep the viewer could not see, while the structure each one *did* compute and put on
  the wire was never drawn by anything. This is the failure `StackCanvas` was itself created
  to fix ("the actual stack was computed but never drawn"), inverted: here the canvas is
  right and the payload is missing.
- **Root cause:** `CatalogTracerMetadataTest` checks that the CATALOGUE entry and the TRACER
  agree on a dsType. That is one half of the contract, and on its own it is satisfied by two
  files agreeing with each other while both are wrong about the trace — `bulkDsType()`
  defaults every Stack & Queue id to `STACK`, and both tracers returned `STACK`, so the two
  halves matched and every test passed. Nothing compared the declared type against the
  payload the run actually produced. CLAUDE.md's rule ("emit the structure that `dsType()`
  promises") was written down but not enforced.
- **Resolution:** declared the dsType of the structure each one really emits rather than
  inventing payload — `celebrity-problem` to `MATRIX` (it reads an N x N matrix with two
  integer pointers; the classic stack elimination is a different algorithm from the
  two-pointer one implemented) and `number-greater-elements-right` to `ARRAY` (counting is a
  rank query, and the popping that makes a monotonic stack cheap discards exactly the
  information a count has to keep). `bulkDsType()` updated to match both. The regenerated
  golden files differ **only** in the `dsType` field — no description, variable or
  highlighted line moved — which is the evidence that this changed routing and not
  behaviour.
- **Regression guard:** `DsTypePayloadContractTest.declaredDsTypeIsBackedByEmittedPayload`,
  new, parameterized over every registered tracer. It maps each dsType to the field its
  canvas reads (mirroring `canvas/registry.js`) and fails if no step populates it. Proven
  RED first: against the unfixed code it failed on exactly these two ids and passed on the
  other 140 it checks. dsTypes whose canvas has no single required field are skipped rather
  than passed, so the gap is visible in the Surefire report instead of looking like coverage.

## RCA-024 — `CelebrityProblemTracer` startup crash: `ClassNotFoundException: Inputs`

- **Discovered:** 2026-09-07
- **Status:** Resolved
- **Symptom and impact:** the Spring Boot application failed to start with
  `BeanCreationException` for `celebrityProblemTracer`. The full chain was
  `NoClassDefFoundError: Inputs` → `ClassNotFoundException: Inputs` (note: unqualified, not
  `com.dsa.ui.tracer.Inputs`). Every backend endpoint was down.
- **Root cause:** stale incremental compilation output. Maven's incremental compiler
  (`maven-compiler-plugin` default) can leave a `.class` file from a previous compilation
  round intact when its source hasn't changed but a dependency class *has*. The
  `CelebrityProblemTracer` source is correct — it uses `import com.dsa.ui.tracer.*` which
  covers `Inputs` — but its bytecode was compiled (or retained) from a build where
  `Inputs.class` was not yet in the output directory. The JVM resolves `Inputs` lazily when
  it first introspects `run(Inputs, StepEmitter)`, and at that point finds no class on the
  classpath matching the unresolved constant-pool entry. This exact failure mode is specific
  to incremental builds where the tracer package gained new classes (`Inputs.java` was added
  in PR #7) and the downstream file wasn't recompiled.
- **Resolution:** `mvn clean compile` — a full clean build recompiles all sources and
  resolves the constant pool correctly. No source code change was needed.
- **Regression guard:** this is a build-environment issue, not a code defect, so no new test
  is appropriate. The operational guard is: always run `mvn clean test` (not `mvn test`)
  after pulling a branch that added or renamed files in the `tracer` package. The CI workflow
  already runs `mvn -B test` on a fresh checkout (no stale `target/`), so this failure cannot
  reach `main`.

## RCA-025 — `resolvedInput` read off a step, which never carries it

- **Discovered:** 2026-09-12, during the canvas audit
- **Status:** Resolved
- **Symptom and impact:** five branches across two canvases had never executed, and the
  failure was not merely dead code — it drew the **wrong data**. `IntervalCanvas` resolves
  its intervals through a chain of fallbacks; with the `resolvedInput` rungs dead it fell
  through to the `inputSpec` **defaults**. For `n-meetings-in-one-room` that is 15 of 16
  steps, so running your own meetings drew `[1,3,0]/[2,4,6]` while the narration described
  yours. Measured before and after on a real custom run: 7 of 8 steps showed the defaults.
- **Root cause:** `resolvedInput` is a property of the **trace** — `ExecutionTrace` carries
  it once and `TraceResponse` serialises it at the top level — but four call sites read
  `step.resolvedInput`, and nothing has ever placed it on a step. The mistake survived
  because it is invisible at the point of use: `activeStep?.resolvedInput` is valid
  JavaScript that silently yields `undefined`.
- **Resolution:** `useTrace` captures `resolvedInput` from the execute response and clears it
  at request start so a stale echo cannot outlive its trace; `App` passes it to the canvases;
  `IntervalCanvas` and `CaptureStrip` take it as a prop. `CaptureStrip`'s `useMemo`
  dependencies gained it too — without that it would have kept a previous run's intervals
  after a re-run.
- **Regression guard:** `IntervalCanvas.test.jsx` asserts a run's own intervals appear **and**
  that the spec defaults do not; written RED first, where the failure rendered
  `#1[1, 2]#2[3, 4]#3[0, 6]` — the defaults, exactly as a user saw them.
- **The general lesson:** before adding a canvas, check where the field you are reading
  actually lives. Trace-level data (`resolvedInput`, `anchors`, `code`) is not on a step, and
  optional chaining will not tell you.

## RCA-026 — Tests asserted payload shapes the server has never sent

- **Discovered:** 2026-09-12
- **Status:** Resolved
- **Symptom and impact:** dead code reported itself as covered. Three separate cases:
  `IntervalCanvas.test.jsx` and `CaptureStrip.test.jsx` hung `resolvedInput` on a step, so
  they exercised the branches of RCA-025 that cannot run in production; and a test for the
  new `constraints` field asserted against the **in-memory catalogue** while
  `/api/problems/{id}` silently dropped the field, so the feature shipped populated
  correctly and serving nothing, green throughout.
- **Root cause:** a hand-written fixture is only as true as its author's model of the wire.
  Nothing compared the fixture to a real response, and `/api/problems/{id}` builds its map
  field by field, so a model field is not served until someone names it there.
- **Resolution:** the fixtures now carry what the running backend actually returns, verified
  against it rather than assumed. `DetailResponseContractTest` walks `ProblemDetail` by
  reflection and fails on any field the wire does not carry, with an `INTENTIONALLY_ABSENT`
  set so an omission stays a decision.
- **Regression guard:** `DetailResponseContractTest`, proven RED by deleting the
  `constraints` line again — the failure names the field.
- **The general lesson:** assert over the wire, not over the object. A fixture invented at
  the keyboard can validate code that can never execute.

### RCA-026 follow-up — 2026-10-10 retired UI tests were not production coverage

The legacy shell's leaf components survived P4b with unit tests but no production
import path. A Vite/Rollup production-loader audit at `9de01cd` found19 unreachable
JS/JSX/CSS files; removing them leaves the same115 production-loaded modules. The
audit explicitly does not certify individual exports or CSS selectors.

The local P9 slice retires64 tests of that unused tree, preserves live input-editor
assertions, and adds49 checks across the actual library/workspace and build graph.
Shared category filtering, curriculum order, copying the committed address, statement
fallback/disclosure, Analysis structure presence/queue markers and slash ownership
are now checked at their live seams. Deliberately breaking these behaviors and adding
an orphan source file produced27 failures across seven suites; the mutations were
restored before the clean run. Tests of the old panel toggles, sidebar section headings,
drawer preferences and neighbour watched badge are retired mechanics, not claimed
as new workspace features. Legacy persisted keys are left untouched.

An initial Node test needed a DOM-setup guard; initial sharing probes also used a
Playground-only button in Analysis and counted unrelated timers. Those failures are
test-harness corrections, not evidence of production defects. Valid RED evidence is
recorded separately. The lesson remains: test imports do not establish production
reachability, and deleting old tests is safe only after accounting for their assertions.

## RCA-027 — Retagging a `dsType` misses the entries registered outside the bulk helper

- **Discovered:** 2026-09-12 and 2026-09-13, three times in a row
- **Status:** Resolved (recurring; the guard is what catches it)
- **Symptom and impact:** every batch retag left catalogue entries behind, because the same
  topic registers problems in two ways — a bulk table driven by a `bulkDsType`-style helper,
  and individual `problems.put(...)` calls with their own literal. Sliding Window left one
  (`longest-substring-without-repeating`), Binary Search left fourteen, Recursion &
  Backtracking left two. Untouched, those render through the wrong canvas.
- **Root cause:** there is no single place a topic's `dsType` is decided, so "change the
  topic's type" has no single edit.
- **Resolution:** none needed beyond finishing each retag — but the workflow now assumes a
  second pass. Run `CatalogTracerMetadataTest` after changing any tracer's `dsType`; it names
  the stragglers by id.
- **Regression guard:** `CatalogTracerMetadataTest.catalogueDsTypesMatchEveryRegisteredTracer`,
  which caught all three batches and reported the ids verbatim.
- **The general lesson:** a retag is not done when the tracers compile. Grep the service for
  the literal as well as the helper, and let the cross-tier test decide.

## RCA-028 — A payload contract written narrower than the canvas it describes

- **Discovered:** 2026-09-13
- **Status:** Resolved
- **Symptom and impact:** `DsTypePayloadContractTest` failed on correct tracers. Its
  `RECURSION_TREE` rule required `treeNodes`, and its `HEAP` rule required `arrayState`, but
  both canvases read **either** source: `RecursionTreeCanvas` rebuilds the tree from
  `callStack` when a tracer emits no `treeNodes`, and `HeapCanvas` derives whichever of the
  tree or the array was not emitted, since the mapping is arithmetic. The failures named
  `generate-binary-strings`, `heaps-theory` and `implement-min-heap` as broken when they
  were not.
- **Root cause:** the requirement was written from one tracer's habit rather than from what
  the canvas reads, and the two drifted the moment a canvas learned a second source.
- **Resolution:** both rules accept either field, with the reason recorded beside them.
  Neither present is still a failure — that renders an empty canvas, which is the thing the
  test exists to prevent.
- **Regression guard:** the test itself; it is doing its job correctly in both directions.
  What changed is the rule, not the enforcement.
- **The general lesson:** this contract describes the **canvas**, not the tracer. When a
  canvas gains a fallback source, the rule has to gain it in the same commit, or the test
  starts reporting healthy tracers as broken.

## RCA-029 — Truncating a label from the front removed the only part that varied

- **Discovered:** 2026-09-13, reported against the permutations visualizer
- **Status:** Resolved
- **Symptom and impact:** every node in a derived recursion tree read `backtrack(` and the
  tree was unreadable — 16 identical boxes where the whole point is that they differ.
- **Root cause:** the node label was truncated to its first 11 characters. In a recursion
  tree every node calls the *same* function, so the name is the one part carrying no
  information, repeated once per node, while the arguments are the only thing distinguishing
  siblings. Truncating from the front kept exactly the wrong half.
- **Resolution:** nodes show what is inside the parentheses — `idx=0`, `open=1,close=0` —
  with the whole frame kept in a `<title>` for hover, and the node widened to suit.
- **Regression guard:** `RecursionTreeCanvas.derived.test.jsx` asserts two sibling frames
  render distinguishably and that the bare function name is not what appears.
- **The general lesson:** when truncating for display, keep the part that varies. A cap
  chosen for layout can silently destroy the information the element exists to convey, and
  no test catches it unless one asserts that two different inputs look different.

## RCA-030 — A retired topic left its `switch` `default:` returning steps

- **Discovered:** 2026-09-12, by the full-catalogue audit in `AUDIT.md` (F1)
- **Status:** Resolved, permanently — the layer that held it is deleted
- **Symptom and impact:** twelve of the eighteen legacy services still ended their
  `switch (problemId)` in a `default:` that **returned** steps. With every catalogued id
  traced on `/api/problems`, those branches had no legitimate consumer left and existed only
  to serve a wrong animation to whatever id nobody had explicitly retired. Seven id/route
  pairs were live: `/api/graphs/advanced/execute/dijkstra-min-heap` answered 200 with the
  graph-intro animation.
- **Root cause:** retiring a topic was done id by id, and `default:` was treated as the
  holding pen for "the ones not done yet". Nothing marked the moment the holding pen should
  have become a throw. Worse, the refusals were pinned by **hand-maintained lists** of
  retired ids — a 430-entry `RETIRED_IDS` in `ApiContractTest` and a per-topic `retired` set
  in eight service tests — and drift in those lists is what kept the stragglers invisible
  through four rounds of cleanup.
- **Resolution:** all eighteen services were made to throw, then the legacy layer was deleted
  outright: eighteen controllers, all eighty step generators, and twenty-six test classes.
  The services survive as `ProblemProvider`s owning catalogue metadata only.
- **Regression guard:** `ProblemsApiTest.legacyRoutesNoLongerExist` asserts the routes are
  gone, so reintroducing one fails a test. `ProblemProviderContractTest` is parameterized
  over the providers Spring actually registers rather than over a typed list.
- **The general lesson:** never write a per-id list in a test to express "which ids are in
  state X". Derive it from the registry or the catalogue. A list is a second source of truth
  that drifts silently and hides exactly the cases it was meant to pin.

## RCA-031 — A canvas invented a plausible structure when its state was missing

- **Discovered:** 2026-09-12 (`AUDIT.md` F7)
- **Status:** Resolved
- **Symptom and impact:** `DsuCanvas` read four magic string keys out of `step.variables` and
  defaulted each to a hardcoded literal, so a renamed key or a step without them drew a
  **fabricated seven-element DSU** that looked entirely plausible. Nothing failed; the user
  was shown a lie. This is RCA-001's defect moved into the render path.
- **Root cause:** the DSU has no structural payload field — its state is smuggled through
  `variables` as human-readable strings and re-parsed with a regex in the browser — so the
  canvas had no way to distinguish "absent" from "not yet set" and chose to look complete.
- **Resolution:** missing state renders an explicit "DSU state unavailable" panel.
  `DsTypePayloadContractTest` pins the `parent[]` key, making the variable names a wire
  contract rather than a convention.
- **Regression guard:** three `DsuCanvas.test.jsx` cases, proven RED against the old
  component with "Unable to find `[data-testid=dsu-state-unavailable]`".
- **Still open:** the transport itself. DSU state is still string round-tripping through
  `variables`, which is the most fragile payload path left in the app.

## RCA-032 — A layout refactor removed three panels from mobile with every test green

- **Discovered:** 2026-09-12, while reading a diff — not by a failure
- **Status:** Resolved
- **Symptom and impact:** moving the code panel beside the canvas restructured a ternary and
  made the mobile branch unreachable. The phone layout silently lost the code panel, the
  input editor and the complexity card **at once**, and all 245 tests stayed green.
- **Root cause:** the desktop and mobile layouts share one conditional expression, and
  rewriting its condition changed which branch mobile reaches. No test rendered the app at a
  narrow viewport and asserted the mobile-only affordances exist.
- **Resolution:** the branches were rewritten so each viewport has its own explicit arm.
- **Regression guard:** a mobile-viewport test asserting the tab card's Code control is
  present, proven RED by disabling the branch.
- **The general lesson:** this codebase catches fake work inside a unit very well and wrong
  wiring between units very poorly. A structural change needs a smoke test per breakpoint,
  because "the component still renders" is not the same as "the user can still reach it".

## RCA-033 — Contrast verified in one theme, failing in the other

- **Discovered:** 2026-09-13, while tokenising the canvas role colours
- **Symptom and impact:** every algorithm role fill failed 4.5:1 against its white label in
  the **dark** theme — `#3b82f6` at 3.68:1, `#10b981` at 2.54:1, `#f59e0b` at 2.15:1 — and
  had done so for as long as those values existed as literals in five canvases.
- **Status:** Resolved
- **Root cause:** two compounding. The colours were hardcoded, so the token system's measured
  4.5:1 standard never applied to them. And the first guard written for them checked only the
  light theme — it passed on the first run, which was the tell.
- **Resolution:** `--role-ink` now flips with the theme exactly as `--probe-on` does: dark
  mode keeps bright fills that read against the dark ground and takes near-black ink, light
  mode darkens the fills and goes white. Every role clears 4.5:1 on both sides, measured.
- **Regression guard:** `designTokens.test.js` checks both themes, proven RED by lightening
  `--role-current` for light mode the way anyone adapting a colour naturally would: 1.80:1.
- **The general lesson:** a guard that passes on its first run has not been shown to work.
  For anything theme-dependent, assert both themes in the same test — checking one is a
  coin flip that looks like diligence.

## RCA-034 — A structure that persists between steps rendered as empty on the steps that did not restate it

- **Discovered:** 2026-09-13, by the Stack & Queue topic audit
- **Status:** Resolved
- **Symptom and impact:** `StackCanvas` and `QueueCanvas` read
  `activeStep?.queueOrStackState || []`, which collapses "the stack is empty" and "this step
  did not mention the stack" into the same render. Tracers restate a structure only on the
  steps that change it and narrate in between, so the stack **blinked empty between every
  push**. Measured: **60 steps across 21 of the 24** Stack & Queue problems displayed an
  empty stack while it held items. `stock-span-problem` did it on every other step — push,
  empty, push, empty — which destroys the only thing a monotonic-stack problem teaches.
- **Root cause:** `|| []` treats absence as a value. The payload is genuinely optional per
  step by design; the canvas simply had no way to say "unchanged".
- **Resolution:** `trace/lastPayload.js` returns the most recent stated value, looking back
  no further than the step being shown. An explicit `[]` is a real value and still renders
  empty; only absence looks back.
- **Regression guard:** cases in `StackCanvas.test.jsx` and `QueueCanvas.test.jsx` asserting
  both halves — that a silent step keeps the contents, and that an explicit empty array
  still reads empty. Proven RED against the old expression.
- **Related:** the same shape as RCA-025 and RCA-031 — a missing payload rendered as a
  confident wrong answer. Three canvases have now made this mistake in three different ways.
  Before writing a canvas, decide explicitly what "the trace did not say" should look like,
  and make sure it is distinguishable from a real value.

## RCA-035 — Seven canvases drew the catalogue's data over the caller's own input

- **Discovered:** 2026-09-13, by the Binary Trees / BST audit; the audit's own findings were
  clean and this was found while checking for the RCA-034 shape
- **Status:** Resolved
- **Symptom and impact:** the same defect as RCA-025, present in seven more canvases and far
  wider than any single one. A tracer restates a structure only on the steps that change it;
  every canvas that read `activeStep?.field || problem?.defaultX` therefore fell through to
  the **catalogue default** on every narration step. Run a tree of `[9,8,7,6]` through
  `tree-balanced` and seven of its thirteen steps drew `1,2,3,4,5`.

  Measured across the catalogue: **1506 steps in 142 of 232 problems** drew a catalogue
  default mid-run. `construct-bst-preorder` did it on 84% of its steps.

  | dsType | steps | problems |
  |---|---:|---:|
  | Graph | 612 | 40 |
  | Matrix | 608 | 31 |
  | Array | 176 | 40 |
  | LinkedList | 36 | 9 |
  | RecursionTree | 27 | 3 |
  | Bits | 24 | 9 |
  | String | 23 | 10 |

- **Root cause:** `||` collapses "this step did not restate the structure" into "there is no
  structure", and the chosen replacement was the catalogue's own sample data — which looks
  entirely plausible and is wrong for any run the user configured. The defaults are honest in
  exactly one situation, before any step has emitted anything, and that is the only one the
  expression got right.
- **Resolution:** every affected canvas now uses `trace/lastPayload.js`, which returns the
  most recent stated value and looks back no further than the step being shown. The
  catalogue default survives only as the pre-run fallback. `GraphCanvas` needed more than a
  one-line change: nodes and edges must come from the **same** step, or a carried topology
  renders with no edges at all — a graph as a field of disconnected dots.
- **Regression guard:** a carry test per canvas, each asserting the emitted value survives a
  narration step **and** that the default no longer appears; plus the pre-run case, which
  must still show the default. `TreeCanvas`'s was proven RED first.
- **The general lesson, now fifth time:** this is RCA-025, RCA-031, RCA-034 and this entry —
  four separate canvases inventing data when the trace was silent, in four different ways
  (spec defaults, a hardcoded literal, an empty array, catalogue defaults). **Before writing
  a canvas, decide what "the trace did not say" renders as.** The reflex `|| something`
  is the bug: it always produces a confident answer, and a confident wrong picture is worse
  than an honest blank one.

## RCA-036 — Good delta hygiene in a tracer blanked the canvas that needed the pair

- **Discovered:** 2026-09-13, by the Binary Search audit
- **Status:** Resolved
- **Symptom and impact:** `count-occurrences`, `first-last-occurrence` and
  `floor-ceil-sorted-array` ran correct binary searches beside a canvas that said
  **"No search range for this step."** on every step of every run. Three problems in the
  topic whose whole subject is the search space, with no search space drawn.
- **Root cause:** `SearchSpaceCanvas` reads `low` and `high` off the **same** step, on
  purpose — taking one bound from one moment and the other from another is precisely the
  defect RCA-034/035 ended with in `GraphCanvas`. The three tracers each named only the
  bound that had just moved:

  ```java
  emit.at("lowerMid").var("lb", lb).var("high", mid - 1)   // low never mentioned
  emit.at("lowerMid").var("low", mid + 1)                  // high never mentioned
  ```

  That reads like careful delta hygiene, and against a canvas that carries values forward
  it would be. Here no step ever carried a pair, so there was nothing to carry, and the
  canvas's own guard (`if (low === null || high === null)`) rendered the empty state
  forever. The tracers were right about the algorithm and wrong about the transport.
- **The general shape:** when a canvas needs **two fields together** to mean anything, a
  tracer emitting them separately produces not a degraded picture but no picture at all,
  and every existing contract passes — `DsTypePayloadContractTest` was satisfied because
  all three do emit `arrayState`. The missing payload was in `variables`, which no contract
  looked at.
- **A second finding from the same sweep:** `median-2-sorted-arrays` and
  `kth-element-2-sorted-arrays` did state a range, and it never moved. Both defaults landed
  on a valid partition with the very first guess — 4 and 3 steps, no shrink branch, no
  halving. Same class as RCA-019's `next-permutation`: the default input is the one every
  visitor sees, and a binary search that resolves on probe one animates a single static
  interval.
- **Resolution:** the three tracers now state both bounds (and `mid`) on every search step;
  the two partition tracers took defaults that need three probes. Their cells row was
  rebuilt at the same time — it had been `concat(a, b)` built **after** the swap, so cell 0
  silently changed which array it belonged to mid-trace, and the row stopped being sorted in
  any direction. `PartitionCutView` keeps the caller's order and marks the four boundary
  elements, which is both the algorithm's actual insight and what keeps the canvas out of
  index mode.
- **Regression guard:** `SearchSpaceContractTest`, parameterized over every `SEARCH_SPACE`
  tracer. `statesBothBoundsOnSomeStep` fails when no step carries a numeric low and high
  together; `rangeNarrowsOnDefaults` fails when the default input draws fewer than two
  distinct ranges. Proven RED first: 8 failures naming exactly those five ids.
- **What to check when adding a canvas:** if it needs more than one field to render, say so
  in a contract test at the same time. A canvas whose empty state is reachable from a
  *complete* trace is a canvas with an unwritten contract.

### Follow-on, same sweep — the canvas changed its mind about what it was drawing

`SearchSpaceCanvas` decides per step whether `[low, high]` indexes the cells or names a
range of candidate answers, and its own header warns that "is high small" only coincides
with the answer. The discriminator it chose coincides too. `aggressive-cows` searches
distances 1..8 over five cow positions: answer space, correctly, until `high` shrinks below
five — and then the badge flips to `indices [3, 3]` and starts calling a distance an index,
halfway through the animation. `floor-ceil-sorted-array` flipped the other way.

A tracer does not change what it is searching partway through a run, so the kind is read
once now, from the first step that states a range, and held for the whole trace. Guarded by
`SearchSpaceCanvas.test.jsx`, "does not change its mind about what the range means
mid-animation", proven RED first.

The lesson is narrower than the heuristic: **a per-step inference about a whole-trace fact
will eventually disagree with itself**, and the disagreement is visible to the user as the
picture rewriting its own axis.

## RCA-037 — The recurrence blinked out on every step that did not restate it

- **Discovered:** 2026-09-13, by the Dynamic Programming audit
- **Status:** Resolved
- **Symptom and impact:** the recurrence panel - the headline teaching device of the DP
  canvas - appeared and vanished as the viewer stepped through a trace. **164 of 1133 table
  steps across 26 problems** dropped it after it had already been shown; `print-lis` lost it
  on 30 of its 47 steps, `partition-equal-subset-sum` on 22 of 51, `matrix-chain-
  multiplication` on 18 of 32.
- **Root cause:** `DpTable` carries two fields that look like a pair and are not.
  `formula` is a **constant of the problem** (`dp[i] = dp[j] + 1, ...`); `substitution` is
  **one step's arithmetic** (`dp[3] = dp[2] + 1 = 2`). Tracers attach both together, on the
  steps that actually compute a cell — correctly. `DpTableCanvas` then rendered the block
  only when the *current* step carried both, so base cases, comparison steps and the closing
  summary showed nothing at all. The comparison steps are exactly where a learner needs the
  rule they are evaluating against.
- **The general shape, third occurrence:** this is RCA-034/035 again, one level down. There
  the missing value was a structure at the top of a step; here it is a field nested inside
  `dpTable`, which is why the `lastPayload` sweep did not reach it. **A canvas that reads a
  persistent value off the current step alone will blank it**, wherever that value lives.
- **Resolution:** `DpTableCanvas` carries the *formula* forward from the most recent step
  that stated one, and never carries the substitution — held over, it would caption the
  wrong arithmetic. The block renders whenever a rule is known; a bare substitution still
  renders nothing, because arithmetic with no rule above it is an unexplained fact, while a
  bare rule is the recurrence standing over a step it does not cover, which is what a base
  case is.
- **Regression guard:** `DpTableCanvas.test.jsx` — "holds the rule on screen across the
  steps that do not restate it" and "does not carry a rule backwards to steps before it was
  stated". Proven RED first.

## RCA-038 — A DP table printed unwritten array memory as settled values

- **Discovered:** 2026-09-13, by the Dynamic Programming audit
- **Status:** Resolved
- **Symptom and impact:** `knapsack-01` and `unbounded-knapsack` drew every cell in the
  `known` state from step 1, so the whole table read as already solved. Item 4 at capacity 5
  showed `0` on the first frame and finishes at `13` — and a viewer had no way to tell that
  `0` from a computed one, because both carried the same glyph. The one thing a DP table
  exists to show, unknown cells becoming known, was the one thing these two did not show.
- **Root cause:** the table builder assigned `known` to everything that was not the probe or
  a read. `dp` is a plain `int[][]`, so the unreached cells were Java's zero-fill being
  printed as data. `DpCell` already has the right word for this - `void` - and these two
  tracers never used it.
- **Why no contract test:** the tempting rule ("a cell that later changes value must not
  have been presented as settled") flags five correct tracers. `print-lis`,
  `number-of-lis`, `longest-string-chain`, `largest-divisible-subset` and
  `longest-bitonic-subsequence` all start every cell at `1` and improve it, and their
  narration says so: that 1 is a **genuine lower bound the algorithm holds**, not unwritten
  memory. No structural rule separates the two — the difference is semantic. The golden
  files pin cell state, so the fix is guarded there, and this note exists so the next person
  does not go looking for the test that cannot be written.
- **Resolution:** both builders mark cells past the fill frontier `void` with a `·`, and the
  closing step marks the completed table `resolved` rather than `known` — the "table is
  finished" frame the other DP tracers already end on.

## RCA-039 — A dsType named the structure the trace mentions least

- **Discovered:** 2026-09-13, by the Dynamic Programming audit
- **Status:** Resolved
- **Symptom and impact:** `max-rectangle-area-all-ones` declared `MATRIX`, so `GridCanvas`
  drew the binary board — which the tracer states twice and which never changes. The other
  **60 of its 62 steps** narrate a histogram of column heights and a monotonic stack popping
  through it, emitted as `arrayState`, which a Matrix hero has no renderer for. The viewer
  watched a static board while the words described something not on screen.
- **Root cause:** `DsTypePayloadContractTest` asks whether the declared type's field is
  *ever* populated — `anyMatch`. Two steps out of sixty-two satisfies it. The contract
  proves a tracer is not lying about its canvas; it cannot tell whether the canvas was
  pointed at the run's main structure or its backdrop.
- **The probe that did not work, recorded so it is not repeated:** "the declared type's
  field must not be out-counted by another structure field" flags **33 tracers**, nearly all
  correct — a Stack tracer legitimately emits the input array on every step and the stack
  only where it changes, and `lastPayload` carries the sparse one. Step counts do not
  separate a backdrop from a hero. Nothing mechanical does; this is a judgement about which
  structure the narration is about, and the audit has to make it by reading.
- **Resolution:** retagged `ARRAY`, so the histogram it narrates is the hero, and the board
  is a companion pane — the same split `maximum-rectangles-binary-matrix`, the other tracer
  for this problem, already makes. `canvas/companions.js` now offers the grid companion to
  an Array hero as it already did to a Stack hero; both entries name a real emitter, per
  that file's own rule.
- **Regression guard:** `companions.test.js`, "adds a grid companion for an Array hero when
  any step carries a grid", proven RED first. The dsType itself is pinned by the golden and
  by `CatalogTracerMetadataTest`.

## RCA-040 — The canned-fallback shape, found a third time, in a canvas nobody had reached it in

- **Discovered:** 2026-09-13, by the Greedy Algorithms audit
- **Status:** Resolved
- **Symptom and impact:** none yet — and that is the point of the entry. `IntervalCanvas`
  ended its five-branch interval-resolution chain with a hardcoded literal:

  ```js
  intervals = [
    { id: 1, label: '#1', start: 1, end: 2, state: 'settled' },
    { id: 2, label: '#2', start: 3, end: 4, state: 'probe' },
    ...
  ];
  ```

  Those are `n-meetings-in-one-room`'s own default meetings, pasted in, with invented
  `settled` and `probe` states. Any Interval run that fell off the end of the chain would
  have drawn another problem's data as if it were its own — confidently, with state colours
  it made up. Checked step by step against both live Interval tracers: **0 of 26 steps**
  reach it today.
- **Root cause:** the same instinct as RCA-025 (`IntervalCanvas`'s `resolvedInput`),
  RCA-031 (`DsuCanvas`) and RCA-035 (seven canvases): when a canvas cannot tell what to
  draw, draw *something*. A blank panel looks broken in review; a plausible one does not.
- **Resolution:** replaced with an explicit "No intervals in this step." Its test previously
  pinned the fabricated version as intended behaviour ("renders default intervals when step
  is empty"), so the test was rewritten to state the rule instead of the accident.
- **Why record an unreachable defect:** it was reachable until the RCA-025 fix landed, and
  `insert-interval` moving into this canvas in the same audit is exactly the kind of change
  that makes a dead branch live again. Unreachable is the cheapest moment to delete a
  landmine, not a reason to leave it.

## RCA-041 — A hero canvas that could not draw the structure the run was about (second instance)

- **Discovered:** 2026-09-13, by the Greedy Algorithms audit
- **Status:** Resolved
- **Symptom and impact:** two more of the shape RCA-039 named, found by looking for it
  deliberately rather than by accident:
  - `lru-page-replacement` is `ARRAY`-hero and emits the recency queue — the structure the
    entire algorithm is about — on **13 of its 16 steps**. `ArrayCanvas` never references
    `queueOrStackState`, so it was computed and drawn nowhere.
  - `insert-interval` is a merge along a timeline, labels every cell it emits `"[a,b]"`, and
    is named in `IntervalCanvas`'s own header as one of its problems — yet was tagged
    `ARRAY`, so it drew a bar chart whose bar heights were each interval's *end time*.
- **Root cause:** as RCA-039. `DsTypePayloadContractTest` proves a tracer is not lying about
  its canvas; it cannot tell whether the canvas was pointed at the run's main structure.
- **Resolution:** `insert-interval` retagged `INTERVAL`; `lru-page-replacement` keeps the
  reference string as its hero and gains the existing queue companion, which
  `canvas/companions.js` now offers to an `Array` hero as it already did to `Graph` and
  `Matrix`.
- **A test that was quietly wrong:** `companions.test.js` asserted "adds nothing for a
  non-Graph, non-Matrix hero, even with a populated queueOrStackState", using `Array` as the
  stand-in. Its stated reason — "a dsType whose OWN hero already draws queueOrStackState
  must not also get a companion" — is true of `Stack` and `Queue` and **not** of `Array`,
  which never touches the field. The example had hardened an arbitrary choice into a rule,
  and the rule was blocking the fix. It now names `Stack` and `Queue`, the types the reason
  actually applies to.
- **How to find the next one:** for each tracer, list the structure fields its steps
  populate and ask whether the declared dsType's canvas renders the one the *narration* is
  about. Counting steps does not work — see RCA-039.

## RCA-042 — Five heaps were drawn fully sorted, teaching the misconception the canvas exists to correct

- **Discovered:** 2026-09-13, by the Heaps & PriorityQueue audit
- **Status:** Resolved
- **Symptom and impact:** `HeapCanvas` puts slot `i`'s children at `2i+1` and `2i+2` and
  prints the index under every slot, because "the tree and the array are the SAME structure"
  is the entire lesson (its own header says so). Five tracers fed it a **sorted** snapshot:

  ```java
  List<Integer> values = new ArrayList<>(heap);
  Collections.sort(values);              // <- every step, every one of these problems
  ```

  So the tree drawn was perfectly ordered at every step, on every input — which says a
  priority queue keeps all of its elements in order. It does not; only the root is
  guaranteed, and that is the single most common misconception about heaps. Affected:
  `kth-largest-stream`, `sort-k-sorted-array`, `maximum-sum-combination`, `design-twitter`,
  and `min-cost-connect-sticks`, which was not using a heap at all — it kept a sorted
  `ArrayList` with `remove(0)` and an insert-in-place, while its code panel showed
  `PriorityQueue.poll()`.
- **Root cause:** `java.util.PriorityQueue` does not expose its array. `toArray()` is
  documented to return the elements "in no particular order" — it happens to return the
  internal heap on every mainstream JVM, but that is not something a teaching visualization
  should rest on. Sorting was the reachable way to get *a* deterministic order, and a sorted
  array genuinely is a valid heap, so nothing was ever wrong enough to fail.
- **Resolution:** `ArrayHeap`, a small explicit binary heap with `offer`/`poll`/`slots()`,
  where `slots()` returns the array the class actually sifts. `TaskSchedulerTracer` and
  `ImplementMinHeapTracer` already owned their heap array this way and were always honest;
  this is the same thing, shared. `offer` returns the index the value settled at, which is
  the slot worth highlighting.
- **Verification:** all four changed goldens produce byte-identical answers, every emitted
  array satisfies its heap property, and no trace is fully sorted any more —
  checked programmatically across every step, not by eye. `design-twitter`'s golden did not
  move: its heap never holds more than three elements, where sorted order and heap order
  coincide. It was converted anyway, since the input is caller-supplied.
- **What this says about the class of bug:** the trace was *correct*, the canvas was
  *correct*, the contract tests were satisfied, and the picture still taught the opposite of
  the truth. Nothing mechanical catches that. The question to ask of a visualization is not
  "is this data valid" but "what would a learner conclude from watching it".

## RCA-043 — An empty structure reported as a missing one

- **Discovered:** 2026-09-13, by the Heaps & PriorityQueue audit
- **Status:** Resolved
- **Symptom and impact:** `HeapCanvas` rendered "No heap contents for this step." on **12
  steps across 5 problems** where the heap was genuinely, correctly empty.
  `task-scheduler` was 8 of its 15 steps — and "nothing is schedulable, every remaining task
  is still cooling down, the CPU sits idle" beside an empty heap is precisely that problem's
  lesson. A correct trace looked like a broken canvas.
- **Root cause:** `heapSlots` returned `{slots: [], source: null}` for an empty heap and for
  a step that never mentioned one, so the canvas could not tell them apart. It reported both
  as missing payload.
- **The near-miss worth recording:** the surrounding shape — a structure absent from most
  steps of a trace — is RCA-034/035, which this audit pass had already found three times
  (RCA-037, and twice more in Greedy). Applying that fix here, carrying the last heap
  forward, would have shown `task-scheduler` a heap that the algorithm had *just drained*,
  on the exact steps where its emptiness is the point. Reading the tracer first is what
  separated them: every one of the 12 steps calls `.array(toArray(heap))` or
  `.arrayState(render(heap))` and passes an empty heap. **Absence and emptiness need
  opposite fixes, and they look identical from the payload alone.**
- **Resolution:** `heapSlots` keeps the source when the field was stated but empty, and the
  canvas says "The heap is empty." for that case, reserving "No heap contents for this step."
  for a step that stated neither field.
- **Regression guard:** `HeapCanvas.test.jsx`, "distinguishes an empty heap from a step that
  never mentioned one", proven RED first.

## RCA-044 — Two tracers ran a different algorithm from the one on screen beside them

- **Discovered:** 2026-09-13, by the Heaps & PriorityQueue audit
- **Status:** Resolved
- **Symptom and impact:** `merge-k-sorted-lists` showed
  `PriorityQueue<ListNode> heap ... heap.poll() ... heap.add(smallest.next)` in its code
  panel and executed a **linear scan of three heads** for the minimum. Eighteen steps, and
  not one of them said the word "heap" — the structure the problem exists to teach and the
  reason it is catalogued under Heaps. `min-cost-connect-sticks` was the same shape: code
  panel `PriorityQueue.poll()`, trace a sorted `ArrayList` with `remove(0)`.
- **Root cause:** with exactly three lists, a linear scan returns the same minimum in the
  same order as a heap, so the trace was *correct* and every test passed. `AlgorithmTracer`'s
  contract says `run` "executes the algorithm for real", and nothing enforces that the
  algorithm it executes is the one `annotatedCode()` shows. The anchors line up either way,
  because both versions have a "pick the smallest" line and an "append" line.
- **Resolution:** both now run a real `ArrayHeap` (see RCA-042), and the narration names it:
  the root being popped, the head that takes its place, the heap shrinking when a list runs
  out, and the empty heap as the termination condition. Merged output is unchanged.
- **Two narration bugs this introduced and the golden caught**, which is what golden files
  are for: "push list 2's next head in its place" was emitted on the steps where that list
  was exhausted and nothing was pushed, and "the smallest of the 1 live heads ... without
  comparing them" was both ungrammatical and vacuous. Regenerating a golden without reading
  it would have shipped both.
- **How to find the next one:** read `annotatedCode()` beside `run()` and ask whether the
  same data structure appears in both. A tracer whose narration never names the structure
  its code panel is built around is the tell — `merge-k-sorted-lists` said "smallest head
  among the three candidates" eighteen times.

## RCA-045 — A backtracking topic whose defaults did not backtrack

- **Discovered:** 2026-09-13, by the Recursion & Backtracking audit
- **Status:** Resolved
- **Symptom and impact:** `sudoku-solver`'s default puzzle had **three blanks in an
  otherwise finished grid**, so every cell had exactly one candidate: eighteen steps, no
  dead end, no undo. `m-coloring`'s default was K4 minus an edge with three colors —
  greedily colorable in one pass, ten steps, not a single undo. The `backtrack`, `deadEnd`
  and `undo` anchors were dead on both, which the sweep reports as "dead anchors" and which
  reads like a coverage nit. It is not: **the undo is the subject**. Both problems were
  demonstrating recursion, and the topic is called Backtracking.
- **Root cause:** the same as RCA-019's `next-permutation` and the Binary Search audit's
  `search-rotated-sorted-2` — a default chosen to be small and to succeed, when the branch
  that distinguishes the algorithm only appears on inputs that first fail. Nothing catches
  it, because `anchorsAreAllReachable` accepts coverage across default **or** alternate, and
  both alternates did reach the branch.
- **Resolution:** defaults chosen by simulating the tracer's own search order and requiring
  a retreat:
  - `sudoku-solver`: four blanks, one solution, 34 steps — place, twelve conflicts, a dead
    end where all nine digits fail, an undo, a second dead end and undo, then the real answer
    propagating back up. All six anchors on the first input a visitor sees.
  - `m-coloring`: a triangle 0-1-2 forcing all three colors plus a vertex seeing all of
    them, so first-fit gives vertex 3 color 1, vertex 4 is left with nothing, and color 1
    comes back off vertex 3. Fifteen steps.
- **The sweep's wording is the trap.** "DEAD ANCHORS ['undo']" and "DEAD ANCHORS ['absent']"
  print identically, and one is a coverage nit while the other is the problem not
  demonstrating itself. **Read what the anchor is for**: a terminal failure branch
  (`exhausted`, `noSegmentation`, `deadEnd`-as-answer) genuinely cannot coexist with success
  and belongs to the alternate; a branch that names the technique in the topic's own title
  belongs in the default.

### A case where the default provably cannot show it

`word-break`'s `memoHit` is dead on its default, and deliberately left that way. The memo is
written as `memo.put(start, true)` on the way out of a *successful* call — and every ancestor
of a successful call returns immediately too, so **no later call can ever consult a `true`
entry**. The memo only ever serves `false`. A memo hit therefore requires a failed subtree
whose index is revisited, which a succeeding input rarely produces and a short real-word
dictionary essentially never does. Searched: every real-word candidate that hits the memo
returns `false`. The alternate (`catsandog`) covers it, and the code panel marks it as a
branch this input did not take. This is RCA-019's "the two goals are mutually exclusive"
class, and the reason is worth stating rather than rediscovering.

## RCA-046 — The two most famous backtracking problems showed no recursion depth

- **Discovered:** 2026-09-13, by the Recursion & Backtracking audit
- **Status:** Resolved
- **Symptom and impact:** `n-queens` (79 steps) and `sudoku-solver` were the only two
  tracers in the topic that never called `emit.push`/`emit.pop`. `MemoryComplexityCard`
  renders a live "Call stack" section with the current frame marked, fed entirely from
  `step.callStack` — so for the topic's two flagship problems, and only those, the recursion
  depth was invisible. Their own Matrix siblings `rat-in-a-maze` (63 of 64 steps) and
  `word-search` (20 of 21) both push.
- **Root cause:** `callStack` is optional and nothing asks for it. `DsTypePayloadContractTest`
  checks the field the *dsType's canvas* reads, and both are `MATRIX`, so the grid satisfied
  the contract while the recursion went unreported.
- **Resolution:** both push a frame named for what it is responsible for — `place(col=2)`,
  `solve(4,5)` — so the stack reads as the chain of columns or cells currently being guessed.
- **What adding the frames immediately exposed:** `TracerContractTest` failed with
  *"sudoku-solver ends with 1 frame(s) still on the call stack"* — its last step was emitted
  from inside the recursion, so the sidebar would have frozen one frame deep. It now emits a
  closing step from `run()` after the recursion returns, as `n-queens` already did. The F4
  guard could not see this before, because **a tracer with no call stack is skipped by every
  call-stack assertion**; the suite's skip count dropped from 513 to 511 when these two
  joined. An optional payload is also an opt-out from the tests that police it.

## RCA-047 — A state name that meant one thing to the tracer and the opposite to the canvas

- **Discovered:** 2026-09-13, by the Sliding Window audit
- **Status:** Resolved
- **Symptom and impact:** `maximum-points-cards` drew a window spanning its **entire array on
  all nine of its steps**, motionless, while the narration read "Slide window: drop
  cardPoints[0]=1, add cardPoints[4]=5". The words described a window moving and the picture
  showed one that never did, in the topic whose whole subject is the window.
- **Root cause:** `WindowCanvas` derives the window from **cell states**, not variable names
  — deliberately, and its header says why: the twelve tracers disagree about whether the
  bounds are `left`/`right`, `start`/`end` or just `i`, but they all agree that cells inside
  the window carry a non-default state and everything outside stays `"default"`. That is a
  real contract that lived only in a comment. `MaximumPointsCardsTracer` marked the cards
  *outside* its window `"sorted"`, meaning "already picked" — a sensible-looking name that
  is simply not `"default"`, so every cell read as inside.
- **The general shape:** a shared vocabulary where one value is load-bearing by its absence.
  `"default"` here does not mean "no particular state", it means "outside", and any other
  string — however reasonable for the tracer's own semantics — silently inverts the picture.
  The same trap as `DpCell`'s `known` standing in for `void` (RCA-038), from the other side.
- **Resolution:** outside cells are `"default"`; the picked/unpicked distinction survives in
  the cell `label`, where it was already duplicated.
- **Regression guard:** `WindowContractTest.windowIsAProperSubsetAtSomePoint` over every
  `WINDOW` tracer — the window must be narrower than the array on at least one step. Not on
  every step: several of these problems legitimately end with everything inside. Proven RED
  first, and it named exactly one tracer.

## RCA-048 — A sliding window whose default never slid

- **Discovered:** 2026-09-13, by the Sliding Window audit
- **Status:** Resolved
- **Symptom and impact:** `longest-repeating-character-replacement` shipped with `"ABAB"`
  and `k = 2` — the entire string is replaceable, so `left` never moved. Nine steps of a
  window that only ever grew, with the `shrink` branch dead. The shrink *is* the slide.
- **Root cause:** third occurrence of RCA-045's class in three consecutive audits
  (`search-rotated-sorted-2`'s duplicate branch, `sudoku-solver`'s undo, now this). A
  default picked to be short and to succeed, when the branch that names the technique only
  fires on inputs that first fail a constraint.
- **Resolution:** LeetCode's own second example, `"AABABBA"` with `k = 1` — same answer of
  4, reached through three shrinks, 18 steps. The old default's contrast moved to
  `alternateInput` as `k = 0`, where the window is bounded by a run rather than by free
  replacement.
- **Worth noting:** the sweep reported this as `DEAD ANCHORS ['shrink']`, which is the same
  line it prints for a terminal not-found branch. See RCA-045 — the anchor's *name* is the
  signal, and `shrink` in Sliding Window is as load-bearing as `undo` in Backtracking.

## RCA-049 — A loop that only narrated its successes

- **Discovered:** 2026-09-13, by the Learn the Basics audit
- **Status:** Resolved
- **Symptom and impact:** `check-prime` on its default `n = 29` emitted **three steps**:
  "count factors up to sqrt(29) ~= 5", "i=1 divides 29", "factor count = 2 -> PRIME". The
  loop ran `i = 1..5`; four of those five iterations were silent, because the tracer emitted
  only inside `if (n % i == 0)`. The rejections *are* the trial division — a primality demo
  that shows one hit and a verdict has not shown the algorithm.
- **Root cause:** the `else` branch had no anchor and no emit, so there was nothing to be
  dead and nothing to count. `anchorsAreAllReachable` cannot flag an anchor that does not
  exist, and `check-prime` takes a single `INT`, which puts it in the 152 tracers
  `stepCountGrowsWithInput` skips — the one check that would otherwise notice a loop doing
  no visible work as its bound grows. `TracerContractTest` already pins that skip list at
  152 with a comment saying a tracer lands there "sometimes right and sometimes because it
  should have taken an array instead of a fixture". This is a third reason to land there:
  the input genuinely is a scalar, and the loop over it is still where the work happens.
- **Resolution:** a `noFactor` anchor and a step per rejected divisor. Three steps become
  seven on the default, and the count now grows with `sqrt(n)` as it should.
- **Why no new contract test:** the honest generalisation is "scale an INT field and require
  more steps", and most INT fields are not sizes — `k`, `target`, a bit position, the index
  in `check-ith-bit-set`. Growing those would fail tracers that are legitimately flat. The
  golden pins the seven steps; this note records why the rule cannot be written.
- **How to find the next one:** read `run()` beside `annotatedCode()` and look for a branch
  in the source with no anchor on it. An unanchored branch is invisible to every existing
  check by construction.

## RCA-050 — Two problems taught the same thing in the same words

- **Discovered:** 2026-09-13, by the Strings audit
- **Status:** Resolved
- **Symptom and impact:** `kmp-lps-algo` and `longest-happy-prefix` build the same LPS array
  with narration that was identical sentence-for-sentence, differing only in whether the
  string was called `pattern` or `s`. Two problems, one lesson, told twice.
- **Root cause:** `noTwoTracersProduceIdenticalTraces` fires only on exact equality of the
  whole fingerprint, so different default inputs are enough to pass it. The audit-topic
  skill names this gap explicitly — "two tracers that differ in a single step number pass it
  while being pedagogically interchangeable" — and the sweep's similarity check is per topic,
  which both of these are in, yet they scored below its threshold because the inputs differ
  in length.
- **Resolution:** not a different input — a different *lesson*. The array is the answer for
  `longest-happy-prefix` and a tool for `kmp-lps-algo`, so the latter now says what each
  number buys a search: where a mismatch resumes, why the text pointer never moves backwards,
  and what the finished array means for the O(m) bound. Same algorithm, same array, and a
  reader can now say what each problem is for.
- **The rule this follows:** the fix for a near-identical pair is never to perturb a value
  until the similarity score drops. It is to change what each trace *narrates* — as
  `power-set` (captures at every node) and `subsets-i` (captures at the pick/non-pick leaves)
  already do for the same output set.

## RCA-051 — What reading all 431 golden files found, and what it says about checking

- **Discovered:** 2026-09-13, reading every golden trace end to end for the first time
- **Status:** Resolved
- **What was found:** seven defects in four classes. Two are mechanical and repetitive, two
  are not:

  | class | scale |
  |---|---|
  | "1 <plural>" — "at most 1 replacements", "only 1 nodes remain", "1 transactions are allowed" | 33 steps, 14 problems |
  | "%d-th" — "the 2-th largest", "the 3-th root", "the 5-th missing positive integer" | 12 steps, 7 problems |
  | a trace ending without stating its result — `left-rotate-k`, `lfu-cache`, `lru-cache` | 3 problems |
  | narration contradicting the picture on the same step — `left-rotate-k`'s swap | 1 problem |
  | a claim of uniqueness where there was a tie — `city-smallest-neighbors` | 1 problem |

- **The swap is the one worth describing.** `left-rotate-k` emitted its step *after*
  mutating, and printed both cells' **old** contents: "Swap nums[0]=1 and nums[1]=2" beside
  a picture already showing 2 at index 0. Words and cells disagreed on the same step, in
  the same frame, and every test passed. It now says where the values landed.
- **Three traces simply stopped.** `left-rotate-k` ended on the last swap of its third
  reversal; `lfu-cache` ended on "Key 3 frequency bumped. minFreq = 2"; `lru-cache` on
  whatever its final operation happened to be. For a cache, the contents and their recency
  order *are* the result. All three now close with one.
- **What this says about writing checkers.** The first draft of the checker reported **283
  hits and every one was an artifact**: `2^2 - 1 = 3` parsed as `2 - 1 = 3`, a four-term sum
  parsed as its last two terms, and "1 beats" parsed as a plural noun. A checker that cries
  wolf is worse than no checker, because the next person stops reading its output. Three
  rounds of tightening brought it to 33 real hits and a handful of understood false
  positives — and even then, of the four problems flagged for a value claim, three were
  cases where `arrayState` legitimately holds a *different* array from the one the sentence
  names.
- **What reading found that no checker could.** All stated arithmetic was correct — every
  sum, product, modulus and shift, including `4095 × 65 mod 100000 = 66175` and
  `4^2 * 5^2 = 400`. Every stated inequality held. The defects that mattered were structural:
  a missing ending, a tense mismatch between sentence and payload, a tie presented as a
  win. **Regexes find repetition; only reading finds a sentence that is true of the wrong
  moment.**
- **Regression guard:** `NarrationContractTest` over every tracer's default trace — 862
  assertions covering the two repetitive classes, proven RED first with 21 failures. The
  other three were one-offs and are pinned by their goldens.
- **Left deliberately:** `"1 step(s)"` and `"6 vertex/vertices"`, a parenthesised-plural
  dodge used in about 45 places. Clumsy rather than false, and now a one-call fix whenever
  someone wants it.

## RCA-052 — A bulk rewrite the compiler could not check, and what caught it instead

- **Discovered:** 2026-09-13, replacing the "(s)" plural dodge
- **Status:** Resolved
- **The change:** 84 narration sites hedged their counts — "1 step(s)", "6 vertex/vertices",
  "0 node(s)". The count is known when the step is emitted, so the sentence can simply say
  "1 step" or "4 steps". Rewriting 84 argument lists by hand invites its own mistakes, so
  the transformation was scripted: turn `"%d cell(s)"` into `"%d cell%s"` and insert
  `Narration.s(<that argument>)` at the slot the new `%s` creates.
- **What went wrong, in order:**
  1. **The governing argument was indexed against the wrong list.** For the *second* `(s)`
     in one format the script used the new slot number to look up the old argument array,
     so `"%d account(s) collapse into %d merged account(s): %s"` rendered as *"3 merged
     account[John: ...]: s"*.
  2. **"The specifier before the noun" is not always the count.** `"reads %d consecutive
     '%c' character(s)"` has a `%c` between them, so the script pluralised on the character
     instead of the count and produced *"1 consecutive '1' characters"*.
  3. **A ternary chooses the format at some call sites**, so `args[0]` was not a literal and
     nothing lined up.
  4. **Making a noun singular exposed verbs that were never checked.** "1 subarray ending at
     index 1 **sum** to 2", "1 combination that **use** at least one more coin", "Its 1
     distinct email **sort** to mary@mail.com". The plural noun had been hiding them.
- **What caught what.** `javac` caught three sites, and only because the mis-slotted
  argument happened to be a `String` where a `%d` wanted a number. `GoldenTraceTest` caught
  two more at runtime with `IllegalFormatConversionException`. **Neither can catch a
  swapped pair of ints**, and neither has any opinion about "1 subarray sum to 2". Every one
  of those was found by reading all 238 changed description lines in the golden diff.
- **The rule:** a bulk rewrite of *rendered text* is verified by reading the rendered text,
  not by the compiler and not by the tests going green. The golden files exist precisely so
  that diff is readable.
- **Regression guard:** `NarrationContractTest.nothingHedgesItsPlurals`, over every tracer's
  default trace, proven RED first with 48 failures. Its message names the verb trap, since
  that is the part the next person will miss.

## RCA-053 — Investigated: two spurious test failures, no bug found

- **Discovered:** 2026-09-14, two full-suite runs during heavy concurrent session activity
  (bulk file edits landing in quick succession, and separately, browser automation running
  alongside the suite)
- **Status:** Closed, no fix — recorded because "the suite is flaky" was left as an open
  question and deserved a real answer rather than staying folklore.
- **Symptom:** one run failed `Sidebar.categories.test.js` with a vague async rejection; a
  separate run failed with `HTMLCanvasElement.prototype.getContext ... Not implemented`, the
  literal string `CaptureStrip.test.jsx`'s `fakeCanvas()` helper throws when deliberately
  simulating a browser without canvas support. Both cleared on an immediate re-run with no
  code changed.
- **What was checked and ruled out:** the natural suspect for the second failure is a leaked
  `vi.spyOn(HTMLCanvasElement.prototype, 'getContext')` bleeding into another file's tests.
  Read the test file: the mock is created inside `describe('CaptureStrip', ...)`, and that
  block's own `afterEach(() => vi.restoreAllMocks())` covers every call site. Vitest's
  default pool also runs each file in an isolated worker/module context, so a
  prototype-level spy in one file cannot reach another file's run regardless. Five repeated
  full-suite runs, and five more with a file touched between each to force a rebuild, all
  passed clean — the failure did not reproduce under any deliberate attempt.
- **Conclusion:** both incidents coincided with heavy concurrent CPU load in the session
  (rapid successive file edits in one case, live browser automation in the other). The
  likely mechanism is a starved worker thread timing out mid-test and vitest's recovery path
  surfacing a stale or unrelated error as the suite's result, not a defect in the mock
  scoping or the component under test.
- **Why this is worth a permanent entry despite finding nothing:** "flaky, investigate
  later" is exactly the kind of note that gets carried forward and never actually checked.
  This is the check. If it recurs *without* concurrent load competing for the machine, that
  would be new information and worth reopening — this entry is not a promise it can never
  happen, only a record that the obvious cause was ruled out.

## RCA-054 — A run's parts drifted apart: steps from one input, its label, draft and link from others

- **Discovered:** 2026-09-29, UI revamp P0 baseline, reproduced in Chromium against the real
  backend at `82f2808` (REVAMP_TRACKER.md B1–B7)
- **Status:** Fixed in the P1 session PR
- **Symptom:** after a custom run the canvas showed target 18 while "Running on" said
  target 9. Reopening the editor reset the draft to 9. A rejected input (400) was written into
  the share link while the old run stayed on screen. Loading a saved preset ran it but left
  the old values in the fields. An unknown `/problem/:id` silently opened Two Sum.
- **Root cause:** one shape, several copies. "What ran" was five independent setters in
  `useTrace`, and the success path of `runInput` updated the steps but not `resolvedInput`.
  The draft lived inside `InputPanel`, so unmounting the editor destroyed it. `runAndShare`
  wrote the link *before* the run's outcome was known. The preset button called `onRun`
  without touching the draft. `App` picked `problems[0]` for an id it did not know and
  redirected there. Every one of these is the same failure: a view of the session derived
  from a source other than the committed run.
- **Fix:** a run is now one committed object (steps, input echo, anchors, truncation,
  submitted snapshot, problem id), replaced only by a response that is still the newest
  after its body is decoded. `useProblemSession` owns the draft above every panel and shares
  the input only after `runInput` resolves `{ ok: true }`. A failed rerun keeps the previous
  run and labels it. `useShareableView` is the only writer of `step`/`input`/`view` and
  merges writes. An unknown id renders an explicit not-found state.
- **Guard (RED first):** `useTrace.session.test.js`, `App.session.test.jsx` and the new
  `InputPanel.test.jsx` cases. 29 of the new cases failed against `82f2808` before the fix.
  Seven existing integration tests had passed only *because* of the unknown-id redirect: they
  opened `/problem/two-sum` against catalogues without it. They now open their own problem.
- **Lesson:** when a screen describes a run, every part of that description must be read
  from the run itself, never from the component that happened to submit it.

### RCA-054 follow-up — 2026-11-19 restoration used another approach's defaults

Two-string LCS preflight exposes a generic same-page/cold-link seam: restoring a
different approach can seed omitted draft fields from inputSpecRef before the requested
candidate commits. The server correctly normalizes the raw partial input against the
requested approach, so the run/echo can use its defaults while the editor retains the
previous approach's defaults. A bare recursive link can likewise leave an over-limit
canonical example in the editor after a successful smaller default run.

New explicitly fictional two-STRING hook contracts reproduce6 failures/9 cases without
pretending those fixtures are genuine LCS API evidence. The fix resolves the requested
definition's spec before seeding. If that metadata is late or unavailable, raw partial
values stay partial and derived defaults fill only omitted fields when the correct spec
arrives. Unknown approach defaults are never guessed from the current candidate. Server
submissions remain exact; responses never overwrite edits made while pending. The unused
old-spec ref is removed. The first focused59/full1,052-test pass was preliminary.
Independent review then reproduced two variants with the actual catalogue-summary shape
(canonical inputSpec but no approach definitions): an explicit candidate borrowed that
canonical spec while metadata was late, and a bare candidate reset retained old draft
ownership when its spec was unknown. Permanent real-summary fixtures are RED4/14 before
the additional guard/reset fix. An unresolved explicit candidate now waits for its own
spec; a default reset clears ownership immediately, with later defaults filling only
omitted fields. Final focused63 and normal full frontend1,056/93 files plus build pass,
without retries, relaxed settings or weakened assertions. Four real Chromium/Firefox
navigation rows cover12 contexts/56 upstream requests with held actual metadata/POST
bodies, late edits, bare/partial links, Back/Forward and rejected runs. Five independent
review probes also pass. The LCS package's full backend/API/browser gates pass; exact-head
CI governs publication. See docs/ui-revamp/dp-approaches/lcs/VERIFICATION.md.

### RCA-054 follow-up — 2026-10-07 DP approach identity

Approach selection extends the same atomic-run contract: preparing another solution must
not replace source/type/complexity above a retained trace. Those fields now travel with
the committed executable and are checked after body decode. Approach and input share in
one URL write only after success; restoration executes before seeking; retry preserves its
original executable. Canonical demo structures are cleared for alternatives, not relabelled
as live state. Regression coverage is in `useProblemSession.approaches.test.jsx` and
`Approaches.integration.test.jsx`, with RED evidence and real-backend matrix in the DP plan.

### RCA-054 follow-up — 2026-10-08 isolated approach comparison

Comparison snapshots the displayed run's resolved input, not the draft or prepared approach.
Its explicit requests have independent generations/abort cleanup, strict returned problem,
approach and input checks, and per-side outcomes. It never writes the main run or URL; a
partial failure retains the successful side without claiming two completed answers.
Removing the post-decode generation guard makes both the retry-race and cleared-pending
tests fail. Native comparison navigation stays local, but Ctrl/Meta chords remain available
globally; the Ctrl+K regression failed before that modifier guard. A separate RED layout
guard prevents empty teaching wrappers from adding space to unrelated problems.

The D4 follow-up also found that the older input-comparison hook discarded truncation,
accepted empty/malformed responses, and did not check canonical response identity or the
submitted input echo. Its two results now commit as one problem/approach-keyed object,
with strict encoding/event validation and explicit cut-short notices. Omitted server
defaults are allowed; submitted fields must match. Comparison controls own unmodified
playback keys without swallowing Ctrl/Meta+K. Nine initial integrity cases, the cut-short
UI case and the main-playback keyboard case failed before these fixes. Four more RED
cases cover unknown encodings and malformed approach-comparison events. A workspace
retirement regression fails when the main-run comparison key is removed: old decoded
bodies must never land under a newly committed input. Close/new-run, StrictMode replay,
retired retries and post-decode cancellation are covered without weakening earlier tests.

### RCA-054 follow-up — 2026-10-09 committed comparison ownership and teaching

Retained callbacks must not start requests after unmount or retire a different current
problem/approach. Both comparison hooks now adopt owner identity in a layout effect,
not while rendering. Compare inputs also adopts its alternate-input snapshot only after
commit: three Suspense/startTransition regressions proved that a speculative render could
otherwise block the still-displayed problem's action or send its uncommitted input.
Six retained-callback/invalid-pair cases and all three concurrency cases were proved RED.

Both comparison paths reject non-string debug values rather than stringify malformed
answers/counters into apparent agreement (eight additional RED cases). Teaching is optional:
invalid metadata cannot crash an otherwise valid workspace or add a blank wrapper. Backend
definitions reject blank teaching text/notes and undeclared source anchors. Frontend notes
must be authored own properties; aliases of a source line cannot choose between conflicting
notes by map order. Unit/API/workspace regressions cover those seams, not just the records.

A real native-zoom keyboard journey caught focus loss from disabling Run comparison and
partial focus occlusion under the sticky rail. The busy button now remains focusable with
aria-disabled/aria-busy and guarded submission, and comparison controls have scroll clearance.
The browser failures were reproduced before the fixes; the busy/duplicate-request unit
regression was RED too. Zoom evidence uses a disposable Chromium extension's native tab zoom,
not CSS scaling; captures use the actual zoomed surface because CSS-sized clips cropped it.

### RCA-054 follow-up — 2026-10-03 re-audit R1/R2

- **Status:** Fixed and verified in the `fix/ui-revamp-reaudit` change set.
- **Symptoms:** source ArrowLeft/ArrowRight changed playback while reading long lines.
  If the default execution failed and a shared input was rejected or unreadable, notices
  claimed default input and playback at step 1 although there were no trace steps. An
  offline sample was also called default input despite its input being unknown.
- **Causes:** the source-owned key set omitted horizontal arrows. Link refusal used a
  binary retained-custom flag, so default, offline and absent runs all produced the same
  copy. The step-dropped branch did not inspect whether a run existed.
- **Fix:** preserve native horizontal source scrolling and stop propagation to playback;
  carry custom/default/offline/none state from the matching committed run into refusal
  notices; name absent-run step restoration explicitly. Analysis validation copy likewise
  checks whether there are steps before claiming a previous run.
- **Guard (RED first):** 11 workspace cases fail against `ea5e579`: both source arrows and
  unavailable-default link combinations, plus no-run Analysis validation. All pass after
  the fix. Full frontend: 616 tests. Forty Chromium checks verify native scrolling and
  truthful failure notices in both themes at desktop/phone widths using API fixtures.
- **Lesson:** absence of a custom submission does not prove a default execution exists;
  describe only the matching run that was actually committed.

### RCA-054 follow-up — 2026-10-07 native disclosure shortcut ownership

- **Symptoms:** Space on the phone Menu summary also toggled playback. End on an
  All algorithms link inside the open Menu sought to the final trace step.
- **Cause:** the global shortcut handler exempted native buttons from Space, but not
  summaries; disclosure navigation keys then bubbled to the document-level player.
- **Fix:** native summaries retain Space activation. Open disclosure menus stop
  navigation-key propagation without cancelling the browser's action; Escape closes
  the menu and returns focus to its summary. Native Tab is not trapped.
- **Guard (RED first):** the two native-disclosure cases in
  `ProblemWorkspace.test.jsx` fail before the fixes (End changed step 1 to step 6).
  Chromium checks native Space/open and Escape/focus in both themes at phone widths.
- **Lesson:** a native control owns its activation and navigation keys even when it
  is not represented by an ARIA composite-widget role.

### RCA-054 follow-up — 2026-12-07 suspended navigation leaked URL ownership

A pending React transition could render `useLatestSearchParams` for another pathname or
location state and then suspend. The visible page's retained search handler still used
refs updated during that uncommitted render: typing on `/library` could navigate to
`/other`, or copy the destination's state into its own search update. Committed-only
parameter adoption did not protect the separately published setter and state refs.

Publish both refs in the existing layout effect, before the location-identity early
return; include the router setter in its dependencies. Synchronous local query updates,
write tokens, bounded pending entries, external-navigation counting and unmount guards
remain unchanged. This repair retains Router 6.30.6 and its transition future flags;
the prepared Router 7 dependency migration is not part of this package.

Two controlled Suspense/startTransition regressions exercise same-path and cross-path
navigation, urgent successive typing, unrelated parameters, state/path ownership,
suspension release and actual external push/Back/Forward through retired write tokens.
The final tests fail against HEAD's old hook (2 failed, 5 passed: speculative state and
pathname assertions), then pass 7/7 after byte-exact restoration of the fix. All five
existing tests and their assertions remain. This is React/router regression proof,
not a new real-backend browser or public deployment certification.

## RCA-055 — Correct-looking traces with wrong answers, found by writing the problem statements

- **Discovered:** 2026-10-02, while writing own-words statements for every problem (#163, #164
  and the following batches). Each example's tracer output was checked against an independent
  reference: a hand calculation, a brute force, or a fuzzed reference implementation.
- **Status:** Fixed in this PR
- **Symptom:** ten tracers produced a well-formed, numbered, anchored, input-sensitive trace that
  ended on the wrong answer, or crashed on a valid edge of their own input space:
  - infix-to-postfix and infix-to-prefix treated `^` as left-associative: `A^B^C` gave `AB^C^` and
    `^^ABC`.
  - book-allocation answered 90 for 5 students and 4 books (correct: −1).
  - row-max-ones answered row 0 for an all-zero matrix (correct: −1).
  - lower-bound and upper-bound printed the letter `n` instead of the array length.
  - count-good-numbers swapped its two exponents, so every odd n was wrong (n = 1 gave 4).
  - max-product-subarray printed `-0`.
  - second-largest-element answered −1 for `[-1, -5]`.
  - leaders-in-array dropped an equal leader.
  - subset-sum, partition-equal, partition-min-diff and target-sum returned HTTP 500 on any 0 item.
- **Root cause:** no test asserted an answer. `TracerContractTest` proves a trace is structurally
  sound and responds to its input, and goldens pin the default run. Neither checks that the final
  value is correct, and every one of these lives off the default input. The DP crash was
  `Set.of(a, b)` with `a == b`: a zero item makes "skip" and "take" read the same cell.
- **Fix:** each tracer corrected in its displayed code and its `run()` together, with the
  narration corrected where it stated the rule backwards (count-good-numbers). second-largest-element
  now takes the problem's positive domain instead of letting its −1 sentinel collide with data, and
  book-allocation's alternate input exercises the new no-allocation branch.
- **Guard (RED first):** `TracerAnswerRegressionTest`, exact input → correct final value. 17 of its
  20 rows failed against the unfixed code. The other 3 are guards that left-associative operators
  and even n still work. `StatementContractTest` now pins another answer per statement example, so
  each statement added is a further correctness check, not just documentation.
- **Lesson:** a trace can be honest about *what it did* and still be wrong about *the answer*. A
  correctness check needs an oracle independent of the tracer; the statements now provide one per
  problem.

## RCA-056 — Legal DP inputs that never reached an answer, and constraints that were declared but not enforced

- **Discovered:** 2026-10-05, by an independent verification of all 56 DP problems. For each problem a reviewer wrote a brute-force reference from the problem definition (not from the tracer), checked every statement example and explanation (114), and compared the tracer with the reference on 60–80 random and edge-case valid inputs (about 5,000 runs).
- **Status:** Fixed in #204 and #205; examples strengthened in #206.
- **Symptom:** no tracer gave a wrong answer to an input its statement allows, and no example was wrong. But:
  - **13 problems accepted inputs whose trace exceeded the 2 MB response budget.** The run stopped, marked "cut short", before the answer step, so a learner who entered a legal input never saw the result. Examples: knapsack-01 with 8 items and capacity 30; partition-set-min-abs-diff on most allowed inputs; edit-distance at length 15.
  - **ninjas-training returned HTTP 500** for a grid narrower than 3 columns.
  - **knapsack-01 / unbounded-knapsack returned HTTP 500** for unequal weight/value lists, or silently dropped the extra values.
  - **coin-change-2 counted repeated coins as different coins:** `[2,2]`, amount 4 gave 3; the correct answer is 1.
  - **largest-divisible-subset returned `[2,2,4]`** as a "subset".
- **Root cause:**
  - **Budget.** Every step carries the whole DP table, and the number of steps grows with the number of cells, so the payload grows with cells². The input limits were per field, but the cost depends on their product (rows × sum + 1).
  - **Unenforced constraint.** `InputValidator` never implemented `minCols`. Ninjas-training and celebrity-problem declared it, and it was silently ignored.
  - **Missing rules.** The distinct-coins and distinct-values rules were never declared.
- **Fix:**
  - `DpTraceSupport.requireTableFits` refuses any input whose table would exceed 225 cells (15 × 15, measured as the largest that finishes). It is a field error that names the table and what to shrink. edit-distance and wildcard-matching are limited to length 14, print-lis to 22.
  - `minCols` is enforced.
  - Unequal knapsack lists are refused.
  - `distinct()` is declared for coin-change-2 and largest-divisible-subset.
- **Guard (RED first):**
  - `DpTableBudgetTest`: each problem's largest allowed input must finish with the brute-force answer, and one step over must be refused. All 13 over-limit rows were red.
  - `TracerAnswerRegressionTest.dpInputsOutsideTheProblemAreRefused` and `InputValidatorTest.rejectsTooNarrow`: red on the unfixed code.
- **Lesson:**
  - "Truncated, and says so" is honest, but it is not the same as usable: an input the editor accepts should be able to finish. Bound inputs by what they cost, and give the reader a field error rather than a run that cannot end.
  - A constraint a tracer *declares* is not a constraint the validator *enforces*. A declared but unknown key should be found by a test, not by a 500.

### RCA-056 follow-up — 2026-10-16 grid editor minimum columns

The API enforced minCols, but GridField's removal button and handler still stopped only
at one column. Ninja's Training could therefore be edited from its required three columns
to two and immediately rejected. The editor now reads the declared minimum for both
the disabled state and mutation guard. It does not silently repair an existing rejected
two-column draft: Add column remains an explicit action. Two new GridField tests fail
against the old editor (nine controls pass), then all eleven pass after the fix.

Zero-valued Training inputs also exposed misleading canonical narration: strict `> best`
left the predecessor activity at -1 when every candidate tied at zero. Selecting the first
real eligible predecessor before comparing later ones preserves answers, states, source
and positive-input goldens while eliminating the invented activity. The new backend
zero-score regression fails on the previous implementation; exhaustive binary-score
and seeded full-domain answer/source checks guard the affected algorithm family.

### RCA-056 follow-up — 2026-10-09 Frog Jump approach bounds

The first array-input approach rollout exposed a scalar-only comparison summary: it
read `min`/`max` but hid genuine `minLength`/`maxLength` and element-value bounds behind
generic copy. Two RED tests now protect collection ranges and zero bounds; the summary
uses only declared metadata. Backend refusals still preserve the whole rejected draft.
Frog Jump recursion is independently capped at length10:143 actual calls fit the existing
220-node renderer, while length11 would require232. Memoization retains length20 and
caches zero rather than treating it as unknown. Real API measurements and independent
path/source tests are recorded in the DP plan. Its dated continuation records the
completed local candidate browser gates; broader rollout/human acceptance remains open.

### Derived recursion viewport follow-up — 2026-10-09

Screenshot inspection of Frog Jump's largest memoized input found a populated SVG whose
top-left scroll viewport contained no visible calls. The root recenters over discovered
children; presence/count and page-overflow checks cannot detect that empty-looking view.
The renderer now anchors its horizontal viewport to the root as layout moves, preserving
manual pan offsets, vertical scroll and focus; a new run centers its own root. Container
resize is observed, with observer/listener cleanup. Four new geometry regressions proved
RED (direct completed-run seek, layout growth with manual pan, replacement run, resize/
cleanup). Browser gates now require an actually visible root for both advertised maxima,
not merely143/38 DOM nodes. Own-tree tracers retain their layout. No calls are fabricated
or omitted to fit the viewport; the large diagram still scrolls locally.

## RCA-057 — Real DP traces displayed placeholder Java instead of complete solutions

- **Discovered:** 2026-10-07, after the owner reported `solve(Object input)` calling
  `initialiseBaseCases`, `evaluateTransitionCandidates` and `extractAnswer`.
- **Status:** Fixed in the complete-DP-source repair package.
- **Scope:** all 431 live detail responses were scanned for that placeholder family;
  27 matched. This scan does not independently certify completeness of the other 404.
- **Root cause:** `RemainingDpTracer` supplied one shared sketch, with a second sketch
  for reconstruction. The real `run()` methods computed answers, but the source API
  returned inherited placeholder code. Anchor bounds/reachability and golden tests
  accepted the sketch: neither proved that displayed Java could compile or solve a case.
- **Fix:** each affected tracer loads its own complete, annotated Java 17 resource by
  ID, with no fallback. Both placeholder constants are deleted. Separate buy/sell,
  forward/reverse and palindrome/cuts phases now highlight their actual statements.
  Algorithm results, narration and snapshot data are unchanged.
- **Guard (RED first):** the initial 28 source-contract cases failed on the original
  implementation. The final 57 cases compile the exact displayed sources without app
  classes, execute default/alternate inputs and all 66 published examples, check typed
  input bindings and results, verify HTTP detail/full/delta source agreement, and check
  phase anchors. Registry-wide placeholder and resource-ownership guards prevent drift.
- **Lesson:** a correct trace with in-bounds highlights can still teach fabricated
  code. Displayed source needs its own executable contract, not just visual snapshots.

### RCA-057 follow-up — 2026-10-10 missing helpers outside the sketch family

The separate default-source inventory found 53 Java listings with omissions other than
platform node definitions. Correct traces and reachable anchors had not detected these:
Print LIS called undefined `collect`/`answer`, while other listings omitted `opener`,
`toArray`, `reverse` or `swap`. The sketch-signature guard was deliberately bounded and
could not establish completeness of unrelated sources.

The first five-listing repair supplies complete Java 17 resources for Print LIS, Balanced
Parentheses, Asteroid Collision, Next Permutation and Quick Sort, owned by their registered
`CompleteSourceTracer` family. Strict resource loading has no sketch fallback; only an
immutable source string is cached. Algorithms, limits, narration and trace state are
unchanged, including LIS ties, first-element Quick Sort pivots and survivor ordering.

`DisplayedCoreSolutionTest` compiles the exact API source without JDK import wrappers or
app helpers, executes typed inputs against traces and independent examples/edge cases,
checks resource ownership, phase statements and HTTP detail/full/delta delivery. Keeping
the old listings caused 12/17 cases to fail; the five HTTP identity cases passed because
identity alone does not prove completeness. Compiling unsorted-sort/reversed-survivor
mutants failed 2/2 additional selective probes, and were restored. The full 8,040-test
suite passes after reconciling the intentionally stale Print LIS inventory fingerprint.

Remaining: 48 other known helper/state/type failures, 77 authoritative platform contexts,
C++ labelling and semantic review of compiler successes. This is a bounded repair, not
all-source certification or implementation of additional DP forms.

### RCA-057 follow-up — 2026-10-10 complete parametric-search helpers

The next source-only batch repairs Book Allocation, Painter's Partition, Shipping Within
D Days and Minimum Days for Bouquets. Each now owns a standalone typed `Solution` with
the missing min/max/sum helpers. Tracer algorithms, validation caps and trace data remain
unchanged. The displayed midpoint uses the equivalent overflow-safe expression.

Four new tests failed against the old listings (21 cases total, four failures). The
expanded registry-derived contract passes29 cases: all nine core owners compile and
execute defaults, alternates and21 published examples, with exact HTTP source/anchor
delivery. Independent tests enumerate every cut pattern for selected short seeded
arrays and use interval DP for bouquets, not the tracer's greedy feasibility code.
Constant-answer and overlapping-bouquet mutations compiled but failed2/2 probes; restored.
The full backend passes8,052 tests with500 existing skips. Four parsed goldens change
only source/anchors/highlight lines. Forty-four other known non-platform omissions remain.

Candidate audits also found two separate accepted-input defects, deliberately excluded
from source-only certification: `smallest-divisor`, nums=[1,2], threshold=1 returns2
although no divisor is feasible; `matrix-median`, matrix=[[9,1,2]] returns9 instead of2.
The former statement requires threshold>=length but validation does not. The latter
does not enforce sorted rows, and its even default/lower-median behavior conflicts with
the authored odd-cell statement. Both were reproduced through TraceRunner and require
a separately tested input/content correction, not copying incorrect answers into source.

Visual inspection found another pre-existing honesty gap: `SearchSpaceCanvas.lastBounds`
skips steps that update only low or high. Book Allocation's final answer113 therefore
still draws answers[112,112] and probing112 after a low=113 update. This frontend correction
is pending separately; source-highlight/browser gates do not prove canvas-result semantics.

## RCA-058 — A bounded default-trace cache used unbounded caller encoding strings

- **Discovered:** 2026-10-07 while implementing the DP approach API (D1).
- **Symptom:** omitted encoding, `delta`, and `DELTA` produced the same response but
  occupied separate entries. Arbitrary `?encoding=...` values were also accepted as
  delta and became distinct lifetime cache keys, contrary to the documented two-encoding
  bound. Rate limiting slowed requests but did not bound accumulated keys.
- **Root cause:** the controller keyed by raw requested encoding while `TraceResponse`
  chose an effective encoding later. Validation and cache identity disagreed.
- **Fix:** resolve the registered approach and normalize supported encoding before
  lookup. Cache keys are typed `(problem, approach, effectiveEncoding)` records. Unknown
  encodings return a documented 400; no custom-input response enters this cache.
- **Guard (RED first):** `SolutionApproachesApiTest.encodingAliasesDoNotMultiplyDefaultCacheEntries`
  and `unsupportedEncodingIsRefusedBeforeCaching` failed on the prior code. Selected
  executable/cache separation is also checked with distinct registered test executables.
- **Lesson:** a cache is bounded by trusted identities only when those identities are
  validated and canonicalized before lookup, not after a value has been computed.

## RCA-059 — Saved-input controls escaped the workspace target and overflow gates

- **Discovered:** 2026-10-10 during the early cleanup's read-only preset check and the
  subsequent layout acceptance package. A one-letter preset's Load/Remove controls
  measured 23×36 and 24×36px. Opening Save input widened a 320px page by 153px and a 390px
  page by 83px. Keyboard focus used an outward ring clipped by the rounded preset group.
- **Root cause:** preset buttons retained leaf-specific36px styles instead of the shared
  44px floor. The nowrap save row contained an input with intrinsic width. The group
  clipped overflow, while the shared focus rule drew outside its children. Earlier
  editor parity checks used defaults without saved presets or the save form open.
- **Fix:** both preset actions use shared target, typography, meaningful border and ink
  tokens. The save row wraps and its input may shrink. A specific inset focus treatment
  remains inside the rounded group; the remove icon is decorative and16px.
- **Guard (RED first):** the two new InputPanel style guards fail on surgical regressions
  to the old target/wrapping rules; removing the inset treatment fails its guard.
  The keyboard-modality browser baseline reproduces the actual clipping, targets and
  form overflow across five widths/both themes. Final Chromium/Firefox journeys also
  measure populated presets, settled keyboard focus, long names and preserved drafts.
- **Lesson:** default-editor parity does not certify populated editor states. Measure
  the open save form and short/long saved names, and use keyboard modality plus settled
  paint for focus evidence; mouse-only programmatic focus is not that evidence.

## RCA-060 — Numeric input bounds did not establish algorithm preconditions

- **Discovered:** 2026-10-10 during the complete-source inventory; locally repaired on
  `fix/parametric-search-contracts`, publication pending.
- **Symptom:** Smallest Divisor accepted nums=[1,2],threshold=1 and returned2 even though
  no divisor can make two positive ceiling terms sum to1. Matrix Median accepted
  unsorted [[9,1,2]] and returned9 rather than2. Its existing even default also conflicted
  with an odd-only authored statement, despite intentionally selecting the lower median.
- **Cause:** generic size/value validation cannot prove cross-field feasibility or sorted
  rows. The tracer assumed those algorithm preconditions without checking them. Compiling
  an incomplete displayed listing would not catch either accepted-input defect.
- **Fix:** reject impossible thresholds and unsorted rows before emitting steps, with
  field-specific400 errors. Preserve valid even grids, explicitly labelled as a lower-median
  visualizer extension—not an arithmetic average. Complete both exact standalone sources
  with real helpers and equivalent guards; do not sort or substitute user input.
- **Guards:** input/HTTP/help regressions and independent displayed-source oracles fail on
  the original implementation (9 failures in10 selected cases). The compiling constant
  divisor and upper-median mutations fail2/2. Both mutations were restored. The corrected
  validators exposed invalid synthetic growth fixtures; adapt those fixtures to valid
  thresholds/sorted rows, retaining all growth assertions and the existing skip count.
- **Lesson:** certify algorithm preconditions at the accepted-input boundary, and compare
  displayed code with independent answers. A successful default trace is not that proof.

## RCA-061 — Delta-only search bounds left a completed run showing its prior probe

- **Discovered:** 2026-10-10 by visual inspection of Book Allocation's final answer113.
  Locally repaired on `fix/parametric-search-contracts`, publication pending.
- **Symptom:** the canvas still showed answers[112,112]/probing112 after the low-only113
  update and done step. Feasibility scans also kept the preceding probe's input highlights.
- **Cause:** the canvas correctly carries a whole paired snapshot rather than merging
  unrelated bounds (RCA-036), but tracers emitted only changed halves. It also preferred
  the carried snapshot's cells over the current cells, accepted null/blank bounds as0,
  and treated metadata named m (students/exponent) as a midpoint.
- **Fix:** the five complete-source minimum-feasible searches emit paired actual low/high
  on every search step; mid exists only during probes/scans and disappears after updates.
  Done carries the actual exhausted interval. Impossible early exits invent no interval.
  The canvas validates complete alias pairs, prefers current input cells, excludes m,
  draws zero candidates without a live marker and displays only an explicit current answer.
  Neither last-step position nor intermediate ans is evidence of completion.
- **Guards:** snapshot RED16 cases/14 failures; impossible alternates already passed.
  Canvas RED26 cases/11 failures. Final snapshot20 and canvas26 cases pass; additional
  truncated-workspace coverage preserves the existing unfinished/watched rules. Deliberate
  stale-highlight and ans-as-result mutations fail individually, then are restored.
  Parsed goldens permit only declared paired-bound/source changes and reject a resolved-
  input mutation. Existing numeric bounds, narration, answers and structures stay identical.
- **Scope:** five owners receive full per-step snapshots, not all27 SearchSpace owners.
  Silent commentary still carries one coherent pair; no cross-step variable-map folding,
  description parsing or fabricated terminal interval was introduced.

## RCA-062 — Preparing an approach replaced an untouched draft with different defaults

- **Discovered:** 2026-10-10 during the owner-requested five-problem DP rollout, before publication.
- **Symptom:** LIS's canonical eight-element example became the recursive approach's six-element default on selection, without an explicit edit or run. Edited/shared drafts were unaffected, hiding the defect in earlier pilots whose defaults matched.
- **Cause:** `useInputDraft` correctly derives defaults until an edit exists, but `selectApproach` changed the schema without first snapshotting the visible values. The draft then followed the new schema's defaults.
- **Fix:** selecting a recognized approach freezes the current draft before adopting its spec. A functional state update retains any already queued same-tick edit instead of overwriting it with stale rendered defaults. New limits still appear, and oversized input is refused; only an explicit Restore defaults action replaces the values with the newly selected defaults. The prior execution and URL remain unchanged until success.
- **Guard:** the untouched-draft regression in `useProblemSession.approaches.test.jsx` fails before the fix. Real-backend LIS default journeys at all five widths/both themes keep all eight values, return400 for recursion, retain the old share link and focus the error summary. Final browser manifests are under `dp-approaches/requested-five/`; unpublished/partial probes are not acceptance evidence.
- **Lesson:** preservation tests must cover untouched derived defaults as well as edited drafts. Approach-specific defaults may legitimately differ; selecting one is not authorization to replace the user's visible input.

### RCA-062 usability follow-up — 2026-10-12 preserved input needs an actionable limit explanation

The owner encountered LIS's intended400 when its untouched eight-value tabulation
example was run as recursion (maximum6). The preserved-run semantics were correct,
but the selector gave no immediate explanation, and Code/Analysis said only that some
fields were rejected. The local follow-up displays declared size/value mismatches,
offers Adjust input and an explicit Replace input with this approach's example action,
and renders the server's exact field messages outside Playground. Replacement edits
only; it pauses, returns focus to the editor, and never executes or shares by itself.
Bounds, algorithms, defaults, prior-run retention and success-only sharing are unchanged.

Seven final UI regressions fail against the merged baseline `b3a3497`;the22 pre-existing
approach integration cases still pass there. Helper tests cover genuine field types,
zero/null/absent bounds and no mutation; a parallel review caught an initial fabricated
GRID type and it was corrected to INT_GRID before final verification. Initial tests with
missing jest-dom setup are excluded from proof. The final local evidence and release
limits are recorded in the implementation log; this is not a second backend validator
or a promise that a draft without size/value warnings passes grammar/joint constraints.

## RCA-063 — Rejected-input identity and rendering assumed the current draft was validated

- **Discovered:** 2026-10-12 during the preserved-input recovery follow-up; local fix on
  `fix/approach-input-guidance`, publication awaiting approval.
- **Symptoms:** a late400 or explicit example replacement could leave old field errors
  attached to different input/an executable. Editing back to an old rejected value or
  remounting the editor could steal focus. Focus mode hid field-specific recovery.
  Partial shared input seeded before its spec omitted authoritative defaults. Rejected
  mixed-row grids could crash both their details summary and editor; empty grids silently
  became [[0]], misrepresenting the caller's rejected input.
- **Causes:** errors lacked a submitted-input/executable identity; focus was tied to a
  changing field-error object and editor lifetime rather than a newly observed submission.
  Draft derivation treated any stored partial input as complete. Summary/grid rendering
  assumed server-validated array rows even though shared input may be malformed.
- **Fix:** snapshot each rejection atomically; expose field errors only to its matching
  draft/executable and keep a separate labelled past-attempt notice otherwise. Track error
  focus at workspace lifetime, show recovery in Focus, and reveal the editor before focusing.
  Fill only omitted draft fields from authoritative defaults and freeze visible defaults
  on preparation without dropping queued edits. Render captured rejection as exact JSON;
  unsupported grid shapes remain raw input until explicit default restoration.
- **RED guards:**5 validation-identity failures on the pre-extension code;4 partial-default
  failures;2 malformed-JSON failures;1 focused mutation of submission identity;2 editor
  remount/Focus failures;5 invalid-grid cases fail on the merged GridField while its4
  existing cases pass. Stages overlap, so counts are not added. All mutations restored.
  Final853 frontend tests and36 real-backend Chromium/Firefox rows pass, including genuine
  delayed400 responses and null/numeric shared grid rows. Backend/dependencies unchanged.
- **Lesson:** validation belongs to the submitted input, not whatever is currently edited.
  A closed disclosure still renders its children. Never apply validated-data formatters to
  rejected shared input, fabricate replacement values, or treat editor remount as a new error.

### RCA-057 follow-up — 2026-10-13 complete string reversal and rolling-hash sources

Reverse Every Word called an absent `reverse` helper. Rabin–Karp called absent `hash`
and `roll` helpers, formed an out-of-range first substring for a longer pattern, and
unconditionally rolled beyond its final window. Adding only a class/JDK-import wrapper
to either original listing still fails Java17 compilation. Their live tracers already
handled these inputs correctly; this is a displayed-source defect, not a new algorithm.

The local source-only package moves just those owners to the existing strict core-source
resource family, retaining explicit String type and unchanged runtime/spec/alternate
behavior. Reverse preserves every space and includes its actual swap helper. Rabin–Karp
uses the genuine BASE256/MOD101 hash, exact collision verification, negative-remainder
normalization, safe first-window initialization and a guarded final roll. Its existing
window marker now points at the window-bound loop, which also truthfully explains a
longer-pattern no-window decision without adding an unreachable anchor.

Two new source tests fail against the original listings. Independently compiled sources
are compared with exhaustive token-reversal and naive-match oracles; compiled hash values
and emitted window hashes are checked against expanded polynomial arithmetic. Compiling
no-op reversal, hash-only matches and zero-hash-helper mutations all fail their selected
regressions, then are restored. Declared/runtime return-type guards catch three further
compiling mutants with numeric strings or incorrect result declarations. All six are
restored. Source ownership, typed fields, published examples and HTTP detail/full/delta
delivery remain registry-derived. Exactly two parsed goldens
change only code/anchors/highlight lines. Final counts, completed browser manifests,
excluded compilation attempts and publication limits are recorded in the batch3 evidence.

This does not repair pre-existing canonical complexity metadata: Rabin–Karp receives
graph-traversal metadata from AdvancedGraphService, and Reverse Every Word's StringService
template incorrectly claims constant auxiliary space. Correct provider-owned authored
values before canonical approach snapshots in a separate tested package. Default source
compilation and source/trace agreement are not catalogue-wide metadata certification.

## RCA-064 — A character whitelist was mistaken for valid expression grammar

- **Discovered:** 2026-10-14, while following up the incomplete-source inventory.
- **Status:** Local fix on `fix/infix-source-validation`; publication tracked separately.
- **Symptom:** both infix converters accepted `(A+B`, `A+B)`, `A++B`, `AB` and `()` and
  returned HTTP200, `truncated:false` and completion narration. Postfix could include a
  literal unmatched `(` or an empty answer. The input contained allowed characters but
  was not an expression under either problem's authored binary-operator statement.
  The displayed code also omitted precedence helpers; Prefix omitted reverse-and-swap.
  Review also found Prefix's equal-exponent pop narrated as `3 < 3` although its answer
  was correct; that custom-run explanation now names reversed-scan associativity.
- **Root cause:** the input spec restricted alphabet/length only. Correct conversion on
  valid defaults, associativity regressions and anchor reachability did not establish
  the precondition on arbitrary accepted input. The generic Randomize path generated
  lowercase strings even for these uppercase-only expression fields.
- **Fix:** each spec declares `requireInfixExpression`; InputValidator checks operand/
  operator order and balanced nonempty groups before source parsing or trace execution.
  Field errors name `expression`. Served help explicitly excludes unary operators,
  spaces and implicit multiplication. Exact standalone sources include the real helpers
  and their own grammar guards. Only flagged frontend string fields use the bounded
  infix randomizer; Randomize remains a draft edit, not a run or share operation.
- **Guard (RED first):** all39 initial selected source/grammar/API/spec cases fail on the
  old implementation. Each final source is independently compiled and checked against
  recursive-descent trees on233 valid expressions, and refuses4,673 invalid expressions
  alongside the shared validator. Disabling shared validation fails36/38 selected checks;
  flipped source associativity and removed source guards each fail2/2. Four frontend
  guards fail when the generator branch is disabled. All mutations restored before
  final suites. The separate narration regression is RED on the old message, classified
  by the actual incoming highlighted operator, not just the popped symbol. See
  `docs/ui-revamp/evidence/source-code/infix-contracts/` for completed
  acceptance evidence and excluded attempts; staged proof counts overlap.
- **Lesson:** allowed characters are not a valid program. Enforce declared grammatical
  preconditions at the trust boundary, and make input-generating controls honor them.
  Exact displayed-source execution is a separate contract from a correct animation.

### RCA-064 follow-up — 2026-10-21 Randomize ignores paired-array contracts (partially fixed)

Read-only capacity-family preflight reproduces a pre-existing input UX defect on the
unchanged frontend and canonical Knapsack spec. Calling randomizeInput with RNG sequence
[0.125,0.1,0.1,0.25,0.3,0.4,0.5,0] produces weights=[3,3], values=[31,41,51], capacity=1.
Every field satisfies its own bounds, but the paired lengths differ. Both Knapsack
tracers correctly reject unequal lists; this is a generated-invalid-draft problem,
not a false success or permission to ignore/drop extra values. Joint visualizer budgets
can likewise be violated by independently generated field sizes.

At that preflight the generic generator consulted only individual InputFields; the shared
InputSpec did not declare these cross-field relationships in machine-readable form. Do not infer them
from problem IDs, label/help prose, silently repair a user's submitted draft, or shrink
the canonical input domain to make Randomize pass. A separately scoped fix should expose
and validate declared map-level relationships/budgets, then have Randomize honor them.
Prove the generated-input contract RED against the current generator, retain draft-only
Randomize semantics, and test server acceptance, paired index order, deterministic RNG,
joint budgets and real editor/run/error recovery. No fix/permanent RED guard was claimed
at that preflight. D6 input-generation work remains open; the capacity batch preserves truthful400s.

The2026-10-28 pairing package declares immutable equalLengthGroups for three canonical
Knapsack owners and four capacity approaches. Shared validation rejects unequal normalized
lists before execution; the generator chooses one length from their intersected bounds,
then each field's own values in order. Manual drafts are never truncated/padded/sorted
to satisfy the relation. Existing values/weights error paths and per-field domains remain.
Empty metadata is omitted for other owners; budget copies preserve the relation. Raw
length metadata is validated exactly before numeric narrowing so Java and JSON cannot
disagree about malformed bounds. RED:7/10 backend cases,29/68 generator cases, plus an
independent metadata-bound RED. Removing group handling also breaks the actual editor
test; the generator is restored byte-for-byte afterward. Final evidence is recorded in
`evidence/paired-input/VERIFICATION.md`.

Pairing/echo fixes merge in #238 / `6548b87` at19:27:57Z after push/PR CI40754015496/
40754229303; post-merge CI40754541772 passes. At that merge checkpoint table/call-budget
generation remained open for the next separate package from fetched merged main.

This closes only unequal-length generation for those owners. Canonical225-cell, memo80-cell
and recursion220-call refusals remain unchanged; some paired samples can still exceed
them. Meeting end/start ordering, platform pairs, graph relations and other catalogue
constraints are not inferred or certified. Do not claim Randomize always produces a
runnable input, or D6 completion, from this package.

### RCA-064 follow-up — 2026-10-28 Knapsack work-limit generation

The subsequent package declares and centrally validates the unchanged225-cell canonical,
80-cell memo and220-call recursion guards for both Knapsack DP owners. A bounded iterative
counter measures the uncached tree, including base calls, without computing answers or
emitting events. For fixed positive weights the count is monotone in capacity; the generic
generator samples ordered pairs first, then a feasible capacity within the original1–30
domain. Cheap8-weight20/capacity30 recursion remains accepted (45/53 calls), instead of
being incorrectly restricted by memo/table dimensions. Other owners keep their existing guards.

Backend RED7/8 and generator RED37/112 are recorded; the final101 focused backend cases
pass. Independent review adds and proves a missing-declared-minLength regression. Full
backend8,351 cases/500 unchanged skips, frontend992 tests/89 files,432 unchanged goldens,
build/startup,60 real API executions and24 engine journeys pass. A mislabeled seeded test
matrix is corrected to actual80/220 policies after the full frontend run; corrected112
targeted cases pass and fresh exact-head full CI is required before merge. No production
change is needed for that fixture correction. All8 screenshots are inspected; source,
accepted trace data, defaults/domains and budgets are preserved.

This resolves generated Knapsack table/tree overflow for the current six declarations;
it does not certify coins/subsets/parity-derived targets, meeting semantics or every future
work-limit schema. `evidence/knapsack-work-limits/VERIFICATION.md` records artifact identities,
measurements, preserved failure keys and scope. The owner requests current publication and
then a stop to new changes; broader D6 and release gates remain open.

### RCA-064 follow-up — 2026-11-19 coin/subset limits and distinct sampling

The owner resumed work after #239. Four direct amount/target table owners and their
memo forms still enforced visualization budgets only inside run(), so Randomize could
not see those bounds. Both coin recursions use exactly the existing reusable skip/take
call shape. The declarations now expose the unchanged225/80-cell and220-call limits
at the shared input boundary. Equal-partition's parity shortcut and derived table guard
remain local; attaching an unconditional table rule there would reject valid fast answers.

Coin Change II also declares distinct denominations. The old generic list generator
retried duplicate draws20 times and then emitted the duplicate anyway. A repeated high
RNG value produced eight25s, which the unchanged server correctly refused. Sparse
sampling without replacement fixes generation without sorting unless requested, inventing
fallback values, changing manual drafts, or shrinking validation bounds. Generated
lengths intersect numeric cardinality and joint length bounds. The separate sparse-tree
path is preserved.

Initial regressions:20/41 backend checks fail (all10 served declarations and all10
shared-boundary refusals);21 existing behavior controls pass. The distinct generator's
initial21 cases fail19 with2 controls. Additional targeted regressions catch empty-only
and missing-maximum length handling before final verification. The package's
`evidence/coin-subset-work-limits/VERIFICATION.md` records final gates and exclusions.
No broad D6, derived-budget, source, human, performance or release gate is closed by
these ten existing contracts.

### RCA-056 follow-up — Phone Combinations budget/source/result contract

Read-only candidate preflight finds another accepted input that cannot finish:
`letter-combinations-phone`, `digits="777777"`, passes the declared1–6/[2-9] spec but
stops at2,367 steps/2 MB after1,014 of4,096 expected captures, without the final count.
The response honestly says `truncated:true`; this is a usability/input-budget gap, not
a falsely completed answer. `77777` finishes1,024 captures in2,389 steps; `222222`
finishes729 in1,822. A fix must measure worst-case branching, not blindly raise global
budgets. Preserve rejected drafts/prior runs and disclose any visualizer-specific bound.

Implementation on `fix/phone-combinations-contract` (2026-10-28) preserves the1–6 domain
and measures full shape cost before the first event, using the emitter's unchanged byte
accounting. Order matters:222227 completes972 results, but722222 has more intermediate
events and is refused before emitting. This does not impose a blanket five-digit input cap
or increase global budgets. A shared mutable path supports honest O(N) auxiliary space;
time is O(N*P), with O(N*P) returned output storage. Complete standalone Java includes
KEYPAD, actual completed results accompany the count, and authored examples agree.

Generic generator hints alphabet/randomMaxLength yield valid2–9 samples of up to five
digits without changing validation limits. The recursion strip now displays the supplied
character label, retaining genuine numeric values when no label exists. Analysis retains
the complete result list behind its existing full-value disclosure; the220-node diagram
limit remains explicitly distinct from execution completion.

RED guards: backend8 failures/1 missing-statement error/1 control; generator19 failures,
18 controls; character rendering2 failures/1 numeric control. Source-return and omitted
call-stack-cost mutations fail2/2 and are restored. Final backend8,324 cases/500 unchanged
skips, frontend915 tests/86 files, build,432 regenerated goldens and launcher cleanup pass.
Only the Phone golden changes: source/line anchors and actual final results; all22 default
events, path/capture data and descriptions are preserved. Real API18 requests pass, with
largest measured full1,797,480 bytes under the unchanged2MB budget. Final26 Chromium/
Firefox journeys,4 visual rows/eight inspected screenshots and4 computed-contrast rows
pass against one frozen JAR/source/assets set. Merged in #236 / `eae15a4` at18:33:15Z;
exact-head push/PR CI40745695300/40745711138 and post-merge CI40746203161 pass. Bounded
public API checks confirm complete source, default nine results and an unsafe-input400.
No broad
project, real-device, screen-reader, performance or public rollout closure is claimed.

## RCA-065 — Fixed real-number search iterations overstated answer precision

- **Discovered:** 2026-10-14, read-only next-source preflight.
- **Status:** Fixed and merged in #235 / `00ffc24` on2026-10-28; exact-head push/PR
  CI40734687948/40734704437 and post-merge CI40735187978 pass. Bounded public source,
  default202-step answer4.00000 and custom122-step answer333.33333 checks pass; this is
  not all-input/public-browser or exact deployed-binary certification.
- **Symptom:** Gas Stations accepts `stations=[0,1000], k=2` and reports `333.34351`.
  The exact optimum is1000/3; reported two decimals333.34 differ from333.33, contradicting
  the authored statement's “exact to two decimal places” claim. `[0,999], k=2` reports
  333.01016 instead of333; `[0,100,500,1000], k=5` reports133.34656 instead of400/3.
- **Root cause:**15 halvings leave a possible interval width of1000/2^15 (~0.03052)
  at the declared coordinate cap. Printing five decimals is not five-decimal accuracy.
- **Fix:** runtime and complete standalone Java use40 halvings: initial width<=1000
  leaves width<1e-9. Five-decimal output uses Locale.ROOT. Every event carries its actual
  paired raw bounds, width and explicit continuous domain; decisions/done clear the probe.
  The canvas uses high−low for continuous width, keeps legacy discrete inclusive counts,
  and refuses unknown domains. Statement examples and owner metadata now agree with the
  actual source/runtime. Existing input limits and global trace budgets are unchanged.
- **RED-first guards:** GasStationsPrecisionTest initially fails8/10, with input/budget
  controls passing. Exact rational feasibility independently checks280 small/seeded traced
  cases and51,011 compiled-source entries (including repeats;50,000 cover every permitted
  two-station gap/K pair). The new continuous canvas suite initially fails13/15, then all
  41 new/existing canvas cases pass. Mutating source return to high+1, removing the raw high
  snapshot, and reverting runtime to15 halvings each causes the intended guard to fail;
  all mutations are restored. Core resource ownership now checks actual registered source
  identity, retaining reverse coverage through CompleteSourceTracer's final resource path.
- **Verification:** full backend8,311 cases/0 failures/errors/500 unchanged skips; normal
  frontend891 tests/85 files; build and launcher cleanup pass. Real full/delta API checks
  agree on eight authored scenarios plus four refusals. Both maximum-sized examples finish
  in642 steps; the largest measured full response is664,165 bytes under the existing2MB
  budget. Evidence and bounded browser results live in `docs/ui-revamp/evidence/gas-precision/`.
  This closes this owner's known precision/source defect, not catalogue-wide algorithm,
  accessibility, real-device, performance or release acceptance.
- **Lesson:** formatting precision is not an accuracy guarantee. Prove the bracket and
  rounding against an independent oracle, then verify the served source, metadata, budgets
  and canvas semantics together.

## RCA-066 — Out-of-range numbers became different successful inputs

- **Discovered:** 2026-10-14, read-only InputValidator and real API/browser preflight.
- **Status:** Fixed and merged in #227 / `e65cc95` after branch/PR/post-merge CI passed.
  Verification is recorded in the dated implementation log. The infix package did not
  change these paths; public whole-catalogue deployment is not certified by the merge.
- **Symptom:** `count-good-numbers` with JSON `n=4294967297`, `-4294967295`, or
  `340282366920938463463374607431768211457` returns200, `resolvedInput.n=1`, answer5.
  Arrays, grids, trees and linked lists exhibit the same wrap. Graph payload numeric
  conversion correctly refuses overflow, but a graph's scalar `start=4294967296` still
  becomes0. Nine of ten targeted requests accept a different value instead of400.
- **Real UI:** the number control is natively invalid, but Run is server-authoritative.
  It succeeds with draft/share input4294967297, while “Input used” and the trace show1,
  with no field error. This is not a frontend atomic-session race: the server silently
  changed the requested integer before validating it.
- **Root cause:** `checkInt`, `checkIntArray` (also list/tree) and `checkGrid` call
  `Number.intValue()` before checking declared bounds. Long/BigInteger overflow wraps.
  The checked `graphInteger` path demonstrates the missing precondition elsewhere.
- **Required fix:** validate exact representability before narrowing at the shared
  trust boundary. Retain whole-number/type rules, position numbering, null tree slots,
  all declared bounds and collection semantics. A client-only fix is insufficient.
- **Guard originally required:** RED-first unit and real HTTP cases for positive/negative
  Long and BigInteger overflow across all affected field types;32-bit boundary/control
  values where allowed; existing Graph refusal;400 with no trace; a browser rejected-run
  preserving prior result/step/link and focusing its field error. At discovery no fix or
  permanent test existed; the implementation below now supplies them. Inventory finds478 numeric field
  declarations across340 problems using these paths; this is structural exposure, not
  proof that every endpoint/input was individually reproduced.
- **Evidence:** `infix-contracts/numeric-boundary-preflight.json`,
  `numeric-boundary-browser.json`/PNG and `numeric-field-inventory.json`.

### RCA-066 implementation

Scalar, array/list/tree and grid values now use the same exact conversion as graph
payloads before declared bounds. BigInteger uses intValueExact; other integral JSON
numbers must fit signed32-bit before narrowing. Floating/decimal values are refused,
not truncated. Tree nulls, existing type-error wording, position/row numbering and
all subsequent schema constraints are retained. No frontend-only suppression or cap change.

ExactIntegerValidationTest covers all five kinds, positive/negative Long/BigInteger
overflow, valid32-bit edges, primitive wrappers, decimals, null slots and aggregation.
ExactIntegerHttpTest exercises six real scalar/collection endpoints in both encodings,
with the existing checked graph-payload path as control. The initial19-case suite
fails14 cases on merged #226; the five valid-boundary controls already pass.
The real browser rejection journey checks previous input/source/step/link identity,
retained rejected draft and summary focus. This is a shared-boundary fix, not a claim
that all340 structurally exposed endpoints were individually exercised.

## RCA-067 — Correct DP totals paired with incorrect predecessor/counting explanations

- **Discovered:**2026-10-16, read-only preflight of the next grid recurrence package.
- **Status:** Partially fixed locally in the following Falling Path/Triangle package:
  the one-column narration guard was RED before its correction. It now covers1×1,
  R×1,1×C and edge/interior predecessor counts/read coordinates. Full verification passes:
  8,246 backend cases/500 unchanged skips, unchanged432 goldens, real HTTP one-column
  checks and100 browser journeys. Publication is pending separate approval.
  The separate square-counting explanation remains OPEN;
  neither issue was changed by the preceding merged House/Training/Obstacle package.
- **Falling path:** `MinimumFallingPathSumTracer.java:136` chooses a three-predecessor
  explanation, otherwise assumes two predecessors at either edge. A one-column matrix
  has only ONE predecessor. Real HTTP full trace for matrix[[2],[3]] returns200, complete
  answer5 and candidates1, yet says it read two cells including upper-right. The numeric
  execution and DP payload are correct; the narration describes a nonexistent cell.
- **Square counting:** `CountSquareSubmatricesTracer.java:99` adds side-length s to total,
  then claims every smaller square at that endpoint was counted earlier. For an all-ones
  2×2 grid, the last cell contributes2 and total becomes5. Both its1×1 and2×2 ending
  squares are counted NOW; only the other three endpoints'1×1 squares were counted earlier.
  Real HTTP confirms those values and the contradictory sentence. The answer is correct.
- **Root cause:** explanations encoded a common-shape assumption or copied an intuitive
  story instead of stating the actual eligible predecessors/current contribution.
- **Required fix/guard:** establish RED before changing code. Falling-path cases must
  cover1×1,R×1,1×C and both edges/interior, comparing narrated valid predecessors with
  real candidates/read coordinates. Count-squares cases must assert the contribution
  means one square of each size1..s ending HERE, plus independent totals on all-zero,
  single-cell,2×2 ones and asymmetric grids. Regenerate and read affected goldens; keep
  correct answers, actual source and input semantics unchanged.
- **Separate integration prerequisite:** the square tracer currently reports final total,
  not answer. This is not a fabricated/wrong total, but future approach comparison needs
  an explicit backend answer field; do not guess it in the frontend or mark an absent
  recorded answer as a successful comparison.

## RCA-068 — HTTP fixtures consumed a shared production rate-limit bucket

- **Discovered:**2026-10-16, #229 push CI38940505920. PR CI passed on the same head,
  but the fast push run reported two HttpCachingTest failures with429 responses.
- **Root cause:** the new approach boundary POST requests used MockMvc's default
  client address. Spring's shared test context retained that client's normal60/minute
  bucket, so unrelated caching requests could run out of tokens. Slower local runs
  replenish enough tokens to hide this order/runtime-dependent fixture pollution.
- **Fix:** each new boundary scenario uses its own problem+approach client identity,
  matching the existing discovery/encoding fixtures. No production limiter, cache,
  runtime, dependency or global test cap is changed; assertions are not weakened.
- **Guard (RED first):** each boundary case now asserts the request's actual isolated
  client identity. All three parametrized cases fail against the old default-address
  request, independent of token timing; the scoped request must satisfy the assertion
  and still return field-level400 with no trace. Full suites and both CI events are
  repeated before merge. This also constrains future approach HTTP fixtures.

## RCA-069 — Text alternative called permanently excluded DP cells unknown

- **Discovered:**2026-10-18, current-batch review before publishing Falling Path/Triangle.
- **Status:** Fixed and merged as #230 / `e35dd35` on2026-10-18 after explicit approval;
  exact-head and post-merge CI pass. CI normal frontend command passes863/863 tests.
- **Symptom:** Triangle's actual table has #/void padding and its new memo caption correctly
  explains exclusion. StepStateSummary nevertheless calls every void cell unknown. A
  screen-reader user receives a contradictory account, in both recursive memo and existing
  tabulation. Canonical obstacle tables share the same #/void contract.
- **Root cause:** the text alternative reduced the table's state/value pair to state alone.
  Automated visual/domain-caption/cell-count checks did not inspect that text alternative.
- **Fix:** recognise the existing # PLUS void contract as excluded (#), without problem-ID
  inference or a new payload state. Unknown dots remain unknown; known zero/-1 stay actual
  known/read values; a literal # with a known state is not inferred to be excluded. Actual
  table-cell accessible names distinguish #/void as excluded and dot/void as unknown,
  preserving CSS/glyphs and the other existing state/value labels.
- **Guard (RED first):** two rendered StepStateSummary cases, using the actual RecursionTree
  and DpTable wire types, fail on the previous summary with eight existing controls passing.
  All ten pass after the fix. A cell-label guard fails before its correction with13
  existing controls passing; all24 targeted tests across both components pass afterward.
  The real shape probe now compares excluded/unknown counts
  in the workspace text alternative with actual step cells, both after shared-step
  restoration and at the final step. The final audit requires that proof on every memo/
  canonical shape row, together with exact per-cell accessible names from the payload.
  Broader real-screen-reader acceptance remains open.
- **Verification:**8246 backend cases/500 unchanged skips;432 unchanged golden cases;
  863 frontend tests across83 files with one worker and unchanged assertion/time limits;
  fresh build and100 repeated current-bundle browser journeys. Twelve actual table-shape
  rows prove both text alternatives. Source/package/assets audit passes2026-10-18.
  Default-worker timing/setup failures and fixture adjustments are explicitly recorded
  in the implementation log/verification.json, not counted as passing runs.

## RCA-070 — A small memo table still exhausted the response-copy budget

- **Discovered:**2026-10-18, subset-family pre-publication stress verification.
- **Status:** Fixed, verified and merged in subset-family #231 / `435c362` on2026-10-21;
  final exact-head checks and post-merge main CI39656155506 pass.
- **Symptom:** Subset Sum memoization on nums=[0,0,0,0,0,0,1,4,2,1], target=8
  has only99 allocated cells and139 calls, below the renderer's220-node cap, but
  stops at477 steps under the existing2000-KB estimated-response budget. The HTTP
  body is1,874,480 bytes and truncated=true, with no completed answer.
- **Root cause:** the provisional100-cell cap was copied from another recurrence
  without a sufficiently dense skip/take/cache-hit witness. Each event copies the
  memo table; call count or table size alone does not establish response safety.
- **Fix:** preserve max length10 and numeric domains, but refuse joint memo tables
  above80 cells before allocating/emitting. No target clipping, input repair,
  source substitution, global-budget increase, or relaxation of truncation honesty.
  Six-item recursion and the canonical225-cell table guard remain unchanged.
- **Guard (RED first):** three real-run assertions fail against the100-cell code
  because the dense inputs return instead of being rejected. The final guards also
  check HTTP400 with nums field errors and no steps at81 cells and on the99-cell
  counterexample; dense80-cell and ten-item controls must complete. The preliminary
  API/browser sweep is excluded and repeated against the final package.

## RCA-071 — SPA fallback masked an unavailable analytics script as successful HTML

- **Discovered:**2026-10-27, during the owner's Vercel Analytics setup request.
- **Status:** Reserved-route repair merged/deployed in #234 / `3399213`.
  Production script delivery is verified. Normal visitor collection and authenticated
  dashboard totals remain unconfirmed; the served SDK deliberately excludes automated
  browsers, so headless visits do not establish collection or live-payload redaction.
- **Symptom:** the existing Analytics React component requests
  `/_vercel/insights/script.js`, which returns HTTP200 with `text/html` and the app's
  index page. A real Chromium visit throws `Unexpected token '<'`. The Speed Insights
  script returns JavaScript, so routing alone does not prove why Analytics is unavailable.
- **Cause established:** the broad SPA fallback matches Vercel's reserved paths and
  converts an absent platform endpoint into a misleading HTML success. Project-level
  Web Analytics enablement/generated-route availability is a separate unverified seam.
- **Repair:** keep the existing pinned SDK, production-only React mount and URL redaction;
  exclude the exact `/_vercel` segment and descendants from the SPA fallback. Preserve
  API proxy routing, ordinary problem deep links and similarly named normal routes.
- **Guard:** six reserved-endpoint cases fail before the rewrite change, while seven
  SPA/API controls pass; all13 routing cases plus3 existing redaction cases pass after.
  A deployment check must verify JavaScript content and actual collection requests,
  not merely HTTP200 or the component's presence. Dashboard totals need authenticated
  confirmation. Evidence: `docs/ui-revamp/evidence/analytics/before.json`.
- **Lesson:** SPA fallbacks must not impersonate platform endpoints; SDK installation,
  feature activation, script delivery and event collection are distinct requirements.

## RCA-072 — Recursive path labels used transport numbers and fill-only ink

- **Discovered:**2026-10-28 during Phone Combinations source/results work and visual review.
- **Symptom:** the path for a captured word displays97 instead of the supplied label a.
  Plain path text uses --role-ink, intended for coloured fills: actual Chromium/dark
  measurement is1.22:1 (rgb20 on rgb38). The completed-value override also measures
  only3.77:1 on the light unfilled panel in the quantitative token guard.
- **Cause:** RecursionTreeCanvas reads numeric transport values instead of optional
  character labels, and reuses fill-label/edge colours for unfilled small text.
- **Fix:** render label??value, retaining real numeric zero/negative values. Both strip
  text rules use --text-primary; state bars and global role colours are unchanged.
- **Guards:** two meaningful label REDs with a numeric control; base and completed-text
  contrast REDs; static4.5:1 guard across dark and both light declarations. Final actual
  Chromium/Firefox measurements are12.81:1 dark and18.20:1 light. Full915 frontend tests/
  build and all final Phone browser/visual phases repeat against the corrected bundle;
  earlier artifacts are excluded, not counted as final evidence.
- **Scope:** path-strip text, not a whole-canvas palette or screen-reader certification.
  `evidence/phone-contract/` records source, artifact, screenshot and contrast identities.

## RCA-073 — Counting a square-ending state was explained as reusing an earlier count

- **Status:** merged in #237 / `03abc79`; push/PR CI40748751024/40748764960 and post-merge
  CI40749101387 pass. Bounded public2×2 input returns the corrected sentence/metadata and5.
- **Discovered:**2026-10-28, following the read-only DP narration audit.
- **Symptom:** on a 2×2 all-ones matrix, the final cell contributes two squares, but its
  explanation says every smaller one was counted earlier. The 1×1 at this cell is new,
  as is the 2×2 ending here. Generic complexity also reports undefined N/K and O(N)
  storage for an algorithm that rewrites its matrix in place.
- **Cause:** the copy confuses squares contained in the largest ending square with
  squares sharing its bottom-right corner. Generic catalogue metadata was inherited
  without checking the actual implementation or input adapter.
- **Fix:** describe one new ending square of every side length 1 through k. Declare
  O(R*C) time and O(1) algorithm auxiliary space, separately disclosing O(R*C)
  input-conversion storage, O(1) output and excluded animation snapshots. Reconcile
  the inventory's canonical metadata without changing its DP rollout status.
- **Guards:** corrected pre-fix run has3 intended failures/5 controls;9 focused tests
  pass after the fix. Independent top-left/side enumeration checks all16 binary2×2
  matrices and larger cases, actual before/after snapshots, source compilation,
  metadata at HTTP seams, full/delta equivalence and honest tiny-budget truncation.
  All432 goldens regenerate; only10 count descriptions change. Source, input, anchors,
  recurrence, grids, event count and answers are identical.
- **Scope:** one owner's narration and canonical metadata. No alternative DP forms,
  input limits, dependencies, session behavior or global budgets change. Final gate
  evidence and exclusions are in `evidence/count-squares/VERIFICATION.md`.

### RCA-073 metadata follow-up — 2026-11-19 LPS full-table storage

The next LPS approach package finds the same catalogue-fallback defect: the canonical
owner compares text with its reversal using a full square prefix table, while generic
metadata advertises undefined N/K time and O(N) space. A dedicated canonical metadata
check fails before the owner-specific declaration is added; missing registration is the
second independent RED (2/2). The owner now declares O(N^2) time and auxiliary space,
explicitly accounting for O(N) reversed text, O(1) scalar output and excluded animation
snapshots. Canonical source, execution, examples and input spec remain unchanged.

The focused LPS tests check catalogue, detail, nested canonical approach and full/delta
execution metadata together, rather than updating an inventory to agree with itself.
They also compare all three actual source/runtime forms with direct palindrome answers.
Full build, live proof and publication remain separately gated; see the LPS package's
verification record when those gates complete. This repairs one owner's metadata, not
all remaining generic catalogue declarations.

### RCA-073 metadata follow-up — 2026-11-30 Edit Distance full-table storage

Edit Distance likewise inherited generic O(N*K) time/O(N) space despite allocating the
whole source/target prefix matrix. Registration and canonical metadata fail two intended
checks before this package. Its owner now states O(M*N) time and auxiliary space for
nonempty visualizer inputs, with the exact base-inclusive bound, scalar output and
excluded animation/bookkeeping storage stated separately. Source, execution, examples,
input spec and14-character cap are preserved; only this owner's metadata changes.

Ten accepted focused tests verify registry/catalogue/detail/nested/default/custom/full/
delta identity and complexity together, alongside independent ordered-index alignment
answers, explicit edit-operation BFS, exact source execution, real child order/cache/
stack/anchors, nonzero empty-prefix bases, refusals and honest truncation. A preliminary
metadata-switch placement compile error is retained/excluded; the accepted run uses
stable corrected source hashes. Full/local live/publication gates are separate and
recorded in docs/ui-revamp/dp-approaches/edit-distance/VERIFICATION.md. Other generic
catalogue complexity declarations remain outside this owner's repair.

### RCA-073 metadata follow-up — 2026-12-07 Distinct Subsequences full-table storage

The same fallback describes Distinct Subsequences as O(N*K) time/O(N) space although
its unchanged implementation retains a full long-valued source/target prefix table.
Missing alternative registration and wrong canonical metadata fail2/2 before adding the
owner-specific declaration. The corrected O(M*N) time/auxiliary-space description names
both lengths, explains the base-inclusive table, scalar output and excluded animation
snapshots, and is checked at catalogue/detail/nested/full/delta seams. Canonical source,
runtime, examples and visualizer caps stay unchanged; new long recursion/memoization
forms have separate fitting examples and measured response-budget gates.

A separate detail-HTTP assertion fails before restoring the linked official statement's
omitted final-answer-fit constraint. The final result's signed32-bit guarantee does not
narrow the project's public long return type or certify arbitrary1000-character inputs
or every intermediate table cell. The source-problem condition remains separate from
smaller visualizer caps. This repairs one owner's metadata/statement, not all generic
catalogue declarations. Full local, live and publication evidence is recorded separately
in `docs/ui-revamp/dp-approaches/distinct-subsequences/VERIFICATION.md`.

## RCA-074 — A phone input echo had labels but no readable values

- **Status:** fixed and merged in #238 / `6548b87`; exact-head and post-merge CI pass.
- **Discovered:**2026-10-28 during actual paired-input screenshot review.
- **Symptom:** at320px, a complete Knapsack input with capacity1, weights[1], values[1]
  appears as crowded labels and brackets. Measured capacity value width is0px for9px
  text; weights/value boxes are5.19/7.16px for27px text. The page itself does not overflow,
  and DOM/title assertions pass, masking the missing visible numbers in both themes.
- **Cause:** the comfortable InputSummary keeps all field entries in one shrinking flex
  line. Each field name refuses to shrink, so values lose their space. Parent clipping
  and per-value ellipses cannot make that remaining space readable.
- **Fix:** wrap comfortable field entries and bound each entry to the container width.
  Long individual values retain their own ellipsis/title and the legacy compact variant
  stays unchanged. No input data, editor, sharing or trace semantics change.
- **Guard:** a real shared-input measurement is RED on both phone themes and passes
  desktop controls. The final browser journey checks actual short text ranges and all
  clipping ancestors rather than trusting title attributes or page-width checks alone.
  `evidence/paired-input/` records the before/after measurements and bounded screenshots.
- **Scope:** readable short input echoes, not full long-value disclosure, every device,
  native zoom, screen-reader or whole-layout certification.


## RCA-075 — Legacy evidence could bypass a mandatory rollout gate

- **Discovered:** 2026-11-30 independent review of Edit Distance's evidence admission.
- **Symptom:** the inventory status writer OR-ed old generic verification routes before
  the mandatory LCS/LPS/Edit Distance routes. A same-ID legacy-shaped proof could return
  true early, admitting a candidate even when its required API/sampler/recovery/navigation
  evidence was missing. Those legacy files do not currently exist for these owners;
  review does not claim a real existing row was falsely promoted.
- **Cause:** helper-level rejection tests did not exercise a competing true predecessor
  in the actual status expression. Testing the new positive branch with all old gates
  false proved wiring, but not exclusivity.
- **Fix:** derive mandatory owners from their authored profile cases and route them
  exclusively through their own complete proof. Unrelated generic and climbing-pilot
  paths retain their previous behavior. No application, backend trace, source, budget,
  dependency or live browser-probe bytes change for this fix.
- **RED-first guard:** six failures/25 controls in the actual writer/routing before the
  fix cover each mandatory profile with generic-true/own-false and own-true/no-legacy
  cases. All219 Node evidence tests then pass, including positive complete admission,
  unrelated fallback and pilot controls. Independent re-review confirms the real writer
  calls the exclusive route. This is stronger admission logic, not proof by itself that
  a browser ran; captured real exits, artifact identity and actual image review remain
  required. Package verification is in dp-approaches/edit-distance/VERIFICATION.md.


## RCA-076 — Locked development transitives remained in vulnerable version ranges

- **Discovered:**2026-12-07, fresh locked dependency assessment during release work.
- **Symptom:** the existing graph reports11 affected entries even while unit/build gates
  pass. Four development transitives have Windows command/argument injection, custom
  zero-size generator loops, indexed source-map offset DoS and automatic-pong memory
  exhaustion advisories. These are version matches, not reproduced production exploits.
- **Cause:** parent ranges already permit fixes, but lock resolution retains earlier
  versions. Ordinary behavior tests do not establish advisory cleanliness, and a dated
  audit snapshot is not a current release result.
- **Scoped fix:** update only cross-spawn,nanoid,source-map-js,ws within existing ranges;
  preserve root dependencies, production Router, Vite/Vitest, backend BOM and app source.
  Current allowed versions are7.1.2/3.3.20/1.3.0/8.23.1. Source-map-js raises its Node
  floor to6, below the current app/toolchain requirement. No force update/override.
- **Actual guard:** original locked report causes the targeted audit predicate to fail
  with4 names; resolved report removes those4 and passes the scoped predicate. Overall
  npm audit still reports7 entries and exits1; production Router findings remain2.
  Installation integrity/installed versions, normal full tests/build, byte identity,
  dev/preview/browser and exact-head CI are separate compatibility gates.
- **Limits:** no Windows runtime or exploit certification. Router, coupled toolchain,
  supported backend BOM and broader release assessment remain open. Do not describe a
  green scoped predicate or behavior suite as a clean full dependency graph.
  `docs/ui-revamp/evidence/transitive-lock/VERIFICATION.md` records evidence/exclusions.

### RCA-076 follow-up — 2026-12-15 production Router support and advisories

The four-transitive repair did not fix Router's two production audit entries. Upstream
security policy no longer supports6.x; the fresh versioned metadata supports7.18.7 on
Node>=20/React>=18. This package upgrades the existing DOM dependency and its exact core,
retains React18/declarative routes/imports and the#247 commit-only URL ownership repair,
and removes obsolete future props from18 production/test wrapper files. Default
transition behavior stays enabled; assertions, timeouts and worker settings are unchanged.

The actual locked production audit changes from2 affected entries/exit1 to0/exit0;
the same-day publication audit remains nonzero at6 development entries, including
newly reported existing semver; the Dec15 snapshot had5. Those repairs remain separate.
No reachable exploit, backend security repair or whole-project clearance is inferred.
The candidate graph and installed graph match, including preserved#246 transitive fixes.
All109 focused routing cases,1,080 frontend tests,313 Node evidence tests,8,439 backend
cases/500 unchanged skips,432 unchanged golden checks, launcher and build pass. Browser
verification and publication are tracked in docs/ui-revamp/evidence/router-upgrade/VERIFICATION.md;
preliminary harness failures cannot be promoted to complete runtime proof.

### RCA-076 follow-up — 2026-12-16 supported frontend tooling and Node LTS

After Router#248, six development npm findings remain. Upgrade Vite7.3.8,
Vitest5.1.2 and semver6.3.2 with supported Node24 LTS. Project engines/.nvmrc,
CI, Docker and README agree on24.x. Actual candidate and installed full/production
audits both return0; production declarations and resolved React18/Router7 are unchanged.
Old tinypool/vite-node/execa dependencies are removed rather than hidden by overrides.

The newer runner exposes a synchronous history test exceeding its unchanged5s deadline:
1,079/1,080 full cases pass, and the unchanged isolated near-limit test also times out.
Cache its stable Next-page control, keep all99 clicks and4999/49-entry/seek4998 assertions,
and add attachment/enabled/final-disabled guards. All seven targeted history tests and
then1,080 full tests pass. No worker/timeout/isolation/mock-default relaxation or app
performance change is claimed. Backend8,439/500 skips,432 unchanged goldens,313 Node
checks, build and launcher pass. Browser/publication evidence and interrupted process
receipts are tracked in docs/ui-revamp/evidence/frontend-toolchain/VERIFICATION.md.
