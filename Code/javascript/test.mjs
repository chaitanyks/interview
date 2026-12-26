import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import { debounce, throttle, memoizeAsync, all, runLimited, Emitter } from "./tools.mjs";
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
assert.equal(execFileSync(process.execPath, ["order.mjs"]).toString().trim().split(/\s+/).join(" "), "1 5 3 4 2");
{ const got = []; const o = { f: debounce(function (x) { got.push([this === o, x]); }, 40) }; o.f(1); await sleep(10); o.f(2); await sleep(10); o.f(3); await sleep(90); assert.deepEqual(got, [[true, 3]]); o.f(4); await sleep(70); assert.equal(got.length, 2); }
const soft = async (name, body) => { try { await Promise.race([body(), sleep(1500).then(() => { throw new Error("never finished"); })]); } catch (e) { console.log("FAILED", name + ":", String(e.message).split("\n")[0]); process.exitCode = 1; } };
// a virtual clock, so a slow machine can't change the result
const clock = () => {
  let now = 0, id = 0; const waiting = new Map(), real = [globalThis.setTimeout, globalThis.clearTimeout, Date.now];
  globalThis.setTimeout = (f, ms) => { waiting.set(++id, { at: now + ms, f, id }); return id; }; globalThis.clearTimeout = (i) => { waiting.delete(i); };
  Object.defineProperty(performance, "now", { value: () => now, configurable: true }); Date.now = () => 1e12 - 7 * now;      // the wall clock even runs backwards
  return { now: () => now, to(end) { for (;;) { const n = [...waiting.values()].filter((x) => x.at <= end).sort((x, y) => x.at - y.at || x.id - y.id)[0]; if (!n) break; waiting.delete(n.id); now = n.at; n.f(); } now = end; },
    stop() { [globalThis.setTimeout, globalThis.clearTimeout, Date.now] = real; delete performance.now; } };
};
const play = (make, ms, calls) => { const c = clock(), out = [], o = { f: make(function (...x) { out.push([c.now(), ...x, this === o]); }, ms) }; try { for (const [t, ...x] of calls) { c.to(t); o.f(...x); } c.to(1e6); } finally { c.stop(); } return out; };
await soft("throttle: LeetCode 2676", async () => {
  assert.deepEqual(play(throttle, 100, [[20, 1]]), [[20, 1, true]]); assert.deepEqual(play(throttle, 50, [[50, 1], [75, 2]]), [[50, 1, true], [100, 2, true]]);
  assert.deepEqual(play(throttle, 70, [[50, 1], [75, 2], [90, 8], [140, 5, 7], [300, 9, 4]]), [[50, 1, true], [120, 8, true], [190, 5, 7, true], [300, 9, 4, true]]); });
await soft("throttle and debounce: random calls", async () => { let seed = 7; const rnd = (n) => (seed = (seed * 48271) % 2147483647) % n;
  for (let round = 0; round < 3000; round++) { const ms = 1 + rnd(20), calls = []; let t = 0; for (let i = 0, n = rnd(12); i < n; i++) calls.push([t += rnd(15), i]);
    const want = []; let end = -1, kept = null; const flush = (upTo) => { while (kept && end <= upTo) { want.push([end, kept[1], true]); kept = null; end += ms; } };          // a window that starts again when it still holds a call
    for (const c of calls) { flush(c[0]); if (c[0] >= end) { want.push([c[0], c[1], true]); end = c[0] + ms; kept = null; } else kept = c; } flush(Infinity);
    assert.deepEqual(play(throttle, ms, calls), want, JSON.stringify({ ms, calls })); assert.deepEqual(play(debounce, ms, calls), calls.filter((c, i) => i === calls.length - 1 || calls[i + 1][0] - c[0] >= ms).map((c) => [c[0] + ms, c[1], true]), JSON.stringify({ ms, calls })); } });
