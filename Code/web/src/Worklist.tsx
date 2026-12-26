import { useReducer } from 'react';

// [reducer]
type Task = { id: number; name: string; done: boolean };
type State = { tasks: Task[]; filter: string; selected: ReadonlySet<number>; error: string };
type Action =
  | { type: 'filter'; text: string }
  | { type: 'toggle'; id: number }
  | { type: 'select'; ids: number[] }
  | { type: 'complete' | 'failed'; ids: number[] };

const mark = (tasks: Task[], ids: number[], done: boolean) =>
  tasks.map(t => (ids.includes(t.id) ? { ...t, done } : t));      // new rows only where needed

export function reducer(state: State, action: Action): State {
  switch (action.type) {
    case 'filter': return { ...state, filter: action.text };
    case 'toggle': {
      const selected = new Set(state.selected);
      if (!selected.delete(action.id)) selected.add(action.id);
      return { ...state, selected };
    }
    case 'select': return { ...state, selected: new Set(action.ids) };
    case 'complete': {
      const tasks = mark(state.tasks, action.ids, true);
      return { ...state, tasks, error: '', selected: new Set() };
    }
    case 'failed': {
      const tasks = mark(state.tasks, action.ids, false);
      return { ...state, tasks, error: 'Not saved. Try again.' };
    }
  }
}
// [/reducer]
// [worklist]
type Props = { start: Task[]; save: (ids: number[]) => Promise<void> };

export function Worklist({ start, save }: Props) {
  const [state, dispatch] = useReducer(reducer,
    { tasks: start, filter: '', selected: new Set<number>(), error: '' });
  const text = state.filter.toLowerCase();
  const shown = state.tasks.filter(t => !t.done && t.name.toLowerCase().includes(text));
  // only rows you can see: a hidden one must not be completed by mistake
  const chosen = shown.filter(t => state.selected.has(t.id)).map(t => t.id);

  async function complete() {
    dispatch({ type: 'complete', ids: chosen });                               // show it at once
    try { await save(chosen); }
    catch { dispatch({ type: 'failed', ids: chosen }); }                       // or take it back
  }

  return (
    <section aria-label="Worklist">
      <input aria-label="Filter" value={state.filter}
        onChange={e => dispatch({ type: 'filter', text: e.target.value })} />
      <button disabled={chosen.length === 0} onClick={complete}>Complete {chosen.length}</button>
      <label><input type="checkbox" checked={shown.length > 0 && chosen.length === shown.length}
        onChange={e => {
          dispatch({ type: 'select', ids: e.target.checked ? shown.map(t => t.id) : [] });
        }} /> All</label>
      <ul>
        {shown.map(t => (
          <li key={t.id}><label><input type="checkbox" checked={state.selected.has(t.id)}
            onChange={() => dispatch({ type: 'toggle', id: t.id })} /> {t.name}</label></li>
        ))}
      </ul>
      {state.error && <p role="alert">{state.error}</p>}
    </section>
  );
}
// [/worklist]
