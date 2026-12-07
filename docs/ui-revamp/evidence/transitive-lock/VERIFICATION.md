# Targeted locked development dependencies — 2026-12-07

Local verification is complete; independent final review and exact-head CI gate publication.
Scope is four already-present development transitives
within their existing parent ranges; no direct dependency, application source, Router,
Vite/Vitest, backend BOM, input contract or trace budget changes.

Base: Distinct Subsequences #245 / `2f59601d088e8b76ed8e6995a4c4bffdf4dd6e3e`.
Its exact-head push/PR CI47870599264/47870748796 and post-main CI47871452451 pass.
The public API subsequently advertises all three Distinct forms and returns default
answers4/3/3 with the expected source/input/caps; that bounded metadata/default check
is separate from a browser, deployed-binary or all-input certificate. DP inventory stays
27 verified/merged,28 planned,1 requiring a different formulation.

## Actual lock and advisory changes

| Existing entry | Before | After | Existing parent range remains valid |
| --- | --- | --- | --- |
| cross-spawn |7.0.6|7.1.2| Yes |
| nanoid |3.3.16|3.3.20| Yes |
| source-map-js |1.2.1|1.3.0| Yes |
| ws |8.21.1|8.23.1| Yes |

Exactly these four package entries change: version/resolved/integrity, plus source-map-js'
Node engine floor from0.10 to6. Current Node20.19.4 and the existing app/toolchain floor
meet that requirement. It is a within-range update, not four patch-only versions.
No node is added/removed, root package.json/POM stays byte-identical, and no override or
force update is used. [Comparison](lock-comparison.json) records the actual graph and
primary registry responses; integrity values match registry metadata. Original CRLF
format is retained. The read-only Git whitespace check recognizes CR-at-EOL while still
checking actual trailing blanks, extra EOF blanks and space-before-tab.

The fresh locked [before audit](audit-before-all.json) reports11 affected entries
(3 moderate,5 high,3 critical). [After](audit-after-all.json):7 (3 moderate,2 high,
2 critical), with all four target names absent. [Production audit](audit-after-production.json)
still has the same Router high/DOM moderate entries. These remaining findings are open;
this package does not claim a clean dependency graph or backend security remediation.

The reported target issues concern Windows command/argument injection in cross-spawn,
zero-size custom-generator loops in nanoid, indexed source-map offset denial of service,
and unbounded automatic pong responses in ws. Primary advisory URLs/ranges are retained
in the actual audit, not inferred from version numbers alone. Version matches are not
proof an exploit was reachable or a production incident occurred. Windows runtime and
exploit payloads are not tested by this Linux/WSL compatibility package.

[Scoped guard](check-scoped-audit.py) actually exits1 against the original report and0
against the resolved report, while preserving the whole remaining count. Its
[receipt](scoped-audit-status.json) distinguishes the targeted security gate from overall
`npm audit` (still exit1 due to the seven remaining entries). No version-string-only
unit test is substituted for this real advisory graph.

## Installation and test evidence

`npm ci --no-audit --no-fund` succeeds with unchanged lock SHA256
`74e0c22a13856397779be56e840a83d5a30c80f553521bb9c6200824e43aa544`.
All four installed versions match the lock. Audit is run separately; disabling its
duplicate installation report does not count as a clean result.

Normal full backend:8,439 tests /85 suites, zero failures/errors,500 unchanged skips.
All432 golden checks /431 files and the launcher process-group cleanup smoke pass.
All1,509 captured backend source/test/POM/launcher files and all1,118 target entries
stay byte-identical, matching the original JAR SHA256
`7ae5cc0a590d10773cc0cdfdcc37dad96d6fcc1dcbe3f1650f1bf6ceb95b5a51`.
This is unchanged-backend compatibility proof, not a backend dependency upgrade.