await soft("memoize uses all arguments", async () => { let n = 0; const f = memoizeAsync(async (a, b) => { n++; return a + b; }); assert.deepEqual([await f(1, 2), await f(1, 3), await f(1, 2)], [3, 4, 3]); assert.equal(n, 2); });
await soft("all takes any iterable", async () => { assert.deepEqual(await all(new Set([1, 2])), [1, 2]); });
await soft("all takes holes", async () => { assert.deepEqual(await all([1, , 3]), [1, undefined, 3]); });
await soft("limit must be at least 1", async () => { await assert.rejects(runLimited([async () => 1], 0), RangeError); assert.deepEqual(await runLimited([async () => 1], Infinity), [1]); });
await soft("a failure stops the rest", async () => { let started = 0; const tasks = [...Array(8).keys()].map((i) => async () => { started++; await sleep(10); if (i === 1) throw new Error("boom"); }); await assert.rejects(runLimited(tasks, 2), /boom/); await sleep(80); assert.ok(started <= 3, "started " + started); });
await soft("the same handler twice", async () => { const e = new Emitter(); let n = 0; const f = () => n++; const off = e.on("x", f); e.on("x", f); e.emit("x"); assert.equal(n, 2); off(); e.emit("x"); assert.equal(n, 3); });
{ let calls = 0; const f = memoizeAsync(async (k) => { calls++; await sleep(20); if (k === "bad" && calls === 2) throw new Error("no"); return k + "!"; });
  assert.deepEqual(await Promise.all([f("a"), f("a"), f("a")]), ["a!", "a!", "a!"]); assert.equal(calls, 1);
  await assert.rejects(f("bad"), /no/); assert.equal(await f("bad"), "bad!"); assert.equal(calls, 3); assert.equal(await f("bad"), "bad!"); assert.equal(calls, 3);
  const g = memoizeAsync(() => { throw new Error("sync"); }); await assert.rejects(g(1), /sync/); }
{ assert.deepEqual(await all([]), []); assert.deepEqual(await all([sleep(30).then(() => 1), 2, Promise.resolve(3)]), [1, 2, 3]); await assert.rejects(all([sleep(20), Promise.reject(new Error("x"))]), /x/); }
{ let now = 0, most = 0; const task = (i) => async () => { most = Math.max(most, ++now); await sleep(5 + (i % 3) * 5); now--; return i * i; };
  assert.deepEqual(await runLimited([...Array(12).keys()].map(task), 3), [...Array(12).keys()].map((i) => i * i)); assert.equal(most, 3); assert.deepEqual(await runLimited([], 3), []); }
{ const e = new Emitter(), got = []; const off = e.on("x", (v) => { got.push("a" + v); off(); }); e.on("x", (v) => got.push("b" + v)); e.emit("x", 1); e.emit("x", 2); e.emit("none"); assert.deepEqual(got, ["a1", "b1", "b2"]); }
// React hook: typing fast, old answers, errors
import { JSDOM } from "jsdom";
const dom = new JSDOM("<div id='r'></div>"); globalThis.window = dom.window; globalThis.document = dom.window.document; globalThis.IS_REACT_ACT_ENVIRONMENT = true;
const React = (await import("react")).default; const { createRoot } = await import("react-dom/client"); const { act } = await import("react");
const { useSuggestions } = await import("./useSuggestions.mjs");
const asked = [], delay = { a: 80, ab: 10, bad: 5 };
globalThis.fetch = (url, { signal }) => new Promise((ok, no) => { const q = decodeURIComponent(url.split("=")[1]); asked.push(q); signal.addEventListener("abort", () => no(Object.assign(new Error("stopped"), { name: "AbortError" }))); setTimeout(() => ok({ ok: q !== "bad", status: 500, json: async () => [q + "1", q + "2"] }), delay[q] ?? 5); });
let shown; const App = ({ text }) => { shown = useSuggestions(text, 30); return null; };
const root = createRoot(document.getElementById("r")), time = clock();
const show = (text) => act(async () => { root.render(React.createElement(App, { text })); });
const go = (ms) => act(async () => { for (let i = 0; i < ms; i++) { time.to(time.now() + 1); for (let k = 0; k < 12; k++) await null; } });
await show("x"); await go(29); await show("xy"); await go(29); await show("a"); assert.deepEqual(asked, []); await go(29); assert.deepEqual(asked, []); await go(1); assert.deepEqual(asked, ["a"]);      // asks 30 ms after the last key
assert.deepEqual(shown, { items: [], loading: true });
await go(20); await show("ab"); await go(41); assert.deepEqual(asked, ["a", "ab"]); assert.deepEqual(shown, { items: ["ab1", "ab2"] }); await go(200); assert.deepEqual(shown, { items: ["ab1", "ab2"] });      // the slow old answer never shows
await show("bad"); assert.deepEqual(shown, { items: ["ab1", "ab2"], loading: true }); await go(40); assert.equal(shown.error.message, "500"); assert.deepEqual(shown.items, []); assert.ok(!shown.loading);
await show("a&b c"); assert.deepEqual(shown, { items: [], loading: true }); await go(40); assert.deepEqual(shown, { items: ["a&b c1", "a&b c2"] });
await show(""); assert.deepEqual(shown, { items: [] }); await go(100); assert.deepEqual(asked, ["a", "ab", "bad", "a&b c"]);
await show("late"); await act(async () => root.unmount()); time.to(1e6); assert.equal(asked.length, 4); time.stop();      // nothing is asked after the page is gone
console.log(process.exitCode ? "some tests failed" : "JavaScript and React code: all tests passed"); process.exit();
