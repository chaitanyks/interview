import { useCallback, useRef, useState } from 'react';

// [infinite]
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
// [/infinite]
