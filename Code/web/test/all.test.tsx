import { test, afterEach } from 'node:test';
import assert from 'node:assert/strict';
import { useCallback, useState } from 'react';
import { act, cleanup, fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Autocomplete } from '../src/Autocomplete';
import { Worklist, reducer } from '../src/Worklist';
import { Kanban, move } from '../src/Board';
import { useInfinite } from '../src/useInfinite';
import { added, makeStore, removed, selectPieces } from '../src/store';
import { getOrder, groupBy, label, retry, sleep } from '../src/api';

afterEach(() => cleanup());
const pause = (ms: number) => act(() => sleep(ms));
const until = (check: () => void) => waitFor(check, { timeout: 15_000 });     // patient, for a busy computer
const options = () => screen.queryAllByRole('option').map(x => x.textContent);

test('retry', async () => {
  let n = 0; assert.equal(await retry(async () => { if (++n < 3) throw new Error('x'); return 'ok'; }, 3, 1), 'ok'); assert.equal(n, 3);
  n = 0; await assert.rejects(retry(async () => { n++; throw new Error('always'); }, 3, 1), /always/); assert.equal(n, 3);
  n = 0; const at = performance.now(); await assert.rejects(retry(async () => { n++; throw new Error('x'); }, 3, 40)); assert.ok(performance.now() - at >= 20 + 40 - 5); 
});

test('getOrder', async () => {
  const real = globalThis.fetch; const answer = (body: unknown, status = 200) => { globalThis.fetch = (async () => new Response(JSON.stringify(body), { status })) as typeof fetch; };
  answer({ id: 'a', status: 'paid', cents: 5 }); assert.deepEqual(await getOrder('a'), { ok: true, data: { id: 'a', status: 'paid', cents: 5 } });
  for (const bad of [null, 5, {}, { id: 'a', status: 'lost', cents: 5 }, { id: 'a', status: 'paid', cents: 1.5 }, { id: 1, status: 'paid', cents: 5 }]) { answer(bad); assert.deepEqual(await getOrder('a'), { ok: false, error: 'unexpected answer' }); }
  answer({}, 404); assert.deepEqual(await getOrder('a'), { ok: false, error: 'status 404' });
  globalThis.fetch = (async () => { throw new TypeError('no network'); }) as typeof fetch; assert.deepEqual(await getOrder('a'), { ok: false, error: 'TypeError' });
  let asked = ''; globalThis.fetch = (async (u: string) => { asked = u; return new Response('{}'); }) as unknown as typeof fetch; await getOrder('../x?y'); assert.equal(asked, '/v1/orders/..%2Fx%3Fy');
  globalThis.fetch = real; assert.equal(label('paid'), 'Paid');
  assert.deepEqual(groupBy([1, 2, 3], x => (x % 2 ? 'odd' : 'even')), { odd: [1, 3], even: [2] });
});

test('autocomplete: keyboard, old answers, failure', async () => {
  const user = userEvent.setup({ delay: null }); const asked: string[] = []; const chosen: string[] = []; const wait: Record<string, number> = { pu: 350, pun: 5 };
  const load = async (q: string) => { asked.push(q); await sleep(wait[q] ?? 5); if (q === 'bad') throw new Error('x'); return q === 'pu' ? ['Puducherry', 'Pune', 'Purnia'] : q === 'pun' ? ['Pune', 'Punjab'] : []; };
  render(<Autocomplete label="City" load={load} onChoose={c => chosen.push(c)} />);
  const box = screen.getByRole('combobox', { name: 'City' });
  await user.type(box, 'pu'); await until(() => assert.deepEqual(asked, ['pu'], 'one request for two letters'));
  await user.type(box, 'n'); await until(() => assert.deepEqual(options(), ['Pune', 'Punjab']));
  await pause(500); assert.deepEqual(options(), ['Pune', 'Punjab'], 'the slow old answer is ignored');
  assert.equal(box.getAttribute('aria-expanded'), 'true'); assert.equal(screen.getByRole('status').textContent, '2 found');
  await user.keyboard('{ArrowUp}'); assert.equal(screen.getByRole('option', { selected: true }).textContent, 'Punjab', 'up from the start goes to the end');
  await user.keyboard('{ArrowDown}'); assert.equal(screen.getByRole('option', { selected: true }).textContent, 'Pune'); assert.equal(box.getAttribute('aria-activedescendant'), screen.getByRole('option', { selected: true }).id);
  await user.keyboard('{ArrowDown}{ArrowDown}'); assert.equal(screen.getByRole('option', { selected: true }).textContent, 'Pune', 'and round again');
  await user.keyboard('{Enter}'); assert.deepEqual(chosen, ['Pune']); assert.equal((box as HTMLInputElement).value, 'Pune'); assert.deepEqual(options(), []);
  await user.clear(box); await user.type(box, 'pun'); await until(() => assert.equal(options().length, 2)); await user.keyboard('{Escape}'); assert.deepEqual(options(), [], 'escape closes');
  await user.type(box, '{Backspace}'); await until(() => assert.ok(screen.getByText('Purnia'))); await user.click(screen.getByText('Purnia')); assert.deepEqual(chosen, ['Pune', 'Purnia'], 'a click works although the field loses focus');
  await user.clear(box); await user.type(box, 'bad'); await until(() => assert.equal(screen.getByRole('status').textContent, "Suggestions aren't available"));
  await user.clear(box); await pause(400); assert.deepEqual(options(), []);
});

