const test = require('node:test');
const assert = require('node:assert/strict');
const fixture = require('./distinct-subsequences-evidence-fixture.cjs');
const fs = require('node:fs');
const path = require('node:path');
const { createRequire } = require('node:module');
// These explicit read-only modes prove guard sensitivity, never runtime evidence.
function validator() {
  if (process.env.DISTINCT_SUBSEQUENCES_MISSING_GUARD_BASELINE === '1') return () => false;
  if (process.env.DISTINCT_SUBSEQUENCES_NAV_GUARD_MUTANT !== '1' && process.env.DISTINCT_BOUNDARY_GUARD_MUTANT !== '1')
    return require('./distinct-subsequences-evidence-contract.cjs').validateDistinctSubsequencesEvidenceManifest;
  const file = path.join(__dirname, 'distinct-subsequences-evidence-contract.cjs');
  const source = fs.readFileSync(file, 'utf8').replace(process.env.DISTINCT_BOUNDARY_GUARD_MUTANT === '1'
    ? 'validateBoundaries(boundaries, sampler, assets, sources);' : 'validateNavigation(navigation, sampler, assets, sources);', '');
  const module = { exports: {} };
  new Function('require', 'module', 'exports', source)(createRequire(file), module, module.exports);
  return module.exports.validateDistinctSubsequencesEvidenceManifest;
}
const validateDistinctSubsequencesEvidenceManifest = validator();
function proof() {
  const docs = fixture();
  return { recovery: docs['input-recovery-results.json'], sampler: docs['sampler-api-results.json'],
    transport: docs['api-results.json'], navigation: docs['navigation-results.json'], boundaries: docs['boundary-results.json'], assets: ['/assets/real.js', '/assets/real.css'] };
}
test('complete independent Distinct Subsequences input/source/artifact proof is accepted', () => {
  assert.equal(validateDistinctSubsequencesEvidenceManifest(proof()), true);
});
test('legal short dispatch gaps do not invalidate ordered evidence within the backend minute limit', () => {
  const value = proof(), requests = value.navigation.rows[0].warmRequests;
  requests[1].dispatchedAt = new Date(Date.parse(requests[0].dispatchedAt) + 500).toISOString();
  assert.equal(validateDistinctSubsequencesEvidenceManifest(value), true);
});
for (const [name, mutate] of [
  ['missing boundary document', p => { delete p.boundaries; }],
  ['missing boundary axis', p => { p.boundaries.rows.pop(); }],
  ['duplicate boundary axis', p => { p.boundaries.rows[0] = { ...p.boundaries.rows[1] }; }],
  ['borrowed boundary input', p => { p.boundaries.rows[0].input.source = 'a'; }],
  ['old boundary artifact', p => { p.boundaries.localPackage = { ...p.boundaries.localPackage, sha256: 'f'.repeat(64) }; }],
  ['boundary before package', p => { p.boundaries.generated = '2026-11-18T17:00:00.000Z'; }],
  ['wrong boundary source', p => { p.boundaries.rows[0].sourceHash = 'f'.repeat(64); }],
  ['fabricated boundary answer', p => { p.boundaries.rows[0].answer = '999'; }],
  ['missing boundary step-clamp proof', p => { p.boundaries.rows[0].outOfRangeNoticeAndLinkReset = false; }],
  ['missing canonical table proof', p => { p.boundaries.rows[0].allCanonicalCellsKnownAndLastReachable = false; }],
  ['missing known-zero reuse', p => { p.boundaries.rows.find(row => row.approachId === 'memoization').zeroCacheReuseAndUnknownDistinct = false; }],
  ['missing longer-target zero proof', p => { p.boundaries.rows.find(row => row.approachId === 'recursion').longerTargetZero = false; }],
  ['missing boundary screenshot', p => { p.boundaries.screenshots.pop(); }],
  ['unreviewed boundary screenshot', p => { p.boundaries.screenshots[0].inspected = false; }],
  ['invalid boundary screenshot hash', p => { p.boundaries.screenshots[0].sha256 = 'invalid'; }],
  ['missing sampler document', p => { delete p.sampler; }],
  ['missing complete API document', p => { delete p.transport; }],
  ['missing recovery document', p => { delete p.recovery; }],
  ['missing navigation document', p => { delete p.navigation; }],
  ['false cold-summary protection', p => { p.navigation.rows[0].coldCanonicalSummaryCannotSupplyUnknownRecursiveEditor = false; }],
  ['false unresolved no-input reset protection', p => { p.navigation.rows[0].coldNoInputResetRetiresOldDraftBeforeLateEdits = false; }],
  ['missing navigation axis', p => { p.navigation.rows.pop(); }],
  ['duplicate navigation axis', p => { p.navigation.rows[0] = { ...p.navigation.rows[1] }; }],
  ['old navigation assets', p => { p.navigation.servedBuild.assets = ['/assets/old.js', '/assets/real.css']; }],
  ['wrong navigation JAR', p => { p.navigation.localPackage = { ...p.navigation.localPackage, sha256: 'f'.repeat(64) }; }],
  ['navigation before package', p => { p.navigation.generated = '2026-11-18T17:00:00.000Z'; }],
  ['missing navigation request', p => { p.navigation.rows[0].warmRequests.pop(); }],
  ['wrong omitted recursive default', p => { p.navigation.rows[0].coldPartialRequests[1].resolvedInput.target = 'rabbit'; }],
  ['borrowed navigation source', p => { p.navigation.rows[0].coldPartialRequests[1].sourceHash = 'f'.repeat(64); }],
  ['unexpected navigation request body', p => { p.navigation.rows[0].warmRequests[3].input.target = 'rabbit'; }],
  ['navigation falsely accepts rejection', p => { p.navigation.rows[0].warmRequests.at(-1).status = 200; }],
  ['missing navigation screenshot', p => { p.navigation.screenshots.pop(); }],
  ['duplicate navigation screenshot', p => { p.navigation.screenshots[0].file = p.navigation.screenshots[1].file; }],
  ['unreviewed navigation screenshot', p => { p.navigation.screenshots[0].inspected = false; }],
  ['inaccurate screenshot viewport', p => { p.navigation.screenshots[0].viewport.width = 390; }],
  ['invalid screenshot rectangle', p => { p.navigation.screenshots[0].targetRect.width = -1; }],
  ['screenshot target behind sticky rail', p => {
    p.navigation.screenshots[0].targetRect.top = 20;
    p.navigation.screenshots[0].targetRect.bottom = 320; // Keep geometry valid; only rail clearance is wrong.
  }],
  ['incomplete actual sampler', p => { p.sampler.complete = false; }],
  ['duplicate sampler profile', p => { p.sampler.rows[0] = { ...p.sampler.rows[1] }; }],
  ['wrong actual request count', p => { p.sampler.requests = 17; }],
  ['wrong sampler answer', p => { p.sampler.rows[0].expected = 999; }],
  ['failed encoding comparison', p => { p.sampler.rows[0].fullDeltaEqual = false; }],
  ['missing actual-sampler proof', p => { p.sampler.rows[0].actualFrontendSampler = false; }],
  ['unsupported long recursive input', p => { p.sampler.rows[0].input.source = 'aaaaaaa'; }],
  ['missing input field', p => { delete p.sampler.rows[0].input.target; }],
  ['inaccurate canonical spec', p => { p.sampler.specifications[2].inputSpec.fields[0].constraints.maxLength = 10; }],
  ['wrong approach default', p => { p.sampler.specifications[0].inputSpec.fields[0].defaultValue = 'rabbbit'; }],
  ['mismatched served source', p => { p.sampler.specifications[0].sourceHash = 'f'.repeat(64); }],
  ['mismatched recovery source', p => { p.recovery.rows[0].sourceHash = 'f'.repeat(64); }],
  ['partial real API scenarios', p => { p.transport.rows.pop(); }],
  ['incorrect real API answer', p => { p.transport.rows[0].answer = '999'; }],
  ['response at byte limit', p => { p.sampler.rows[0].fullBytes = 2_000_000; }],
  ['impossible response size', p => { p.sampler.rows[0].deltaBytes = -1; }],
  ['wrong JAR identity', p => { p.recovery.localPackage = { ...p.recovery.localPackage, sha256: 'f'.repeat(64) }; }],
  ['evidence predates package', p => { p.sampler.generated = '2026-11-18T17:00:00.000Z'; }],
  ['incorrect build assets', p => { p.recovery.servedBuild.assets = ['/assets/other.js', '/assets/other.css']; }],
  ['missing recovery axis', p => { p.recovery.rows.pop(); }],
  ['false reverse canonical empty-map reset claim', p => { p.navigation.rows[0].reverseCanonicalEmptyMapResetsDirtyDraft = false; }],
  ['wrong native maxlength claim', p => { p.recovery.rows[0].nativeMaxLengthMatchesSelected = false; }],
  ['lost canonical alternate on memo preparation', p => { p.recovery.rows[0].canonicalExamplesAndOverLimitDraftRetainedWhenMemoSelected = false; }],
  ['missing successful share-update proof', p => { p.recovery.rows[0].generatedInputRunsAndShares = false; }],
  ['unsupported recovery claim', p => { p.recovery.rows[0].noAutomaticTruncation = false; }]
]) test(`Distinct Subsequences proof refuses ${name}`, () => {
  const value = proof(); mutate(value); assert.equal(validateDistinctSubsequencesEvidenceManifest(value), false);
});

test('Distinct Subsequences proof refuses reverse-default claims without canonical empty-map execution', () => {
  const value = proof();
  const requests = value.navigation.rows[0].warmRequests;
  const reverse = requests.findIndex(request => request.method === 'POST' && request.approach === 'canonical' && Object.keys(request.input).length === 0);
  assert(reverse >= 0); requests.splice(reverse, 2);
  assert.equal(validateDistinctSubsequencesEvidenceManifest(value), false);
});
