const test = require('node:test');
const assert = require('node:assert/strict');
const { spawnSync } = require('node:child_process');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const { cases, maximum, oracle } = require('./edit-distance-cases.cjs');
test('edit-distance evidence requires its explicit registered profile', () => {
  const result = spawnSync(process.execPath, ['-e', "require('./dp-audit-profile.cjs')"], {
    cwd: __dirname, env: { ...process.env, DP_AUDIT_FAMILY: 'edit-distance' }
  });
  assert.equal(result.status, 0, result.stderr.toString());
});
function stringControls() {
  const source = fs.readFileSync(path.join(__dirname, 'linear-grid-journey.cjs'), 'utf8');
  const context = { cases, assert };
  vm.runInNewContext(source.slice(source.indexOf('async function edit('), source.indexOf('function assertAnswer('))
    + '\nthis.editInput = edit; this.checkDraft = assertDraft;', context);
  const values = new Map([['Word 1 (source)', ''], ['Word 2 (target)', '']]);
  const page = {
    getByRole(role, options) {
      assert.equal(role, 'button'); assert.equal(options.name, 'Edit input');
      return { isVisible: async () => false };
    },
    getByLabel(label, options) {
      assert(values.has(label), 'Use the actual word1/word2 labels, never LCS first/second'); assert.equal(options.exact, true);
      return { fill: async value => values.set(label, value), inputValue: async () => values.get(label) };
    }
  };
  return { ...context, page, values };
}
test('existing string editor fills both actual source and target fields', async () => {
  const { editInput, page, values } = stringControls(); const c = cases[0];
  await editInput(page, c.id, c.input);
  assert.deepEqual([...values], [['Word 1 (source)', 'cat'], ['Word 2 (target)', 'cut']]);
});
test('existing draft reader notices either wrong retained field', async () => {
  const { checkDraft, page, values } = stringControls(); const c = cases[0];
  values.set('Word 1 (source)', 'cat'); values.set('Word 2 (target)', 'cut'); await checkDraft(page, c.id, c.input);
  for (const label of values.keys()) {
    const original = values.get(label); values.set(label, 'zzz');
    await assert.rejects(checkDraft(page, c.id, c.input)); values.set(label, original);
  }
});
function breadthFirst(source, target) {
  const alphabet = ['a', 'b'], limit = Math.max(source.length, target.length), queue = [[source, 0]], seen = new Set([source]);
  for (let offset = 0; offset < queue.length; offset++) {
    const [word, cost] = queue[offset]; if (word === target) return cost;
    const next = new Set();
    for (let index = 0; index < word.length; index++) {
      next.add(word.slice(0, index) + word.slice(index + 1));
      for (const character of alphabet) next.add(word.slice(0, index) + character + word.slice(index + 1));
    }
    if (word.length < limit) for (let index = 0; index <= word.length; index++)
      for (const character of alphabet) next.add(word.slice(0, index) + character + word.slice(index));
    for (const value of next) if (!seen.has(value)) { seen.add(value); queue.push([value, cost + 1]); }
  }
  throw Error('Missing bounded edit path');
}
test('alignment reference agrees with independent breadth-first edits for all binary words through2', () => {
  const words = ['', 'a', 'b', 'aa', 'ab', 'ba', 'bb'];
  for (const word1 of words) for (const word2 of words)
    assert.equal(oracle(cases[0].id, { word1, word2 }), breadthFirst(word1, word2), `${word1}/${word2}`);
});
test('alignment reference handles nonzero empty-prefix bases, shifts, replacements and worked examples', () => {
  const id = cases[0].id;
  for (const [word1, word2, expected] of [['', '', 0], ['', 'abc', 3], ['abc', '', 3], ['cat', 'cut', 1],
    ['horse', 'ros', 3], ['intention', 'execution', 5], ['kitten', 'sitting', 3], ['ab', 'ba', 2],
    ['abc', 'abc', 0], ['aba', 'aca', 1], ['a', 'abc', 2], ['abc', 'a', 2]]) {
    assert.equal(oracle(id, { word1, word2 }), expected);
    assert.equal(oracle(id, { word1: word2, word2: word1 }), expected);
  }
  assert.throws(() => oracle('invented', { word1: '', word2: '' }));
});
test('authored drafts preserve distinct approach defaults and meaningful comparison changes', () => {
  const c = cases[0]; assert.equal(String(oracle(c.id, c.input)), c.answer);
  assert.equal(oracle(c.id, { ...c.input, [c.draftStringField]: c.draftStringValue }), 3);
  assert.deepEqual(c.defaults.recursion, { word1: 'cat', word2: 'cut' });
  assert.deepEqual(c.defaults.memoization, { word1: 'horse', word2: 'ros' });
  assert.deepEqual(c.defaults.canonical, { word1: 'horse', word2: 'ros' });
  for (const input of [c.input, ...Object.values(c.extra)]) for (const word of Object.values(input)) {
    assert(/^[a-z]+$/.test(word)); assert(word.length <= 3);
  }
  assert.equal(c.rejected.word1.length, 4);
});
function shape(input, memo) {
  const known = new Map(); let calls = 0, branches = 0;
  function visit(i, j) {
    calls++; const key = `${i},${j}`;
    if (memo && known.has(key)) return known.get(key);
    let value;
    if (i === 0 || j === 0) value = i === 0 ? j : i;
    else {
      branches++;
      value = input.word1[i - 1] === input.word2[j - 1] ? visit(i - 1, j - 1)
        : 1 + Math.min(visit(i - 1, j - 1), visit(i - 1, j), visit(i, j - 1));
    }
    if (memo) known.set(key, value); return value;
  }
  const answer = visit(input.word1.length, input.word2.length);
  return { calls, events: 3 * calls + branches + 2, answer, states: known.size };
}
test('three-way mismatch witnesses enforce smaller recursion and memo visualization caps', () => {
  const id = cases[0].id;
  assert.deepEqual(shape(maximum(id, 'recursion'), false), { calls: 94, events: 315, answer: 3, states: 0 });
  assert.deepEqual(shape(maximum(id, 'memoization'), true), { calls: 148, events: 495, answer: 7, states: 64 });
  assert.equal(maximum(id, 'canonical').word1.length, 14);
  assert.equal(oracle(id, maximum(id, 'canonical')), 14);
  assert.equal(oracle(id, { word1: 'a'.repeat(14), word2: 'a'.repeat(14) }), 0);
  assert.throws(() => maximum('invented', 'recursion')); assert.throws(() => maximum(id, 'invented'));
});
test('actual sampler API helpers preserve nonzero bases and three-way edit rather than LCS costs', () => {
  const { callCount, prefixOracle } = require('./edit-distance-api.cjs');
  assert.equal(callCount(maximum(cases[0].id, 'recursion')), 94);
  for (const [first, second, expected] of [['', 'abc', 3], ['abc', '', 3], ['ab', 'ab', 0], ['ab', 'ba', 2],
    ['abc', 'xyz', 3], ['a', 'abc', 2], ['abc', 'a', 2], ['horse', 'ros', 3]])
    assert.equal(prefixOracle(first, second), expected);
});
