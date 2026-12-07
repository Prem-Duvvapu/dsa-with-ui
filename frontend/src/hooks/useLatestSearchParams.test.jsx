import React, { Suspense, startTransition, useLayoutEffect } from 'react';
import { render, screen, fireEvent, act } from '@testing-library/react';
import '@testing-library/jest-dom';
import { describe, expect, it } from 'vitest';
import { MemoryRouter, Router, Routes, Route, useLocation, useNavigate } from 'react-router-dom';
import useLatestSearchParams from './useLatestSearchParams';

let location;
let navigateRef;
function Harness() {
  const [params, update] = useLatestSearchParams();
  const navigate = useNavigate();
  navigateRef = navigate;
  location = useLocation();
  return (
    <div>
      <output data-testid="q">{params.get('q') ?? ''}|{params.get('view') ?? ''}</output>
      <button onClick={() => { update((p) => p.set('q', 'tree')); update((p) => p.set('view', 'code')); }}>two writes</button>
      <button onClick={() => navigate('/?q=elsewhere')}>external</button>
      <button onClick={() => { update((p) => p.set('q', 'b')); update((p) => p.set('q', 'a')); }}>round trip</button>
    </div>
  );
}

const mount = (path = '/') => render(
  <MemoryRouter initialEntries={[path]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
    <Routes><Route path="/" element={<Harness />} /></Routes>
  </MemoryRouter>
);

describe('useLatestSearchParams', () => {
  it('shows a write at once and merges a second write in the same tick onto it', () => {
    mount('/?step=3');
    fireEvent.click(screen.getByText('two writes'));
    expect(screen.getByTestId('q')).toHaveTextContent('tree|code');
    const params = new URLSearchParams(location.search);
    expect([params.get('q'), params.get('view'), params.get('step')]).toEqual(['tree', 'code', '3']);
  });

  it('adopts a navigation it did not make', () => {
    mount('/?q=mine');
    expect(screen.getByTestId('q')).toHaveTextContent('mine|');
    fireEvent.click(screen.getByText('external'));
    expect(screen.getByTestId('q')).toHaveTextContent('elsewhere|');
  });

  it('does not treat its own delivered writes as external, however many land', () => {
    mount('/');
    for (let i = 0; i < 5; i += 1) fireEvent.click(screen.getByText('round trip'));
    expect(screen.getByTestId('q')).toHaveTextContent('a|');
    expect(location.search).toBe('?q=a');
  });

  it('adopts an external navigation even when it matches an earlier write of its own', () => {
    // The review's sequence: at ?q=a, write q=b then q=a in one tick, then navigate
    // elsewhere to ?q=b. String equality mistook that navigation for the stale own write.
    mount('/?q=a');
    fireEvent.click(screen.getByText('round trip'));
    expect(screen.getByTestId('q')).toHaveTextContent('a|');
    act(() => navigateRef('/?q=b'));
    expect(new URLSearchParams(location.search).get('q')).toBe('b');
    expect(screen.getByTestId('q')).toHaveTextContent('b|');
  });

  it('adopts an external navigation that reuses the location key, as page-load entries do', () => {
    // Browsers start the page-load entry, and any entry React Router did not create, with
    // location.key "default". Comparing keys alone missed a navigation between two such
    // entries, so a same-page link went unnoticed and an old run landed (review B1, in Chromium).
    const navigator = { replace: () => {}, push: () => {}, go: () => {}, createHref: (to) => String(to) };
    let seen;
    function Reader() {
      const [params] = useLatestSearchParams();
      seen = params.get('q');
      return null;
    }
    const at = (search) => (
      <Router location={{ pathname: '/', search, hash: '', state: null, key: 'default' }} navigator={navigator}>
        <Reader />
      </Router>
    );
    const { rerender } = render(at('?q=first'));
    expect(seen).toBe('first');
    rerender(at('?q=second'));
    expect(seen).toBe('second');
  });
});

// The navigation must render the hook and THEN suspend. A synchronous loop of writes
// never exposes render-only callback/state publication from an interrupted transition.
function concurrentHarness() {
  let release;
  const held = new Promise((resolve) => { release = resolve; });
  let blocked = true;
  const attempts = [];
  let committed;
  let navigate;

  function Gate() {
    const current = useLocation();
    if (blocked && new URLSearchParams(current.search).has('hold')) {
      attempts.push(current.pathname);
      throw held;
    }
    return null;
  }

  function Editor() {
    const [params, update, navigation] = useLatestSearchParams();
    const current = useLocation();
    const routerNavigate = useNavigate();
    useLayoutEffect(() => {
      committed = current;
      navigate = routerNavigate;
    });
    return (
      <>
        <label>Search<input value={params.get('q') ?? ''} onChange={(event) => {
          const value = event.target.value;
          update((next) => next.set('q', value));
        }} /></label>
        <output data-testid="kept">{params.get('keep')}</output>
        <output data-testid="navigation">{navigation}</output>
        <Gate />
      </>
    );
  }

  render(
    <MemoryRouter initialEntries={[{
      pathname: '/library', search: '?q=base&keep=committed', state: { owner: 'committed' },
    }]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <Suspense fallback={<p>Suspended destination</p>}><Editor /></Suspense>
    </MemoryRouter>
  );
  return {
    attempts,
    get committed() { return committed; },
    navigate: (...args) => navigate(...args),
    release: async () => {
      blocked = false;
      await act(async () => { release(); await held; });
    },
  };
}

describe('useLatestSearchParams interrupted navigation', () => {
  it.each(['/library', '/other'])('keeps committed path and state when urgent typing interrupts a suspended navigation to %s', async (destination) => {
    const harness = concurrentHarness();
    try {
      await act(async () => {
        startTransition(() => harness.navigate(`${destination}?q=speculative&keep=speculative&hold=1`, {
          state: { owner: 'speculative' },
        }));
      });
      expect(harness.attempts).toContain(destination);
      expect(screen.queryByText('Suspended destination')).not.toBeInTheDocument();
      expect(screen.getByLabelText('Search')).toHaveValue('base');
      expect(harness.committed.pathname).toBe('/library');

      fireEvent.change(screen.getByLabelText('Search'), { target: { value: 't' } });
      expect(screen.getByLabelText('Search')).toHaveValue('t');
      expect(screen.getByTestId('kept')).toHaveTextContent('committed');
      expect(harness.committed.pathname).toBe('/library');
      expect(harness.committed.state.owner).toBe('committed');
      expect(harness.committed.search).toBe('?q=t&keep=committed');
      fireEvent.change(screen.getByLabelText('Search'), { target: { value: 'ty' } });
      fireEvent.change(screen.getByLabelText('Search'), { target: { value: 'typed' } });
      expect(screen.getByLabelText('Search')).toHaveValue('typed');
      expect(harness.committed.search).toBe('?q=typed&keep=committed');
      expect(screen.getByTestId('navigation')).toHaveTextContent('0');

      await harness.release();
      expect(screen.getByLabelText('Search')).toHaveValue('typed');
      expect(harness.committed.pathname).toBe('/library');
      expect(harness.committed.state.owner).toBe('committed');
      expect(harness.committed.search).toBe('?q=typed&keep=committed');
      expect(screen.getByTestId('navigation')).toHaveTextContent('0');

      // A history entry carrying a delivered (now retired) own token is external
      // when reached again. It must not suppress restoration on Back/Forward.
      await act(async () => harness.navigate('/library?q=external&keep=external', {
        state: { owner: 'external' },
      }));
      expect(screen.getByLabelText('Search')).toHaveValue('external');
      expect(screen.getByTestId('kept')).toHaveTextContent('external');
      expect(screen.getByTestId('navigation')).toHaveTextContent('1');
      await act(async () => harness.navigate(-1));
      expect(screen.getByLabelText('Search')).toHaveValue('typed');
      expect(screen.getByTestId('kept')).toHaveTextContent('committed');
      expect(harness.committed.state.owner).toBe('committed');
      expect(screen.getByTestId('navigation')).toHaveTextContent('2');
      await act(async () => harness.navigate(1));
      expect(screen.getByLabelText('Search')).toHaveValue('external');
      expect(harness.committed.state.owner).toBe('external');
      expect(screen.getByTestId('navigation')).toHaveTextContent('3');
    } finally {
      await harness.release();
    }
  });
});
