// Compatibility cases are selected from actual registry snapshots, not an owner list.
const fs = require('node:fs');
const path = require('node:path');
const { gunzipSync } = require('node:zlib');
const assert = require('node:assert/strict');

function observe(records) {
  const result = { oneRow: false, prefixPair: false, multipleRoots: false,
    excludedSigned: false, slice: false, zeroHit: false };
  let excluded = false, negative = false;
  for (const record of records.filter(r => r.response.approachId === 'memoization')) {
    result.prefixPair ||= record.summary.inputSpec.fields.filter(f => f.type === 'STRING').length === 2;
    let roots = 0;
    for (const step of record.response.steps) {
      const variables = step.variables ?? {}, cells = step.dpTable?.cells ?? [];
      if (variables.event === 'enter' && step.callStack?.length === 1) roots++;
      result.oneRow ||= cells.length === 1 && cells[0].length > 1;
      result.slice ||= typeof variables.memoSlice === 'string';
      result.zeroHit ||= variables.event === 'cache-hit' && variables.value === '0';
      negative ||= /^-\d+$/.test(variables.value ?? '');
      excluded ||= cells.some(row => row.some(cell => cell.value === '#' && cell.state === 'void'));
    }
    result.multipleRoots ||= roots > 1;
  }
  result.excludedSigned = excluded && negative;
  return result;
}

const FEATURES = [
  ['slice', '3D labelled memo slice'],
  ['excludedSigned', 'Excluded padding and signed cached values'],
  ['prefixPair', 'Two-string prefix state'],
  ['multipleRoots', 'Multiple genuine recursive roots'],
  ['oneRow', 'One-row memo table'],
  ['zeroHit', 'Known zero reused from cache']
];

function selectCases(records, helperClasses) {
  const byProblem = new Map();
  for (const record of records) {
    const { response, implementationClass } = record;
    if (!helperClasses.has(implementationClass?.split('.').at(-1))) continue;
    if (!['recursion', 'memoization'].includes(response.approachId)) continue;
    const group = byProblem.get(response.problemId) ?? [];
    group.push(record); byProblem.set(response.problemId, group);
  }
  const groups = [...byProblem.entries()].sort(([a], [b]) => a.localeCompare(b))
    .filter(([, rows]) => ['recursion', 'memoization'].every(form => ['default', 'alternate'].every(inputKind =>
      rows.some(row => row.response.approachId === form && row.inputKind === inputKind))));
  const used = new Set();
  return FEATURES.map(([key, feature]) => {
    const group = groups.find(([id, rows]) => !used.has(id) && observe(rows)[key]);
    assert(group, `Registry snapshots have no unused generic-helper representative for ${feature}`);
    const [problemId, rows] = group; used.add(problemId);
    return { problemId, feature, featureKey: key,
      records: rows.sort((a, b) => `${a.response.approachId}:${a.inputKind}`.localeCompare(`${b.response.approachId}:${b.inputKind}`)) };
  });
}

function loadRecords(directory, classByPair) {
  return fs.readdirSync(directory).filter(name => /__(default|alternate)__full\.json\.gz$/.test(name))
    .sort().map(name => {
      const record = JSON.parse(gunzipSync(fs.readFileSync(path.join(directory, name))));
      const [, , inputKind] = name.split('__');
      const pair = `${record.response.problemId}/${record.response.approachId}`;
      const implementationClass = classByPair[pair];
      assert.equal(typeof implementationClass, 'string', `Missing registry class identity for ${pair}`);
      return { ...record, implementationClass, inputKind, snapshotFile: name };
    });
}

function helperClasses(sourceDirectory) {
  return new Set(fs.readdirSync(sourceDirectory).filter(name => name.endsWith('.java')).flatMap(name => {
    const source = fs.readFileSync(path.join(sourceDirectory, name), 'utf8');
    return source.includes('new RecursiveDpExecution(') ? [source.match(/\bclass\s+(\w+)/)?.[1]].filter(Boolean) : [];
  }));
}

module.exports = { FEATURES, observe, selectCases, loadRecords, helperClasses };
