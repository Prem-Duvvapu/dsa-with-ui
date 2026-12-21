import React from 'react';
import { render, screen, within } from '@testing-library/react';
import '@testing-library/jest-dom';
import { describe, expect, it } from 'vitest';
import GridCanvas, { GridCompanion } from './GridCanvas';

describe('GridCanvas', () => {
  it('shows a placeholder when there is no grid data', () => {
    render(<GridCanvas step={{}} />);
    expect(screen.getByText('No grid data available')).toBeInTheDocument();
  });

  it('renders every cell of the current step\'s grid', () => {
    render(<GridCanvas step={{ gridState: [[1, 0], [0, 1]] }} />);
    expect(screen.getAllByText('1')).toHaveLength(2);
    expect(screen.getAllByText('0')).toHaveLength(2);
  });

  it('falls back to the problem\'s default grid when the step carries none', () => {
    render(<GridCanvas step={{}} problem={{ defaultGrid: [[2]] }} />);
    expect(screen.getByText('2')).toBeInTheDocument();
  });
});

describe('GridCompanion', () => {
  it('shows an explicit empty state when the step carries no grid', () => {
    render(<GridCompanion step={{}} />);
    expect(screen.getByText('empty')).toBeInTheDocument();
  });

  it('renders inside a companion pane, titled and every cell present', () => {
    render(<GridCompanion step={{ gridState: [[1, 0], [1, 1]] }} title="Grid" />);

    expect(screen.getByLabelText('Grid')).toBeInTheDocument();
    expect(screen.getAllByText('1')).toHaveLength(3);
    expect(screen.getAllByText('0')).toHaveLength(1);
  });

  it('does not print per-cell coordinates the way the hero variant does', () => {
    // The companion pane is a fraction of the hero's width - the "(r,c)" subtitle that
    // fits under a 55px hero cell would overflow a 22px companion one.
    const { container: hero } = render(<GridCanvas step={{ gridState: [[1]] }} />);
    const { container: companion } = render(<GridCompanion step={{ gridState: [[1]] }} />);

    expect(hero.textContent).toContain('(0,0)');
    expect(companion.textContent).not.toContain('(0,0)');
  });

  it('keeps what the run emitted when a later step does not restate it', () => {
    // Measured app-wide: 1506 steps across 142 of 232 problems fell through to the
    // catalogue default mid-run, drawing the catalogue's data over the caller's input.
    const steps = [{ gridState: [[1, 0], [0, 1]] }, { description: 'narration only' }];
    render(<GridCanvas problem={{ defaultGrid: [[9, 9], [9, 9]] }} steps={steps} currentStepIndex={1} currentStep={steps[1]} />);
    expect(screen.getAllByText('1')).toHaveLength(2); expect(screen.queryByText('9')).not.toBeInTheDocument();
  });
});

describe('Nearest-one distance grids', () => {
  it.each(['nearest-cell-1', 'distance-nearest-1'])('renders both matrices for %s even at 9 by 9', (id) => {
    const grid = Array.from({ length: 9 }, () => Array(9).fill(0));
    grid[0][0] = 1;
    const gridState = grid.map((row, r) => row.map((_, c) => r + c));
    render(<GridCanvas problem={{ id }} resolvedInput={{ grid }} step={{ gridState }} />);
    for (const title of ['Input grid', 'Distance grid']) {
      const table = within(screen.getByRole('table', { name: title }));
      expect(table.getByRole('rowheader', { name: 'Row 8' })).toHaveTextContent('8');
      expect(table.getByRole('columnheader', { name: 'Column 0' })).toHaveTextContent('0');
      expect(table.getByRole('columnheader', { name: 'Column 8' })).toHaveTextContent('8');
      expect(table.getAllByRole('cell')).toHaveLength(81);
    }
  });

  it('does not infer an input grid from the distances or the default for an offline trace', () => {
    render(<GridCanvas problem={{ id: 'nearest-cell-1', defaultGrid: [[1]] }} step={{ gridState: [[0]] }} />);
    expect(screen.queryByRole('table', { name: 'Input grid' })).not.toBeInTheDocument();
    expect(screen.getByText('0')).toBeInTheDocument();
  });
});
