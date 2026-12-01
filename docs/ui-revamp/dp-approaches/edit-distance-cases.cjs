// Independent alignment enumeration: choose ordered source/target indices to pair,
// delete/insert all unpaired positions and pay one per mismatched pair.
const id = 'edit-distance';
const cases = [{
  id, input: { word1: 'cat', word2: 'cut' }, answer: '1', roots: 1,
  stringLabels: { word1: 'Word 1 (source)', word2: 'Word 2 (target)' },
  draftStringField: 'word1', draftStringValue: 'zzz',
  defaults: {
    recursion: { word1: 'cat', word2: 'cut' },
    memoization: { word1: 'horse', word2: 'ros' },
    canonical: { word1: 'horse', word2: 'ros' }
  },
  rejected: { word1: 'abcd', word2: 'cut' },
  memoExtra: {
    'one-by-seven': { word1: 'a', word2: 'bbbbbbb' },
    'seven-by-one': { word1: 'aaaaaaa', word2: 'b' },
    'six-by-seven': { word1: 'aaaaaa', word2: 'bbbbbbb' },
    'seven-by-six': { word1: 'aaaaaaa', word2: 'bbbbbb' },
    'equal-seven': { word1: 'abababa', word2: 'abababa' },
    'fitting-alternate': { word1: 'kitten', word2: 'sitting' }
  },
  extra: {
    match: { word1: 'aba', word2: 'aba' },
    'zero-cache': { word1: 'aba', word2: 'aca' },
    insertions: { word1: 'a', word2: 'abc' },
    deletions: { word1: 'abc', word2: 'a' }
  }
}];
function maximum(problemId, form) {
  if (problemId !== id) throw Error(`No authored edit-distance maximum for ${problemId}`);
  if (!['recursion', 'memoization', 'canonical'].includes(form)) throw Error(`Unknown form ${form}`);
  const length = form === 'recursion' ? 3 : form === 'memoization' ? 7 : 14;
  return { word1: 'a'.repeat(length), word2: 'b'.repeat(length) };
}
const selections = new Map(), answers = new Map();
function choose(length, count) {
  const key = `${length}:${count}`;
  if (selections.has(key)) return selections.get(key);
  const result = [];
  function enumerate(next, selected) {
    if (selected.length === count) { result.push(selected); return; }
    for (let index = next; index <= length - count + selected.length; index++)
      enumerate(index + 1, [...selected, index]);
  }
  enumerate(0, []); selections.set(key, result); return result;
}
function oracle(problemId, input) {
  if (problemId !== id) throw Error(`No independent edit-distance reference for ${problemId}`);
  const { word1, word2 } = input;
  if (![word1, word2].every(word => typeof word === 'string' && word.length <= 14))
    throw Error('The authored alignment oracle covers strings through length14.');
  const key = JSON.stringify([word1, word2]);
  if (answers.has(key)) return answers.get(key);
  const m = word1.length, n = word2.length;
  // These exact alignment bounds avoid enumerating the largest routine witnesses.
  // Equal strings pair every equal position for0. Empty input leaves only unpaired
  // positions. With disjoint alphabets every pair mismatches, so pairing min(m,n)
  // positions minimizes m+n-count at max(m,n); there are no cheaper equal pairs.
  if (word1 === word2) { answers.set(key, 0); return 0; }
  if (m === 0 || n === 0 || ![...new Set(word1)].some(character => word2.includes(character))) {
    const distance = Math.max(m, n); answers.set(key, distance); return distance;
  }
  // Pairing all positions on the shorter side gives this valid upper bound.
  let best = Math.max(m, n);
  for (let count = Math.min(m, n); count >= 0; count--) {
    const unpaired = m + n - 2 * count;
    if (unpaired >= best) continue;
    for (const source of choose(m, count)) for (const target of choose(n, count)) {
      let cost = unpaired;
      for (let index = 0; index < count && cost < best; index++)
        if (word1[source[index]] !== word2[target[index]]) cost++;
      best = Math.min(best, cost);
      if (best === Math.abs(m - n)) { answers.set(key, best); return best; }
    }
  }
  answers.set(key, best); return best;
}
module.exports = { cases, maximum, oracle };
