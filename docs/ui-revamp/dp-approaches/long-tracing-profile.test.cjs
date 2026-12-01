const { test } = require('node:test');
const assert = require('node:assert/strict');
const { selectCases, observe, FEATURES } = require('./long-tracing-profile.cjs');

function records(id, feature) {
  return ['recursion', 'memoization'].flatMap(approachId => ['default', 'alternate'].map(inputKind => ({
    implementationClass: 'test.RealHelperCaller', inputKind,
    summary: { inputSpec: { fields: feature === 'prefixPair' ? [{ type: 'STRING' }, { type: 'STRING' }] : [{ type: 'INT' }] } },
    response: { problemId: id, approachId, steps: feature === 'multipleRoots' ? [
      { callStack: ['first() #1'], variables: { event: 'enter' } },
      { callStack: ['second() #2'], variables: { event: 'enter' } }
    ] : [{ variables: { event: feature === 'zeroHit' ? 'cache-hit' : 'store',
      value: feature === 'excludedSigned' ? '-3000000001' : '0',
      ...(feature === 'slice' ? { memoSlice: 'row 1' } : {}) },
      dpTable: { cells: feature === 'oneRow' ? [[{ value: '1' }, { value: '·' }]]
        : [[{ value: feature === 'excludedSigned' ? '#' : '1', state: 'void' }], [{ value: '·' }]] } }] }
  })));
}

test('derives six distinct representatives from available helper pairs, retaining both declared inputs', () => {
  const all = FEATURES.flatMap(([feature], i) => records(`synthetic-owner-${i}`, feature));
  const selected = selectCases(all, new Set(['RealHelperCaller']));
  assert.equal(selected.length, 6);
  assert.equal(new Set(selected.map(row => row.problemId)).size, 6);
  for (const row of selected) {
    assert.equal(row.records.length, 4);
    assert(observe(row.records)[row.featureKey]);
    assert.deepEqual(new Set(row.records.map(r => r.inputKind)), new Set(['default', 'alternate']));
  }
});

test('fails closed if a feature or declared alternate is absent; never substitutes non-helper traces', () => {
  const all = FEATURES.flatMap(([feature], i) => records(`synthetic-owner-${i}`, feature));
  assert.throws(() => selectCases(all, new Set(['OtherCaller'])), /no unused generic-helper representative/);
  assert.throws(() => selectCases(all.filter(r => r.inputKind !== 'alternate'), new Set(['RealHelperCaller'])), /no unused generic-helper representative/);
  assert.throws(() => selectCases(all.filter(r => !r.response.problemId.endsWith('-0')), new Set(['RealHelperCaller'])), /3D labelled memo slice/);
});

test('one root repeated across two inputs is not a multiple-root run', () => {
  const rows = records('synthetic-owner', 'multipleRoots');
  for (const row of rows) row.response.steps.pop();
  assert.equal(observe(rows).multipleRoots, false);
});

test('unknown and negative strings are not misclassified as a known-zero cache hit', () => {
  const rows = records('synthetic-owner', 'zeroHit');
  for (const row of rows) row.response.steps[0].variables.value = '·';
  assert.equal(observe(rows).zeroHit, false);
  for (const row of rows) row.response.steps[0].variables.value = '-9223372036854775808';
  assert.equal(observe(rows).zeroHit, false);
});
