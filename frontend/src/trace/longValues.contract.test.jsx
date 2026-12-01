import React from 'react';
import { render, screen, within } from '@testing-library/react';
import '@testing-library/jest-dom';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { decodeTrace } from './decodeTrace';
import { validComparisonSteps } from './validComparisonSteps';
import DpTableCanvas from '../components/DpTableCanvas';
import StepStateSummary from '../components/StepStateSummary';
import StateInspector from '../workspace/StateInspector';
import ApproachComparison from '../workspace/ApproachComparison';
import emittedFull from './fixtures/synthetic-long-full.json';
import emittedDelta from './fixtures/synthetic-long-delta.json';

const comparison = vi.hoisted(() => ({ results: null }));
vi.mock('../hooks/useApproachComparison', () => ({ default: () => ({
  pending: false, results: comparison.results, compare: vi.fn(), clear: vi.fn()
}) }));

// Synthetic transport-contract fixtures only: no public algorithm or admitted input
// claims these results. The backend helper separately verifies actual Long emission.
const VALUES = ['9007199254740993', '9223372036854775807', '-9223372036854775808',
  '-3000000001', '0', '1'];
const table = (value, state = 'known') => ({ rowLabels: ['state'], colLabels: ['result', 'pending'],
  cells: [[{ value, state }, { value: '·', state: 'void' }]] });
function response(value, encoding = 'delta') {
  return { encoding, steps: [
    { stepNumber: 1, activeLine: 1, keyframe: true, description: `Store ${value}`,
      dsType: 'RecursionTree', callStack: ['synthetic(0) #1'],
      variables: { event: 'store', value, calls: '1', callId: '1' }, dpTable: table(value, 'probe') },
    { stepNumber: 2, activeLine: 1, description: `Reuse ${value}`,
      variables: { event: 'cache-hit', value, calls: '2', callId: '2' }, dpTable: table(value, 'read') },
    { stepNumber: 3, activeLine: 1, description: `Answer = ${value}`,
      callStack: [], variables: { event: 'done', value, answer: value, calls: '2' } }
  ] };
}
afterEach(() => { comparison.results = null; });

describe('decimal-string long result contract (synthetic, not public owner coverage)', () => {
  it('decodes genuine synthetic TraceRunner long output exactly, including cache hits and the done result', () => {
    expect(emittedFull.problemId).toBe('synthetic-long-instrumentation');
    // Full JSON can omit nullable graph fields that the delta decoder materializes.
    const completeFull = decodeTrace({ encoding: 'delta',
      steps: emittedFull.steps.map(step => ({ ...step, keyframe: true })) });
    const decoded = decodeTrace(emittedDelta);
    expect(decoded).toEqual(completeFull);
    expect(decoded.at(-1).variables.answer).toBe('7000000000');
    for (const value of ['9007199254740992', '9007199254740993', '9223372036854775807', '-9223372036854775808', '0', '1', '-4']) {
      expect(decoded.some(step => step.variables.event === 'cache-hit' && step.variables.value === value)).toBe(true);
      expect(decoded.at(-1).dpTable.cells.flat().some(cell => cell.value === value && cell.state === 'known')).toBe(true);
    }
  });

  it.each(VALUES)('keeps %s exact through full and delta decode, cache and done', value => {
    const full = response(value, 'full');
    expect(decodeTrace(full)).toBe(full.steps);
    const decoded = decodeTrace(response(value));
    expect(decoded[0].variables.value).toBe(value);
    expect(decoded[1].variables.value).toBe(value);
    expect(decoded[1].dpTable.cells[0][0]).toEqual({ value, state: 'read' });
    expect(decoded[2].variables.answer).toBe(value);
    expect(decoded[2].dpTable.cells[0][0].value).toBe(value);
    expect(decoded[2].callStack).toEqual([]);
    expect(decoded[2].stepNumber).toBe(3);
    expect(validComparisonSteps(decoded)).toBe(true);
  });

  it.each(VALUES)('renders %s exactly in the memo cell and its accessible name', value => {
    render(<DpTableCanvas step={{ dpTable: table(value, 'read') }} />);
    const cell = screen.getByRole('cell', { name: `row state, column result: ${value} (read)` });
    expect(within(cell).getByText(value, { exact: true })).toHaveClass('dp-value');
    expect(screen.getByRole('cell', { name: 'row state, column pending: · (unknown)' })).toHaveClass('dp-cell-void');
  });

  it.each(VALUES)('preserves %s in analysis and the accessible state summary', value => {
    const step = decodeTrace(response(value)).at(-1);
    render(<><StateInspector step={step} steps={[step]} dsType="RecursionTree" />
      <StepStateSummary step={step} dsType="RecursionTree" /></>);
    const variables = screen.getByRole('region', { name: 'Variables' });
    const answer = within(variables).getByText('answer', { exact: true }).closest('div');
    expect(within(answer).getByText(value, { exact: true })).toBeVisible();
    expect(screen.getByTestId('step-state-summary')).toHaveTextContent(`answer is ${value}`);
    expect(screen.getByTestId('step-state-summary')).toHaveTextContent(`column result: ${value} (read)`);
  });

  function renderComparison(first, second) {
    const approaches = ['recursion', 'memoization'].map(id => ({ id, label: id,
      inputSpec: { fields: [{ name: 'n', label: 'N', constraints: { min: 0, max: 1 } }] } }));
    comparison.results = [first, second].map((value, i) => ({ run: {
      ...response(value, 'full'), approachId: approaches[i].id, resolvedInput: { n: 0 }, truncated: false
    } }));
    render(<ApproachComparison problemId="synthetic-helper-contract" approaches={approaches}
      run={{ approachId: 'recursion', resolvedInput: { n: 0 } }} onPrepare={vi.fn()} />);
  }

  it('distinguishes adjacent answers beyond 2^53 instead of rounding them into agreement', () => {
    const first = '9007199254740992', second = '9007199254740993';
    renderComparison(first, second);
    expect(screen.getByRole('status')).toHaveTextContent('The recorded answers differ; inspect the runs.');
    expect(within(screen.getByRole('region', { name: 'recursion comparison' })).getByText(first, { exact: true })).toBeVisible();
    expect(within(screen.getByRole('region', { name: 'memoization comparison' })).getByText(second, { exact: true })).toBeVisible();
  });

  it('allows equal signed-long boundary strings to agree without a numeric conversion', () => {
    renderComparison('9223372036854775807', '9223372036854775807');
    expect(screen.getByRole('status')).toHaveTextContent('Both complete runs recorded the same answer.');
    expect(screen.getAllByText('9223372036854775807', { exact: true })).toHaveLength(2);
  });

  it('rejects unquoted numeric debug answers rather than treating a lossy JSON number as exact', () => {
    const steps = response('9007199254740993', 'full').steps;
    steps.at(-1).variables.answer = 9007199254740992;
    expect(validComparisonSteps(steps)).toBe(false);
  });
});
