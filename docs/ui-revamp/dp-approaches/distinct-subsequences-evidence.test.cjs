const test = require('node:test');
const assert = require('node:assert/strict');
const { spawnSync } = require('node:child_process');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const inventorySource = process.env.DISTINCT_INVENTORY_BASELINE === '1'
  ? require('node:child_process').execFileSync('git', ['show', 'HEAD:docs/ui-revamp/dp-approaches/refresh-inventory.cjs'], { cwd: __dirname, encoding: 'utf8' })
  : fs.readFileSync(path.join(__dirname, 'refresh-inventory.cjs'), 'utf8');
const { cases, maximum, oracle, caps } = require('./distinct-subsequences-cases.cjs');
test('Distinct Subsequences evidence requires its explicit registered profile', () => {
  const result = spawnSync(process.execPath, ['-e', "require('./dp-audit-profile.cjs')"], {
    cwd: __dirname, env: { ...process.env, DP_AUDIT_FAMILY: 'distinct-subsequences' }
  });
  assert.equal(result.status, 0, result.stderr.toString());
});
function writer(legacy, own) {
  const file = inventorySource;
  const context = { candidateUiVerified: () => legacy, requestedCandidateUiVerified: () => false,
    linearGridCandidateUiVerified: (id, folder) => folder === 'distinct-subsequences' && own,
    require: name => require(name) };
  vm.runInNewContext(file.slice(file.indexOf('function rolloutCandidateUiVerified('), file.indexOf('(async () => {'))
    + '\nthis.route = rolloutCandidateUiVerified;', context);
  return context.route;
}
test('actual inventory route cannot admit Distinct from legacy true when own mandatory proof is false', () => {
  assert.equal(writer(true, false)(cases[0].id), false);
});
test('actual inventory route admits valid own Distinct proof without legacy evidence', () => {
  assert.equal(writer(false, true)(cases[0].id), true);
});
test('actual inventory writer uses exclusive rollout admission for candidate status', () => {
  const file = inventorySource;
  assert(file.includes(': rolloutCandidateUiVerified(problem.id)'));
});
test('independent position selection counts repeated index sets and empty-prefix boundaries', () => {
  for (const [source, target, expected] of [['', '', 1], ['abc', '', 1], ['', 'a', 0], ['ababa', 'aba', 4],
    ['aaaaaa', 'aaa', 20], ['rabbbit', 'rabbit', 3], ['babgbag', 'bag', 5], ['abc', 'z', 0],
    ['ab', 'abba', 0], ['abc', 'abc', 1], ['aaaaaaaaaaaa', 'aaaaaa', 924]])
    assert.equal(oracle(cases[0].id, { source, target }), expected, `${source}/${target}`);
  assert.throws(() => oracle('invented', { source: '', target: '' }));
});
test('all authored shared cases fit every form and retain distinct defaults/caps', () => {
  const c = cases[0]; assert.equal(String(oracle(c.id, c.input)), c.answer);
  assert.equal(oracle(c.id, { ...c.input, [c.draftStringField]: c.draftStringValue }), 0);
  for (const input of [c.input, ...Object.values(c.extra)]) for (const [key, value] of Object.entries(input)) {
    assert(/^[a-z]+$/.test(value)); for (const form of Object.keys(caps)) assert(value.length <= caps[form][key]);
  }
  assert.equal(c.rejected.source.length, 7);
  assert.notDeepEqual(c.defaults.recursion, c.defaults.canonical);
  for (const form of Object.keys(caps)) for (const [key, value] of Object.entries(maximum(c.id, form)))
    assert.equal(value.length, caps[form][key]);
  assert.throws(() => maximum('invented', 'recursion')); assert.throws(() => maximum(c.id, 'invented'));
});

