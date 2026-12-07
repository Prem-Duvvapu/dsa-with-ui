// Actual owner boundary traces: canonical full table, known-zero memo reuse, and a
// target longer than its source. No fabricated responses or substitute executions.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
const { cases, maximum, oracle } = require('./distinct-subsequences-cases.cjs');
const { root, sourceHash, packageSnapshot } = require('../evidence/paired-input/api.cjs');
const id = cases[0].id;
function scenarios() {
  return ['chromium', 'firefox'].flatMap(engine => [
    ...[[320, 'dark'], [1366, 'light']].map(([width, theme]) => ({ engine, width, theme, form: 'canonical', label: 'canonical-maximum', input: maximum(id, 'canonical') })),
    { engine, width: 320, theme: 'dark', form: 'memoization', label: 'known-zero-reuse', input: cases[0].memoExtra['known-zero-reuse'] },
    { engine, width: 320, theme: 'dark', form: 'recursion', label: 'longer-target', input: cases[0].extra['longer-target'] }
  ]);
}
async function main() {
  const types = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
  const base = process.env.FRONTEND_URL || 'http://127.0.0.1:5180';
  const out = process.env.AUDIT_OUTPUT_DIR ? path.resolve(process.env.AUDIT_OUTPUT_DIR) : path.join(__dirname, id);
  fs.mkdirSync(out, { recursive: true });
  const localPackage = packageSnapshot(), servedBuild = await require('../evidence/served-build-identity.cjs')(base);
  const { decodeTrace } = await import(pathToFileURL(path.join(root, 'frontend/src/trace/decodeTrace.js')).href);
  const pace = require('../evidence/pace-executions.cjs')(), rows = [], screenshots = [];
  for (const engine of ['chromium', 'firefox']) {
    const browser = await types[engine].launch();
    try { for (const scenario of scenarios().filter(item => item.engine === engine)) {
      const { width, theme, form, label, input } = scenario, height = width === 320 ? 568 : 768;
      const page = await browser.newPage({ viewport: { width, height }, colorScheme: theme, reducedMotion: 'reduce' });
      page.setDefaultTimeout(30000); await pace(page);
      await page.addInitScript(theme => { localStorage.setItem('dsa-ui:seenWelcome', 'true'); localStorage.setItem('dsa-ui:theme', JSON.stringify(theme)); }, theme);
      const errors = []; let requests = 0;
      const execute = url => new URL(url).pathname === `/api/problems/${id}/execute`;
      page.on('pageerror', error => errors.push(error.message)); page.on('request', request => { if (execute(request.url())) requests++; });
      const pending = page.waitForResponse(response => execute(response.url()) && response.request().method() === 'POST');
      const encoded = Buffer.from(JSON.stringify(input)).toString('base64url');
      await page.goto(`${base}/problem/${id}?approach=${form}&input=${encoded}&step=4000`);
      const response = await pending; assert.equal(response.status(), 200); assert.deepEqual(response.request().postDataJSON(), input);
      const raw = await response.json(), steps = decodeTrace(raw), final = steps.at(-1);
      assert.equal(raw.problemId, id); assert.equal(raw.approachId, form); assert.equal(raw.truncated, false);
      assert.deepEqual(raw.resolvedInput, input); assert.equal(final.variables.answer, String(oracle(id, input))); assert.deepEqual(final.callStack, []);
      assert(steps.length < 4000);
      const seek = page.getByRole('slider', { name: 'Seek to step', exact: true });
      await page.waitForFunction(() => document.querySelector('input[aria-label="Seek to step"]')?.value === '0');
      await page.getByText(`This link pointed to step 4000, but this run has ${steps.length} steps. Showing step 1.`, { exact: true }).waitFor();
      await page.waitForFunction(() => !new URL(location.href).searchParams.has('step'));
      const beforeViews = requests; await seek.fill(String(steps.length - 1));
      if (final.dpTable) {
        if (form === 'memoization') await page.getByText('Memo table', { exact: true }).click();
        const table = page.locator('table.dp-table'); await table.waitFor();
        const cells = final.dpTable.cells.flat();
        assert.deepEqual(await table.locator('td .dp-value').allTextContents(), cells.map(cell => cell.value));
        const labels = final.dpTable.cells.flatMap((row, i) => row.map((cell, j) =>
          `row ${final.dpTable.rowLabels[i]}, column ${final.dpTable.colLabels[j]}: ${cell.value} (${cell.state === 'void' && cell.value === '·' ? 'unknown' : cell.state})`));
        assert.deepEqual(await table.locator('td').evaluateAll(nodes => nodes.map(node => node.getAttribute('aria-label'))), labels);
        if (form === 'canonical') {
          assert.equal(cells.length, (input.source.length + 1) * (input.target.length + 1));
          assert(cells.every(cell => /^\d+$/.test(cell.value)));
          const last = table.locator('td').last(); await last.scrollIntoViewIfNeeded();
          assert(await last.evaluate(node => { const cell = node.getBoundingClientRect(), viewport = node.closest('.dp-table-wrap').getBoundingClientRect();
            return cell.right > viewport.left && cell.left < viewport.right && cell.bottom > viewport.top && cell.top < viewport.bottom; }));
        } else {
          assert(steps.some(step => step.variables.event === 'cache-hit' && step.variables.value === '0'));
          assert(cells.some(cell => cell.value === '0' && cell.state !== 'void'));
          assert(cells.some(cell => cell.value === '·' && cell.state === 'void'));
        }
      }
      for (const view of ['Code walkthrough', 'Analysis', 'Playground']) {
        await page.getByRole('tab', { name: view, exact: true }).click();
        if (view === 'Code walkthrough') {
          const sourceButton = page.getByRole('button', { name: 'Source', exact: true }); if (await sourceButton.isVisible()) await sourceButton.click();
          const source = page.getByRole('region', { name: 'Java source', exact: true }); await source.waitFor();
          const shown = await source.locator(':scope > div').evaluateAll(nodes => nodes.map(node => node.lastElementChild.textContent).join('\n'));
          assert.equal(shown.replace(/\r\n/g, '\n'), raw.code.replace(/\r\n/g, '\n'));
        }
        assert.equal(await seek.inputValue(), String(steps.length - 1));
      }
      await page.getByRole('button', { name: 'Edit input', exact: true }).click();
      for (const [key, title] of Object.entries(cases[0].stringLabels)) assert.equal(await page.getByLabel(title, { exact: true }).inputValue(), input[key]);
      assert.equal(requests, beforeViews); assert.deepEqual(errors, []); assert(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth));
      let screenshot = null;
      if (engine === 'chromium' && form === 'canonical') {
        screenshot = `canonical-maximum-${width}-${theme}.png`;
        const stage = page.locator('[data-tour="canvas"]');
        await stage.evaluate(node => { node.scrollIntoView({ block: 'start', behavior: 'instant' }); const rail = document.querySelector('[data-tour="view-rail"]'); scrollBy(0, node.getBoundingClientRect().top - (rail?.getBoundingClientRect().bottom ?? 0) - 12); });
        await page.screenshot({ path: path.join(out, screenshot), fullPage: false });
        screenshots.push({ file: screenshot, sha256: sourceHash(fs.readFileSync(path.join(out, screenshot))), engine, width, theme, scope: 'viewport', inspected: false });
      }
      rows.push({ problemId: id, engine, width, theme, approachId: form, label, input, requestedStep: 4000, restoredStep: 1,
        steps: steps.length, answer: final.variables.answer, sourceHash: sourceHash(raw.code), requests, screenshot,
        passed: true, outOfRangeNoticeAndLinkReset: true, exactDraftRetained: true, noUnsolicitedExecution: true,
        sourceAndStepRetained: true, actualTableCellsAndAccessibleLabels: form !== 'recursion',
        allCanonicalCellsKnownAndLastReachable: form === 'canonical',
        zeroCacheReuseAndUnknownDistinct: form === 'memoization', longerTargetZero: label === 'longer-target', noOverflowOrErrors: true });
      await page.close(); console.log(`PASS Distinct boundary ${engine}/${width}/${label}`);
    } } finally { await browser.close(); }
  }
  assert.equal(rows.length, 8); assert.deepEqual(packageSnapshot(), localPackage); assert.deepEqual(await require('../evidence/served-build-identity.cjs')(base), servedBuild);
  fs.writeFileSync(path.join(out, 'boundary-results.json'), JSON.stringify({ generated: new Date().toISOString(), realBackend: true,
    buildMode: 'production-preview', servedBuild, localPackage, rows, screenshots,
    limits: 'Eight real response boundary journeys, with local full-table panning. Selected screenshots do not display every cell at once or certify real devices.' }, null, 2));
}
module.exports = { scenarios };
if (require.main === module) main().catch(error => { console.error(error); process.exitCode = 1; });
