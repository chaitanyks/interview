import { useEffect, useState } from "react";

function useSuggestions(text, wait = 300) {
  const [state, setState] = useState({ items: [] });
  useEffect(() => {
    if (!text) { setState({ items: [] }); return; }
    setState(({ items }) => ({ items, loading: true }));
    const stop = new AbortController();
    const timer = setTimeout(async () => {
      try {
        const answer = await fetch(
          "/suggest?q=" + encodeURIComponent(text),
          { signal: stop.signal });
        if (!answer.ok) throw new Error(answer.status);
        setState({ items: await answer.json() });
      } catch (error) {
        if (error.name !== "AbortError")
          setState({ items: [], error });
      }
    }, wait);
    return () => {               // runs before the next effect
      clearTimeout(timer);       // still typing: don't ask
      stop.abort();              // old request: ignore its answer
    };
  }, [text, wait]);
  return state;                  // items, loading, error
}
export { useSuggestions };