function writtenStatus(legacy, own) {
  const calls = [], context = { __dirname, process: { env: {} }, require };
  vm.runInNewContext(inventorySource.split('(async () => {')[0], context);
  Object.assign(context, {
    detail: { approaches: [{}, {}] }, problem: { id: cases[0].id }, verifiedPilot: false, verifiedTeachingComparison: false,
    reviewed: new Map([[cases[0].id, { plannedForms: ['recursion', 'memoization', 'tabulation'] }]]),
    candidateUiVerified: () => { calls.push('legacy'); return legacy; }, requestedCandidateUiVerified: () => { calls.push('requested'); return legacy; },
    linearGridCandidateUiVerified: (id, folder) => { calls.push([id, folder]); return id === cases[0].id && folder === 'distinct-subsequences' && own; }
  });
  const start = inventorySource.indexOf('alternativeStatus:') + 'alternativeStatus:'.length;
  const end = inventorySource.indexOf(',\n      alternativeSafetyBounds:', start); assert(start > 0 && end > start);
  vm.runInNewContext('result=' + inventorySource.slice(start, end), context);
  return { status: context.result, calls };
}
test('actual status expression keeps Distinct pending when legacy is true and mandatory own proof is false', () => {
  assert.deepEqual(writtenStatus(true, false), { status: 'backend-pilot; UI pending', calls: [[cases[0].id, 'distinct-subsequences']] });
});
test('actual status expression admits Distinct completed own proof without consulting legacy gates', () => {
  assert.deepEqual(writtenStatus(true, true), { status: 'backend-and-UI-candidate-verified; family rollout pending', calls: [[cases[0].id, 'distinct-subsequences']] });
});
function stringControls() {
  const source = fs.readFileSync(path.join(__dirname, 'linear-grid-journey.cjs'), 'utf8'), context = { cases, assert };
  vm.runInNewContext(source.slice(source.indexOf('async function edit('), source.indexOf('function assertAnswer('))
    + '\nthis.editInput=edit; this.checkDraft=assertDraft;', context);
  const values = new Map([['Source', ''], ['Target', '']]);
  const page = { getByRole: () => ({ isVisible: async () => false }), getByLabel(label, options) {
    assert(values.has(label)); assert.equal(options.exact, true);
    return { fill: async value => values.set(label, value), inputValue: async () => values.get(label) };
  } };
  return { ...context, values, page };
}
test('shared string editor and draft reader use both actual Source/Target labels', async () => {
  const { editInput, checkDraft, values, page } = stringControls(), c = cases[0];
  await editInput(page, c.id, c.input); await checkDraft(page, c.id, c.input);
  assert.deepEqual([...values], [['Source', 'ababa'], ['Target', 'aba']]);
  for (const label of values.keys()) { const old = values.get(label); values.set(label, 'zz'); await assert.rejects(checkDraft(page, c.id, c.input)); values.set(label, old); }
});
test('actual sampler helpers preserve skip plus take, longer-target zero and empty-target one', () => {
  const { callCount, prefixOracle } = require('./distinct-subsequences-api.cjs');
  assert.equal(callCount(maximum(cases[0].id, 'recursion')), 127);
  for (const [source, target, expected] of [['', '', 1], ['abc', '', 1], ['', 'a', 0], ['aaaaaa', 'aaa', 20], ['ab', 'abba', 0], ['rabbbit', 'rabbit', 3]])
    assert.equal(prefixOracle(source, target), expected);
});
function completeDocuments() {
  const id = cases[0].id, servedBuild = { assets: ['/assets/real.js', '/assets/real.css'] };
  const docs = { 'comparison-results.json': { realBackend: true, servedBuild,
    rows: ['chromium', 'firefox'].flatMap(engine => [[390, 'dark'], [1366, 'light']].map(([width, theme]) => ({
      problemId: id, engine, width, theme, passed: true, noUnsolicitedExecution: true, sameCommittedInput: true,
      nativeKeyboardActivation: true, independentSliders: true, mainDraftStepAndLinkRetained: true
    }))) } };
  for (const [name, engine, nativeZoom, sizes] of [
    ['chromium-standard-zoom1', 'chromium', 1, [[320, 568], [390, 844], [768, 1024], [1366, 768], [1440, 900]]],
    ['firefox-standard-zoom1', 'firefox', 1, [[390, 844], [1366, 768]]],
    ['chromium-standard-zoom2', 'chromium', 2, [[640, 1136], [1366, 768]]],
    ['chromium-maximum-zoom1', 'chromium', 1, [[320, 568], [1366, 768]]],
    ['firefox-maximum-zoom1', 'firefox', 1, [[320, 568], [1366, 768]]]
  ]) docs[`${name}.json`] = { realBackend: true, buildMode: 'production-preview', engine, servedBuild,
    rows: sizes.flatMap(([width, height]) => ['light', 'dark'].flatMap(theme =>
      (name.includes('maximum') ? ['recursion', 'memoization'] : ['recursion']).map(initial => ({
        problemId: id, width, height, theme, initial, nativeZoom, noOverflowOrErrors: true,
        rootCount: 1, allStateCoordinatesVisible: true, allCallsRenderedAndRootVisible: true, memoCellsRendered: true,
        allThreeExecuted: true, inputAndStepRestored: true, viewsDoNotExecute: true, refusalPreservesRunAndDraft: true
      })))) };
  return Object.assign(docs, require('./distinct-subsequences-evidence-fixture.cjs')());
}
function actualAdmission(docs) {
  const exists = file => path.dirname(file) === path.join(__dirname, 'distinct-subsequences') && Object.hasOwn(docs, path.basename(file));
  const context = { __dirname, process: { env: {} }, require: name => name === 'fs' ? {
    existsSync: exists, readFileSync: file => { assert(exists(file)); return JSON.stringify(docs[path.basename(file)]); }
  } : require(name) };
  vm.runInNewContext(inventorySource.split('(async () => {')[0]
    + `\nresult=linearGridCandidateUiVerified(${JSON.stringify(cases[0].id)},'distinct-subsequences');`, context);
  return context.result;
}
test('actual own admission accepts complete matrix plus real-shaped synthetic own proof documents', () => {
  assert.equal(actualAdmission(completeDocuments()), true);
});
for (const file of ['api-results.json', 'sampler-api-results.json', 'input-recovery-results.json', 'navigation-results.json', 'boundary-results.json'])
  test(`actual own admission refuses a complete generic matrix missing ${file}`, () => {
    const docs = completeDocuments(); delete docs[file]; assert.equal(actualAdmission(docs), false);
  });
