// Real existing-int compatibility only. Synthetic long helper/unit fixtures are separate.
const fs = require('node:fs');
const path = require('node:path');
const assert = require('node:assert/strict');
const { createHash } = require('node:crypto');
const { pathToFileURL } = require('node:url');
const { selectCases, loadRecords, helperClasses } = require('./long-tracing-profile.cjs');
const root = path.resolve(__dirname, '../../..');
const hash = buffer => createHash('sha256').update(buffer).digest('hex');
const base = process.env.FRONTEND_URL || 'http://127.0.0.1:5180';
const output = process.env.AUDIT_OUTPUT_DIR;
const baseline = process.env.AUDIT_BASELINE_DIR;
const classesFile = process.env.AUDIT_REGISTRY_CLASSES;
const jarFile = process.env.AUDIT_JAR_PATH;
const MAX_EXECUTIONS = 40;
const pace = require('../evidence/pace-executions.cjs')();
const seek = page => page.getByRole('slider', { name: 'Seek to step', exact: true });
const picker = page => page.getByRole('combobox', { name: 'Solution approach', exact: true });
const share = input => Buffer.from(JSON.stringify(input)).toString('base64url');
const identityFiles = [__filename, path.join(__dirname, 'long-tracing-profile.cjs'),
  path.join(__dirname, '../evidence/pace-executions.cjs'),
  path.join(__dirname, '../evidence/served-build-identity.cjs'),
  path.join(root, 'frontend/src/trace/decodeTrace.js'),
  path.join(root, 'frontend/src/trace/recursionTree.js')];
const identities = () => Object.fromEntries(identityFiles.map(file => [path.relative(root, file), hash(fs.readFileSync(file))]));

async function ready(page) {
  await picker(page).waitFor();
  await page.waitForFunction(element => !element.disabled, await picker(page).elementHandle());
}
async function push(page, target) {
  // Same native external navigation used by the existing Edit Distance lifecycle probe.
  await page.evaluate(url => {
    const state = { idx: (history.state?.idx ?? 0) + 1, key: crypto.randomUUID(), usr: null };
    history.pushState(state, '', url);
    dispatchEvent(new PopStateEvent('popstate', { state }));
  }, target);
}
async function safe(page, errors) {
  assert.deepEqual(errors, [], 'Browser exception');
  assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth), 'Page-wide overflow');
  assert(await page.locator('[data-recursion-diagram]').count() <= 1, 'Duplicate primary diagram');
}
async function source(page, run) {
  await page.getByRole('tab', { name: 'Code walkthrough', exact: true }).click();
  const button = page.getByRole('button', { name: 'Source', exact: true });
  if (await button.isVisible()) await button.click();
  const region = page.getByRole('region', { name: 'Java source', exact: true });
  await region.waitFor();
  const text = await region.locator(':scope > div').evaluateAll(nodes => nodes.map(node => node.lastElementChild.textContent).join('\n'));
  assert.equal(text, run.code, 'Displayed source differs from the committed response');
}
async function screenshot(page, target, filename) {
  await target.evaluate(node => {
    node.scrollIntoView({ block: 'start', inline: 'nearest', behavior: 'instant' });
    const rail = document.querySelector('[data-tour="view-rail"]');
    scrollBy({ top: node.getBoundingClientRect().top - Math.max(12, (rail?.getBoundingClientRect().bottom ?? 0) + 12), behavior: 'instant' });
  });
  await page.evaluate(() => new Promise(resolve => requestAnimationFrame(() => requestAnimationFrame(resolve))));
  const geometry = await target.evaluate(node => {
    const rect = element => { const r = element?.getBoundingClientRect();
      return r ? { top: r.top, bottom: r.bottom, left: r.left, right: r.right } : null; };
    return { target: rect(node), rail: rect(document.querySelector('[data-tour="view-rail"]')),
      width: innerWidth, height: innerHeight };
  });
  assert(geometry.target.top >= (geometry.rail?.bottom ?? 0) - 1, 'Screenshot target hidden by sticky rail');
  await page.screenshot({ path: filename, fullPage: false });
  return geometry;
}

