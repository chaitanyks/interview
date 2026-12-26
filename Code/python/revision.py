"""AI code for the revision document. Everything between [name] markers is printed."""
import json
from collections import Counter, defaultdict

import numpy as np


def softmax(x):
    e = np.exp(x - x.max(axis=-1, keepdims=True))
    return e / e.sum(axis=-1, keepdims=True)

def self_attention(x, Wq, Wk, Wv):   # one row per token
    q, k, v = x @ Wq, x @ Wk, x @ Wv
    scores = q @ k.T / np.sqrt(k.shape[-1])
    later = np.triu(np.ones(scores.shape, dtype=bool), 1)
    scores = np.where(later, -np.inf, scores)
    return softmax(scores) @ v       # no look at the future


def fuse(rankings, k=60):            # reciprocal rank fusion
    score = defaultdict(float)
    for ranking in rankings:
        for place, doc in enumerate(ranking, 1):
            score[doc] += 1 / (k + place)
    return sorted(score, key=score.get, reverse=True)


def kappa(a, b):                     # agreement beyond luck
    n = len(a)
    agree = sum(x == y for x, y in zip(a, b)) / n
    left, right = Counter(a), Counter(b)
    luck = sum(left[t] * right[t] for t in left) / n ** 2
    if luck == 1:                    # one label: no answer
        return float("nan")
    return (agree - luck) / (1 - luck)


def run_agent(model, tools, goal, max_steps=8):
    chat = [{"role": "user", "content": goal}]
    seen = Counter()
    for _ in range(max_steps):       # and money, time
        reply = model(chat)
        chat.append({"role": "assistant", **reply})
        if not reply["calls"]:
            return reply["text"]
        for call in reply["calls"]:
            name, args = call["name"], call["args"]
            key = json.dumps([name, args], sort_keys=True)
            seen[key] += 1
            try:
                if seen[key] > 2:
                    raise ValueError("tried twice")
                # check rights and ask for approval here
                result = tools[name](**args)
            except Exception as e:   # tell the model
                result = f"error: {e!r}"
            chat.append({"role": "tool", "id": call["id"],
                         "content": str(result)})
    raise RuntimeError("too many steps")