test('actual own admission rejects wrong roots, unknown-cell claims, source identity and unreviewed screenshots', () => {
  for (const mutate of [
    docs => { docs['firefox-maximum-zoom1.json'].rows[0].rootCount = 0; },
    docs => { docs['boundary-results.json'].rows.find(row => row.approachId === 'memoization').zeroCacheReuseAndUnknownDistinct = false; },
    docs => { docs['sampler-api-results.json'].specifications[0].sourceHash = 'f'.repeat(64); },
    docs => { docs['boundary-results.json'].screenshots[0].inspected = false; },
    docs => { docs['navigation-results.json'].screenshots[0].inspected = false; }
  ]) { const docs = completeDocuments(); mutate(docs); assert.equal(actualAdmission(docs), false); }
});
test('combination enumeration agrees with a separate bitmask selection oracle for every binary pair through4', () => {
  const words = ['']; for (let length = 1; length <= 4; length++) for (let mask = 0; mask < 2 ** length; mask++)
    words.push(Array.from({ length }, (_, index) => mask & 2 ** index ? 'a' : 'b').join(''));
  for (const source of words) for (const target of words) {
    let expected = 0;
    for (let mask = 0; mask < 2 ** source.length; mask++) {
      let selected = ''; for (let index = 0; index < source.length; index++) if (mask & 2 ** index) selected += source[index];
      if (selected === target) expected++;
    }
    assert.equal(oracle(cases[0].id, { source, target }), expected, `${source}/${target}`);
  }
});