test('worklist', async () => {
  const user = userEvent.setup(); let fail = false; const saved: number[][] = [];
  const start = ['Call Asha', 'Mail Bilal', 'Call Chen'].map((name, i) => ({ id: i + 1, name, done: false }));
  let answer = () => {};                                                        // the server answers when the test says so
  render(<Worklist start={start} save={ids => new Promise<void>((ok, no) => { answer = () => { if (fail) no(new Error('x')); else { saved.push(ids); ok(); } }; })} />);
  const rows = () => within(screen.getByRole('list')).queryAllByRole('listitem').map(x => x.textContent?.trim());
  await user.click(screen.getByLabelText('All')); assert.ok(screen.getByRole('button', { name: 'Complete 3' }));
  await user.type(screen.getByLabelText('Filter'), 'call'); assert.deepEqual(rows(), ['Call Asha', 'Call Chen']);
  assert.ok(screen.getByRole('button', { name: 'Complete 2' }), 'the hidden row is not counted');
  await user.click(screen.getByRole('button', { name: 'Complete 2' })); assert.deepEqual(rows(), [], 'gone at once'); assert.deepEqual(saved, []); await act(async () => answer()); assert.deepEqual(saved, [[1, 3]]);
  await user.clear(screen.getByLabelText('Filter')); assert.deepEqual(rows(), ['Mail Bilal']);
  fail = true; await user.click(screen.getByLabelText('Mail Bilal')); await user.click(screen.getByRole('button', { name: 'Complete 1' })); assert.deepEqual(rows(), []); await act(async () => answer());
  await until(() => assert.deepEqual(rows(), ['Mail Bilal'], 'back after the failure')); assert.equal(screen.getByRole('alert').textContent, 'Not saved. Try again.');
  const s = { tasks: start, filter: '', selected: new Set([1]), error: '' }; const next = reducer(s, { type: 'toggle', id: 1 }); assert.equal(s.selected.size, 1); assert.equal(next.selected.size, 0); assert.equal(next.tasks, s.tasks);
  const done = reducer(s, { type: 'complete', ids: [2] }); assert.equal(done.tasks[0], start[0], 'untouched rows stay the same object'); assert.notEqual(done.tasks[1], start[1]);
});

test('board', async () => {
  const b = { Todo: ['a', 'b'], Doing: [], Done: ['c'] }; const copy = structuredClone(b);
  assert.deepEqual(move(b, 'a', 'Doing'), { Todo: ['b'], Doing: ['a'], Done: ['c'] }); assert.deepEqual(b, copy); assert.equal(move(b, 'a', 'Todo'), b); assert.equal(move(b, 'a', 'Nowhere'), b);
  const user = userEvent.setup(); render(<Kanban start={b} />);
  await user.selectOptions(screen.getByLabelText('Move a'), 'Done'); assert.ok(within(screen.getByRole('region', { name: 'Done' })).getByText('a')); assert.ok(screen.getByText('Done (2)', { selector: 'h2' }));
  const data: Record<string, string> = {}; const dataTransfer = { setData: (k: string, v: string) => { data[k] = v; }, getData: (k: string) => data[k] };
  fireEvent.dragStart(screen.getByText('b', { selector: 'article' }), { dataTransfer }); fireEvent.drop(screen.getByRole('region', { name: 'Doing' }), { dataTransfer }); assert.ok(within(screen.getByRole('region', { name: 'Doing' })).getByText('b', { selector: 'article' }));
});

