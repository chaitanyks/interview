"""Runs all functions of ai_guide.py, and checks the numbers in the guide. python test_ai_guide.py"""
import heapq
from collections import Counter, OrderedDict

import numpy as np

import ai_guide

checks = 0


def ok(x):
    global checks
    checks += 1
    assert x


g = vars(ai_guide)
rng = np.random.default_rng(1)

# older code
x = rng.normal(size=(5, 8)); W = [rng.normal(size=(8, 8)) for _ in range(4)]
a = g["self_attention"](x, *W[:3]); y = x.copy(); y[4] += 1; b = g["self_attention"](y, *W[:3])
ok(np.allclose(a[:4], b[:4]) and not np.allclose(a[4], b[4]))                       # no looking ahead
ok(np.allclose(g["multi_head"](x, *W, 1), a @ W[3]))
ok(g["sample"]([1, 5, 2], temperature=0) == 1 and all(g["sample"]([0, 9, 0], 1, 0.5) == 1 for _ in range(20)))
ok(abs(g["kv_cache_gb"](32, 8, 128, 8000) - 1.05) < 0.01)
ok(g["chunk"]([("H", ["a b", "c d", "e f"])], 4, 1) == ["H\na b c d", "H\nc d e f"])
bm = g["BM25"](["the cat sat".split(), "the dog ran".split(), "error e1042 found".split()]); ok(bm.search(["e1042"], 1) == [2] and bm.search(["cat"], 1) == [0])
ok(g["fuse"]([["a", "b"], ["b", "c"]])[0] == "b")
ok(bm.search("how do i reset my login".split(), 3) == [] and bm.search(["the"], 5) in ([0, 1], [1, 0]))              # no shared word: no hit
ok(all(g["sample"]([0, 9, 0], 1, 0) == 1 for _ in range(20)))                                                       # top_p = 0
long = [("H", ["w " * k for k in (6, 4, 9, 3, 8, 2, 10, 1)])]; ok(all(len(c.split("\n")[1].split()) <= 10 for o in (0, 1, 2, 3) for c in g["chunk"](long, 10, o)))
ok(all(sum("w1" in c for c in g["chunk"]([("H", ["w0", "w1", "w2 w3"])], n, 1)) >= 1 for n in (2, 3, 4)))
# the numbers of 5.8 to 5.10, 3.2 and 3.8
ok(50e6 * 20 / 1e5 * 3 == 30_000 and 30_000 * 20 == 600_000 and 30_000 * 500 == 15e6 and 15e6 / 2000 == 7500)
ok(280 * 1000 / 10_000 == 28 and 280 * 300 / 2000 == 42 and 140 / 2 == 70)
ok(11 < 1e6 / 86_400 < 12 and 10_000 < 1e6 / 86_400 * 900 < 11_000 and 460 < 1e6 * 40 / 86_400 < 465)
ok(abs(0.6 + 800 / 80 - 10.6) < 1e-9 and 1e6 * 500 * 10 / 1e6 == 5000 and abs(0.4 * 5400 + 0.1 * 540 - 2214) < 1e-9 and abs(g["kv_cache_gb"](32, 32, 128, 8000) - 4.2) < 0.01)
replies = iter([dict(cost=0.1, text="", calls=[dict(name="find", args={}, id=1)]), dict(cost=0.1, text="done", calls=[])])
ok(g["run_agent"](lambda chat: next(replies), dict(find=dict(run=lambda: 5, risky=False)), "goal") == "done")
def stops(model):
    try: g["run_agent"](model, {}, "goal")
    except g["Stop"]: return True
