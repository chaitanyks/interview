// The start page: npm start. Change a component, save, and look at what happens.
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { Autocomplete } from './Autocomplete';
import { Kanban } from './Board';
import { useInfinite } from './useInfinite';
import { Worklist } from './Worklist';

const wait = (ms: number) => new Promise<void>(done => setTimeout(done, ms));
const cities = ['Bengaluru', 'Bhopal', 'Chennai', 'Delhi', 'Hyderabad', 'Kolkata', 'Mumbai', 'Pune', 'Punjab'];

async function findCities(text: string) {                     // stands for your server
  await wait(300);
  if (text === 'error') throw new Error('try this too');
  return cities.filter(c => c.toLowerCase().includes(text.toLowerCase()));
}
async function save(ids: number[]) {
  await wait(800);
  if (ids.includes(3)) throw new Error('row 3 always fails');
}
async function numbers(cursor?: string) {
  await wait(400);
  const from = Number(cursor ?? 1);
  return { items: Array.from({ length: 20 }, (_, i) => from + i), next: from < 180 ? String(from + 20) : undefined };
}

function Numbers() {
  const { items, failed, more, end } = useInfinite(numbers);
  return (
    <div style={{ height: 160, overflow: 'auto', border: '1px solid #ccc' }}>
      {items.map(n => <div key={n}>Row {n}</div>)}
      {failed && <button onClick={more}>Try again</button>}
      <div ref={end}>&nbsp;</div>
    </div>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <h1>Practise React</h1>
    <h2>Search box: type "pun", then use the arrow keys</h2>
    <Autocomplete label="City" load={findCities} onChoose={city => console.log('chosen', city)} />
    <h2>Worklist: complete Ann and Bob. Then try Cat: the server says no, and the row comes back</h2>
    <Worklist start={[{ id: 1, name: 'Call Ann', done: false }, { id: 2, name: 'Mail Bob', done: false }, { id: 3, name: 'Meet Cat', done: false }]} save={save} />
    <h2>Board: drag a card, or use the list</h2>
    <Kanban start={{ Open: ['Login', 'Search'], Doing: ['Payment'], Done: [] }} />
    <h2>A list without an end</h2>
    <Numbers />
  </StrictMode>,
);