test('endless list', async () => {
  let eyes: { cb: (e: { isIntersecting: boolean }[]) => void; on: boolean }[] = []; let visible = true;
  globalThis.IntersectionObserver = class { cb; me; constructor(cb: never) { this.cb = cb; this.me = { cb: cb as never, on: false }; eyes.push(this.me); } observe() { this.me.on = true; setTimeout(() => this.me.on && this.me.cb([{ isIntersecting: visible }]), 0); } unobserve() { this.me.on = false; } disconnect() { this.me.on = false; } } as never;
  const asked: (string | undefined)[] = []; let fail = false;
  const load = async (c?: string) => { asked.push(c); await sleep(5); if (fail) throw new Error('x'); const n = Number(c ?? 0); if (n >= 1) visible = false; return { items: [n * 2, n * 2 + 1], next: n < 3 ? String(n + 1) : undefined }; };
  function List() { const { items, failed, more, end } = useInfinite<number>(load); return <><ul>{items.map(i => <li key={i}>{i}</li>)}</ul>{failed && <button onClick={() => void more()}>again</button>}<button onClick={() => { void more(); void more(); }}>twice</button><div ref={end} /></>; }
  const rows = () => screen.queryAllByRole('listitem').map(x => x.textContent); const after = async (n: number) => { await until(() => assert.equal(rows().length, n)); await pause(60); assert.equal(rows().length, n); };
  render(<List />); await after(4); assert.deepEqual(asked, [undefined, '1'], 'the first page was too short, so it went on by itself, then stopped');
  await userEvent.click(screen.getByText('twice')); await after(6); assert.deepEqual(asked, [undefined, '1', '2'], 'two calls at once load one page');
  fail = true; await userEvent.click(screen.getByText('twice')); await until(() => assert.ok(screen.getByText('again'))); assert.equal(asked.length, 4); fail = false;
  await userEvent.click(screen.getByText('again')); await after(8); assert.deepEqual(rows(), ['0', '1', '2', '3', '4', '5', '6', '7']); assert.equal(screen.queryByText('again'), null);
  await userEvent.click(screen.getByText('twice')); await pause(60); assert.equal(asked.length, 5, 'nothing after the last page');
  cleanup(); assert.ok(eyes.every(e => !e.on), 'the observer is gone');
});

test('store', () => {
  const store = makeStore(); const before = store.getState().cart; store.dispatch(added('pen')); store.dispatch(added('pen')); store.dispatch(added('mug'));
  assert.deepEqual(store.getState().cart, { pen: 2, mug: 1 }); assert.equal(selectPieces(store.getState()), 3); assert.deepEqual(before, {}); store.dispatch(removed('pen')); assert.equal(selectPieces(store.getState()), 1);
});

test('claims in the text', async () => {
  assert.deepEqual([10, 9, 1].sort(), [1, 10, 9]); assert.deepEqual(['1', '2', '3'].map(parseInt as never), [1, NaN, NaN]); assert.notEqual(0.1 + 0.2, 0.3);
  const a = [3, 1, 2]; assert.deepEqual(a.toSorted(), [1, 2, 3]); assert.deepEqual(a, [3, 1, 2]); assert.deepEqual(a.with(0, 9), [9, 1, 2]);
  // a parent that makes a new function for each render asks again and again
  let calls = 0; const user = userEvent.setup();
  function Parent({ stable }: { stable: boolean }) { const [, set] = useState(0); const same = useCallback(async () => { calls++; return ['x']; }, []); const fresh = async () => { calls++; return ['x']; }; return <><button onClick={() => set(n => n + 1)} onMouseDown={e => e.preventDefault()}>draw</button><Autocomplete label="L" load={stable ? same : fresh} onChoose={() => {}} /></>; }
  render(<Parent stable={false} />); await user.type(screen.getByRole('combobox'), 'q'); await until(() => assert.equal(calls, 1)); await user.click(screen.getByText('draw')); await until(() => assert.equal(calls, 2, 'asked again although nothing was typed')); cleanup();
  calls = 0; render(<Parent stable />); await user.type(screen.getByRole('combobox'), 'q'); await until(() => assert.equal(calls, 1)); await user.click(screen.getByText('draw')); await pause(700); assert.equal(calls, 1);
  // a changed key starts a component afresh
  function Field() { const [v, set] = useState(''); return <input aria-label="f" value={v} onChange={e => set(e.target.value)} />; }
  const { rerender } = render(<Field key="1" />); await user.type(screen.getByLabelText('f'), 'hello'); rerender(<Field key="1" />); assert.equal((screen.getByLabelText('f') as HTMLInputElement).value, 'hello'); rerender(<Field key="2" />); assert.equal((screen.getByLabelText('f') as HTMLInputElement).value, '');
});
