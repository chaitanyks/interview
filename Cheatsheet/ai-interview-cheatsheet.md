# AI interview cheat sheet

> Building with large language models (LLMs). A round of 45 minutes leaves you about 35. Code is Python 3 with NumPy.

**Contents**

- [Run a design question](#run-a-design-question)
- [Ask first](#ask-first)
- [Key terms](#key-terms)
- [If you may code with an AI assistant](#if-you-may-code-with-an-ai-assistant)
- [Answering from your own data (RAG)](#answering-from-your-own-data-rag)
- [Fix RAG by symptom](#fix-rag-by-symptom)
- [Prompt, RAG, tools or fine-tuning?](#prompt-rag-tools-or-fine-tuning)
- [Agents: use the simplest that works](#agents-use-the-simplest-that-works)
- [Make agents reliable](#make-agents-reliable)
- [Test it (evals)](#test-it-evals)
- [Common mistakes](#common-mistakes)
- [Security](#security)
- [Faster and cheaper](#faster-and-cheaper)
- [What if it goes wrong?](#what-if-it-goes-wrong)
- [Machine learning basics](#machine-learning-basics)
- [Typical design questions](#typical-design-questions)
- [Code to know by heart](#code-to-know-by-heart)
  - [Vector search, and how to score it](#vector-search-and-how-to-score-it)
  - [Split text into overlapping chunks](#split-text-into-overlapping-chunks)
  - [Merge keyword and vector results (RRF)](#merge-keyword-and-vector-results-rrf)
  - [Agent loop with tools](#agent-loop-with-tools)
  - [Structured output: validate, then retry](#structured-output-validate-then-retry)
  - [Attention, from scratch](#attention-from-scratch)

## Run a design question

| Step | Min | What you produce |
| --- | --- | --- |
| 1. Clarify | 4 | Users, the task, the cost of a wrong answer |
| 2. Measure | 4 | Test cases and a score, before any design |
| 3. Baseline | 4 | One prompt and nothing else |
| 4. Design | 9 | Data, search, tools, checks on the output |
| 5. Deep dive | 9 | The weakest part: search, tools or tests |
| 6. Run it | 5 | Safety, speed, cost, monitoring, rollout |

## Ask first

- Does this need an LLM, or would rules or search do?
- What does a wrong answer cost, and who would notice?
- Where is the truth: documents, a database, an API?
- May the system act, or only suggest?
- How fast, how cheap and how private must it be?

## Key terms

| Term | In one line |
| --- | --- |
| Token | About 4 characters, or ¾ of an English word |
| Context window | All the tokens the model can handle at once |
| Embedding | A vector. Similar meanings sit close together |
| HNSW | Graph index for fast, approximate vector search |
| Attention | Each token weighs the others to find what matters |
| Hallucination | Fluent text that is wrong or has no source |
| Temperature | Low is steady, high is varied. Even 0 can vary a little |
| Reasoning tokens | Hidden thinking. Slower, and billed as output |
| KV cache | Saved attention state. Grows with the context |
| Quantisation | Fewer bits per weight. 7B weights: 14 GB at 16 bits, 3.5 GB at 4 |
| LoRA | Fine-tunes small add-on matrices, not every weight |
| Mixture of experts | Only part of the network runs for each token |
| Agent | A model that calls tools in a loop to reach a goal |
| MCP | Open standard that connects AI apps to tools and data |

## If you may code with an AI assistant

- **Nobody said that AI is allowed? Then don't use it.** It can end your application.
- 60 minutes: 8 read the code and tests, 10 fix the first bug alone, 27 build in pieces, 10 make it fast, 5 explain.
- Say your plan aloud, then ask for one small piece.
- Give it the signature, the limits and the edge cases.
- Read every line, and run the tests after each change.
- Say what you kept, what you changed and why.

## Answering from your own data (RAG)

![RAG pipeline. Ahead of time: documents with permissions are split by heading and indexed as vectors and words. For each question: rewrite it with context, search and keep about 50 chunks, rerank and keep about 5, build a prompt with sources, let the model write an answer, check sources and format, and return the answer with citations. Log questions, sources and ratings to build a test set.](images/ai-answering-from-your-own-data-rag.png)

RAG: find relevant text, then answer from it. Search is usually the weak link, so test it separately.

## Fix RAG by symptom

| What you see | What to try |
| --- | --- |
| The right text is never found | Hybrid search: vectors plus keywords. Rewrite the question |
| Found, but ranked low | Fetch about 50, then rerank to 5 |
| A chunk makes no sense alone | Split on headings. Add the title and a short summary to it |
| The answer ignores the source | Send fewer chunks. Ask for quotes |
| The answer is out of date | Re-index on every change. Filter by date |
| Users see what they shouldn't | Filter by permission inside the search, not afterwards |
| It guesses when nothing fits | Set a minimum score, and let it say "I don't know" |

## Prompt, RAG, tools or fine-tuning?

| You need | Use |
| --- | --- |
| Better instructions or format | A clearer prompt with examples |
| Facts that all fit in the prompt | Put them in, and cache them |
| Private or changing facts, at scale | RAG |
| Live data, or actions | Tools |
| A fixed style, or one narrow task | Fine-tuning |
| The same quality for less | Distillation into a small model |

Work from the top, and measure each step.

## Agents: use the simplest that works

| Pattern | Use it when |
| --- | --- |
| Single call | One prompt can do the task |
| Prompt chain | Steps are fixed. Check between them |
| Router | Inputs fall into clear types |
| Parallel calls | Independent parts, or a vote |
| Orchestrator-workers | You can't know the parts in advance |
| Evaluator-optimizer | Feedback clearly improves it |
| Agent loop | The model must pick each next step |

Start at the top. Each step down costs more time, money and control.

## Make agents reliable

- Few tools, with clear names, strict inputs and useful errors.
- Limits on steps, time and money.
- A person approves anything costly or hard to undo.
- Repeating an action must be safe: use idempotency keys.
- Save progress after each step, so a crash can resume.
- Summarise old turns. Keep key facts outside the chat.
- Log every prompt, tool call and result.

## Test it (evals)

| What to test | How to score it |
| --- | --- |
| Search | Recall@k: is the right text in the top k? |
| Grounding | Does a source support each claim? |
| Fixed answers | Exact match, schema checks, unit tests |
| Open answers | A model as judge with a rubric, checked against people on 200 to 300 answers (kappa above 0.6) |
| Agents | The real result, not what it claims. Repeat each task |
| Live use | Ratings, edits, hand-offs to people, A/B tests |
| Speed and cost | Time to first word, p95 latency, cost per task |

Start with 30 to 50 real questions, and add every failure you find. 100 examples: about 8 points either way. 400: about 4. Run them on every change.

## Common mistakes

- Building an agent when one prompt would do.
- No way to tell a good answer from a bad one.
- Blaming the model when search found the wrong text.
- Business rules in the prompt instead of in code.
- Trusting the model to enforce permissions.
- Naming tools and frameworks without saying why.
- Forgetting cost, speed and what happens on failure.
- Quoting model names or prices that are out of date.

## Security

| Risk | Defence |
| --- | --- |
| Prompt injection, typed in or hidden in a document | You can't fully block it. Treat text as data, and limit what the model may do |
| Private data leaks | Check the user's permissions in code. Mask data in logs. Block outside pictures and links in answers: hidden text can put private words into the address |
| Too much power | Least access, the user's own rights, human approval |
| Unsafe output | Never run it as SQL, HTML or shell without checks |
| Runaway cost | Limit tokens, steps and spend per user |
| Poisoned data, models or tools | Trusted sources, fixed versions, reviewed MCP servers |
| Poisoned memory | Separate it by user, and let it expire |
| Confident mistakes | Show sources. Send risky answers to a person |

Read more: OWASP's 2026 Top 10 lists, one for LLM apps and one for agents.

## Faster and cheaper

| Lever | Why it helps |
| --- | --- |
| Model routing | Easy requests go to a small, cheap model |
| Prompt caching | Put fixed text first: a repeated start costs far less |
| Shorter answers | Output is slower and costs more than input |
| Streaming | Words appear sooner, though the total is the same |
| Less context | Cheaper, and often a better answer |
| Parallel and batch | Run independent calls together. Batch what can wait |
| Answer cache | Reuse answers, but only for users with the same access |
| Own hosting | Batching and quantisation fit more on each GPU |

## What if it goes wrong?

| What goes wrong | What you do |
| --- | --- |
| The provider is slow or down | Timeout, one retry, then a second model that has passed your tests |
| You hit rate limits | Queue, back off, set a quota per user |
| The JSON is invalid | Use schema output, validate, retry with the error |
| The model gets upgraded | Pin the version, and test before you switch |
| Quality slips over time | Score a sample of live traffic, and alert |
| Long chats forget what was said | Summarise old turns, and look facts up again |

## Machine learning basics

| Idea | In short |
| --- | --- |
| Overfitting | Good on training data, poor on new data. Add data, simplify or stop early |
| Bias and variance | Too simple to see the pattern, or too sensitive to noise |
| Data splits | Train to learn, validation to tune, test once at the end |
| Precision | Of the ones flagged, how many were right |
| Recall | Of the real ones, how many were found |
| F1 | 2PR ÷ (P + R). Low if either one is low |
| Rare classes | Ignore accuracy. Use precision and recall. Extra weight pushes up every chance, so calibrate again |
| Data leakage | Test data slips into training. Split by time or user |
| Drift | Live data moves away from training data. Monitor, retrain |
| Transformer | Attention plus feed-forward layers. Trains in parallel |
| Training an LLM | Predict the next token, then learn from examples and from preferences (RLHF, DPO) |

## Typical design questions

| Design a... | Core idea | Hard part |
| --- | --- | --- |
| Support assistant | RAG over help pages, tools for orders, hand-off | Refund rules belong in code, not in the prompt |
| Company search | Keyword plus vector search, with citations | Permissions. Keeping the index fresh |
| Code review bot | Read the change and related code, then comment | False alarms: check each finding again |
| Invoice reader | Schema output, rules, a queue for people | Odd layouts. Knowing when it is unsure |
| Coding agent | Plan, edit, run tests, repeat | A safe sandbox. Knowing when to stop |
| Agent platform | Save every step, tools behind one gate | Rights of the user, limits, approvals that take days |
| Ask-a-database | Find the tables, write SQL, run it read-only | SQL that runs but is wrong |
| Moderation | Small classifier first, LLM for hard cases | Speed, appeals, people who try to get round it |
| Recommender | Fetch candidates, then rank them | New users and items. Feedback loops |
| Voice assistant | Stream speech to text, model, speech | Fast replies. Interruptions |
| Chat product | Worker writes numbered pieces, the phone reads on | GPUs are the cost. Budgets for each user |

## Code to know by heart

### Vector search, and how to score it

```python
def top_k(query, docs, k):            # one row per document
    q = query / np.linalg.norm(query)
    d = docs / np.linalg.norm(docs, axis=1, keepdims=True)
    return np.argsort(-(d @ q))[:k]     # cosine, best first
def recall_at_k(found, relevant, k):
    return len(set(found[:k]) & relevant) / len(relevant)
```

### Split text into overlapping chunks

```python
def chunk(words, size, overlap):        # size > overlap
    step, end = size - overlap, max(len(words) - overlap, 1)
    return [words[i:i + size]
            for i in range(0, end, step) if words]
```

### Merge keyword and vector results (RRF)

```python
def fuse(rankings, k=60):
    score = defaultdict(float)
    for ranking in rankings:
        for place, doc in enumerate(ranking, 1):
            score[doc] += 1 / (k + place)
    return sorted(score, key=score.get, reverse=True)
```

### Agent loop with tools

```python
def run_agent(llm, tools, chat, max_steps=10):
    seen = Counter()
    for _ in range(max_steps):      # also limit money, time
        reply = llm(chat)
        chat.append(reply)
        if not reply["tool_calls"]:
            return reply["content"]
        for call in reply["tool_calls"]:
            name, args = call["name"], call["args"]
            key = json.dumps([name, args], sort_keys=True)
            seen[key] += 1
            try:
                if seen[key] > 2:
                    raise ValueError("already tried twice")
                # a risky tool: check rights, ask a person
                result = tools[name](**args)
            except Exception as e:  # let the model recover
                result = f"error: {e!r}"
            chat.append({"role": "tool", "id": call["id"],
                         "content": str(result)})
    raise RuntimeError("step limit reached")
```

### Structured output: validate, then retry

```python
def extract(llm, prompt, check, tries=2):
    for _ in range(tries):
        reply = llm(prompt)
        try:
            data = json.loads(reply)
            check(data)             # raises if a rule fails
            return data
        except (ValueError, KeyError, TypeError) as e:
            prompt += f"\nInvalid, please fix: {e!r}"
    raise ValueError("no valid answer")
```

### Attention, from scratch

```python
def attention(Q, K, V, mask=None):
    scores = Q @ K.swapaxes(-1, -2) / np.sqrt(K.shape[-1])
    if mask is not None:            # True: may look at it
        scores = np.where(mask, scores, -np.inf)
    w = np.exp(scores - scores.max(-1, keepdims=True))
    return w / w.sum(-1, keepdims=True) @ V
```
