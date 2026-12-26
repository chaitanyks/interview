import { useEffect, useId, useState } from 'react';
import type { KeyboardEvent } from 'react';

// [autocomplete]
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
// [/autocomplete]
