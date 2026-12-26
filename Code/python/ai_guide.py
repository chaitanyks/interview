"""Every Python block of the AI guide, in its order. The exercise of section 4.4 is in garage.py."""
import json
import math
from collections import Counter, defaultdict

import numpy as np


def softmax(x):
    e = np.exp(x - x.max(axis=-1, keepdims=True))   # subtract the max so exp can't overflow
    return e / e.sum(axis=-1, keepdims=True)

def self_attention(x, Wq, Wk, Wv):                   # x: one row per token
    q, k, v = x @ Wq, x @ Wk, x @ Wv
    scores = q @ k.T / np.sqrt(k.shape[-1])          # how much each token looks at each other one
    later = np.triu(np.ones_like(scores, dtype=bool), k=1)
    scores = np.where(later, -np.inf, scores)        # a token can't see what comes after it
    return softmax(scores) @ v


def multi_head(x, Wq, Wk, Wv, Wo, heads):
    n, d = x.shape
    def split(m):                                    # (n, d) -> (heads, n, d / heads)
        return (x @ m).reshape(n, heads, d // heads).transpose(1, 0, 2)
    q, k, v = split(Wq), split(Wk), split(Wv)
    scores = q @ k.transpose(0, 2, 1) / np.sqrt(d // heads)
    scores = np.where(np.triu(np.ones((n, n), dtype=bool), 1), -np.inf, scores)
    out = softmax(scores) @ v                        # each head works on its own
    return out.transpose(1, 0, 2).reshape(n, d) @ Wo # join the heads, then mix them


def sample(logits, temperature=1.0, top_p=1.0, rng=None):
    if temperature == 0:
        return int(np.argmax(logits))                # greedy: always the most likely token
    p = softmax(np.asarray(logits, dtype=float) / temperature)
    order = np.argsort(-p)                           # most likely first
    keep = np.cumsum(p[order]) - p[order] < top_p    # smallest group that reaches top_p
    keep[0] = True                                   # always at least one
    chosen = order[keep]
    rng = rng or np.random.default_rng()
    return int(rng.choice(chosen, p=p[chosen] / p[chosen].sum()))


def kv_cache_gb(layers, kv_heads, head_size, tokens, bytes_per_number=2):
    return 2 * layers * kv_heads * head_size * tokens * bytes_per_number / 1e9     # keys and values
# kv_cache_gb(32, 8, 128, 8_000)  ->  about 1.05 GB for one 8,000-token conversation


def chunk(sections, limit, overlap):                 # sections: (heading, list of sentences)
    chunks = []
    for heading, sentences in sections:              # never mix two sections in one chunk
        now, size = [], 0
        for s in sentences:
            words = len(s.split())
            if now and size + words > limit:
                chunks.append(heading + "\n" + " ".join(now))
                now = now[-overlap:] if overlap else []             # repeat the last few sentences
                while now and sum(len(x.split()) for x in now) + words > limit:
                    now.pop(0)                                      # but never go over the limit
                size = sum(len(x.split()) for x in now)
            now.append(s)
            size += words
        if now:
            chunks.append(heading + "\n" + " ".join(now))
    return chunks


class BM25:                                          # keyword search over lists of words
    def __init__(self, docs, k1=1.5, b=0.75):
        self.docs, self.k1, self.b = [Counter(d) for d in docs], k1, b
        self.length = [len(d) for d in docs]
        self.average = sum(self.length) / len(docs)
        self.found_in = Counter(word for d in self.docs for word in d)

    def score(self, query, i):
        total = 0.0
        for word in query:
            n, tf = self.found_in[word], self.docs[i][word]
            idf = math.log(1 + (len(self.docs) - n + 0.5) / (n + 0.5))      # rare words count more
            size = 1 - self.b + self.b * self.length[i] / self.average      # long texts count less
            total += idf * tf * (self.k1 + 1) / (tf + self.k1 * size)       # each repeat adds less
        return total

    def search(self, query, k):
        marks = [self.score(query, i) for i in range(len(self.docs))]
        hits = [i for i, mark in enumerate(marks) if mark > 0]          # no shared word: not a hit
        return sorted(hits, key=lambda i: -marks[i])[:k]


def fuse(rankings, k=60):                            # reciprocal rank fusion
    score = defaultdict(float)
    for ranking in rankings:
        for place, doc in enumerate(ranking, 1):
            score[doc] += 1 / (k + place)            # only places matter, so scales can differ
    return sorted(score, key=score.get, reverse=True)


class Stop(Exception):
    pass

def run_agent(model, tools, goal, max_steps=8, max_cost=0.50, approve=lambda call: False):
    chat, spent = [{"role": "user", "content": goal}], 0.0
    seen = Counter()
    for _ in range(max_steps):
        reply = model(chat)
        spent += reply["cost"]
        chat.append({"role": "assistant", "content": reply["text"], "calls": reply["calls"]})
        if not reply["calls"]:
            return reply["text"]                     # no more tools to call: this is the answer
        if spent > max_cost:
            raise Stop("over budget")                # after the answer: you've paid for that one
        for call in reply["calls"]:
            key = json.dumps([call["name"], call["args"]], sort_keys=True)
            seen[key] += 1
            tool = tools.get(call["name"])
            if tool is None:
                result = f"error: no tool called {call['name']}"
            elif seen[key] > 2:
                result = "error: you already tried this twice, try something else"
            elif tool["risky"] and not approve(call):
                result = "error: a person said no"
            else:
                try:
                    result = tool["run"](**call["args"])
                except Exception as e:               # tell the model, so it can recover
                    result = f"error: {e}"
            chat.append({"role": "tool", "id": call["id"], "content": str(result)})
    raise Stop("too many steps")


def recall_at_k(found, relevant, k):                 # how much of the right text did we find?
    return len(set(found[:k]) & relevant) / len(relevant)

def mrr(runs):                                       # how high is the first right answer?
    total = 0
    for found, relevant in runs:
        places = [i for i, doc in enumerate(found, 1) if doc in relevant]
        total += 1 / places[0] if places else 0
    return total / len(runs)

def ndcg_at_k(found, grade, k):                      # grade: how useful each document is, 0 to 3
    def dcg(grades):
        return sum((2 ** g - 1) / math.log2(i + 1) for i, g in enumerate(grades, 1))
    best = dcg(sorted(grade.values(), reverse=True)[:k])
    return dcg([grade.get(doc, 0) for doc in found[:k]]) / best if best else 0.0


def kappa(a, b):                                     # two lists of labels for the same answers
    agree = sum(x == y for x, y in zip(a, b)) / len(a)
    left, right = Counter(a), Counter(b)
    luck = sum(left[label] * right[label] for label in left) / len(a) ** 2
    return float("nan") if luck == 1 else (agree - luck) / (1 - luck)


def scores(truth, chance, cutoff=0.5):
    says_yes = chance >= cutoff
    hits = np.sum(says_yes & (truth == 1))
    precision = hits / max(np.sum(says_yes), 1)      # of those we flagged, how many were right
    recall = hits / max(np.sum(truth == 1), 1)       # of the real ones, how many we found
    f1 = 2 * precision * recall / max(precision + recall, 1e-12)
    return precision, recall, f1

def auc(truth, chance):                              # chance a real case scores above a false one
    yes, no = chance[truth == 1], chance[truth == 0]
    wins = (yes[:, None] > no).sum() + 0.5 * (yes[:, None] == no).sum()
    return wins / (len(yes) * len(no))


def fit_logistic(X, y, rate=0.1, steps=2000, l2=0.0):
    w, b = np.zeros(X.shape[1]), 0.0
    for _ in range(steps):
        p = 1 / (1 + np.exp(-(X @ w + b)))
        error = p - y                                # the gradient of the log loss is this simple
        w -= rate * (X.T @ error / len(y) + l2 * w)  # l2 pulls the weights towards zero
        b -= rate * error.mean()
    return w, b


def kmeans(X, k, steps=100, seed=0):
    rng = np.random.default_rng(seed)
    centres = X[rng.choice(len(X), k, replace=False)].astype(float)
    for _ in range(steps):
        away = ((X[:, None] - centres) ** 2).sum(axis=2)            # each point to each centre
        group = away.argmin(axis=1)
        moved = np.array([X[group == j].mean(axis=0) if np.any(group == j) else centres[j]
                          for j in range(k)])        # an empty group keeps its centre
        if np.allclose(moved, centres):
            break
        centres = moved
    return centres, group


def train_bpe(words, merges):                        # words: {"low": 5, "lower": 2, ...}
    pieces = {word: list(word) for word in words}    # start from single letters
    learned = []
    for _ in range(merges):
        pairs = Counter()
        for word, count in words.items():
            for pair in zip(pieces[word], pieces[word][1:]):
                pairs[pair] += count
        if not pairs:
            break
        best = max(pairs, key=lambda p: (pairs[p], p))      # most common, ties by name
        learned.append(best)
        for word in words:
            pieces[word] = merge(pieces[word], best)
    return learned

def merge(parts, pair):
    out = []
    for part in parts:
        if out and (out[-1], part) == pair:
            out[-1] += part                          # glue it to the piece before
        else:
            out.append(part)
    return out


def train_network(X, y, hidden=16, rate=0.5, steps=3000, seed=0):     # y holds 0s and 1s
    rng = np.random.default_rng(seed)
    W1, b1 = rng.normal(size=(X.shape[1], hidden)), np.zeros(hidden)
    W2, b2 = rng.normal(size=hidden) / np.sqrt(hidden), 0.0

    def forward(A):
        h = np.maximum(0, A @ W1 + b1)               # hidden layer: ReLU
        return h, 1 / (1 + np.exp(-(h @ W2 + b2)))   # output: a chance between 0 and 1

    for _ in range(steps):
        h, p = forward(X)
        out = (p - y) / len(y)                       # how wrong each answer is
        back = np.outer(out, W2) * (h > 0)           # only active units pass the error back
        W2 -= rate * h.T @ out
        b2 -= rate * out.sum()
        W1 -= rate * X.T @ back
        b1 -= rate * back.sum(axis=0)
    return lambda A: forward(A)[1]


def people_needed(rate, lift, z=1.96, power=0.84):   # in each group: 5% false alarms, 80% power
    new = rate + lift
    spread = rate * (1 - rate) + new * (1 - new)
    return math.ceil((z + power) ** 2 * spread / lift ** 2)

def z_score(hits_a, n_a, hits_b, n_b):               # above 1.96 or below -1.96: hardly luck
    p = (hits_a + hits_b) / (n_a + n_b)              # the rate if both groups were the same
    return (hits_b / n_b - hits_a / n_a) / math.sqrt(p * (1 - p) * (1 / n_a + 1 / n_b))
