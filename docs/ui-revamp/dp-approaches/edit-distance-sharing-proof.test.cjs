// Pure URL-assertion tests; never used as runtime browser evidence.
const test = require('node:test');
const assert = require('node:assert/strict');
const { assertSharedRunLocation } = require('./edit-distance-recovery.cjs');
const input = { word1: 'zzz', word2: 'zzz' };
const address = (value = input, approach = 'recursion', owner = 'edit-distance') =>
  `https://example.test/problem/${owner}?${new URLSearchParams({ approach, input: Buffer.from(JSON.stringify(value)).toString('base64url') })}`;
test('successful-run sharing proof accepts the exact generated input and executable', () => {
  assert.equal(assertSharedRunLocation(address(), input, 'recursion'), true);
});
for (const [name, url] of [
  ['missing input', 'https://example.test/problem/edit-distance?approach=recursion'],
  ['previous default run', address({ word1: 'cat', word2: 'cut' })],
  ['different executable', address(input, 'memoization')],
  ['different problem', address(input, 'recursion', 'longest-common-subsequence')],
  ['missing target field', address({ word1: 'zzz' })],
  ['malformed shared JSON', 'https://example.test/problem/edit-distance?approach=recursion&input=not-json']
]) test(`successful-run sharing proof rejects ${name}`, () => {
  assert.throws(() => assertSharedRunLocation(url, input, 'recursion'));
});
