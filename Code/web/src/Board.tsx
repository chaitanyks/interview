import { useState } from 'react';

// [board]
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
// [/board]
