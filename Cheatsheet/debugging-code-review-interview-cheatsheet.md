# Debugging and code review cheat sheet

> Front: debugging round. Back: code review round. Code is Java 17.

**Contents**

- [Run the round (60 minutes)](#run-the-round-60-minutes)
- [Work through each bug](#work-through-each-bug)
- [Ways to narrow it down](#ways-to-narrow-it-down)
- [Say it out loud](#say-it-out-loud)
- [Common mistakes](#common-mistakes)
- [What the symptom tells you](#what-the-symptom-tells-you)
- [Tools that save time](#tools-that-save-time)
- [If it's a live incident](#if-its-a-live-incident)
- [Java bugs you should see at once](#java-bugs-you-should-see-at-once)
- [Practice: find the five bugs](#practice-find-the-five-bugs)
- [Answers (cover these first)](#answers-cover-these-first)
- [Run the round (45 minutes)](#run-the-round-45-minutes)
- [Check in this order](#check-in-this-order)
- [Label every comment](#label-every-comment)
- [Sum it up like this](#sum-it-up-like-this)
- [Common mistakes](#common-mistakes-1)
- [Practice: review this pull request](#practice-review-this-pull-request)
- [What to say (cover this first)](#what-to-say-cover-this-first)
- [Then ask the author](#then-ask-the-author)
- [Say it well](#say-it-well)
- [Reviewing code an AI wrote](#reviewing-code-an-ai-wrote)
- [When you disagree](#when-you-disagree)
- [One way to fix the refund code](#one-way-to-fix-the-refund-code)

## Run the round (60 minutes)

| Step | Min | What you do |
| --- | --- | --- |
| 1. Set up | 5 | Get it running. Find the test command |
| 2. Survey | 5 | Run every test. Group failures by likely cause |
| 3. Fix | 42 | One bug at a time, about 14 minutes each |
| 4. Wrap up | 8 | Run it all again. Say what you'd check next |

At Stripe, candidates report an hour in a real open-source library with two to four planted bugs. Docs and search are fine, AI isn't. How you find each bug counts as much as the fix.

## Work through each bug

| For each bug | How |
| --- | --- |
| Reproduce it | The smallest test that fails every time |
| Read the error | All of it. Start at the first line that's your code |
| Say a guess | One cause, and what would prove it wrong |
| Check it | Debugger or one print. Change one thing at a time |
| Fix the cause | Not the symptom. Keep the change small |
| Prove it | That test passes, and so does everything else |

## Ways to narrow it down

| Narrow it down | Best when |
| --- | --- |
| Stack trace | It crashes |
| Halve the input | One bad record hides among many |
| Search the history | It used to work |
| Compare two cases | One works and a similar one doesn't |
| Log both ends | Data goes in right and comes out wrong |
| Thread dump | It hangs |

## Say it out loud

> Three tests fail, and two are about order, so I'll start with the sort. My guess is that it puts the rarest word first. If so, `"a a b"` will give b. It does. I'll swap the two counts and run every test again.
>
> Stuck for ten minutes? "The input is right and the sort is right, so it's somewhere in between. I'll note that, fix the next one and come back."

## Common mistakes

- Changing code before you can reproduce the bug.
- Changing three things at once.
- Editing the test so that it passes.
- Staring in silence. Say what you're thinking.
- Setting up your debugger on the day, not before.
- Choosing a language you rarely use.

## What the symptom tells you

| What you see | Suspect first |
| --- | --- |
| Fails only sometimes | A race, the clock, random order |
| Fails only after other tests | Shared state left behind |
| Wrong at the start or end | Off by one, empty input |
| Right once, then wrong | State not reset, input changed |
| Totals slightly off | `double` for money, integer division |
| Huge or negative number | Overflow |
| Can't find a key that's there | `equals` or `hashCode`, spaces, case |
| Hangs | Deadlock, full pool, call with no timeout |
| Slower as data grows | Loop in a loop, query in a loop, no index |
| Memory keeps growing | A cache or list that's never cleared |
| Works only on my machine | Settings, versions, time zone, data size |
| Your fix changes nothing | Old build, wrong file, cached result |

## Tools that save time

| To do this | Use |
| --- | --- |
| Run one test (Maven) | `mvn test -Dtest=OrderTest#refund` |
| Run one class (Gradle) | `gradle test --tests OrderTest` |
| Find the breaking commit | `git bisect start HEAD v1.2` |
| Let git test each one | `git bisect run ./test.sh`. 0 is good, 1 is bad, 125 is "can't tell" |
| See when text changed | `git log -S "timeout = 30"` |
| See where threads are stuck | `jcmd <pid> Thread.print`, three times |
| Stop on one bad record | A breakpoint with a condition |
| Stop where it's thrown | An exception breakpoint |
| Try a fix while paused | Evaluate expression |

`git bisect start` takes the bad commit first, then a good one.

## If it's a live incident

- Stop the harm first: roll back, or switch it off.
- What changed? Check the last release and settings.
- Who is affected, since when, and where?
- Follow one failing request through the logs.
- Afterwards, add the alert that would have caught it.

## Java bugs you should see at once

| Code | Problem | Fix |
| --- | --- | --- |
| `i <= list.size()` | One step too far | `i < list.size()` |
| `a == b` on objects | Compares identity | `a.equals(b)` |
| `s.trim();` | Result is lost | `s = s.trim();` |
| `done / total * 100` | Usually gives 0 | `100L * done / total` |
| `(lo + hi) / 2` | Can overflow | `lo + (hi - lo) / 2` |
| `x.compareTo(y) == 1` | May return 3 | `> 0` |
| `new BigDecimal(0.1)` | Not exactly 0.1 | Pass `"0.1"` instead |
| `remove` in a for-each | Throws or skips | `removeIf` |
| Returning a list field | Callers can edit it | `List.copyOf(items)` |
| Check, then `put` | Two threads get in | `putIfAbsent` on a `ConcurrentHashMap` |
| `unlock()` at the end | Skipped on error | Put it in `finally` |
| An empty `catch` | Hides the failure | Log it or rethrow it |

## Practice: find the five bugs

```java
 1 // The k most common words, most common first.
 2 // Ignore case. Ties go in alphabetical order.
 3 static List<String> topWords(String text, int k) {
 4     Map<String, Integer> count = new HashMap<>();
 5     for (String w : text.split(" ")) {
 6         w.toLowerCase();
 7         count.merge(w, 1, Integer::sum);
 8     }
 9     List<String> words = new ArrayList<>(count.keySet());
10     words.sort((a, b) -> count.get(a) == count.get(b)
11         ? a.compareTo(b)
12         : count.get(a) - count.get(b));
13     return words.subList(0, k);
14 }
```

## Answers (cover these first)

| Line | Try this | Bug and fix |
| --- | --- | --- |
| 5 | "a  b", or only spaces | Empty words are counted. Split on `\\s+` and skip empty words. `trim()` alone isn't enough |
| 6 | `"The the"` | The result is lost. Assign it back to `w` |
| 10 | `p` and `a`, 200 of each | `==` on `Integer` objects fails above 127. Use `equals` |
| 12 | `"a a b"` | Rarest comes first. Swap `a` and `b` |
| 13 | One word, k = 5 | Crashes. Use `Math.min(k, words.size())` |

## Run the round (45 minutes)

| Step | Min | What you do |
| --- | --- | --- |
| 1. Purpose | 5 | Read the description. What should it do? |
| 2. Shape | 5 | Skim it all. Is this the right approach? |
| 3. Detail | 20 | Every line, in the order below |
| 4. Rank | 5 | Blockers first. Drop most small points |
| 5. Discuss | 10 | Talk through the top three or four |

Three or four well-argued blockers beat a long list of style notes.

## Check in this order

| Look at | Ask yourself |
| --- | --- |
| 1. Design | Does it belong here, and fit what exists? |
| 2. Correctness | Empty, missing, repeated or huge values? |
| 3. Failure | What if a call times out, or runs twice? |
| 4. Threads | Can two requests get here at once? |
| 5. Security | Is input trusted? Access checked? Secrets logged? |
| 6. Data | Do old data and old clients still work? Can we undo it? |
| 7. Tests | Would they fail if the code were wrong? |
| 8. Speed | Does it loop or query more as data grows? |
| 9. Clarity | Good names? Simpler than this? |

## Label every comment

| Label | What it tells the author |
| --- | --- |
| Blocker | This must change before we merge |
| Should | Worth fixing, now or straight after |
| Nit | Small. Your choice |
| Question | I don't follow this yet |
| Praise | This is good, and here's why |

## Sum it up like this

> This adds refunds, and it's easy to follow. I'd hold the merge for five problems. The worst two: a repeated request can pay the customer twice, and anyone can refund any order. Fix all five, test a repeat and a failed payment, and I'd approve it.

## Common mistakes

- Ten comments on style and none on the bug.
- Not saying which comments block the merge.
- Reading line by line before you know the purpose.
- Asking for a rewrite in your own style.

## Practice: review this pull request

```java
 1 class RefundService {
 2     Map<String, Double> refunds = new HashMap<>();
 3     boolean refund(String userId, String orderId,
 4                    double amount) {
 5         Order order = db.findOne(
 6             "SELECT * FROM orders WHERE id = '"
 7             + orderId + "'");
 8         if (refunds.get(orderId) == null) {
 9             try {
10                 gateway.pay(order.card(), amount);
11                 refunds.put(orderId, amount);
12             } catch (Exception e) {
13                 // carry on
14             }
15         }
16         log.info("Refunded " + order.card());
17         return true;
18     }
19 }
```

## What to say (cover this first)

| Line | What to write |
| --- | --- |
| 3 | Blocker: `userId` is never used. Check that this person may refund this order, and no more than was paid |
| 6 | Blocker: a quote in the id changes the SQL. Use a parameter |
| 8 | Blocker: two requests at once, or a restart, and we pay twice. Save it in the database first, with the order id as a unique key |
| 12 | Blocker: a failed payment still returns true. Tell the caller |
| 16 | Blocker: card numbers end up in the logs. Log the order id |
| 2 | Should: `double` isn't exact. Count the cents in a `long` |
| 5 | Should: a missing order isn't handled, so line 16 crashes |
| All | Should: add tests for a repeated refund and a failed payment |
| All | Praise: short, and easy to follow |

## Then ask the author

- Can an order be refunded in parts?
- Can support staff issue refunds, or only the buyer?
- What if the payment service takes 30 seconds?
- How will we find out that refunds are failing?
- How do we switch this off if it goes wrong?

## Say it well

| Instead of | Write |
| --- | --- |
| "This is wrong." | "If the list is empty, this throws. Could we return early?" |
| "Why did you do this?" | "I expected a map here. What made the list a better fit?" |
| "This is slow." | "This compares every pair, and lists reach 100,000. A set would fix it." |
| "Looks risky." | "If this times out and retries, the customer pays twice." |
| "Rename this." | "Nit: `d` could be `daysLate`." |
| "LGTM" (looks good to me) on a big change | "I checked the logic and tests, but not the SQL." |

## Reviewing code an AI wrote

- Does everything it calls really exist?
- Does the codebase already do this somewhere?
- Is it longer or more general than it needs to be?
- Do the tests check behaviour, or just repeat the code?
- Does it swallow errors to look safe?

## When you disagree

- Facts and data beat opinions. The style guide settles style.
- If it leaves the code better, approve it. It needn't be perfect.
- Talk about the code, never the person.
- Too big to review? Agree the design, then ask to split it.

## One way to fix the refund code

```java
Refund refund(String userId, String orderId, long cents) {
    Order order = orders.find(orderId)
        .filter(o -> o.owner().equals(userId))
        .orElseThrow();       // not yours = not found
    if (cents <= 0 || cents > order.paidCents())
        throw new IllegalArgumentException("bad amount");
    // One refund per order: a repeat gets the same row.
    Refund r = refunds.createOrGet(orderId, cents);
    if (r.cents() != cents)
        throw new IllegalStateException("other amount");
    if (r.done()) return r;
    // Same key every time. Not the key of the payment!
    gateway.pay(order.card(), cents, "refund-" + orderId);
    log.info("Refunded " + orderId);
    return refunds.markDone(orderId);
}
```

`orders.find` passes the id as a SQL parameter. `long` holds cents exactly. Errors now reach the caller. Refunds in parts? Give each one its own id, lock the payment's row, then check the sum.