ok(g["run_agent"](lambda c: dict(cost=0.6, text="paid", calls=[]), {}, "goal") == "paid")                # a finished answer is given back
ok(stops(lambda c: dict(cost=0.6, text="", calls=[dict(name="x", args={}, id=1)])) and stops(lambda c: dict(cost=0, text="", calls=[dict(name="x", args={}, id=1)])))
ok(g["recall_at_k"]([1, 2, 3], {2, 9}, 2) == 0.5 and g["mrr"]([([1, 2], {2}), ([3], {4})]) == 0.25 and g["ndcg_at_k"]([1, 2], {1: 3, 2: 1}, 2) == 1)
ok(abs(g["kappa"]("yyyn", "yynn") - 0.5) < 1e-9 and g["kappa"]("yn", "yn") == 1 and g["kappa"]("yy", "yy") != g["kappa"]("yy", "yy"))      # one label only: not a number
truth, chance = np.array([1, 0, 1, 0]), np.array([.9, .6, .4, .1]); ok(g["scores"](truth, chance)[:2] == (0.5, 0.5) and g["auc"](truth, chance) == 0.75)
X = rng.normal(size=(400, 2)); yy = (X[:, 0] - 2 * X[:, 1] + 0.3 > 0).astype(float); w, c = g["fit_logistic"](X, yy); ok(np.mean((X @ w + c > 0) == yy) > 0.97)
P = np.vstack([rng.normal(0, .1, (20, 2)), rng.normal(5, .1, (20, 2))]); centres, group = g["kmeans"](P, 2); ok(len(set(group[:20])) == 1 and group[0] != group[20])
ok(g["train_bpe"]({"low": 5, "lower": 2}, 2) == [("o", "w"), ("l", "ow")])

# the small network: right gradients, and it learns something that a straight line can't
xor = np.array([[0, 0], [0, 1], [1, 0], [1, 1.]]); want = np.array([0, 1, 1, 0.])
ok(sum(np.all((g["train_network"](xor, want, seed=s)(xor) > 0.5) == (want == 1)) for s in range(20)) == 20)
ring = rng.uniform(-1, 1, (600, 2)); inside = (np.hypot(*ring.T) < 0.6).astype(float)
model = g["train_network"](ring[:400], inside[:400]); ok(np.mean((model(ring[400:]) > 0.5) == (inside[400:] == 1)) > 0.93)
def loss(p, y): return -np.mean(y * np.log(p) + (1 - y) * np.log(1 - p))
before, after = (loss(np.clip(g["train_network"](ring, inside, steps=s)(ring), 1e-9, 1 - 1e-9), inside) for s in (1, 50)); ok(after < before)

# experiments
n = g["people_needed"](0.10, 0.01); ok(14_600 < n < 14_800); ok(3.7 < g["people_needed"](0.10, 0.005) / n < 4.1)
z = lambda p, q, m: g["z_score"](*(rng.binomial(m, r) if k == 0 else m for r in (p, q) for k in (0, 1)))
found = np.mean([z(.10, .11, n) > 1.96 for _ in range(4000)]); false = np.mean([abs(z(.10, .10, n)) > 1.96 for _ in range(4000)])
ok(0.77 < found < 0.83 and 0.035 < false < 0.065)
def peeks(days=20, size=1000):
    a = rng.binomial(size, .1, days).cumsum(); b = rng.binomial(size, .1, days).cumsum(); m = size * np.arange(1, days + 1)
    return any(abs(g["z_score"](a[i], m[i], b[i], m[i])) > 1.96 for i in range(days))
often = np.mean([peeks() for _ in range(2000)]); ok(often > 3 * 0.05); print(f"looking every day for 20 days: {often:.0%} false alarms")
ok(round(99 / 1098 * 100) == 9 and 99_900 * 0.01 == 999)

# section 4.5: every line really fails on the input next to it
def merge(items, right):
    out = [list(items[0])]
    for s, e in items[1:]:
        last = out[-1]
        if s <= last[1]: last[1] = max(last[1], e) if right else e
        else: out.append([s, e])
    return out
ok(merge([(1, 10), (2, 3)], False) == [[1, 3]] and merge([(1, 10), (2, 3)], True) == [[1, 10]])
def find(a, x, last):
    lo, hi = 0, len(a) - 1
    while lo < hi or last and lo == hi:
        mid = (lo + hi) // 2
        if a[mid] == x: return mid
        if a[mid] < x: lo = mid + 1
        else: hi = mid - 1
    return -1
ok(find([5], 5, False) == -1 and find([5], 5, True) == 0)
counts = Counter(["z", "a", "a"]); ok(heapq.nlargest(1, counts) == ["z"] and heapq.nlargest(1, counts, key=counts.get) == ["a"])
seen = set(); ok([x for x in [1, 1, 2] if x not in seen and seen.add(x)] == []); seen = set(); ok([x for x in [1, 1, 2] if x not in seen and not seen.add(x)] == [1, 2])
data = OrderedDict(a=1, b=2); data.get("a"); data["c"] = 3; data.popitem(last=False); ok("a" not in data)

# numbers in the designs
ok(200e6 * 10 / 1e5 == 20_000 and 20_000 * 1000 == 20e6 and 0.02 * 50_000 == 1000)
print(checks, "checks passed")
