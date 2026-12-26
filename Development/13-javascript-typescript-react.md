# JavaScript, TypeScript and React

> How the language and React really work, four components that interviewers ask for, and a frontend design from start to finish. All code was type-checked and tested. The quick questions are in part 11 of `6-quick-revision`.

**Contents**

- [1. How JavaScript runs](#1-how-javascript-runs)
  - [1.1 One thread, two queues](#11-one-thread-two-queues)
  - [1.2 Traps that look harmless](#12-traps-that-look-harmless)
  - [1.3 Promises](#13-promises)
- [2. TypeScript that helps](#2-typescript-that-helps)
  - [2.1 Three habits](#21-three-habits)
  - [2.2 A generic function](#22-a-generic-function)
  - [2.3 Words and settings](#23-words-and-settings)
- [3. React](#3-react)
  - [3.1 What happens after a click](#31-what-happens-after-a-click)
  - [3.2 Do you need an effect?](#32-do-you-need-an-effect)
  - [3.3 Where does state belong?](#33-where-does-state-belong)
  - [3.4 Redux Toolkit](#34-redux-toolkit)
  - [3.5 It's slow. What do you do?](#35-its-slow-what-do-you-do)
- [4. Four components they ask for](#4-four-components-they-ask-for)
  - [4.1 Search box with suggestions](#41-search-box-with-suggestions)
  - [4.2 A list with a filter and many choices](#42-a-list-with-a-filter-and-many-choices)
  - [4.3 A board with cards to drag](#43-a-board-with-cards-to-drag)
  - [4.4 An endless list](#44-an-endless-list)
- [5. A frontend design from start to finish](#5-a-frontend-design-from-start-to-finish)
- [6. Speed and access for everybody](#6-speed-and-access-for-everybody)
  - [6.1 A measure is bad](#61-a-measure-is-bad)
  - [6.2 Access](#62-access)
- [7. "What do you do when...?"](#7-what-do-you-do-when)
- [8. Questions they ask](#8-questions-they-ask)
- [9. Practise: 2 hours](#9-practise-2-hours)

## 1. How JavaScript runs

### 1.1 One thread, two queues

Your code, the answers to clicks and the drawing of the page share **one thread**. The browser runs the current code to its end. Then it takes **all** microtasks (promises, `await`), then **one** task (a timer, a click, an answer from the network), and it may draw. Then it starts again.

```js
console.log('1');
setTimeout(() => console.log('2'), 0);
Promise.resolve().then(() => console.log('3'));
(async () => {
  console.log('4');
  await null;                    // everything after this line is a microtask
  console.log('5');
})();
queueMicrotask(() => console.log('6'));
console.log('7');
```

It prints **1 4 7 3 5 6 2.** First everything that runs straight through: 1, 4 and 7. Then the microtasks in the order they were made: 3, 5 and 6. The timer comes last, although it was set to 0.

- A loop of two seconds freezes the page for two seconds. `async` doesn't help, because the loop is still in the same thread. Cut the work into pieces, or move it into a **web worker**.
- Everything over 50 ms is called a *long task*. That's what makes a page feel slow.

### 1.2 Traps that look harmless

| You write | What happens | Better |
| --- | --- | --- |
| `for (var i = 0; i < 3; i++) setTimeout(() => log(i))` | 3 3 3. There's one `i` for all | `let`: a new one in each round |
| `const f = user.hello; f()` | `this` is lost: it depends on who calls | `user.hello.bind(user)`, or an arrow function |
| `['1', '2', '3'].map(parseInt)` | 1, NaN, NaN. `map` also passes the position | `map(Number)` |
| `[10, 9, 1].sort()` | 1, 10, 9. It sorts as text, and changes the array | `toSorted((a, b) => a - b)` |
| `0.1 + 0.2 === 0.3` | False | Money in whole cents |
| `{...order}` | Copies one level. The list inside is still shared | `structuredClone(order)` |
| `if (count)` | 0 is false too | `count !== undefined`, or `count ?? 10` |
| `items.forEach(async x => ...)` | Nobody waits | `for...of`, or `Promise.all(items.map(...))` |

### 1.3 Promises

- **Both at once:** `const [user, orders] = await Promise.all([getUser(id), getOrders(id)])`. Two `await` lines, one after the other, take the sum of both times.
- `fetch` **only fails if there's no answer.** A 404 or a 500 is an answer. So check `ok`.
- **Always set a time limit:** `fetch(url, { signal: AbortSignal.timeout(5000) })`.
- **An error in a promise that nobody waits for** gets lost. Return the promise, or `await` it.

```ts
export const sleep = (ms: number) => new Promise<void>(done => setTimeout(done, ms));

export async function retry<T>(work: () => Promise<T>, tries = 3, wait = 200): Promise<T> {
  for (let i = 1; ; i++) {
    try {
      return await work();                            // without await, the catch below sees nothing
    } catch (error) {
      if (i >= tries) throw error;
      await sleep(wait * 2 ** (i - 1) * (0.5 + Math.random() / 2));  // longer each time, and random
    }
  }
}
```

Repeat only what's safe to repeat. After a 400 it's useless, because the request will still be wrong.

## 2. TypeScript that helps

### 2.1 Three habits

1. **Make wrong states impossible.** A union with a tag (`ok`) can't be both a success and an error.
2. **Check what comes from outside.** Types are gone when the program runs. A library such as Zod does it for larger objects.
3. **Let the compiler find the forgotten case,** with `never`.

```ts
type Order = { id: string; status: 'new' | 'paid' | 'sent'; cents: number };
type Result<T> = { ok: true; data: T } | { ok: false; error: string };

function isOrder(x: unknown): x is Order {           // types are gone at run time, so look yourself
  if (typeof x !== 'object' || x === null) return false;
  const o = x as Partial<Order>;
  return typeof o.id === 'string' && Number.isInteger(o.cents)
    && (o.status === 'new' || o.status === 'paid' || o.status === 'sent');
}

export async function getOrder(id: string): Promise<Result<Order>> {
  try {
    const url = `/v1/orders/${encodeURIComponent(id)}`;
    const answer = await fetch(url, { signal: AbortSignal.timeout(5000) });
    if (!answer.ok) return { ok: false, error: `status ${answer.status}` };    // 404 doesn't throw
    const body: unknown = await answer.json();
    return isOrder(body) ? { ok: true, data: body } : { ok: false, error: 'unexpected answer' };
  } catch (e) {
    return { ok: false, error: e instanceof Error ? e.name : 'unknown' };    // no network, too slow
  }
}

export function label(status: Order['status']): string {
  switch (status) {
    case 'new': return 'Waiting for payment';
    case 'paid': return 'Paid';
    case 'sent': return 'On its way';
    default: return status satisfies never;            // forget a new status, and it won't compile
  }
}
```

### 2.2 A generic function

`T` is the item and `K` the kind of key. `Partial`, because a group may not exist. So the compiler makes you think of `undefined`:

```ts
export function groupBy<T, K extends string>(items: readonly T[], key: (item: T) => K) {
  const groups: Partial<Record<K, T[]>> = {};
  for (const item of items) (groups[key(item)] ??= []).push(item);
  return groups;
}
```

### 2.3 Words and settings

| Word | What to know |
| --- | --- |
| `strict` | Always on. Without it, `null` isn't checked at all |
| `noUncheckedIndexedAccess` | `items[0]` may be `undefined`. It isn't part of `strict` |
| `unknown` or `any` | Check before you use it. Or no checks at all, and that spreads to everything it touches |
| `as` | "Be quiet, I know better." Each one is a place where the compiler can't help you |
| `satisfies` | Checks the shape, and keeps the exact type |
| `enum` | Rarely. A union of texts needs no code when it runs, and Node can start such files directly |
| `T extends U ? X : Y` | A choice between types. `infer` picks a part out: that's how `ReturnType` works |
| `readonly` | Only the compiler checks it. `Object.freeze` works when it runs, one level deep |

**Moving a large project to TypeScript:** allow both kinds of files, begin with the parts that others use, switch on `strict` folder by folder, and count the `any`s in the build so that they only go down.

## 3. React

### 3.1 What happens after a click

![An event sets new state. React calls the components again, which is the render. It compares the result with the old one, and the commit changes the page. After that the effects run, and they may set state again.](images/javascript-what-happens-after-a-click.png)

*Render may run several times or be thrown away. So it must not change anything outside.*

- **State is a photo of one render.** `setCount(count + 1)` twice adds one. `setCount(c => c + 1)` twice adds two.
- **A component renders again** when its own state changes, when its parent renders, or when a context that it reads changes.
- **The** `key` **says who's who.** Change it, and the component starts afresh. That's the simplest way to empty a form.
- **Hooks run in a fixed order,** because React finds them by their position. So never put one into an `if` or a loop.

### 3.2 Do you need an effect?

| You want to | Do this |
| --- | --- |
| Work something out from state or props | Do it while rendering. No effect, and no second state |
| Do something after a click | In the handler of the click |
| Start afresh when the user changes | `key={userId}` |
| Load data | A query library such as TanStack Query. Or an effect that stops the old request |
| Listen to something outside React | An effect that starts it, and returns a function that ends it |

An effect that runs forever usually has an object or a function in its list that's new in every render.

### 3.3 Where does state belong?

| What | Where |
| --- | --- |
| What the server knows | A query cache. It loads, remembers, repeats, and loads again after a change |
| Filter, page, open tab | In the address. Then a link shows everybody the same thing |
| One component needs it | `useState`. Several values that change together: `useReducer` |
| User, language, colours | Context. Everyone who reads it renders again |
| Many screens change it | Redux Toolkit, or something smaller such as Zustand |

### 3.4 Redux Toolkit

```ts
const cart = createSlice({
  name: 'cart',
  initialState: {} as Record<string, number>,               // product → pieces
  reducers: {
    added(state, { payload: id }: PayloadAction<string>) {
      state[id] = (state[id] ?? 0) + 1;
    },
    removed(state, { payload: id }: PayloadAction<string>) { delete state[id]; },
  },
});
export const { added, removed } = cart.actions;
export const makeStore = () => configureStore({ reducer: { cart: cart.reducer } });
type RootState = ReturnType<ReturnType<typeof makeStore>['getState']>;
export const selectPieces = (s: RootState) => Object.values(s.cart).reduce((sum, n) => sum + n, 0);
```

It looks as if the reducer changed the old state. It works on a draft, and Redux Toolkit makes the copy. Outside of `createSlice`, never do this. A component reads one part with `useSelector(selectPieces)`, and renders again only if that part has changed. Context can't do that.

### 3.5 It's slow. What do you do?

1. **Measure** with the *Profiler* in React's developer tools: who renders, how long, and why?
2. **Move the state down** to the component that needs it, so that fewer others render.
3. **Draw only the rows you can see** (virtualisation), from a few hundred rows on.
4. `memo` skips a component if all its props are the same. An object or function made in the parent is new each time, so keep it with `useMemo` or `useCallback`. React's compiler can do all of this for you.
5. **Let the input go first:** `useDeferredValue(text)` gives the slow list the new text a moment later.

## 4. Four components they ask for

In 45 minutes: ask what's needed (5), name the state and the components (5), write the simple version (20), then errors, keyboard and tests (15).

### 4.1 Search box with suggestions

```tsx
type Props = {
  label: string;
  load: (text: string, signal: AbortSignal) => Promise<string[]>;    // the same function each time
  onChoose: (item: string) => void;
};

export function Autocomplete({ label, load, onChoose }: Props) {
  const id = useId();
  const [text, setText] = useState('');
  const [items, setItems] = useState<string[]>([]);
  const [active, setActive] = useState(-1);
  const [open, setOpen] = useState(false);
  const [failed, setFailed] = useState(false);
  const shown = open && text.trim() ? items : [];       // worked out here, not stored a second time

  useEffect(() => {
    if (!open || !text.trim()) return;
    const stop = new AbortController();
    const timer = setTimeout(async () => {
      let found: string[] = [], failed = false;
      try { found = await load(text, stop.signal); } catch { failed = true; }
      if (stop.signal.aborted) return;                  // an old answer never overwrites a new one
      setItems(found); setFailed(failed); setActive(-1);
    }, 250);
    return () => { clearTimeout(timer); stop.abort(); };
  }, [text, open, load]);

  function choose(item: string) {
    setText(item); setOpen(false); onChoose(item);
  }

  function onKeyDown(e: KeyboardEvent) {
    const n = shown.length;
    if (e.key === 'Escape') setOpen(false);
    if (!n || !['Enter', 'ArrowDown', 'ArrowUp'].includes(e.key)) return;
    e.preventDefault();
    if (e.key === 'ArrowDown') setActive((active + 1) % n);
    else if (e.key === 'ArrowUp') setActive((active <= 0 ? n : active) - 1);
    else if (active >= 0) choose(shown[active]);
  }

  return (
    <div>
      <label htmlFor={id}>{label}</label>
      <input id={id} role="combobox" aria-expanded={shown.length > 0} aria-controls={`${id}-list`}
        aria-autocomplete="list" aria-activedescendant={active >= 0 ? `${id}-${active}` : undefined}
        value={text} onChange={e => { setText(e.target.value); setOpen(true); }}
        onKeyDown={onKeyDown} onBlur={() => setOpen(false)} />
      <ul id={`${id}-list`} role="listbox" aria-label={label} hidden={shown.length === 0}>
        {shown.map((item, i) => (
          <li key={item} id={`${id}-${i}`} role="option" aria-selected={i === active}
            onMouseDown={e => { e.preventDefault(); choose(item); }}>{item}</li>
        ))}
      </ul>
      <p role="status">
        {failed ? "Suggestions aren't available" : shown.length ? `${shown.length} found` : ''}
      </p>
    </div>
  );
}
```

**What they check:** one request and not one for each letter. An old, slow answer never wins. The arrow keys, Enter and Escape work. A click works, although the field loses the focus first. An error is said aloud (`role="status"`). And `load` must be the same function each time, or it asks again after every render of the parent.

**How you test it,** the way a person uses it:

```ts
await user.type(screen.getByRole('combobox', { name: 'City' }), 'pun');
await user.click(await screen.findByRole('option', { name: 'Pune' }));     // waits until it's there
expect(onChoose).toHaveBeenCalledWith('Pune');
```

### 4.2 A list with a filter and many choices

First the changes, as a pure function that you can test without a browser:

```tsx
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
```

**What they check:** the visible rows are worked out and not stored. Rows hidden by the filter aren't completed by mistake. The change shows at once and goes back if saving fails (*optimistic update*).

### 4.3 A board with cards to drag

```tsx
export type Board = Record<string, string[]>;                 // column → cards, in order

export function move(board: Board, card: string, to: string): Board {
  if (!(to in board) || board[to].includes(card)) return board;
  const next: Board = {};
  for (const name of Object.keys(board)) next[name] = board[name].filter(c => c !== card);
  next[to].push(card);                                        // our own new list, so this is fine
  return next;
}

export function Kanban({ start }: { start: Board }) {
  const [board, setBoard] = useState(start);
  const names = Object.keys(board);
  return (
    <div className="board">
      {names.map(name => (
        <section key={name} aria-label={name}
          onDragOver={e => e.preventDefault()}               // without this, nothing can be dropped
          onDrop={e => {
            const card = e.dataTransfer.getData('text/plain');
            setBoard(b => move(b, card, name));
          }}>
          <h2>{name} ({board[name].length})</h2>
          {board[name].map(card => (
            <article key={card} draggable
              onDragStart={e => e.dataTransfer.setData('text/plain', card)}>
              {card}
              <select aria-label={`Move ${card}`} value={name}     // the way for keyboard and phone
                onChange={e => { const to = e.target.value; setBoard(b => move(b, card, to)); }}>
                {names.map(n => <option key={n}>{n}</option>)}
              </select>
            </article>
          ))}
        </section>
      ))}
    </div>
  );
}
```

**What they check:** `move` is a pure function. Without `preventDefault` in `onDragOver`, nothing can be dropped. Dragging doesn't work with a keyboard, and the browser's own version hardly works on a phone, so there's a list to choose from as well. For the order within a column, add the position to `move`.

### 4.4 An endless list

```ts
type Page<T> = { items: T[]; next?: string };

export function useInfinite<T>(load: (cursor?: string) => Promise<Page<T>>) {
  const [items, setItems] = useState<T[]>([]);
  const [failed, setFailed] = useState(false);
  const now = useRef({ busy: false, done: false, cursor: undefined as string | undefined });

  const more = useCallback(async () => {
    const s = now.current;
    if (s.busy || s.done) return false;                     // never the same page twice
    s.busy = true;
    try {
      const page = await load(s.cursor);
      s.cursor = page.next; s.done = !page.next;
      setItems(old => [...old, ...page.items]); setFailed(false);
      return !s.done;
    } catch { setFailed(true); return false; }              // show a button that calls more() again
    finally { s.busy = false; }
  }, [load]);

  const end = useCallback((node: Element | null) => {     // <div ref={end} /> stands below the list
    if (!node) return;
    const eye = new IntersectionObserver(async ([entry]) => {
      if (entry.isIntersecting && await more()) {
        eye.unobserve(node); eye.observe(node);              // still in view? Then it calls again
      }
    }, { rootMargin: '400px' });                            // start before the user gets there
    eye.observe(node);
    return () => eye.disconnect();
  }, [more]);

  return { items, failed, more, end };
}
```

**What they check:** no page twice. If the first page is too short to fill the screen, it goes on by itself. After an error it stops, and a button tries again. A cursor and not a page number, or new entries push others onto the next page. And after a thousand rows: draw only the visible ones.

## 5. A frontend design from start to finish

"Design the task list of a sales app." A million people a month, up to 10,000 rows for each, filters, many choices, changes from colleagues.

| Step | What to say |
| --- | --- |
| Scope, 5 minutes | Who uses it, on which devices? Which three actions matter? How fresh must it be? Offline? Languages? |
| Screens and parts | Page → command bar, filter, list → row → details. Say which part owns which state |
| Data | Rows by id, and lists of ids for each filter. So a changed row is right everywhere |
| API | `GET /tasks?filter=mine&after=c81&limit=50`: a cursor, only the fields that the row shows, and an `ETag`. `POST /tasks/complete` with a list of ids and a key against repeats |
| Drawing | Only the visible rows. Fixed row height, or measure. Load the next page 400 pixels before the end |
| Changes | Show them at once, and take them back after an error. With a version for each row, so nobody overwrites a colleague. Say which of 50 rows failed |
| Live | Server-sent events with the ids that changed. Load again after a lost connection |
| Speed | First rows within 2.5 seconds on a normal laptop. Code split by page, the first list sent along with the page |
| Access | A real table or list. Everything works with the keyboard. The number of chosen rows is said aloud |
| Errors | Each part fails alone (error boundary). An empty list, no network and no permission look different |
| Running it | Behind a flag, 1% first. Real users' measurements, errors by version, and how often people finish a task |

## 6. Speed and access for everybody

### 6.1 A measure is bad

| Measure | What helps |
| --- | --- |
| LCP: the main part comes late | Look first at the server's answer, then at what blocks drawing. Send HTML from the server or the CDN. Load the main picture early (`fetchpriority="high"`), and never lazily |
| INP: it reacts slowly | Cut long tasks into pieces. Less work in the handler: show the change first, do the rest afterwards. Fewer elements on the page |
| CLS: things jump | Width and height for pictures. Keep room for what comes later. Fonts with a similar replacement |
| Too much JavaScript | Look at what's inside with a bundle analyser. One huge library for one function? Split by page, load on demand |

**Caching:** files with a hash in the name stay for a year (`immutable`). The HTML itself is asked for each time (`no-cache`).

### 6.2 Access

| Rule | How you check it |
| --- | --- |
| Use the real element: `button`, `label`, `dialog`, `h1` | It then works with keyboard and screen reader by itself. ARIA only fills gaps |
| Everything works with the keyboard | Put the mouse away. Tab, Enter, Space, Escape. You always see where you are |
| Focus goes where people expect it | Into the dialog, and back to the button afterwards. `dialog.showModal()` does both |
| Enough contrast | 4.5 to 1 for normal text, 3 to 1 for large text and controls |
| Never colour alone | "Overdue" as a word or a symbol, too |
| Changes are said aloud | `role="status"`, or `role="alert"` for errors |
| Test it | A tool such as axe finds perhaps a third to a half. Then use a screen reader yourself |

## 7. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| The page is empty after a release | Old pages ask for files that are gone. Keep the old files for a few weeks, and never cache the HTML. Reload once when a file can't be loaded |
| It only fails for some users | Collect errors with version, browser and source maps. Then compare who has it: browser, language, amount of data, flags |
| Typing is slow | The profiler shows what renders with each letter. Move the state down, draw fewer rows, let the list follow later |
| "Hydration failed" | Server and browser drew different things: a date, a random number, a check for `window`. Do that after the first render |
| Memory grows | Take two heap snapshots and compare. Look for timers, listeners, and caches without a limit |
| The user saved, and sees the old value | The cache doesn't know. After saving, mark that query as old, or put the answer into it |
| Two clicks send two orders | Disable the button while it runs, **and** send a key against repeats. The button alone isn't enough |
| A test fails now and then | It waits for a time and not for a result. Use `findBy...` and roles. Answer the network yourself |
| A library needs an old React | Look for a successor first. Then a small copy of what you need. A second React on the page is the last way out |

## 8. Questions they ask

| They ask | Short answer |
| --- | --- |
| Context or Redux? | Context hands a value down, and all readers render. With Redux, each component picks its part |
| What is concurrent rendering? | React can pause a render for something more urgent, or throw it away. So rendering must be pure |
| `useEffect` or `useLayoutEffect`? | After the drawing. Or before it, if you must measure and move something |
| What are Server Components? | They run on the server, may read the database, and send no code to the browser. They have no state and no clicks |
| Where do you keep a sign-in token? | In an `HttpOnly` cookie, with a small server in between. Not in local storage, where any script can read it |
| How do you test a component? | Like a user: find by role, act, look. Answer the network yourself. Don't test the state inside |
| How do you share components between teams? | A package with versions, a page that shows every variant, and picture tests. Changes that break something get a new major version |
| Micro-frontends? | When many teams must release alone. The price: libraries twice, different looks, harder tests |
| CSS: how do you avoid surprises? | Styles that belong to one component (modules), a few variables for colours and distances, and low specificity |
| How would you upgrade React? | Read the list of changes, run the codemods, switch on `StrictMode`, then page by page behind a flag |

## 9. Practise: 2 hours

The code is in `Code\web`. Run `npm install` there, then `npm test`. With `npm start` you see all the parts in your browser. You need Node.js, see `0-set-up`.

1. Say aloud what the first example prints, and why. Then change it, and say it again.
2. Write `debounce`, `Promise.all` and `memoize` for async functions from memory. They're in part 16 of `6-quick-revision`.
3. Build the search box in 40 minutes. Then use it without a mouse.
4. Build the worklist without looking. Which rows does "Complete" take when a filter is on?
5. Draw the design from part 5 for another product, such as a chat or a photo feed.
