# Debugging and monitoring

> How to find a fault, what to measure, how to ask your logs, and how to behave in an incident. The Kusto queries were checked with Microsoft's own parser, and the Java commands were run on a real deadlock.

**Contents**

- [1. How to find any fault](#1-how-to-find-any-fault)
- [2. What to watch](#2-what-to-watch)
  - [2.1 Three kinds of signals](#21-three-kinds-of-signals)
  - [2.2 The numbers that matter](#22-the-numbers-that-matter)
  - [2.3 Goals and alarms](#23-goals-and-alarms)
  - [2.4 Good logs](#24-good-logs)
- [3. Asking your logs](#3-asking-your-logs)
  - [3.1 Kusto (KQL)](#31-kusto-kql)
  - [3.2 Prometheus (PromQL)](#32-prometheus-promql)
- [4. Looking into a running program](#4-looking-into-a-running-program)
  - [4.1 A deadlock in Java](#41-a-deadlock-in-java)
  - [4.2 Reading thread dumps](#42-reading-thread-dumps)
- [5. "What do you do when...?"](#5-what-do-you-do-when)
  - [5.1 The errors jump up](#51-the-errors-jump-up)
  - [5.2 It's slow since this morning](#52-its-slow-since-this-morning)
  - [5.3 The memory keeps growing](#53-the-memory-keeps-growing)
  - [5.4 The CPU is at 100%](#54-the-cpu-is-at-100)
  - [5.5 Only one customer has the problem](#55-only-one-customer-has-the-problem)
  - [5.6 It only happens in production](#56-it-only-happens-in-production)
  - [5.7 It happened once, and I can't repeat it](#57-it-happened-once-and-i-cant-repeat-it)
  - [5.8 One service is slow, and everything falls over](#58-one-service-is-slow-and-everything-falls-over)
- [6. In an incident](#6-in-an-incident)
- [7. Questions they ask](#7-questions-they-ask)
- [8. Practise: 45 minutes](#8-practise-45-minutes)

## 1. How to find any fault

1. **See it yourself.** What exactly happens, since when, for whom? What did you expect?
2. **Make it small.** The smallest input that still fails.
3. **What has changed?** A release, a setting, the data, the load. Most faults come right after a change.
4. **Cut the way in half.** Is the value still right in the middle? Then the fault is behind it.
5. **One guess at a time.** Say what you'd see if you were right, then look. Change only one thing.
6. **Repair the cause** and not the symptom. Write the test that would have found it.

> **Say this:** "I can see the error for one customer since 10:40, and there was a release at 10:35. My first guess is the new discount rule. If that's right, only orders with a coupon fail. Let me check that."

This is what they're listening for: a fact, a guess, and a way to prove it. The LLD guide, section 8, has a debugging round to practise.

## 2. What to watch

### 2.1 Three kinds of signals

| Signal | Answers | Example | Price |
| --- | --- | --- | --- |
| Metric | How much? How often? Since when? | Errors per minute | Cheap, however many requests |
| Log | What exactly happened? | "Payment 17 refused: card expired" | Grows with every request |
| Trace | Where did the time go? | 480 of 500 ms in the stock service | Usually only a part is kept |

You start with a **metric** ("errors are up"), go to a **trace** ("the stock service is slow"), and end at a **log** ("no free connection"). One id joins the trace and its logs. From a metric, you get there by time and service. **OpenTelemetry** is the common standard for collecting them.

### 2.2 The numbers that matter

- **For each service (RED):** requests per second, errors, duration. Google adds a fourth, how full it is (*saturation*), and calls them the four golden signals.
- **For each resource (USE):** how busy, how long is the queue, how many errors.
- **For duration, never the average.** Take p50, p95 and p99. If the average is 100 ms, one user in a hundred may still wait five seconds.
- **You can't average percentiles.** Store how many requests fell into each range of times, and add those up.

### 2.3 Goals and alarms

- **SLI:** what you measure. "The share of requests under 300 ms without an error."
- **SLO:** your goal. "99.9% in 30 days."
- **Error budget:** what's left. 0.1% of 30 days are 43 minutes with everything down. With 1% errors, it lasts three days. If it's used up, you repair before you build new things.
- **Wake people up for what users feel,** and not for a busy CPU. Every alarm needs something to do, and a page that says what.
- Two alarms work well together. The fast one wakes someone up when 2% of the budget is gone within an hour, or 5% within six. The slow one writes a ticket when 10% is gone within three days.

### 2.4 Good logs

```json
{"time": "2026-12-25T10:40:07Z", "level": "info", "service": "shop", "trace": "4bf92f35",
 "event": "payment_refused", "order": 4711, "reason": "card_expired", "ms": 212}
```

Fields and not sentences, so you can search and count. The same names in all services. **No passwords, no card numbers, no e-mail addresses.** *Error* means that a person must look. *Warning* means that it was solved, but keep an eye on it. *Info* is for things that matter to the business.

## 3. Asking your logs

### 3.1 Kusto (KQL)

A query is a pipe, and each step passes a table on to the next one. The names here are those of Application Insights. It often keeps only a part of all requests (*sampling*), and `itemCount` says for how many each row stands. So add it up, and don't count rows.

```kusto
// Which operations fail most, in the last hour?
requests
| where timestamp > ago(1h) and success == false
| summarize failures = sum(itemCount), users = dcount(user_Id) by name, resultCode
| top 10 by failures desc

// The slowest 1% for each five minutes, as a picture
requests
| where timestamp > ago(1d) and name == "POST /orders"
| summarize p50 = percentile(duration, 50), p99 = percentile(duration, 99) by bin(timestamp, 5m)
| render timechart

// The share of errors for each server. One bad one stands out
requests
| where timestamp > ago(1h)
| summarize total = sum(itemCount), bad = sumif(itemCount, success == false) by cloud_RoleInstance
| extend percent = round(100.0 * bad / total, 2)
| order by percent desc

// Everything that happened in one request, in order
union requests, dependencies, exceptions, traces
| where timestamp > ago(1d) and operation_Id == "4bf92f3577b34da6a3ce929d0e0e4736"
| project timestamp, itemType, name, message = coalesce(message, outerMessage), duration
| order by timestamp asc

// Failed orders, together with the first exception behind each one
requests
| where timestamp > ago(1h) and success == false and name startswith "POST"
| join kind=leftouter (exceptions
    | where timestamp > ago(1h)
    | summarize arg_min(timestamp, type, outerMessage) by operation_Id) on operation_Id
| summarize failures = sum(itemCount) by type, outerMessage
| order by failures desc

// Yesterday and today on top of each other
requests
| where timestamp > ago(2d)
| extend day = iff(timestamp > ago(1d), "today", "yesterday")
| extend clock = iff(day == "today", timestamp, timestamp + 1d)
| summarize requests = sum(itemCount) by bin(clock, 10m), day
| render timechart

// Which errors are new since the release?
let released = datetime(2026-12-25 05:05:00);      // always UTC. That's 10:35 in India
exceptions
| where timestamp > released
| join kind=leftanti (exceptions | where timestamp between (released - 7d .. released)) on problemId
| summarize errors = sum(itemCount), since = min(timestamp) by problemId, type
```

| You know SQL | In Kusto | Remember |
| --- | --- | --- |
| `WHERE` | `where` | Filter by time first. That makes it fast |
| `GROUP BY` | `summarize ... by` |   |
| `SELECT a, b` | `project a, b` | `extend` adds a column and keeps the others |
| `HAVING` | Another `where` after `summarize` |   |
| `LIKE '%x%'` | `has "x"` | `has` finds whole words, and is much faster than `contains` |
| `LIMIT 10` | `take 10` | Any ten. For the largest, use `top 10 by x` |
| `JOIN` | `join kind=inner` | Without `kind`, repeats on the left side are dropped first |

### 3.2 Prometheus (PromQL)

Many companies use Prometheus with Grafana. Counters only go up, so you always ask for their speed:

```ini
# requests per second
sum(rate(http_requests_total[5m]))
# the share of errors
sum(rate(http_requests_total{status=~"5.."}[5m])) / sum(rate(http_requests_total[5m]))
# the time that 99% of the requests stay below
histogram_quantile(0.99, sum by (le) (rate(http_duration_seconds_bucket[5m])))
```

## 4. Looking into a running program

| For | Threads and CPU | Memory |
| --- | --- | --- |
| Java | `jcmd <pid> Thread.print`, three times | `jcmd <pid> GC.class_histogram`, `GC.heap_dump heap.hprof` |
| Java, a recording | `jcmd <pid> JFR.start duration=60s filename=a.jfr` | The same file. Open it with JDK Mission Control |
| .NET | `dotnet-counters monitor`, `dotnet-trace collect` | `dotnet-dump collect`, then `analyze` |
| Node.js | `node --cpu-prof app.js`, or `--inspect` with Chrome | Two heap snapshots in Chrome, then compare |
| Browser | Developer tools, *Performance* | *Memory* |
| Python | `py-spy top --pid <pid>` | `tracemalloc` |
| Linux | `perf top`, `strace -p <pid>` | `pmap -x <pid>` |

**Careful in production:** while Java counts its objects or writes the heap to a file, the program stands still, for seconds or longer. Take the server out of the traffic first.

### 4.1 A deadlock in Java

Two transfers in opposite directions, each holding one account. `jcmd <pid> Thread.print` finds it for you, at the very end. (It doesn't show virtual threads. For those: `jcmd <pid> Thread.dump_to_file -format=json threads.json`.)

```text
Found one Java-level deadlock:
=============================
"transfer-1":
  waiting to lock monitor 0x0000021f34517af0 (object 0x0000000440093868, a Account),
  which is held by "transfer-2"

"transfer-2":
  waiting to lock monitor 0x0000021f34423380 (object 0x0000000440093850, a Account),
  which is held by "transfer-1"
```

### 4.2 Reading thread dumps

| You see | It means |
| --- | --- |
| The same thread at the same place in three dumps | It's stuck there, or that place is slow |
| Many threads wait for one lock | One slow owner. Find it, and look at what it does |
| All threads of the pool wait for the database | The pool isn't the problem. The database is |
| Many threads wait to get a connection | The connection pool is too small, or someone doesn't give them back |
| Everything is idle | The requests don't get here. Look in front of the service |

## 5. "What do you do when...?"

### 5.1 The errors jump up

1. Since when, exactly? What was released or changed just before? If there's something, take it back **now**.
2. Who has it: all users, one region, one server, one customer, one operation?
3. Which error is it, and which part does it come from? Follow one failed request from the front to the back.
4. Say every 15 to 30 minutes what you know, even if it's nothing new.

### 5.2 It's slow since this morning

Look at the trace of a slow request. One long bar: that's the part. Many short bars one after the other: a query in a loop. Gaps between the bars: waiting for a thread, a lock, or the garbage collector.

### 5.3 The memory keeps growing

Take a histogram of objects, wait an hour, and take another one. What has grown? Then ask who holds it. Usual suspects: a map that is only filled, listeners that nobody removes, a queue without a limit, and values that stay in a thread of the pool. If the heap is stable but the process grows, look outside the heap: threads, buffers, native libraries.

### 5.4 The CPU is at 100%

Three dumps, and look for what's always there. Usual suspects: a loop that doesn't end, a regular expression, JSON for a huge answer, or the garbage collector that runs all the time because the memory is nearly full.

### 5.5 Only one customer has the problem

What's special about them: much more data, an old version, a special setting, a name with an unusual letter? Look for their id in the logs. Try it with a copy of their settings, and not with their data on your computer.

### 5.6 It only happens in production

More data, more users at once, other settings, other versions, a firewall in between. Add logs around the place, behind a flag. Send a small part of the traffic to one server that you watch closely.

### 5.7 It happened once, and I can't repeat it

Write down what you know: time, server, request, version. Think about what could run at the same moment. Make the next time tell you more: a log line with the values, an alarm. Then go on. Say openly that you haven't found it.

### 5.8 One service is slow, and everything falls over

Threads wait for it, and then nobody is left for the other work. **Now:** switch off what needs it. **Later:** short time limits, a circuit breaker, a separate pool for it, and an answer without it ("recommendations aren't available").

## 6. In an incident

| Role | Does |
| --- | --- |
| Leader | Decides and asks. Doesn't repair |
| Repair | One to three people who look and change things. Everybody says what they're going to do first |
| Messages | Tells customers and managers, in plain words, at fixed times |
| Writer | Notes every step with the time. You'll need it afterwards |

**Stop the harm first, understand later.** Go back, switch off, move to another region, add servers.

**How bad is it?** Most companies have three or four levels. Level 1: many customers can't work, so wake people up and tell the managers. Level 3: annoying, but it can wait until the morning. Each alarm has a short guide with the first steps (*runbook*).

**Afterwards, a review without blame,** within a few days. People did what seemed right with what they knew. So ask what made the mistake easy. Amazon calls this review a *COE*, and asks "why?" five times:

| Part | Example |
| --- | --- |
| What happened | From 10:35 to 10:41, 8% of all orders failed. About 350 customers saw an error |
| Why | The new discount rule divided by the number of items. Orders with only a voucher have none |
| Why didn't we notice before? | No test with an empty cart. The canary ran for five minutes and had no such order |
| What went well | The alarm came after two minutes. Going back took four |
| What we change | A test for empty carts (Asha, Friday). The canary runs for 30 minutes (Bilal, next week) |

Each change has a name and a date. "Be more careful" isn't a change.

## 7. Questions they ask

| They ask | Short answer |
| --- | --- |
| Logs, metrics or traces? | What happened, how much, and where the time went. One id joins logs and traces. Never put it into a metric, because each value starts a new series |
| Counter, gauge or histogram? | It only goes up. It goes up and down, such as memory. Or it counts how many fell into each range, for percentiles |
| How does a trace get through all services? | Each one passes the id on in the header `traceparent`. If you choose at the start which ones to keep, it's cheap, but you miss rare errors. At the end, you can keep all errors |
| Why p99 and not the average? | The average hides the few who wait long. And those are often your best customers, with the most data |
| What's a good alarm? | Users feel it, someone can do something, and it comes with instructions |
| SLO or SLA? | Your own goal, or a promise in a contract. The goal should be stricter |
| How do you find a slow part among ten services? | One trace through all of them, and look at the longest bar |
| How do you find a memory leak? | Two snapshots under the same load, compare them, and find out who holds what has grown |
| How do you find a race? | Think about what can happen in between, run it many times under load, and look for shared data without a lock |
| How much do you log? | Every failure with its values, and every important step once. Not each line of code |
| You have no access to production. What now? | Logs, metrics, a copy with similar data, and a flag that writes more |
| How do you keep the cost of logs down? | Keep all errors and a part of the rest. Shorter storage for details. Metrics for counting |
| Tell me about an incident | What the users felt, what you did in the first ten minutes, the cause, and what can't happen again. Then stop |
| Who is to blame? | Nobody. If one person can break it with one click, the click is the problem |

## 8. Practise: 45 minutes

1. Write a Java program with two locks in the wrong order. Find the deadlock with `jcmd`, then repair it.
2. Write three of the Kusto queries from memory: errors by operation, p99 over time, one request from beginning to end.
3. Set a goal for a service you know. How many minutes a month may it fail? What wakes you up?
4. Write the review of a real incident with the table in part 6. Would every change have helped?
5. Tell the story of that incident aloud, in two and a half minutes.
