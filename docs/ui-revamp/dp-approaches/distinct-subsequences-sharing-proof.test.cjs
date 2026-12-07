// Pure URL-assertion tests; never used as runtime browser evidence.
const test = require('node:test');
const assert = require('node:assert/strict');
const { assertSharedRunLocation } = require('./distinct-subsequences-recovery.cjs');
const input = { source: 'zzz', target: 'zzz' };
const address = (value = input, approach = 'recursion', owner = 'distinct-subsequences') =>
  `https://example.test/problem/${owner}?${new URLSearchParams({ approach, input: Buffer.from(JSON.stringify(value)).toString('base64url') })}`;
test('successful-run sharing proof accepts the exact generated input and executable', () => {
  assert.equal(assertSharedRunLocation(address(), input, 'recursion'), true);
});
for (const [name, url] of [
  ['missing input', 'https://example.test/problem/distinct-subsequences?approach=recursion'],
  ['previous default run', address({ source: 'ababa', target: 'aba' })],
  ['different executable', address(input, 'memoization')],
  ['different problem', address(input, 'recursion', 'longest-common-subsequence')],
  ['missing target field', address({ source: 'zzz' })],
  ['malformed shared JSON', 'https://example.test/problem/distinct-subsequences?approach=recursion&input=not-json']
]) test(`successful-run sharing proof rejects ${name}`, () => {
  assert.throws(() => assertSharedRunLocation(url, input, 'recursion'));
});
