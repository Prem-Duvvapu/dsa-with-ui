// Independent oracle: enumerate ordered source-position combinations, then compare text.
// Counts index selections, not distinct subsequence strings; no prefix DP recurrence.
const id = 'distinct-subsequences';
const caps = {
  recursion: { source: 6, target: 10 }, memoization: { source: 10, target: 9 }, canonical: { source: 12, target: 10 }
};
const cases = [{
  id, input: { source: 'ababa', target: 'aba' }, answer: '4', roots: 1,
  stringLabels: { source: 'Source', target: 'Target' },
  draftStringField: 'source', draftStringValue: 'zzzzz',
  defaults: {
    recursion: { source: 'ababa', target: 'aba' },
    memoization: { source: 'rabbbit', target: 'rabbit' },
    canonical: { source: 'rabbbit', target: 'rabbit' }
  },
  rejected: { source: 'abababa', target: 'aba' },
  memoExtra: {
    'one-by-nine': { source: 'a', target: 'aaaaaaaaa' },
    'ten-by-one': { source: 'aaaaaaaaaa', target: 'a' },
    'ten-by-eight': { source: 'aaaaaaaaaa', target: 'aaaaaaaa' },
    'many-index-selections': { source: 'aaaaaaaaaa', target: 'aaaaa' },
    'known-zero-reuse': { source: 'ababababab', target: 'aaaaaaaaa' },
    'fitting-alternate': { source: 'babgbag', target: 'bag' }
  },
  extra: {
    match: { source: 'abc', target: 'abc' },
    repeated: { source: 'aaaaaa', target: 'aaa' },
    mismatch: { source: 'abc', target: 'z' },
    'longer-target': { source: 'ab', target: 'abba' }
  }
}];
function maximum(problemId, form) {
  if (problemId !== id) throw Error(`No authored Distinct Subsequences maximum for ${problemId}`);
  if (!Object.hasOwn(caps, form)) throw Error(`Unknown form ${form}`);
  return { source: 'a'.repeat(caps[form].source), target: 'a'.repeat(caps[form].target) };
}
function oracle(problemId, input) {
  if (problemId !== id) throw Error(`No independent Distinct Subsequences reference for ${problemId}`);
  const { source, target } = input;
  if (typeof source !== 'string' || typeof target !== 'string' || source.length > 12 || target.length > 10)
    throw Error('The authored position-combination oracle covers source<=12,target<=10.');
  let count = 0;
  function choose(next, selected) {
    if (selected.length === target.length) { if (selected === target) count++; return; }
    for (let index = next; index <= source.length - target.length + selected.length; index++)
      choose(index + 1, selected + source[index]);
  }
  choose(0, ''); return count;
}
module.exports = { cases, maximum, oracle, caps };