async function main() {
  assert(output && baseline && classesFile && jarFile,
    'Require external AUDIT_OUTPUT_DIR, AUDIT_BASELINE_DIR, AUDIT_REGISTRY_CLASSES, AUDIT_JAR_PATH');
  const resolvedOutput = path.resolve(output);
  assert(!resolvedOutput.startsWith(root + path.sep), 'Keep compatibility evidence outside historical repository proofs');
  fs.mkdirSync(resolvedOutput, { recursive: true });
  const classRows = JSON.parse(fs.readFileSync(classesFile, 'utf8'));
  const classes = Object.fromEntries(classRows.map(row => [`${row.problemId}/${row.approachId}`, row.implementationClass]));
  const records = loadRecords(baseline, classes);
  const selected = selectCases(records, helperClasses(path.join(root, 'backend/src/main/java/com/dsa/ui/approach')));
  const { decodeTrace } = await import(pathToFileURL(path.join(root, 'frontend/src/trace/decodeTrace.js')));
  // Materialize nullable carried fields omitted by full JSON; never round/coerce values.
  const completeFull = steps => decodeTrace({ encoding: 'delta', steps: steps.map(step => ({ ...step, keyframe: true })) });
  const { buildRecursionTree } = await import(pathToFileURL(path.join(root, 'frontend/src/trace/recursionTree.js')));
  const types = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
  const scriptsBefore = identities(), jarBefore = hash(fs.readFileSync(jarFile));
  const served = await require('../evidence/served-build-identity.cjs')(base);
  const assets = Object.fromEntries(await Promise.all(served.assets.map(async asset => {
    const response = await fetch(new URL(asset, base)); assert.equal(response.status, 200);
    return [asset, hash(Buffer.from(await response.arrayBuffer()))];
  })));
  let executions = 0, admittedExecutions = 0;
  const rows = [], screenshots = [], requests = [];
  const receipt = { generated: new Date().toISOString(), status: 'running', scope: 'Existing int owners; not a new long-valued public owner',
    coverage: 'Six registry-derived presentation shapes. Each approach default runs in Chromium, alternate in Firefox; balanced phone/desktop and themes, not every input in every engine.',
    budget: MAX_EXECUTIONS, scriptsBefore, jarBefore, servedAssets: assets,
    registryClassesSha256: hash(fs.readFileSync(classesFile)), baselineManifestSha256: hash(fs.readFileSync(path.join(baseline, 'manifest.json'))),
    selected: selected.map(({ problemId, feature, records: rs }) => ({ problemId, feature, snapshots: rs.map(r => r.snapshotFile) })), rows, screenshots, requests };
  try {
    for (const engine of ['chromium', 'firefox']) {
      const browser = await types[engine].launch();
      try {
        for (let index = 0; index < selected.length; index++) {
          const item = selected[index], phone = (index + (engine === 'firefox' ? 1 : 0)) % 2 === 0;
          const theme = phone ? 'dark' : 'light', viewport = phone ? { width: 320, height: 568 } : { width: 1366, height: 768 };
          const page = await browser.newPage({ viewport, colorScheme: theme });
          page.setDefaultTimeout(30000); await pace(page);
          // A regression must fail the probe without flooding the real server.
          await page.route(url => /^\/api\/problems\/[^/]+\/execute$/.test(url.pathname), async route => {
            if (admittedExecutions >= MAX_EXECUTIONS) { await route.abort('aborted'); return; }
            admittedExecutions++; await route.fallback();
          });
          await page.addInitScript(theme => {
            localStorage.setItem('dsa-ui:seenWelcome', 'true'); localStorage.setItem('dsa-ui:theme', JSON.stringify(theme));
          }, theme);
          const errors = []; page.on('pageerror', error => errors.push(error.message));
          page.on('request', request => {
            const url = new URL(request.url());
            if (/^\/api\/problems\/[^/]+\/execute$/.test(url.pathname)) {
              executions++; requests.push({ engine, problemId: item.problemId, method: request.method(), url: url.pathname + url.search });
            }
          });
          const initial = page.waitForResponse(response => response.request().method() === 'GET'
            && new URL(response.url()).pathname === `/api/problems/${item.problemId}/execute`);
          await page.goto(`${base}/problem/${item.problemId}`);
          const canonicalResponse = await initial; assert.equal(canonicalResponse.status(), 200);
          const canonical = await canonicalResponse.json();
          const canonicalBaseline = records.find(r => r.response.problemId === item.problemId && r.summary.isDefault && r.inputKind === 'default');
          assert(canonicalBaseline, 'Missing canonical default snapshot');
          assert.deepEqual(decodeTrace(canonical), completeFull(canonicalBaseline.response.steps), 'Canonical control changed');
          await ready(page); assert.equal(executions <= MAX_EXECUTIONS, true);
          const metadata = await (await page.request.get(`${base}/api/problems/${item.problemId}`)).json();
          const inputKind = engine === 'chromium' ? 'default' : 'alternate';
          for (const approachId of ['recursion', 'memoization']) {
            const record = item.records.find(r => r.response.approachId === approachId && r.inputKind === inputKind);
            const actual = metadata.approaches.find(a => a.id === approachId);
            assert(actual, 'Selected registry approach absent from HTTP metadata');
            assert.deepEqual(actual, record.summary, 'HTTP metadata differs from registry snapshot');
            const input = record.response.resolvedInput;
            if (inputKind === 'alternate') assert.deepEqual(input, actual.alternateInput);
            else assert.deepEqual(input, Object.fromEntries(actual.inputSpec.fields.map(field => [field.name, field.defaultValue])));
            const before = executions;
            const waiting = page.waitForResponse(response => response.request().method() === 'POST'
              && new URL(response.url()).pathname === `/api/problems/${item.problemId}/execute`);
            await push(page, `/problem/${item.problemId}?${new URLSearchParams({ approach: approachId, input: share(input), step: '3' })}`);
            const response = await waiting; assert.equal(response.status(), 200);
            assert.deepEqual(response.request().postDataJSON(), input);
            const raw = await response.json(), steps = decodeTrace(raw), expected = record.response;
            assert.equal(raw.problemId, item.problemId); assert.equal(raw.approachId, approachId); assert.equal(raw.truncated, false);
            assert.deepEqual(raw.resolvedInput, input); assert.deepEqual(steps, completeFull(expected.steps));
            assert.equal(raw.code, expected.code); assert.deepEqual(raw.anchors, expected.anchors); assert.deepEqual(raw.complexity, expected.complexity);
            await ready(page);
            await page.waitForFunction(index => document.querySelector('input[aria-label="Seek to step"]')?.value === String(index), Math.min(2, steps.length - 1));
            assert.equal(executions, before + 1, 'Shared navigation executed more than once');
            await seek(page).fill(String(steps.length - 1));
            const tree = buildRecursionTree(steps, steps.length - 1);
            assert.equal(tree.truncated, false);
            if (tree.nodes.length) await page.getByRole('img', { name: `Recursion tree, ${tree.nodes.length} calls explored`, exact: true }).waitFor();
            else assert.equal(await page.locator('[data-recursion-diagram]').count(), 0, 'A no-call reduction must not invent recursive nodes');
            assert.equal(await page.locator('[data-recursion-diagram] g[data-state]').count(), tree.nodes.length);
            const final = steps.at(-1);
            assert(await page.getByTestId('step-state-summary').textContent().then(text => text.includes(`answer is ${final.variables.answer}`)));
            const viewRequests = executions;
            await source(page, raw);
            await page.getByRole('tab', { name: 'Analysis', exact: true }).click();
            const answer = page.getByRole('region', { name: 'Variables' }).locator('dt').filter({ hasText: /^answer$/ }).locator('..').locator('dd');
            assert.equal(await answer.textContent(), final.variables.answer);
            await page.getByRole('tab', { name: 'Playground', exact: true }).click();
            assert.equal(executions, viewRequests, 'Presentation change executed');
            assert.equal(await seek(page).inputValue(), String(steps.length - 1));
            let memoValues = null, zeroHitVerified = false;
            if (approachId === 'memoization' && final.dpTable?.cells?.length) {
              await page.getByText('Memo table', { exact: true }).click();
              const table = page.getByRole('table', { name: 'Dynamic programming table', exact: true });
              await table.waitFor();
              memoValues = await table.locator('td .dp-value').allTextContents();
              assert.deepEqual(memoValues, final.dpTable.cells.flat().map(cell => cell.value));
              if (final.variables.memoSlice) await page.getByText(`Showing memo slice: ${final.variables.memoSlice}. Other slices remain cached.`, { exact: true }).waitFor();
              const zeroHit = steps.findIndex(step => step.variables?.event === 'cache-hit' && step.variables.value === '0');
              if (zeroHit >= 0) {
                await seek(page).fill(String(zeroHit));
                await table.locator('td.dp-cell-read .dp-value').filter({ hasText: /^0$/ }).waitFor();
                zeroHitVerified = true;
                await seek(page).fill(String(steps.length - 1));
              }
              if (engine === 'chromium') {
                const filename = `${item.problemId}-${engine}-${viewport.width}-${theme}.png`;
                const geometry = await screenshot(page, table, path.join(resolvedOutput, filename));
                screenshots.push({ filename, sha256: hash(fs.readFileSync(path.join(resolvedOutput, filename))), geometry });
              }
            }
            if (approachId === 'memoization' && !steps.some(step => step.dpTable?.cells?.length)) {
              assert.equal(await page.getByText('Memo table', { exact: true }).count(), 0, 'A no-cache run must not invent a memo table');
            }
            await safe(page, errors); assert(executions <= MAX_EXECUTIONS);
            rows.push({ engine, browserVersion: browser.version(), problemId: item.problemId, feature: item.feature,
              approachId, inputKind, viewport, theme, input, answer: final.variables.answer,
              steps: steps.length, calls: tree.nodes.length, responseSha256: hash(JSON.stringify(raw)),
              sourceSha256: hash(raw.code), memoValues, zeroHitVerified, exactBaseline: true, viewsDoNotExecute: true });
            console.log(`PASS ${item.problemId} ${approachId} ${inputKind} ${engine} ${viewport.width} ${theme}`);
          }
          await page.close();
        }
      } finally { await browser.close(); }
    }
    assert.equal(rows.length, 24); assert.equal(executions, 36); assert.equal(screenshots.length, 6);
    assert(rows.some(row => row.zeroHitVerified), 'Known-zero cache read was not exercised');
    receipt.status = 'passed'; receipt.exitCode = 0;
  } catch (error) { receipt.status = 'failed'; receipt.exitCode = 1; receipt.error = error.stack; throw error;
  } finally {
    receipt.executions = executions; receipt.admittedExecutions = admittedExecutions;
    receipt.scriptsAfter = identities(); receipt.jarAfter = hash(fs.readFileSync(jarFile));
    try { assert.deepEqual(receipt.scriptsAfter, scriptsBefore); assert.equal(receipt.jarAfter, jarBefore); }
    catch (error) { receipt.status = 'failed'; receipt.exitCode = 1; receipt.identityError = error.stack; process.exitCode = 1; }
    fs.writeFileSync(path.join(resolvedOutput, 'compatibility.json'), JSON.stringify(receipt, null, 2) + '\n');
  }
}
if (require.main === module) main().catch(error => { console.error(error); process.exitCode = 1; });
module.exports = { main };
