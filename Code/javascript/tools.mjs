function debounce(fn, ms) {            // wait until it's quiet
  let timer;
  return function (...args) {
    clearTimeout(timer);
    timer = setTimeout(() => fn.apply(this, args), ms);
  };
}
function throttle(fn, ms) {            // first now, last later
  let last = -Infinity, timer;
  return function (...args) {
    clearTimeout(timer);
    const run = () => {
      last = performance.now();
      fn.apply(this, args);
    };
    const wait = last + ms - performance.now();
    if (wait <= 0) run();
    else timer = setTimeout(run, wait);
  };
}

function memoizeAsync(load) {          // asked at Uber
  const saved = new Map();
  return (...args) => {                // plain values
    const key = JSON.stringify(args);
    if (!saved.has(key)) {
      const p = (async () => load(...args))();
      saved.set(key, p);               // the promise itself
      p.catch(() => saved.delete(key)); // not a failure
    }
    return saved.get(key);
  };
}

function all(items) {                  // Promise.all
  return new Promise((resolve, reject) => {
    items = [...items];                // a Set works too
    const out = new Array(items.length);
    let left = items.length;
    if (left === 0) resolve(out);
    items.forEach((item, i) =>
      Promise.resolve(item).then((value) => {
        out[i] = value;                // keep the order
        if (--left === 0) resolve(out);
      }, reject));
  });
}

async function runLimited(tasks, limit) {
  if (!(limit >= 1)) throw new RangeError("limit");
  const out = new Array(tasks.length);
  let next = 0;
  const worker = async () => {
    while (next < tasks.length) {
      const i = next++;                // safe: one thread
      try { out[i] = await tasks[i](); }
      catch (e) { next = tasks.length; throw e; } // stop
    }
  };
  const count = Math.min(limit, tasks.length);
  const all = Array.from({ length: count }, worker);
  await Promise.all(all);
  return out;
}

class Emitter {
  #handlers = new Map();
  on(name, fn) {
    const list = this.#handlers.get(name) ?? new Set();
    const entry = { fn };              // may come twice
    this.#handlers.set(name, list.add(entry));
    return () => list.delete(entry);   // to unsubscribe
  }
  emit(name, ...args) {
    const list = this.#handlers.get(name) ?? [];
    for (const { fn } of [...list]) fn(...args);
  }
}
export { debounce, throttle, memoizeAsync, all, runLimited, Emitter };