The accepted normal frontend run records actual test exit0 and build exit0 with no
received signal,1,078 tests /94 files and unchanged before/after named source/manifest
hashes. All313 Node evidence guards pass. The new JS/CSS output is byte-identical to the
base build (`index-BW7qIb8i.js` / `index-DL2roZqZ.css`), not merely the same filenames.
[Build comparison](build-after.json) records exact bytes; prior source/DP evidence stays
historical and is not relabelled as a new dependency-runtime run.

## Incomplete/excluded attempts

The first isolated resolver succeeded, but its verification expected older preflight
minimums and rejected the newer allowed versions before anything was copied into the
repository. Current registry metadata/integrity and fresh audits are then checked before
accepting the actual four-entry graph. No dependency was rolled back merely to satisfy
that stale expectation.

The first frontend wrapper exits143 after a1,078-pass footer, without recording test
exit or starting a build. Actual wrapper/child process absence is verified before a new
attempt. That footer is not accepted as a completed run; cause/signal sender is unknown.
The new external recorder observes signals and stores each actual command exit, using
an isolated owned child session. CLI, workers, timeouts, test source and assertions are
unchanged. Only the complete wrapper-exit0/no-signal test+build run is accepted. Raw
attempt1 logs and both status receipts remain external at
`/home/prem/validation/dsa-transitive-lock-dec07/`.

A metadata receipt command has a Python `notin` typo; the corrected same hash comparison
passes without changing or rerunning application/build/test code for that correction.
The original lock's CRLF additions trigger a default whitespace warning; preserving the
format and explicitly recognizing CR-at-EOL avoids an unrelated full-file normalization.

## Dev and preview runtime evidence

The accepted development smoke retains the full rapid-typed library query in the input
and URL, with its matching result visible and zero algorithm executions. Vite's browser
HMR connection establishes, and the actually installed ws8.23.1 library completes a
control ping/pong against that endpoint. This checks handshake/framing, not a file-edit
hot-update cycle. No source file is changed while proof services are running.

The shared Distinct link has three observed dev request attempts: one initial canonical
GET is canceled with `net::ERR_ABORTED` and never finishes, the next canonical GET
finishes200 with default3, and one recursion POST finishes200 with default4. Request
paths/methods/approaches, exact input and source are checked. Code source is14px;
Code/Analysis/Playground preserve the final step and answer, with no extra executions,
including after closing the context. The first smoke wrongly expected production's
two attempts in React StrictMode dev. It exits1 and is preserved in a separate directory.
The corrected external probe requires the canceled extra GET explicitly, one completed
GET/one completed POST, bounded exact request accounting and unchanged view-switch
counts. It does not accept arbitrary network errors or duplicate submissions.

After only the verified owned dev process is stopped, preview runs24 recursion/memo
cases and12 canonical controls:36 attempted/admitted executions, both Chromium/Firefox,
actual declared defaults/alternates across six registry-derived shapes. Four cached-zero
checks pass. Source, metadata, steps and results match the accepted baseline. View
changes execute nothing. These are representative shapes, not all431 problems or the
full engine × theme × input matrix. The published long-valued Distinct owner is one
selected representative; a legacy probe receipt caption saying int-only is corrected
to published-owner scope before this accepted runtime. That one-line verification-only
caption does not change application or probe execution logic.

All [six PNGs were directly viewed and hash-checked](visual-review.json). Phone tables
need local panning/vertical scrolling and all rows/result text are not visible at once.
[Dev result](dev-smoke.json), [preview result](compatibility.json),
[handoff](browser-handoff.json) and [service/phase receipt](browser-sequence-status.json)
record both actual phase exits0, unchanged JAR/assets and all21 frozen file hashes.
Owned dev/preview/backend commands, cwds and process groups are verified before stopping;
ports8923/5180 are free. No Maven runs during service proof. Backend controlled SIGTERM
exit143 is separate from the unexplained incomplete frontend wrapper exit143.

Final independent review and exact-head push/PR/main CI remain publication gates.
Router, coupled Vite/Vitest and supported backend BOM work, broad source/DP/human/device/
performance/release gates remain open. No new input/algorithm coverage or whole-project
security, performance, Windows-runtime or public binary certification is claimed.
