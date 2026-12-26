# LLD interview preparation guide

> Everything for low-level design, machine coding, threads, debugging and code review rounds: a six-week plan for full-time study and 17 worked designs in tested Java 17.

**Contents**

- [1. How the round works](#1-how-the-round-works)
  - [Five versions of the same round](#five-versions-of-the-same-round)
  - [How you are scored](#how-you-are-scored)
- [2. Your plan](#2-your-plan)
- [3. Topics in detail](#3-topics-in-detail)
  - [3.1 Java that makes designs shorter](#31-java-that-makes-designs-shorter)
  - [3.2 From words to classes](#32-from-words-to-classes)
  - [3.3 SOLID in practice](#33-solid-in-practice)
  - [3.4 Patterns worth knowing well](#34-patterns-worth-knowing-well)
  - [3.5 Threads: name the race first](#35-threads-name-the-race-first)
  - [3.6 Failure, money, time and tests](#36-failure-money-time-and-tests)
  - [3.7 Tables and APIs](#37-tables-and-apis)
  - [3.8 Java questions](#38-java-questions)
- [4. The 45 minutes in detail](#4-the-45-minutes-in-detail)
- [5. Seventeen worked designs](#5-seventeen-worked-designs)
  - [5.1 Parking lot](#51-parking-lot)
  - [5.2 Rate limiter](#52-rate-limiter)
  - [5.3 Seat booking](#53-seat-booking)
  - [5.4 Splitwise](#54-splitwise)
  - [5.5 Job scheduler](#55-job-scheduler)
  - [5.6 A cache that loads its own values](#56-a-cache-that-loads-its-own-values)
  - [5.7 Elevator](#57-elevator)
  - [5.8 Key-value store with transactions](#58-key-value-store-with-transactions)
  - [5.9 Publish and subscribe](#59-publish-and-subscribe)
  - [5.10 File search](#510-file-search)
  - [5.11 Food delivery](#511-food-delivery)
  - [5.12 Share trading](#512-share-trading)
  - [5.13 Logger](#513-logger)
  - [5.14 Vending machine](#514-vending-machine)
  - [5.15 Snake](#515-snake)
  - [5.16 Pizza prices and offers](#516-pizza-prices-and-offers)
  - [5.17 File system in memory](#517-file-system-in-memory)
- [6. Threads from scratch](#6-threads-from-scratch)
  - [6.1 How the round works](#61-how-the-round-works)
  - [6.2 A blocking queue](#62-a-blocking-queue)
  - [6.3 A thread pool](#63-a-thread-pool)
  - [6.4 A read-write lock](#64-a-read-write-lock)
  - [6.5 Load many pages at once](#65-load-many-pages-at-once)
  - [6.6 Two locks](#66-two-locks)
  - [6.7 Find the mistake](#67-find-the-mistake)
  - [6.8 Jobs that wait for other jobs](#68-jobs-that-wait-for-other-jobs)
- [7. The machine coding round](#7-the-machine-coding-round)
- [8. Debugging, code review and other practical rounds](#8-debugging-code-review-and-other-practical-rounds)
  - [8.1 Debugging](#81-debugging)
  - [8.2 Code review](#82-code-review)
  - [8.3 Other practical rounds](#83-other-practical-rounds)
- [9. More to practise](#9-more-to-practise)
- [10. Before the interview](#10-before-the-interview)
  - [Aim at each company](#aim-at-each-company)

## 1. How the round works

### Five versions of the same round

| Format | Length | What you hand over | Who runs it |
| --- | --- | --- | --- |
| Design discussion | 45 to 60 min | Classes, interfaces and the hard methods in real code | Amazon, Apple, D. E. Shaw. Amazon's senior preparation page has a video on low-level design |
| Design with tables | 45 to 60 min | Classes, plus tables and a few endpoints | Oracle, Walmart, ServiceNow, Flipkart |
| Code design | 60 min | A small system that runs, then one or two new requirements | Atlassian, Uber, Salesforce |
| Machine coding | 60 to 90 min or more | A working program, a demo and a review | Flipkart and other Indian product companies |
| Threads from scratch | 60 min | A queue, a pool or a lock you write yourself, or broken code to repair | Rubrik, Databricks. Sometimes LinkedIn and Apple |

Google and Meta have no round with this name, but the same questions turn up inside coding rounds. Amazon and Atlassian describe their formats on their own websites. The rest comes from 2026 candidate reports, so ask your recruiter: "Will I run the code, and in which editor?"

### How you are scored

| They look for | A mid-level answer | A senior answer |
| --- | --- | --- |
| Scope | Waits to be told | Suggests what to build and what to leave out, and gets agreement |
| Model | Turns every noun into a class | Decides who protects each rule, and names the states |
| Change | Adds another `if` | Asks what is likely to change, and puts an interface only there |
| Threads | Adds `synchronized` everywhere | Names the race, picks the smallest lock, and says what happens with two servers |
| Failure | Shows the happy path | Covers timeouts, repeated requests and half-finished work |
| Tests | "I'd write unit tests" | Passes in a clock and names three tests that matter |

## 2. Your plan

Six weeks, nine hours a week: 90 minutes each weekday, and 90 minutes on Saturday to build something against the clock. This is the LLD column of the full plan in `0-start-here`.

| Week | Monday | Tuesday | Wednesday | Thursday | Friday |
| --- | --- | --- | --- | --- | --- |
| 1 | 3.1 Java, 3.2 Classes | 3.3 SOLID, 4 The 45 minutes | **5.1 Parking lot** | 3.4 First four patterns | 3.4 The other patterns |
| 2 | 3.5 The six races | 3.5 Write the code yourself | **5.2 Rate limiter** | 3.6 Failure, **5.4 Splitwise** | **5.3 Seat booking** |
| 3 | 6.1, 6.2 Your own queue | 6.3 Your own thread pool | **5.5 Job scheduler** | **5.6 Loading cache** | **5.9 Publish and subscribe** |
| 4 | 3.7 Tables and APIs | **5.10 File search** | **5.7 Elevator** | **5.12 Share trading** | **5.13 Logger** |
| 5 | 3.8 Java questions | 8.1 Debugging | 8.2 Code review | **5.17 File system** | 6.4 to 6.8 Threads |
| 6 | Your weakest design again | Company set (section 10) | Company set | 3.4 and 3.8 again | Rest |

| Saturday | Build it in 90 minutes, then compare |
| --- | --- |
| Week 1 | 5.14 Vending machine |
| Week 2 | 5.15 Snake and 5.16 Pizza prices, 45 minutes each |
| Week 3 | 5.8 Key-value store with transactions |
| Week 4 | 5.11 Food delivery, as a full machine coding round with a demo to a person (section 7) |
| Week 5 | Snake and ladder or meeting rooms from section 9, with a demo |
| Week 6 | A mock interview with a person |

**Write code from the first day.** On Monday, after 3.2, write the records, the enum and the interface for the price of a parking lot. On Tuesday, after section 4, write only the interfaces of a coffee machine, in 18 minutes.

**Build it first, then compare.** Bold means a design. For each one, spend 50 minutes on your own version before you read ours. Then write down the three differences that matter most. You learn far more from that than from reading ten solutions.

**Only two weeks?** Do parking lot, rate limiter, seat booking, job scheduler and the queue in 6.2, plus sections 3.4 and 3.5. Between them they use most of the ideas in this guide.

## 3. Topics in detail

### 3.1 Java that makes designs shorter

| Feature | Since | Use it for |
| --- | --- | --- |
| `record` | 16 | Values such as a ticket or an amount. You get `equals`, `hashCode` and `toString` for free |
| `sealed` interface | 17 | A fixed set of types. The compiler knows them all |
| `x instanceof Car c` | 16 | Test and cast in one step |
| `switch` as an expression | 14 | No fall-through, and the compiler checks every enum value |
| `stream.toList()` | 16 | A list nobody can change |
| Patterns in `switch` | 21 | One branch for each type, with no casts |
| Virtual threads | 21 | Thousands of threads that mostly wait. Don't pool them |
| `getFirst()`, `getLast()`, `reversed()` | 21 | Clearer code for lists and linked sets |

Say "I'll write Java 17" at the start, unless they give you another version. The current long-term version is Java 25.

> [!WARNING]
> - You can't change the fields of a record, but a list inside it can still change. So copy it in the constructor with `List.copyOf`.
> - `List.of` and `Map.of` throw an error if you pass `null` or try to change them.
> - `HashMap` has no order. Use `LinkedHashMap` for insertion order and `TreeMap` for sorted keys.

### 3.2 From words to classes

Read the problem once and sort the words:

| In the problem | Usually becomes | Parking lot example |
| --- | --- | --- |
| Things with their own identity | A class with an id | Ticket |
| Things that are just a value | A record | Vehicle, spot |
| A kind or a status | An enum, not a subclass | Motorbike, car, truck |
| Actions | A method on whoever protects the rule | `lot.enter(vehicle)` |
| "It depends on..." | An interface | Pricing |

**Ask who protects each rule.** "A spot can't be given twice" belongs to the parking lot, because only the lot sees every spot. If the rule sits in a class that can't see the whole picture, somebody can break it from outside.

**Use a subclass only when behaviour differs.** A red car and a blue car differ in data. A car and a truck in this problem differ only in size, which is also data. So one record with a size field is enough.

> [!WARNING]
> - One class called `Manager` that does everything is a classic warning sign.
> - Classes with only getters and setters mean the rules live somewhere else. Move them in.
> - Don't return your internal list. Someone will change it.

### 3.3 SOLID in practice

Interviewers don't want definitions. They want to see you use these to make a choice.

| Principle | The question to ask | When to ignore it |
| --- | --- | --- |
| Single responsibility | Who would ask for this to change? Two different people: split it | Don't split code that always changes together |
| Open/closed | Will there be more types? Then a new type should be a new class | One `switch` in one place is fine |
| Liskov substitution | Can I use the child wherever the parent works, with no surprises? | Never. If the answer is no, don't inherit |
| Interface segregation | Does this class need all these methods? | Small interfaces that are always used together can be one |
| Dependency inversion | Can I test this without the real database? | Don't hide simple value classes behind interfaces |

**The most useful one is dependency inversion.** If a service creates its own payment client, you can't test it and you can't replace it. If you pass the client in, both are easy. Every design in section 5 does this with its clock, pricing or payments.

> **Say this:** "I'll put an interface here, because pricing is the rule most likely to change. I won't add one for the ticket, because I can't think of a second kind."

### 3.4 Patterns worth knowing well

Name the problem first and the pattern second. "Pricing will change, so I'll pass in a strategy" is good. "I'll use the strategy pattern" isn't.

**Strategy: several ways to do one thing.** Add a map from name to strategy, and new behaviour needs no change to existing code:

```java
interface Action {
    boolean applies(Lead lead);
    void run(Lead lead);
}

class Actions {
    private final Map<String, Action> byName;               // built from configuration at start-up
    Actions(Map<String, Action> byName) { this.byName = Map.copyOf(byName); }

    boolean run(String name, Lead lead) {                   // new actions never change this method
        Action action = byName.get(name);
        if (action == null) throw new IllegalArgumentException("unknown action " + name);
        if (!action.applies(lead)) return false;
        action.run(lead);
        return true;
    }
}
```

**State: what you can do depends on the status.** A table of allowed moves is often all you need. Use a class for each state only when the behaviour in each one is really different.

```java
enum Status {
    PLACED, PAID, SHIPPED, DELIVERED, CANCELLED;

    private static final Map<Status, Set<Status>> NEXT = Map.of(
        PLACED, Set.of(PAID, CANCELLED),
        PAID, Set.of(SHIPPED, CANCELLED),
        SHIPPED, Set.of(DELIVERED),
        DELIVERED, Set.of(),
        CANCELLED, Set.of());

    Status moveTo(Status next) {                            // every change goes through here
        if (!NEXT.get(this).contains(next))
            throw new IllegalStateException("can't go from " + this + " to " + next);
        return next;
    }
}
```

**Command: treat an action as an object.** Then you can undo it, queue it, log it or try it again:

```java
interface Command { void run(); void undo(); }

class History {
    private final Deque<Command> done = new ArrayDeque<>(), undone = new ArrayDeque<>();

    void run(Command c) { c.run(); done.push(c); undone.clear(); }  // new work ends redo
    boolean undo() {
        if (done.isEmpty()) return false;
        Command c = done.peek();
        c.undo();                                           // if this fails, nothing is lost
        undone.push(done.pop());
        return true;
    }
    boolean redo() {
        if (undone.isEmpty()) return false;
        Command c = undone.peek();
        c.run();
        done.push(undone.pop());
        return true;
    }
}
```

**Chain of responsibility: checks in order.** Each check knows one rule. Streams are lazy, so later checks don't run once one has failed:

```java
interface Check { Optional<String> problem(Order order); }          // empty means it passed

record Checks(List<Check> inOrder) implements Check {               // put cheap checks first
    public Optional<String> problem(Order order) {
        return inOrder.stream().map(c -> c.problem(order)).flatMap(Optional::stream).findFirst();
    }
}
```

**Decorator: add optional behaviour from outside.** Retry and timing are separate, and you choose the order when you join them. The way they're nested here, the time includes all the retries. In real code, wait longer before each new try, as in 5.5.

```java
interface Gateway { Receipt charge(String key, long cents); }

record Retrying(Gateway inner, int attempts) implements Gateway {
    public Receipt charge(String key, long cents) {
        for (int i = 1; ; i++) {
            try { return inner.charge(key, cents); }        // same key, so repeating is safe
            catch (PaymentTimeout e) { if (i >= attempts) throw e; }
        }
    }
}

record Timed(Gateway inner, LongConsumer report) implements Gateway {
    public Receipt charge(String key, long cents) {
        long start = System.nanoTime();
        try { return inner.charge(key, cents); }
        finally { report.accept(System.nanoTime() - start); }
    }
}
// Gateway gateway = new Timed(new Retrying(new CardGateway(), 3), metrics::record);
```

**Adapter: make someone else's library fit your interface.** Only one class knows the vendor, so you can change vendors later:

```java
class VendorGateway implements Gateway {                    // the only class that knows the vendor
    private final VendorClient vendor;
    VendorGateway(VendorClient vendor) { this.vendor = vendor; }

    public Receipt charge(String key, long cents) {
        String amount = BigDecimal.valueOf(cents, 2).toPlainString();       // 1999 -> "19.99"
        int code = vendor.pay(key, amount);
        if (code != 0) throw new IllegalStateException("vendor said " + code);
        return new Receipt(key);
    }
}
```

**Composite: treat one thing and a group of things the same way.** Good for files and folders, menus and organisation charts:

```java
interface Item { String name(); long bytes(); }

record TextFile(String name, long bytes) implements Item {}
record Folder(String name, List<Item> items) implements Item {
    public long bytes() { return items.stream().mapToLong(Item::bytes).sum(); }     // same for both
}
```

**Builder: many optional values.** The checks live in the record, so nobody can get round them:

```java
record Search(String text, int page, int size, Set<String> tags) {
    Search {                                                // checks run however it is built
        if (text.isBlank()) throw new IllegalArgumentException("text is empty");
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("bad page");
        tags = Set.copyOf(tags);
    }
    static Builder of(String text) { return new Builder(text); }

    static class Builder {
        private final String text;
        private int page = 0, size = 20;                    // sensible defaults
        private Set<String> tags = Set.of();
        private Builder(String text) { this.text = text; }
        Builder page(int page) { this.page = page; return this; }
        Builder size(int size) { this.size = size; return this; }
        Builder tags(String... tags) { this.tags = Set.copyOf(List.of(tags)); return this; }
        Search build() { return new Search(text, page, size, tags); }
    }
}
// Search s = Search.of("parking").page(2).tags("java", "design").build();
```

**The rest, in one line each:**

- **Observer:** tell others that something changed. Tell them after the change is saved, never while holding a lock.
- **Factory:** one place that decides which class to create. A map of names to constructors beats a long `switch`.
- **Template method:** fixed steps with gaps for subclasses. Prefer strategy, because it doesn't tie you to a parent class.
- **Singleton:** one instance. Prefer creating one object at start-up and passing it in, because global state makes tests hard.

### 3.5 Threads: name the race first

Almost every question about threads is one of these six. Say which one it is, then fix it.

| Race | Example | Fix in one process | Fix across servers |
| --- | --- | --- | --- |
| Check, then act | The last seat | Both steps under one lock, or `putIfAbsent` | Unique key, or an update with a condition |
| Read, change, write | A balance | `AtomicLong`, `map.merge` | Version column, or `n = n + 1` in SQL |
| Two locks | A transfer | Always lock in the same order | Lock the rows in id order |
| Wait for something | A full queue | `BlockingQueue` | A message queue |
| Many readers, rare changes | Settings | `volatile` plus a new copy | A cache with a version |
| Only one may run | A nightly job | One thread | A lease that expires |

**Check, then act.** Compare-and-set only succeeds if the value still equals the one you read:

```java
class Stock {
    private final AtomicInteger left;
    Stock(int count) { left = new AtomicInteger(count); }

    boolean reserve(int count) {
        if (count < 1) throw new IllegalArgumentException("count");      // -5 would add stock
        int now = left.get();
        while (now >= count) {
            if (left.compareAndSet(now, now - count)) return true;  // still the same: done
            now = left.get();                               // somebody did: look again
        }
        return false;                                       // not enough left
    }
}
```

**Many readers, rare changes.** Never change the map that readers are using. Build a new one, then swap it in:

```java
class Settings {                                            // many reads, rare changes
    private volatile Map<String, String> current = Map.of();        // never changed, only replaced

    String get(String key) { return current.get(key); }     // no lock, always a complete version

    synchronized void set(String key, String value) {
        var copy = new HashMap<>(current);
        copy.put(key, value);
        current = Map.copyOf(copy);                         // readers switch over in one step
    }
}
```

**Taking turns.** This is a common warm-up question. Each thread waits for its own permit and hands the next one over:

```java
class Turns {                                               // prints ping, pong, ping, pong ...
    private final Semaphore ping = new Semaphore(1), pong = new Semaphore(0);

    void ping(int times, Runnable print) throws InterruptedException {
        play(times, print, ping, pong);
    }
    void pong(int times, Runnable print) throws InterruptedException {
        play(times, print, pong, ping);
    }

    private void play(int times, Runnable print, Semaphore mine, Semaphore other)
            throws InterruptedException {
        for (int i = 0; i < times; i++) {
            mine.acquire();
            print.run();
            other.release();                                // hand the turn over
        }
    }
}
```

**Parallel calls that may fail.** Start them all, then wait. Each one has its own time limit and its own fallback:

```java
record Insights(String summary, List<String> actions, List<String> records) {}

class InsightsService {
    private final Function<String, String> summaries;
    private final Function<String, List<String>> actions, records;
    private final Executor pool;

    InsightsService(Function<String, String> summaries, Function<String, List<String>> actions,
                    Function<String, List<String>> records, Executor pool) {
        this.summaries = summaries;
        this.actions = actions;
        this.records = records;
        this.pool = pool;
    }

    Insights load(String email) {                           // start all three before we wait
        var summary = part(() -> summaries.apply(email), "");
        var nextSteps = part(() -> actions.apply(email), List.<String>of());
        var related = part(() -> records.apply(email), List.<String>of());
        return new Insights(summary.join(), nextSteps.join(), related.join());
    }

    private <T> CompletableFuture<T> part(Supplier<T> work, T fallback) {
        try {
            return CompletableFuture.supplyAsync(work, pool)
                .completeOnTimeout(fallback, 300, TimeUnit.MILLISECONDS)    // too slow
                .exceptionally(error -> fallback);                          // failed
        } catch (RejectedExecutionException e) {            // the pool is full: go on without it
            return CompletableFuture.completedFuture(fallback);
        }
    }
}
```

> [!WARNING]
> `completeOnTimeout` ends the waiting, not the work. The slow call keeps its thread. If one source hangs, it soon has all threads of the pool, and then the healthy parts are empty too. So give every call its own timeout, and every source its own small pool.

**Two people edit the same row.** Read the version, change the data, and save only if the version is still the same:

```java
record Account(String id, long cents, int version) {}

interface AccountStore {
    Account find(String id);
    /** UPDATE account SET ..., version = version + 1 WHERE id = ? AND version = ? */
    boolean replace(Account changed);                       // false if the version has moved on
}

class Accounts {
    private final AccountStore store;
    Accounts(AccountStore store) { this.store = store; }

    void change(String id, UnaryOperator<Account> edit) {
        for (int attempt = 0; attempt < 5; attempt++)
            if (store.replace(edit.apply(store.find(id)))) return;  // read again on every try
        throw new IllegalStateException("too many people are changing account " + id);
    }
}
```

> [!WARNING]
> - Never call a payment service, a listener or any unknown code while holding a lock.
> - `get` followed by `put` on a `ConcurrentHashMap` is still a race. Use `merge`, `compute` or `putIfAbsent`.
> - `volatile` makes a change visible. It doesn't make `count++` safe.
> - After `wait()` or `await()`, check the condition again in a `while` loop. A thread can wake up for no reason.
> - Always unlock in `finally`.

### 3.6 Failure, money, time and tests

| Topic | Do | Don't |
| --- | --- | --- |
| Money | `long` cents, and say how you round | `double`. 0.1 + 0.2 isn't 0.3 |
| Dates | Pass in a `Clock` | `Instant.now()` deep in the logic |
| Durations | `System.nanoTime()`, compared by difference | `currentTimeMillis()`. The clock can jump back |
| Expected outcomes | An enum or `Optional`: sold out, declined, not found | Exceptions for things that happen every day |
| Broken rules | An exception with the value in the message | Returning -1 or `null` |
| Repeated requests | A key from the caller, saved with the result | Hoping it won't happen |
| Storage | An interface with a map behind it for now | SQL inside the service |

**How to test a race.** Start many threads at once, then check a rule that must always hold. For example: 300 cars, 100 spots, and no spot given twice. Every design below that uses threads was tested this way.

### 3.7 Tables and APIs

Many rounds end with "now show me the tables". Your classes give you most of the answer:

| In your classes | In the database |
| --- | --- |
| A class with an id | A table with that id as its key |
| A list of simple parts | A second table that points back to the first |
| Many to many | A table in between, with both ids as its key |
| An enum | Text with a `CHECK`, so a wrong value can't be saved |
| A rule such as "one seat, one booking" | A unique key. Then the database protects it on every server |
| Money, time | Whole cents in a `BIGINT`. Times in UTC |

**Let the database say no.** Here is the seat booking from 5.3. The second person to save the same seat gets an error, however many servers you run:

```sql
CREATE TABLE bookings (
    id          BIGINT PRIMARY KEY,
    show_id     BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    status      VARCHAR(10) NOT NULL CHECK (status IN ('HELD', 'PAID', 'CANCELLED')),
    cents       BIGINT NOT NULL CHECK (cents >= 0),
    held_until  TIMESTAMP,
    request_key VARCHAR(64) NOT NULL UNIQUE,          -- the same click can't book twice
    created_at  TIMESTAMP NOT NULL
);
CREATE TABLE booked_seats (
    show_id    BIGINT NOT NULL,
    seat_no    VARCHAR(5) NOT NULL,
    booking_id BIGINT NOT NULL REFERENCES bookings (id),
    PRIMARY KEY (show_id, seat_no)                    -- one seat, one booking
);
CREATE INDEX bookings_by_customer ON bookings (customer_id, created_at);
```

**A hold that has run out still blocks its seats.** So cancel that booking first, in the same transaction, and only then delete its seats:

```sql
-- hold two seats: all four steps in one transaction
UPDATE bookings SET status = 'CANCELLED'              -- 1. end old holds on these seats
WHERE status = 'HELD' AND held_until < now()
  AND id IN (SELECT booking_id FROM booked_seats WHERE show_id = ? AND seat_no IN (?, ?));
DELETE FROM booked_seats                              -- 2. give their seats back
WHERE show_id = ? AND seat_no IN (?, ?)
  AND booking_id IN (SELECT id FROM bookings WHERE status = 'CANCELLED');
INSERT INTO bookings VALUES (?, ?, ?, 'HELD', ?, now() + INTERVAL '5' MINUTE, ?, now());
INSERT INTO booked_seats VALUES (?, ?, ?), (?, ?, ?); -- 4. fails if a seat is taken

-- the card has been charged
UPDATE bookings SET status = 'PAID'
WHERE id = ? AND status = 'HELD' AND held_until > now();      -- no row? Too late: refund
```

**Why not simply delete the old seats?** The first customer may be paying at this very moment. Then both would own the seat. Here, both transactions change the same row in `bookings`. So one of them waits, and then sees what the other one did.

**Then the endpoints.** Three or four are enough:

| Endpoint | It worked | It didn't |
| --- | --- | --- |
| `POST /shows/{id}/bookings` with seats and a request key | 201 with the booking | 409 if a seat is taken |
| `POST /bookings/{id}/payment` | 200 | 402 declined, 410 the hold ran out |
| `GET /customers/{id}/bookings?after=5` | 200, one page | 403 if it isn't you |
| `DELETE /bookings/{id}` | 204 | 409 if the film has started |

- 400 means that the request itself is wrong, 401 that you aren't signed in, 403 that you aren't allowed to do this, 404 that it isn't there, and 429 that you're too fast.
- `GET`, `PUT` and `DELETE` must be safe to repeat. For `POST`, ask for a request key.

> **They may ask**
>
> - "Why not save the seats as text in one column?" You can't search them, and you can't make them unique.
> - "Which index?" The one for your most common question. Put the columns you match first, and the one you sort by last.
> - "Two people edit the same row." A version column: see the end of 3.5.

### 3.8 Java questions

Expect a few of these at Walmart, Goldman Sachs, Oracle and every team that writes Java. Cover the right side and answer in one or two sentences.

**The language**

| They ask | Short answer |
| --- | --- |
| `equals` without `hashCode`? | Equal objects may land in different buckets, so a `HashMap` can't find them. Always write both, or use a record |
| How does a `HashMap` work? | An array of buckets. The hash picks one, and `equals` finds the key in it. It doubles when it's 75% full. Buckets with more than 8 entries become trees, once the table has at least 64 buckets |
| Why is `String` immutable? | It's safe to share between threads, safe as a map key, and equal literals can share one object |
| `==` or `equals`? | `==` compares identity. `Integer` looks right up to 127, because small values are shared, and then fails |
| Interface or abstract class? | An interface says what it can do, and a class can have many. An abstract class shares state and code, and you get only one |
| Checked or unchecked exceptions? | Checked if the caller can really do something about it. Otherwise unchecked |
| What does `final` do? | A variable can't point to something else. The object itself can still change |
| `List<? extends T>` or `List<? super T>`? | Extends if you only read from it, super if you only add to it |
| What happens to generics when it runs? | They're erased. That's why you can't write `new T()`, or `x instanceof List<String>` when x is an `Object` |
| When not to use `Optional`? | For fields and parameters. It's meant for return values |
| What's wrong with a `HashMap` and two threads? | Entries get lost, and nobody tells you. In a test with two threads and 400,000 keys, up to 125,000 were gone. Use `ConcurrentHashMap` |
| Are streams faster than loops? | Usually not. Use them when they're clearer. Parallel streams share one pool, so never block in them |

**Memory**

| They ask | Short answer |
| --- | --- |
| Stack or heap? | Each thread has a stack for its calls and local variables. Objects live on the shared heap |
| How does garbage collection work? | It keeps what can still be reached and frees the rest. Most objects die young, so new ones are checked more often |
| Which collector? | G1 is the default, except on very small machines before Java 27. ZGC keeps pauses under a millisecond and uses a bit more CPU |
| Can Java leak memory? | Yes, if something still points to it: a static map, a listener you never removed, a `ThreadLocal` in a pool |
| It's slow or runs out of memory. What now? | Look at the garbage collection log, then take a heap dump and see what fills it. For slowness, take three thread dumps and compare |

**Threads**

| They ask | Short answer |
| --- | --- |
| `synchronized` or `ReentrantLock`? | `synchronized` is simpler and always unlocks. The lock can time out, be interrupted, and have several conditions |
| Does `static synchronized` lock the same as `synchronized`? | No. It locks the class and not the object, so the two don't keep each other out |
| `wait` or `sleep`? | `wait` gives the lock back, and `sleep` keeps it |
| `submit` or `execute`? | `submit` keeps an error in the `Future`. If nobody calls `get`, nobody ever sees it |
| What does `volatile` guarantee? | Other threads see the new value, and everything written before it. It doesn't make `count++` safe |
| How big should a pool be? | One thread per core for calculations. More for waiting: cores × (1 + waiting time ÷ working time) |
| What does a pool do when it's busy? | New threads up to the core size, then the queue, then up to the maximum, then it refuses. With an unlimited queue it never gets to the maximum |
| Virtual threads? | Cheap threads for work that waits. Make one for each task and don't pool them. They don't make calculations faster |
| What is structured concurrency? | Tasks that start together and end together. If one fails, the rest is cancelled. It's still a preview in Java 27 |
| Why is `ConcurrentHashMap` fast? | Reads take no lock, and a write locks one bucket. It refuses `null` |
| Four conditions for a deadlock? | Only one can hold it, you hold one and wait for another, nobody can take it away, and there's a circle. Break one, usually the circle: always lock in the same order |

**Spring**

| They ask | Short answer |
| --- | --- |
| What is dependency injection? | A class gets what it needs from outside. So you can test it, and swap the parts. Prefer the constructor |
| Are beans safe for threads? | There's one of each by default, shared by all requests. Keep no request data in their fields |
| Why did `@Transactional` do nothing? | The method was called from the same class, so the call never went through Spring's wrapper. Or it's private |
| When does it roll back? | On unchecked exceptions. For checked ones you have to ask for it |
| What is the N+1 problem? | One query for the list, then one more for each row. Load them together with a join |

## 4. The 45 minutes in detail

| Minute | Step | What you say, for a parking lot |
| --- | --- | --- |
| 0 to 5 | Scope | "I'll build entry, exit and pricing for several floors. I'll leave out reservations and lost tickets. Is one process enough, with data in memory?" |
| 5 to 10 | Model | "A ticket joins a vehicle to a spot. Size is an enum. The lot makes sure that no spot is used twice." |
| 10 to 18 | Interfaces | "`enter` returns an optional ticket, because a full lot is normal. `exit` returns the price in cents. Pricing is an interface, because it will change." |
| 18 to 38 | Code | Write `enter`, then `exit`, then one pricing rule. Leave simple getters out and say so |
| 38 to 45 | Stress it | "Two cars at two gates: both methods share one lock. A lot has a few entries a minute, so that's enough. With two servers, the database would refuse a second open ticket for the same spot." |

**This is the working time of a one-hour round.** If the whole round takes 45 minutes, you have about 35. Then take 3 for the scope, 9 for the model and the interfaces, 18 for the code and 5 for the stress test.

> **Say this:** When you're not sure which way to go: "I see two options. A is simpler, B handles more vehicle types later. I'll take A, because we agreed three types. Is that all right?"

## 5. Seventeen worked designs

Each one was compiled for Java 17 and tested, with many threads where that matters. Imports are left out to save space.

### 5.1 Parking lot

**They ask:** "Design a parking lot with several floors. Vehicles enter, get a ticket and pay when they leave."

**Agree first:** one process, data in memory. A vehicle may use a larger spot but never a smaller one. It gets the smallest size that fits, and then the nearest spot of that size.

![The parking lot keeps free spots in one heap for each size, and open tickets by id. It asks a pricing interface for the price. Two classes implement pricing: a price per hour and a daily cap that wraps another price.](images/lld-parking-lot.png)

*Only pricing is an interface, because it's the only rule we expect to change.*

```java
enum Size { MOTORBIKE, CAR, TRUCK }                         // smallest first

record Vehicle(String plate, Size size) {}
record Spot(int floor, int number, Size size) {}
record Ticket(long id, Vehicle vehicle, Spot spot, Instant from) {}

interface Pricing {                                         // the rule most likely to change
    long cents(Ticket ticket, Instant until);
}
class ParkingLot {
    private static final Comparator<Spot> NEAREST =
        Comparator.comparingInt(Spot::floor).thenComparingInt(Spot::number);

    private final Map<Size, PriorityQueue<Spot>> free = new EnumMap<>(Size.class);
    private final Map<Long, Ticket> open = new HashMap<>();
    private final Set<String> inside = new HashSet<>();
    private final Pricing pricing;
    private final Clock clock;
    private long nextId = 1;

    ParkingLot(List<Spot> spots, Pricing pricing, Clock clock) {
        for (Size size : Size.values()) free.put(size, new PriorityQueue<>(NEAREST));
        for (Spot spot : spots) free.get(spot.size()).add(spot);
        this.pricing = pricing;
        this.clock = clock;
    }

    synchronized Optional<Ticket> enter(Vehicle vehicle) {
        if (inside.contains(vehicle.plate()))
            throw new IllegalStateException(vehicle.plate() + " is already parked");
        for (Size size : Size.values()) {
            if (size.compareTo(vehicle.size()) < 0) continue;       // too small
            Spot spot = free.get(size).poll();
            if (spot == null) continue;                             // full: try the next size up
            Ticket ticket = new Ticket(nextId++, vehicle, spot, clock.instant());
            open.put(ticket.id(), ticket);
            inside.add(vehicle.plate());
            return Optional.of(ticket);
        }
        return Optional.empty();                                    // the lot is full
    }

    synchronized long exit(long ticketId) {
        Ticket ticket = open.get(ticketId);
        if (ticket == null) throw new NoSuchElementException("ticket " + ticketId);
        long cents = pricing.cents(ticket, clock.instant());        // may fail, so do it first
        open.remove(ticketId);                                      // a ticket works once
        inside.remove(ticket.vehicle().plate());
        free.get(ticket.spot().size()).add(ticket.spot());
        return cents;
    }
}
record PerHour(Map<Size, Long> rate) implements Pricing {
    public long cents(Ticket ticket, Instant until) {
        long seconds = Duration.between(ticket.from(), until).toSeconds();
        long hours = Math.max(1, (seconds + 3_599) / 3_600);        // part of an hour counts
        return hours * rate.get(ticket.vehicle().size());
    }
}

record DailyCap(Pricing inner, long cap) implements Pricing {       // decorator: one extra rule
    public long cents(Ticket t, Instant until) {
        long total = 0;
        Instant from = t.from();
        do {                                                        // price each 24 hours alone
            Instant end = from.plus(Duration.ofDays(1));
            if (end.isAfter(until)) end = until;
            var day = new Ticket(t.id(), t.vehicle(), t.spot(), from);
            total += Math.min(cap, inner.cents(day, end));
            from = end;
        } while (from.isBefore(until));
        return total;
    }
}
// Pricing pricing = new DailyCap(new PerHour(rates), 2_000);
```

**Why it's built this way**

- One heap for each size gives the nearest free spot in O(log n), without searching the floors.
- The price is worked out before anything changes. If pricing fails, the car is still parked and the ticket still works.
- `DailyCap` wraps any other pricing, so you can combine rules without new code in the lot. It prices each day alone: 25 hours cost one full cap plus one hour.

> **They may ask**
>
> - "The card is declined at the exit." Here, `exit` frees the spot before anyone has paid. Split it in two: `price(ticketId)` changes nothing, and `leave(ticketId)` frees the spot after the payment. Charge the card outside the lock.
> - "Add charging points." Give each spot a set of features, and match on what the vehicle needs.
> - "Show the free spots on a screen." Publish an event after each change, outside the lock.
> - "It must survive a restart." Save tickets in a table. At start-up, a spot is free if it has no open ticket.

### 5.2 Rate limiter

**They ask:** "Allow each client a certain number of calls a second."

**Agree first:** a limit for each client, refuse extra calls and don't queue them, one process to begin with. Then compare the options before you choose:

| Method | How it behaves | Memory for each client |
| --- | --- | --- |
| Token bucket | Allows a short burst, then a steady rate | Two numbers |
| Fixed window | Simple, but allows double around the edge of a window | One counter |
| Sliding log | Exact | One time for each call |
| Sliding counter | A close estimate of the log | Two counters |

```java
interface RateLimiter {
    boolean allow(String client);
}

final class TokenBucketLimiter implements RateLimiter {
    private static final class Bucket {
        double tokens;
        long last;
        Bucket(double tokens, long last) { this.tokens = tokens; this.last = last; }
    }

    private final double capacity, tokensPerNano;
    private final LongSupplier clock;                       // System::nanoTime, or a fake in tests
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    TokenBucketLimiter(double capacity, double perSecond, LongSupplier clock) {
        this.capacity = capacity;
        this.tokensPerNano = perSecond / 1e9;
        this.clock = clock;
    }

    @Override public boolean allow(String client) {
        boolean[] allowed = {false};
        buckets.compute(client, (id, b) -> {                // one thread at a time for a client
            long now = clock.getAsLong();                   // in here, so it never goes backwards
            if (b == null) b = new Bucket(capacity, now);
            refill(b, now);
            if (b.tokens >= 1) { b.tokens -= 1; allowed[0] = true; }
            return b;
        });
        return allowed[0];
    }

    void sweep() {                                          // once a minute: forget full buckets
        for (String client : buckets.keySet())
            buckets.computeIfPresent(client, (id, b) -> {
                refill(b, clock.getAsLong());
                return b.tokens >= capacity ? null : b;     // null removes it
            });
    }

    private void refill(Bucket b, long now) {
        b.tokens = Math.min(capacity, b.tokens + (now - b.last) * tokensPerNano);
        b.last = now;
    }
}
```

If the limit must be exact, keep the time of each call:

```java
final class SlidingWindowLimiter implements RateLimiter {
    private final int limit;
    private final long windowNanos;
    private final LongSupplier clock;
    private final ConcurrentHashMap<String, ArrayDeque<Long>> calls = new ConcurrentHashMap<>();

    SlidingWindowLimiter(int limit, long windowNanos, LongSupplier clock) {
        this.limit = limit;
        this.windowNanos = windowNanos;
        this.clock = clock;
    }

    @Override public boolean allow(String client) {
        ArrayDeque<Long> times = calls.computeIfAbsent(client, id -> new ArrayDeque<>());
        synchronized (times) {
            long now = clock.getAsLong();
            while (!times.isEmpty() && now - times.peekFirst() >= windowNanos) times.pollFirst();
            if (times.size() >= limit) return false;
            times.addLast(now);
            return true;
        }
    }
}
```

**Why it's built this way**

- `compute` lets only one thread at a time work on a client. A busy client hardly slows down the others.
- The clock is read inside `compute`. If you read it before, a slower thread can write an older time over a newer one.
- The clock is passed in, so a test can jump forward an hour in no time.

> **They may ask**
>
> - "Memory grows with every new client." That's what `sweep` is for: a full bucket says no more than no bucket. It must happen inside `compute`. Otherwise a thread may still use a bucket that you've just removed, while the others get a new, full one.
> - "We have 20 servers." Keep the bucket in Redis and update it in one script, or give each server a share of the limit.
> - "Tell the client when to try again." The wait is (1 - tokens) ÷ rate. Send it in the `Retry-After` header.
> - "Paying customers get more." Look up the limit by plan, not by client.

### 5.3 Seat booking

**They ask:** "Design ticket booking for a cinema. Two people must never get the same seat."

**Agree first:** a customer can pick several seats and wants all of them or none. Seats are held for five minutes while they pay.

![Hold the seats, all or none. If that works, charge the card with no lock held. If the charge works, confirm the seats if they are still held. Otherwise: seats taken, release the seats, or refund.](images/lld-seat-booking.png)

*The lock covers holding and confirming, but never the payment.*

```java
class Show {
    private record Mark(String holdId, Instant until) {}    // until is null once the seat is sold

    private final Set<String> seats;
    private final Map<String, Mark> taken = new HashMap<>();        // not in here means free
    private final Clock clock;

    Show(Set<String> seats, Clock clock) {
        this.seats = Set.copyOf(seats);
        this.clock = clock;
    }

    synchronized boolean hold(String holdId, Set<String> wanted, Duration time) {
        if (wanted.isEmpty() || !seats.containsAll(wanted))
            throw new IllegalArgumentException("no such seat");
        Instant now = clock.instant();
        for (String seat : wanted)                          // check every seat before taking any
            if (isTaken(seat, now) && !isHeldBy(holdId, seat)) return false;
        for (String seat : wanted) taken.put(seat, new Mark(holdId, now.plus(time)));
        return true;                                        // all of them, or none
    }

    synchronized boolean confirm(String holdId, Set<String> wanted) {
        Instant now = clock.instant();
        for (String seat : wanted)                          // the hold may have run out
            if (!isTaken(seat, now) || !taken.get(seat).holdId().equals(holdId)) return false;
        for (String seat : wanted) taken.put(seat, new Mark(holdId, null));
        return true;
    }

    synchronized void release(String holdId) {              // never touches a sold seat
        taken.values().removeIf(m -> m.holdId().equals(holdId) && m.until() != null);
    }

    private boolean isTaken(String seat, Instant now) {
        Mark mark = taken.get(seat);
        return mark != null && (mark.until() == null || now.isBefore(mark.until()));
    }
    private boolean isHeldBy(String holdId, String seat) {  // the same request again: it's his own
        return taken.get(seat).until() != null && taken.get(seat).holdId().equals(holdId);
    }
}
class Declined extends RuntimeException {}

interface Payments {
    void charge(String key, long cents);                    // the same key never charges twice
    void refund(String key);
}

class BookingService {
    enum Result { BOOKED, SEATS_TAKEN, DECLINED, TOO_LATE, IN_PROGRESS }

    private static final Duration HOLD = Duration.ofMinutes(5);
    private final Payments payments;
    private final Map<String, Result> finished = new ConcurrentHashMap<>(); // a table in real life
    private final Set<String> running = ConcurrentHashMap.newKeySet();

    BookingService(Payments payments) { this.payments = payments; }

    Result book(Show show, String bookingId, Set<String> seats, long cents) {
        if (!running.add(bookingId)) return Result.IN_PROGRESS;     // one at a time for each id
        try { return bookOnce(show, bookingId, seats, cents); }
        finally { running.remove(bookingId); }
    }

    private Result bookOnce(Show show, String bookingId, Set<String> seats, long cents) {
        Result before = finished.get(bookingId);
        if (before != null) return before;                  // the same request again: same answer
        if (!show.hold(bookingId, seats, HOLD)) return Result.SEATS_TAKEN;
        try {
            payments.charge(bookingId, cents);              // slow, so we hold no lock here
        } catch (Declined e) {
            show.release(bookingId);
            return finish(bookingId, Result.DECLINED);
        }
        if (show.confirm(bookingId, seats)) return finish(bookingId, Result.BOOKED);
        payments.refund(bookingId);                         // paid after the hold ran out
        return finish(bookingId, Result.TOO_LATE);
    }

    private Result finish(String bookingId, Result result) {
        finished.put(bookingId, result);
        return result;
    }
}
```

**Why it's built this way**

- Check every seat before taking any. Otherwise two customers can each end up with half of what they wanted.
- A hold that has run out counts as free straight away, so you don't need a clean-up job for correct results.
- Payment is slow, so it happens outside the lock. That creates one more case: paid, but too late. The answer is a refund.
- There's one lock for each show, so a popular film doesn't block the others.
- A finished booking id always gets the same answer. Without that, someone could book again after a refund: the payment service would see an old key and charge nothing. A new try needs a new id.

> [!WARNING]
> A timeout isn't a "no". The card may have been charged. That's why only `Declined` releases the seats. After any other error the hold stays until it runs out, and a background job asks the payment provider what happened, using the same key.

> **They may ask**
>
> - "Two servers." There are two good ways. The tables in 3.7 let a unique key say no. Or you keep one row for each seat, and update those that are free or whose hold has run out. If that changes fewer rows than you wanted, undo everything.
> - "The customer clicks twice." Once the first request is done, the second gets the same answer. While the first is still running, the second hears `IN_PROGRESS`, and the app asks again a little later.
> - "The customer cancels a paid booking." Under the lock, free the seats if they belong to this id. Then give the money back, outside the lock, and save `CANCELLED` as the result for this id.
> - "100,000 people at opening time." Put a waiting room in front. See the HLD guide.

### 5.4 Splitwise

**They ask:** "Friends share expenses. Show who owes whom, with as few payments as possible."

**Agree first:** one currency, equal or percentage shares, and the totals must be exact to the cent.

```java
record Share(String user, long cents) {}

interface SplitRule {
    List<Share> split(long total);
}

record Equally(List<String> users) implements SplitRule {
    public List<Share> split(long total) {
        long each = total / users.size(), extra = total % users.size();
        List<Share> shares = new ArrayList<>();
        for (int i = 0; i < users.size(); i++)              // the first few pay one cent more
            shares.add(new Share(users.get(i), each + (i < extra ? 1 : 0)));
        return shares;
    }
}

record ByPercent(Map<String, Integer> percent) implements SplitRule {
    public List<Share> split(long total) {
        List<Share> shares = new ArrayList<>();
        long given = 0;
        int sum = 0;
        for (var entry : percent.entrySet()) {
            sum += entry.getValue();
            long upToHere = total * sum / 100;              // round the running total only
            shares.add(new Share(entry.getKey(), upToHere - given));
            given = upToHere;
        }
        return shares;                                      // adds up exactly when sum is 100
    }
}
class Ledger {
    record Payment(String from, String to, long cents) {}

    private final Map<String, Long> balance = new HashMap<>();      // above zero: you are owed

    synchronized void addExpense(String payer, long total, SplitRule rule) {
        List<Share> shares = rule.split(total);
        long sum = shares.stream().mapToLong(Share::cents).sum();
        boolean negative = shares.stream().anyMatch(s -> s.cents() < 0);
        if (total <= 0 || sum != total || negative)         // one check protects every rule
            throw new IllegalArgumentException("shares add up to " + sum + ", not " + total);
        balance.merge(payer, total, Long::sum);
        for (Share s : shares) balance.merge(s.user(), -s.cents(), Long::sum);
    }

    synchronized List<Payment> settleUp() {                 // n people: at most n - 1 payments
        var largest = Comparator.comparingLong(Share::cents).reversed();
        var owed = new PriorityQueue<Share>(largest);
        var owes = new PriorityQueue<Share>(largest);
        balance.forEach((user, cents) -> {
            if (cents > 0) owed.add(new Share(user, cents));
            if (cents < 0) owes.add(new Share(user, -cents));
        });
        List<Payment> payments = new ArrayList<>();
        while (!owes.isEmpty()) {                           // largest debt pays largest credit
            Share from = owes.poll(), to = owed.poll();
            long cents = Math.min(from.cents(), to.cents());
            payments.add(new Payment(from.user(), to.user(), cents));
            if (from.cents() > cents) owes.add(new Share(from.user(), from.cents() - cents));
            if (to.cents() > cents) owed.add(new Share(to.user(), to.cents() - cents));
        }
        return payments;
    }
}
```

**An example.** Ann pays 90 for three people, then Bob pays 30 for three. Ann is owed 50, Bob owes 10 and Cat owes 40. So Cat pays Ann 40 and Bob pays Ann 10: two payments.

**Why it's built this way**

- Store one balance for each person and not one for each pair. Settling up is then easy.
- Every rule goes through the same check, so a faulty new rule can't create or lose money. Without the check for negative shares, 150% and -50% would pass.
- For percentages, round the running total. The rounding error never builds up and the last person makes it exact.

> **They may ask**
>
> - "Is that the fewest payments possible?" Not always. For n people it never needs more than n - 1 payments. Finding the true minimum is NP-hard, so say that and move on.
> - "Bob pays Ann 30 back." That's an expense with one share: `ledger.addExpense("bob", 3000, total -> List.of(new Share("ann", total)))`.
> - "Someone edits an old expense." Never change history. Add an entry that reverses the old one, then add the new one.
> - "Several currencies." Keep a balance for each currency, and convert only when people settle up.

### 5.5 Job scheduler

**They ask:** "Run jobs at a given time, with retries."

**Agree first:** jobs in memory, a limited number of threads, up to four tries. Jobs must be safe to run twice.

![Any thread adds a job to a heap ordered by time. One timer thread sleeps until the earliest job is due and gives it to a pool of workers. A failed job goes back to the heap with a longer delay.](images/lld-job-scheduler.png)

*One thread watches the clock and the others do the work.*

```java
class Scheduler implements AutoCloseable {
    private record Job(long id, Runnable work, long due, int attempt) {}

    private final PriorityQueue<Job> waiting =              // compare nanoTime by difference
        new PriorityQueue<>((a, b) -> Long.signum(a.due() - b.due()));
    private final Set<Long> live = new HashSet<>();         // jobs that may still run
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition changed = lock.newCondition();
    private final ExecutorService workers;
    private final Duration retryAfter;
    private final Consumer<Throwable> gaveUp;               // tell someone: never fail in silence
    private boolean closed;
    private long nextId = 1;

    Scheduler(int threads, Duration retryAfter, Consumer<Throwable> gaveUp) {
        this.workers = Executors.newFixedThreadPool(threads);
        this.retryAfter = retryAfter;
        this.gaveUp = gaveUp;
        new Thread(this::handOut, "scheduler").start();
    }

    long schedule(Runnable work, Duration delay) {
        lock.lock();
        try {
            if (closed) throw new IllegalStateException("the scheduler is closed");
            live.add(nextId);
            add(new Job(nextId, work, System.nanoTime() + delay.toNanos(), 1));
            return nextId++;
        } finally { lock.unlock(); }
    }

    boolean cancel(long id) {                               // a running try isn't repeated
        lock.lock();
        try {
            waiting.removeIf(job -> job.id() == id);
            return live.remove(id);                         // false if it's already finished
        } finally { lock.unlock(); }
    }

    private void add(Job job) {                             // call with the lock held
        waiting.add(job);
        if (waiting.peek() == job) changed.signal();        // new earliest job: wake the thread
    }

    private void handOut() {
        lock.lock();
        try {
            while (!closed) {
                Job next = waiting.peek();
                if (next == null) { changed.await(); continue; }
                long wait = next.due() - System.nanoTime();
                if (wait > 0) { changed.awaitNanos(wait); continue; }       // then look again
                waiting.poll();
                workers.execute(() -> run(next));           // the work never runs under the lock
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally { lock.unlock(); }
    }

    private void run(Job job) {
        if (!isLive(job.id())) return;                      // cancelled while it waited
        Throwable problem = null;
        try { job.work().run(); } catch (Throwable e) { problem = e; }
        if (!tryAgain(job, problem)) gaveUp.accept(problem);
    }

    private boolean isLive(long id) {
        lock.lock();
        try { return live.contains(id); } finally { lock.unlock(); }
    }

    private boolean tryAgain(Job job, Throwable problem) {  // false if somebody must be told
        long pause = retryAfter.toNanos() << (job.attempt() - 1);           // doubles each time
        pause += ThreadLocalRandom.current().nextLong(pause / 2 + 1);       // spread retries out
        lock.lock();
        try {
            if (!live.contains(job.id())) return true;      // cancelled while it ran
            boolean last = job.attempt() == 4 || closed;
            if (problem == null || last) { live.remove(job.id()); return problem == null; }
            add(new Job(job.id(), job.work(), System.nanoTime() + pause, job.attempt() + 1));
            return true;
        } finally { lock.unlock(); }
    }

    @Override public void close() {                         // waiting jobs are dropped
        lock.lock();
        try { closed = true; changed.signalAll(); }
        finally { lock.unlock(); }
        workers.shutdown();
    }
}
```

**Why it's built this way**

- The timer sleeps until the earliest job. It's only woken early if a new job is even earlier.
- Retries wait longer each time, plus a random extra. Otherwise a thousand failed jobs all come back at the same moment.
- After the last try, someone is told. A scheduler that fails in silence is worse than none.
- Cancelling also works when a job already waits for a free thread, and it stops the retries of a job that's running right now. That's what the set of live ids is for.

In real code, start with `ScheduledExecutorService`. Say that first, then explain what yours adds: retries, cancelling by id and a report when a job gives up.

> **They may ask**
>
> - "Every five minutes." When a job finishes, add it again. Measure from its planned time for a fixed rate, or from now for a fixed gap.
> - "It must survive a restart." Keep jobs in a table. Each worker takes due rows with `SELECT ... FOR UPDATE SKIP LOCKED`.
> - "A job never finishes." Give it a time limit, then interrupt it. Say that this only works if the job listens.

### 5.6 A cache that loads its own values

**They ask:** "Design a cache with a size limit and an expiry time. What happens when a popular item expires?"

**That last question is the real one.** Without care, a hundred threads all miss at the same moment and send a hundred identical queries. Here, the first one loads the value and the rest wait for it.

```java
class LoadingCache<K, V> {
    private record Saved<V>(V value, long expires) {}

    private final long ttlNanos;
    private final LongSupplier clock;
    private final Function<K, V> loader;
    private final Map<K, Saved<V>> entries;                 // guarded by this
    private final ConcurrentHashMap<K, CompletableFuture<V>> loading = new ConcurrentHashMap<>();

    LoadingCache(int capacity, long ttlNanos, LongSupplier clock, Function<K, V> loader) {
        this.ttlNanos = ttlNanos;
        this.clock = clock;
        this.loader = loader;
        this.entries = new LinkedHashMap<>(16, 0.75f, true) {       // true: least recent first
            @Override protected boolean removeEldestEntry(Map.Entry<K, Saved<V>> eldest) {
                return size() > capacity;
            }
        };
    }

    V get(K key) {
        V cached = lookUp(key);
        if (cached != null) return cached;
        var mine = new CompletableFuture<V>();
        var other = loading.putIfAbsent(key, mine);
        if (other != null) return other.join();             // someone is loading it: share theirs
        try {
            V value = lookUp(key);                          // they may have finished just before us
            if (value == null) store(key, value = loader.apply(key));       // slow, so no lock
            mine.complete(value);
            return value;
        } catch (Throwable e) {                             // errors too, or others wait forever
            mine.completeExceptionally(e);
            throw e;
        } finally {
            loading.remove(key, mine);
        }
    }

    private synchronized V lookUp(K key) {                  // a read changes the order: lock it too
        Saved<V> s = entries.get(key);
        if (s == null) return null;
        if (clock.getAsLong() - s.expires() < 0) return s.value();
        entries.remove(key);
        return null;
    }

    private synchronized void store(K key, V value) {
        entries.put(key, new Saved<>(value, clock.getAsLong() + ttlNanos));
    }
}
```

**Why it's built this way**

- `LinkedHashMap` with `true` keeps items in order of last use, so the oldest one is easy to drop.
- Even a read changes that order, so reads need the lock too.
- Loading happens outside the lock, so one slow item doesn't block the others.
- **The second look-up closes a gap.** You may miss, and before you can register, another thread finishes loading the same item. Without the second look, you'd load it again.
- If loading fails, everyone who was waiting gets the error, wrapped in a `CompletionException`. Otherwise they'd wait forever.

> **They may ask**
>
> - "Slightly old data is fine." Return the old value at once, and let one thread refresh it in the background.
> - "The item doesn't exist." Remember that too, for a short time, or every request goes to the database. In this class, `null` means "not in the cache". So use `Optional` as the value, and save `Optional.empty()`.
> - "It's too slow with 64 threads." Split it into parts by key. In real code, use Caffeine.

### 5.7 Elevator

**They ask:** "Design the control system for a building with several elevators."

**Agree first:** people press a floor. Opening the doors takes one tick of the clock, and so does moving one floor.

```java
class Car {
    enum Direction { UP, DOWN, IDLE }

    private final TreeSet<Integer> stops = new TreeSet<>();         // sorted, no repeats
    private int floor;
    private Direction direction = Direction.IDLE;

    Car(int floor) { this.floor = floor; }
    int floor() { return floor; }
    boolean isIdle() { return stops.isEmpty(); }

    void request(int target) {
        stops.add(target);
        if (direction == Direction.IDLE && target != floor)         // first call sets the way
            direction = target > floor ? Direction.UP : Direction.DOWN;
    }

    /** One tick of the clock: open the doors here, or move one floor. True if the doors open. */
    boolean step() {
        if (stops.remove(floor)) return true;
        boolean above = stops.higher(floor) != null, below = stops.lower(floor) != null;
        direction = switch (direction) {                    // finish one direction, then turn
            case UP -> above ? Direction.UP : below ? Direction.DOWN : Direction.IDLE;
            case DOWN -> below ? Direction.DOWN : above ? Direction.UP : Direction.IDLE;
            case IDLE -> Direction.IDLE;
        };
        if (direction != Direction.IDLE) floor += direction == Direction.UP ? 1 : -1;
        return false;
    }

    int distanceTo(int target) {                            // floors to travel before we get there
        return switch (direction) {
            case IDLE -> Math.abs(target - floor);
            case UP -> target >= floor ? target - floor
                : 2 * Math.max(floor, stops.isEmpty() ? floor : stops.last()) - floor - target;
            case DOWN -> target <= floor ? floor - target
                : target + floor - 2 * Math.min(floor, stops.isEmpty() ? floor : stops.first());
        };
    }
}

interface Dispatch {                                        // a rule you can swap
    Car choose(List<Car> cars, int floor);
    Dispatch NEAREST = (cars, floor) ->
        cars.stream().min(Comparator.comparingInt(car -> car.distanceTo(floor))).orElseThrow();
}
```

**Why it's built this way**

- A car is a small state machine that moves one tick at a time. You can test a whole day without any threads or waiting.
- A sorted set gives the next stop above or below quickly, and ignores repeated presses.
- A car finishes one direction before it turns. "Always go to the nearest floor" would leave someone at the top waiting forever.
- Choosing a car is a separate rule, so you can change it without touching the car.

> **They may ask**
>
> - "Separate up and down buttons." Store the direction with each call. Only stop if the car is going the same way, or if it's the last call.
> - "Fire alarm." A new state: ignore every call, go to the ground floor and open the doors.
> - "Where do threads come in?" Give each car one thread that owns its state, and send it requests through a queue.

### 5.8 Key-value store with transactions

**They ask:** "Build a store in memory with get, set and delete. Then add begin, commit and rollback, and let transactions nest."

**Agree first:** one user at a time, text values. A commit goes to the transaction outside it, and only the outermost one saves for good.

**The idea.** Don't copy the whole store at `begin`. Keep a small map of changes for each open transaction and read from the newest one down. Rolling back is then just throwing a map away.

```java
class KeyValueStore {
    private final Map<String, String> saved = new HashMap<>();
    private final Deque<Map<String, Optional<String>>> open = new ArrayDeque<>();   // newest first

    Optional<String> get(String key) {
        for (var changes : open) {
            Optional<String> change = changes.get(key);
            if (change != null) return change;              // an empty one means "deleted"
        }
        return Optional.ofNullable(saved.get(key));
    }

    void set(String key, String value) { change(key, Optional.of(value)); }
    void delete(String key) { change(key, Optional.empty()); }

    void begin() { open.push(new HashMap<>()); }
    boolean rollback() { return open.poll() != null; }      // just forget the newest changes
    boolean commit() {
        var changes = open.poll();
        if (changes == null) return false;                  // nothing was open
        changes.forEach(this::change);                      // goes to the level below
        return true;
    }

    private void change(String key, Optional<String> value) {
        if (!open.isEmpty()) open.peek().put(key, value);
        else if (value.isPresent()) saved.put(key, value.get());
        else saved.remove(key);
    }
}
```

**Why it's built this way**

- A deleted key needs its own mark. Without it, `get` would look further down and find the old value.
- `begin` and `rollback` take O(1), however large the store is. `get` checks one map for each open transaction.
- `commit` uses the same `change` method as `set`. So it doesn't need to know whether it writes to a transaction or to the store.

> **They may ask**
>
> - "How many keys have the value X?" Keep a second map from value to count, and update it in `change`. It needs the same layers.
> - "Two users at the same time." Give each session its own layers. At commit, check that nobody changed the keys you read. If they did, start again.
> - "It must survive a crash." Write the changes to a file and flush it before you answer. At start-up, play the file again.

### 5.9 Publish and subscribe

**They ask:** "Design a small message queue in memory. Several groups read the same topic, each at its own speed."

**Agree first:** messages stay in order. We keep the newest ones, up to a limit. A message may arrive twice, but it must not get lost while a reader is working on it.

![A topic holds messages 5 to 8 in a ring. The next message will be number 9. The e-mail group is at message 8 and the search group is at message 6. Each group only stores the number of the first message it still needs.](images/lld-publish-and-subscribe.png)

*Readers don't remove anything. Each group only remembers a number.*

```java
record Message(long offset, String key, String body) {}

class Topic {
    private final Message[] ring;                           // message n is at n % length
    private final Map<String, Long> done = new HashMap<>(); // group -> first message it still needs
    private long end;                                       // number of the next message

    Topic(int keep) { ring = new Message[keep]; }

    synchronized long publish(String key, String body) {
        ring[(int) (end % ring.length)] = new Message(end, key, body);      // replaces the oldest
        notifyAll();
        return end++;
    }

    /** New messages, or an empty list if nothing came in time. Doesn't mark them as done. */
    synchronized List<Message> poll(String group, int max, long waitMillis)
            throws InterruptedException {
        long giveUp = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(waitMillis);
        while (next(group) == end) {
            long left = giveUp - System.nanoTime();
            if (left <= 0) return List.of();
            TimeUnit.NANOSECONDS.timedWait(this, left);
        }
        long from = next(group), to = Math.min(end, from + max);
        return LongStream.range(from, to).mapToObj(n -> ring[(int) (n % ring.length)]).toList();
    }

    synchronized void commit(String group, long offset) {   // everything up to here is done
        if (offset >= end) throw new IllegalArgumentException("no message " + offset + " yet");
        done.merge(group, offset + 1, Math::max);
    }

    private long next(String group) {                       // a very slow group misses the oldest
        return Math.max(done.getOrDefault(group, 0L), end - ring.length);
    }
}
```

**Why it's built this way**

- `poll` doesn't move the position, and `commit` does. If a reader crashes in the middle, it gets the same messages again.
- A slow group can't hold up the others, because nobody waits for it. If it falls too far behind, it loses the oldest messages. Say this aloud, and add a warning for it.
- The ring never grows, so memory is limited from the start.
- `wait` is in a loop with a deadline. After `notifyAll`, a group must check again whether there's anything new for it.

> **They may ask**
>
> - "One group is too slow. Can it have two readers?" Not on one topic, or both get the same messages. Split the topic into parts by a hash of the key, and give each reader its own part. The order is kept for each key.
> - "Send a message exactly once." You can't promise that across a crash. Deliver at least once, and let the reader skip numbers it has already done.
> - "A message always fails." After a few tries, move it to a separate topic, commit, and tell someone.

### 5.10 File search

**They ask:** "Write something like the Unix `find` command: all XML files over 5 MB, and later any other rule." Amazon candidates have reported this one often.

**Agree first:** filters can be combined in any way. Folders can be very deep. Results should appear as they're found.

```java
sealed interface Entry permits Doc, Dir {}
record Doc(String name, long bytes) implements Entry {}
record Dir(String name, List<Entry> inside) implements Entry {}

interface Filter {
    boolean matches(Doc doc);

    default Filter and(Filter other) { return doc -> matches(doc) && other.matches(doc); }
    default Filter or(Filter other) { return doc -> matches(doc) || other.matches(doc); }
    default Filter not() { return doc -> !matches(doc); }

    static Filter largerThan(long bytes) { return doc -> doc.bytes() > bytes; }
    static Filter endsWith(String ending) { return doc -> doc.name().endsWith(ending); }
}

class Finder {
    private record Todo(String path, Dir dir) {}

    /** Reports each match at once, so nothing piles up and the user sees it straight away. */
    static void find(Dir root, Filter filter, Consumer<String> found) {
        var todo = new ArrayDeque<Todo>();                  // our own stack: depth can't hurt us
        todo.push(new Todo(root.name(), root));
        while (!todo.isEmpty()) {
            Todo now = todo.pop();
            for (Entry entry : now.dir().inside()) {
                if (entry instanceof Dir d) todo.push(new Todo(now.path() + "/" + d.name(), d));
                else if (entry instanceof Doc doc && filter.matches(doc))
                    found.accept(now.path() + "/" + doc.name());
            }
        }
    }
}
// Filter wanted = Filter.endsWith(".xml").and(Filter.largerThan(5_000_000));
```

**Why it's built this way**

- A filter is a small function. New rules need no change to the search, and `and`, `or` and `not` combine them freely.
- Results go to a `Consumer`, one by one. On a disk with a million files, the first result shows up at once and nothing piles up in memory.
- Our own stack replaces recursion, so a folder that's 20,000 levels deep is no problem.

> **They may ask**
>
> - "Folders can link to each other." Remember each folder you've been in by its real id, and skip it the second time.
> - "You may not read one of the folders." Report it and go on. One bad folder must not stop the search.
> - "Make it faster." Let several threads take folders from a shared queue. That helps on network drives and hardly at all on one slow disk.
> - "Search for text inside files." Check name and size first, because reading is the slow part.

### 5.11 Food delivery

**They ask:** "Design the order flow of a food delivery app. An order goes from the customer to the kitchen to a rider." The same shape works for cab booking and parcel delivery.

**Agree first:** one restaurant for each order, riders send their place every few seconds, one job at a time for each rider. We leave out payment.

![The states of an order. Placed can become accepted or cancelled. Accepted can become ready or cancelled. Ready becomes picked up, once there is a rider. Picked up becomes delivered.](images/lld-food-delivery.png)

*Write down the states first. They tell you which methods you need.*

```java
enum Status {
    PLACED, ACCEPTED, READY, PICKED_UP, DELIVERED, CANCELLED;

    boolean canBecome(Status next) {
        return switch (this) {
            case PLACED -> next == ACCEPTED || next == CANCELLED;
            case ACCEPTED -> next == READY || next == CANCELLED;    // the kitchen may give up
            case READY -> next == PICKED_UP;
            case PICKED_UP -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}

record Place(double x, double y) {
    double to(Place other) { return Math.hypot(x - other.x, y - other.y); }
}

class Rider {
    final String id;
    volatile Place at;                                      // sent by the phone every few seconds
    private String job;                                     // null means free

    Rider(String id, Place at) { this.id = id; this.at = at; }
    synchronized boolean isFree() { return job == null; }
    synchronized boolean take(String orderId) {             // look and take in one step
        if (job != null) return false;
        job = orderId;
        return true;
    }
    synchronized void finish(String orderId) {              // only ends its own job
        if (orderId.equals(job)) job = null;
    }
}

record Order(String id, String customer, Place restaurant, Status status, String riderId,
             int version) {
    Order with(Status status, String riderId) {             // every change gets the next number
        return new Order(id, customer, restaurant, status, riderId, version + 1);
    }
}
interface RiderChoice { List<Rider> bestFirst(Collection<Rider> free, Place from); }

class OrderService {
    static final RiderChoice NEAREST = (free, from) -> {
        record Near(Rider rider, double distance) {}
        return free.stream().map(r -> new Near(r, r.at.to(from)))   // they move: measure once
            .sorted(Comparator.comparingDouble(Near::distance)).map(Near::rider).toList();
    };

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Rider> riders = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> saidNo = new ConcurrentHashMap<>();      // order: riders
    private final RiderChoice choice;
    private final Consumer<Order> changed;                  // tells the customer, the kitchen...

    OrderService(RiderChoice choice, Consumer<Order> changed) {
        this.choice = choice;
        this.changed = changed;
    }

    void addRider(Rider rider) { riders.put(rider.id, rider); }

    void place(String id, String customer, Place restaurant) {
        var order = new Order(id, customer, restaurant, Status.PLACED, null, 1);
        if (orders.putIfAbsent(id, order) == null) changed.accept(order);   // a repeat does nothing
    }

    Order moveTo(String id, Status next) {
        Order now = orders.compute(id, (key, o) -> {        // one change at a time for each order
            if (o == null) throw new NoSuchElementException("order " + id);
            if (next == Status.PICKED_UP && o.riderId() == null)
                throw new IllegalStateException("order " + id + " has no rider yet");
            if (!o.status().canBecome(next))
                throw new IllegalStateException("can't go from " + o.status() + " to " + next);
            return o.with(next, o.riderId());
        });
        if (next == Status.DELIVERED || next == Status.CANCELLED) release(now);
        changed.accept(now);                                // after compute, never inside it
        return now;
    }

    Optional<Rider> assign(String id) {
        Order order = find(id);
        var no = saidNo.getOrDefault(id, Set.of());
        var free = riders.values().stream().filter(r -> r.isFree() && !no.contains(r.id)).toList();
        for (Rider rider : choice.bestFirst(free, order.restaurant())) {
            if (!rider.take(id)) continue;                  // another order was faster
            Order now = orders.computeIfPresent(id, (key, o) ->
                o.riderId() != null || o.status() == Status.CANCELLED ? o
                    : o.with(o.status(), rider.id));
            if (rider.id.equals(now.riderId())) { changed.accept(now); return Optional.of(rider); }
            rider.finish(id);                               // cancelled, or someone else has it
            return Optional.empty();
        }
        return Optional.empty();                            // nobody is free: try again soon
    }

    void decline(String id, String riderId) {               // says no, or doesn't answer in time
        Rider rider = Optional.ofNullable(riders.get(riderId)).orElseThrow();
        Order now = orders.computeIfPresent(id, (key, o) -> {
            if (!riderId.equals(o.riderId()) || o.status().compareTo(Status.PICKED_UP) >= 0)
                return o;                                   // not his job, or he has the food
            saidNo.computeIfAbsent(id, k -> ConcurrentHashMap.newKeySet()).add(riderId);
            return o.with(o.status(), null);
        });
        if (now != null && now.riderId() == null) rider.finish(id);
    }                                                       // then call assign again

    private void release(Order order) {
        if (order.riderId() != null) riders.get(order.riderId()).finish(order.id());
        saidNo.remove(order.id());
    }

    Order find(String id) {
        return Optional.ofNullable(orders.get(id)).orElseThrow();
    }
}
```

**Why it's built this way**

- Every change of state goes through `moveTo`. So a cancelled order can't be delivered, whoever calls it.
- `compute` lets one thread at a time change an order. Two orders only wait for each other if they share a bucket of the map, so keep the work inside `compute` short.
- A rider is taken in one step. If two orders want the same rider, one of them simply tries the next one.
- If the order was cancelled while we looked for a rider, the rider is set free again.
- Messages go out after the change, never inside `compute`. So two threads can send theirs in the wrong order. That's why every order has a version that grows with each change. The receiver ignores an older one.

> [!WARNING]
> The first version of this code kept the rider's job in an `AtomicReference<String>`. Our stress test found riders who stayed busy forever. `compareAndSet` compares references and not text, and two equal ids can be two different objects. So `finish` quietly did nothing. That's why `Rider` uses `synchronized` and `equals`.

> **They may ask**
>
> - "Choose the rider better." It's one interface. Add the time until the food is ready, so that riders don't wait at the kitchen.
> - "The rider says no, or doesn't answer." Offer the job for 20 seconds, then call `decline` and `assign` again. `decline` takes his id off the order and remembers that he said no. Without that, the nearest rider would be the same one again.
> - "Several servers." Keep the rider's job in the database, and change it with a condition: `UPDATE riders SET job = ? WHERE id = ? AND job IS NULL`.

### 5.12 Share trading

**They ask:** "Match buyers and sellers of a share." It's popular with banks and trading firms, and Amazon candidates have reported it too.

**Agree first:** a buyer never pays more than their limit, and a seller never gets less. The best price goes first, and at the same price the oldest order. The price is that of the order that was already waiting.

```java
enum Side { BUY, SELL }
record Trade(long buyId, long sellId, long price, long quantity) {}

class OrderBook {                                           // one share, used by one thread
    private static class Order {
        final long id, price;
        final Side side;
        long left;                                          // what is still to be traded
        Order(long id, Side side, long price, long left) {
            this.id = id; this.side = side; this.price = price; this.left = left;
        }
    }

    // price -> orders at that price, oldest first
    private final TreeMap<Long, LinkedHashMap<Long, Order>> buys =
        new TreeMap<>(Comparator.reverseOrder());           // the highest offer first
    private final TreeMap<Long, LinkedHashMap<Long, Order>> sells = new TreeMap<>();
    private final Map<Long, Order> open = new HashMap<>();

    List<Trade> add(long id, Side side, long price, long quantity) {
        if (quantity <= 0 || open.containsKey(id))
            throw new IllegalArgumentException("order " + id);
        Order mine = new Order(id, side, price, quantity);
        var other = side == Side.BUY ? sells : buys;
        List<Trade> trades = new ArrayList<>();
        while (mine.left > 0 && !other.isEmpty()) {
            long best = other.firstKey();
            if (side == Side.BUY ? best > price : best < price) break;      // no deal at this price
            Order theirs = other.get(best).values().iterator().next();      // the oldest one
            long amount = Math.min(mine.left, theirs.left);
            mine.left -= amount;
            theirs.left -= amount;
            trades.add(side == Side.BUY ? new Trade(id, theirs.id, best, amount)
                                        : new Trade(theirs.id, id, best, amount));
            if (theirs.left == 0) cancel(theirs.id);        // done: take it off the book
        }
        if (mine.left > 0) {                                // the rest waits for someone
            book(side).computeIfAbsent(price, p -> new LinkedHashMap<>()).put(id, mine);
            open.put(id, mine);
        }
        return trades;
    }

    boolean cancel(long id) {
        Order order = open.remove(id);
        if (order == null) return false;                    // unknown, or traded already
        var level = book(order.side).get(order.price);
        level.remove(id);
        if (level.isEmpty()) book(order.side).remove(order.price);
        return true;
    }

    private TreeMap<Long, LinkedHashMap<Long, Order>> book(Side side) {
        return side == Side.BUY ? buys : sells;
    }
}
```

**An example.** Two sellers wait at 103 with 5 shares each. A buyer wants 8 at up to 104. They get 5 from the older seller and 3 from the other, all at 103. The second seller still has 2 for sale.

**Why it's built this way**

- `TreeMap` gives the best price in O(log n). `LinkedHashMap` keeps orders at one price in order of arrival, and still removes any one of them in O(1).
- Buyers and sellers use the same loop. Only the comparison changes.
- **One thread for each share.** Orders must be matched exactly in the order they came, so more threads can't help. Put a queue in front, and use other threads for other shares.

> **They may ask**
>
> - "Someone changes an order." With fewer shares, it keeps its place. With a new price or more shares, cancel it and add it again at the back.
> - "The same person buys and sells." They must not trade with themselves, so cancel one of the two orders. Ask which one.
> - "Buy at any price." A limit order with the highest possible price. What's left over is cancelled and doesn't wait.
> - "Show the market." Send the total for each price after every change, and not every order.
> - "The program crashes." Save every order, in sequence, before you match it. Play them again and you get exactly the same trades, because nothing here depends on the clock.

### 5.13 Logger

**They ask:** "Design a logging library. It must not slow the program down."

**The real question** is what happens when lines arrive faster than the disk can take them.

**Agree first:** four levels, several outputs. Warnings and errors must arrive. Debug and info lines may be dropped under pressure, but we count them.

```java
enum Level { DEBUG, INFO, WARN, ERROR }
record Line(Instant time, Level level, String thread, String text) {}
interface Output {                                          // console, file, network...
    void write(Line line);
    default void close() {}                                 // a file writes what it still holds
}

class Logger implements AutoCloseable {
    private static final Line STOP = new Line(Instant.EPOCH, Level.ERROR, "", "stop");

    private final BlockingQueue<Line> queue;
    private final AtomicLong dropped = new AtomicLong();
    private final List<Output> outputs;
    private final Clock clock;
    private final Thread writer = new Thread(this::writeAll, "log-writer");
    private final ReadWriteLock gate = new ReentrantReadWriteLock();        // close waits for log
    private volatile Level lowest;                          // can be changed while it runs
    private boolean closed;                                 // guarded by gate

    Logger(Level lowest, int size, List<Output> outputs, Clock clock) {
        this.lowest = lowest;
        this.queue = new ArrayBlockingQueue<>(size);        // no limit = no memory left
        this.outputs = List.copyOf(outputs);
        this.clock = clock;
        writer.start();
    }

    void level(Level lowest) { this.lowest = lowest; }
    long dropped() { return dropped.get(); }

    void log(Level level, Supplier<String> text) {          // text is only built if it's needed
        if (level.compareTo(lowest) < 0) return;
        var line = new Line(clock.instant(), level, Thread.currentThread().getName(), text.get());
        gate.readLock().lock();
        try {
            if (closed) dropped.incrementAndGet();          // too late, but count it
            else if (level.compareTo(Level.WARN) >= 0) put(line);           // wait for a place
            else if (!queue.offer(line)) dropped.incrementAndGet();         // full: skip it
        } finally { gate.readLock().unlock(); }
    }

    private void put(Line line) {                           // gets in, even if we're interrupted
        boolean interrupted = false;
        while (true)
            try {
                queue.put(line);
                if (interrupted) Thread.currentThread().interrupt();        // pass it on
                return;
            } catch (InterruptedException e) { interrupted = true; }
    }

    private void writeAll() {
        try {
            for (Line line = queue.take(); line != STOP; line = queue.take())
                for (Output output : outputs) {
                    try { output.write(line); }
                    catch (Throwable e) { dropped.incrementAndGet(); }      // others go on
                }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        for (Output output : outputs)
            try { output.close(); } catch (Throwable e) { dropped.incrementAndGet(); }
    }

    @Override public void close() {                         // writes what is left, then ends
        gate.writeLock().lock();                            // no call to log is halfway through
        try {
            if (closed) return;
            closed = true;
        } finally { gate.writeLock().unlock(); }
        put(STOP);
        try { writer.join(); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }      // it still ends
    }
}
```

**Why it's built this way**

- One thread writes, so lines never mix and the program doesn't wait for the disk.
- The queue has a limit. Without one, a slow disk slowly eats all the memory.
- The text comes as a `Supplier`. A debug line that nobody wants costs almost nothing.
- One broken output doesn't stop the others.
- `close` first waits until no call to `log` is halfway through, then puts a stop sign at the end of the queue. So everything before it is still written, and what comes later is counted as dropped. At the very end, each output is closed. Without that, a file could lose the lines that it still holds in memory.
- A warning isn't lost when its thread is interrupted. `put` tries again and passes the interrupt on. One rule remains: an output must never write to its own logger, or a full queue would wait for itself.

> **They may ask**
>
> - "New files every day, or every 100 MB." That's an `Output` of its own. The logger doesn't change.
> - "The program crashes." Lines in the queue are lost. For errors, you can write directly and accept that it's slower.
> - "Different levels for different parts of the program." Keep a map from name to level, and look for the longest name that matches.

### 5.14 Vending machine

**They ask:** "Design a vending machine. It takes coins, sells drinks and gives change."

**Agree first:** four coins, one customer at a time. If something can't work, the customer keeps the choice: add money, pick something else or cancel.

```java
enum Coin {
    TEN(10), FIVE(5), TWO(2), ONE(1);                       // largest first
    final int value;
    Coin(int value) { this.value = value; }
}

class VendingMachine {
    enum Result { SOLD, SOLD_OUT, NOT_ENOUGH_MONEY, NO_CHANGE }
    record Sale(Result result, List<Coin> change) {}
    private static class Slot {
        final int price;
        int count;
        Slot(int price, int count) { this.price = price; this.count = count; }
    }

    private final Map<String, Slot> slots = new HashMap<>();
    private final Map<Coin, Integer> box = new EnumMap<>(Coin.class);       // every coin we hold
    private final List<Coin> inserted = new ArrayList<>();                  // for this customer

    void stock(String code, int price, int count) { slots.put(code, new Slot(price, count)); }
    void fill(Coin coin, int count) { box.merge(coin, count, Integer::sum); }
    void insert(Coin coin) { inserted.add(coin); fill(coin, 1); }

    Sale buy(String code) {
        Slot slot = slots.get(code);
        if (slot == null) throw new IllegalArgumentException("no slot " + code);
        if (slot.count == 0) return new Sale(Result.SOLD_OUT, List.of());
        int paid = inserted.stream().mapToInt(c -> c.value).sum();
        if (paid < slot.price) return new Sale(Result.NOT_ENOUGH_MONEY, List.of());
        List<Coin> change = new ArrayList<>();
        if (!pay(paid - slot.price, 0, change)) return new Sale(Result.NO_CHANGE, List.of());
        change.forEach(c -> fill(c, -1));                   // from here on, nothing can fail
        slot.count--;
        inserted.clear();
        return new Sale(Result.SOLD, change);
    }

    List<Coin> cancel() {                                   // give back exactly what they put in
        List<Coin> back = List.copyOf(inserted);
        back.forEach(c -> fill(c, -1));
        inserted.clear();
        return back;
    }

    /** Tries large coins first, but steps back if that fails: 6 may have to be 2 + 2 + 2. */
    private boolean pay(int left, int at, List<Coin> out) {
        if (left == 0) return true;
        if (at == Coin.values().length) return false;
        Coin coin = Coin.values()[at];
        for (int n = Math.min(left / coin.value, box.getOrDefault(coin, 0)); n >= 0; n--) {
            out.addAll(Collections.nCopies(n, coin));
            if (pay(left - n * coin.value, at + 1, out)) return true;
            out.subList(out.size() - n, out.size()).clear();
        }
        return false;
    }
}
```

**Why it's built this way**

- All checks come first: stock, money, change. After that, nothing can fail, so the machine never keeps your money without giving you a drink.
- **Change is the trap.** The machine owes 6 and holds one 5 and three 2s. Taking the largest coin first leaves 1, which it doesn't have. The code steps back and pays 2 + 2 + 2.
- The coins you've just put in can be part of your change.

> **They may ask**
>
> - "Shouldn't this be the State pattern?" Here there are two states: money inside, or not. That's one list. With states that behave differently, such as service mode or out of order, give each one a class.
> - "Add cards." Payment becomes an interface with coins and card. A card needs no change, but it can time out.
> - "The drink gets stuck." A sensor tells you whether something fell. If nothing did, put the money back and mark the slot as broken.

### 5.15 Snake

**They ask:** "Build the snake game." Atlassian candidates have reported it. They want small steps that work, and then changes.

```java
class SnakeGame {
    enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);
        final int rows, cols;
        Direction(int rows, int cols) { this.rows = rows; this.cols = cols; }
    }
    record Cell(int row, int col) {}

    private final int height, width;
    private final Deque<Cell> body = new ArrayDeque<>();    // the head is first
    private final Set<Cell> taken = new HashSet<>();        // the same cells, to check in O(1)
    private final Queue<Cell> food;
    private int score;
    private boolean over;

    SnakeGame(int height, int width, List<Cell> food) {
        this.height = height;
        this.width = width;
        this.food = new ArrayDeque<>(food);
        body.add(new Cell(0, 0));
        taken.add(new Cell(0, 0));
    }

    /** Moves one cell. Returns the score, or -1 once the game is over. */
    int move(Direction d) {
        if (over) return -1;
        Cell head = body.peekFirst(), next = new Cell(head.row() + d.rows, head.col() + d.cols);
        boolean eats = next.equals(food.peek());
        if (!eats) taken.remove(body.pollLast());           // the tail leaves first
        boolean outside = next.row() < 0 || next.col() < 0
            || next.row() == height || next.col() == width;
        if (outside || !taken.add(next)) { over = true; return -1; }
        body.addFirst(next);
        if (eats) { food.poll(); score++; }
        return score;
    }
}
```

**Why it's built this way**

- Two structures hold the same cells: a queue for the order and a set for "is this cell taken?" Every move is O(1), however long the snake is.
- The tail moves before we check the head. So the snake may enter the cell its tail is leaving.
- There's no clock and no screen in here. A test can play a whole game in a millisecond.

> **They may ask**
>
> - "The snake comes out on the other side." Replace the border check with `Math.floorMod(row, height)`.
> - "It only grows every five moves." The rule for growing becomes an interface, with food as one kind.
> - "Two players." Move both heads, then check both. If you check them one at a time, the first player has an advantage.

### 5.16 Pizza prices and offers

**They ask:** "Work out the price of an order with sizes, toppings and special offers." Amazon candidates have reported it. The same shape works for any shop.

```java
record Pizza(long base, List<Long> toppings) {              // prices in paise, never in double
    long price() { return base + toppings.stream().mapToLong(Long::longValue).sum(); }
}

interface Offer { long off(List<Pizza> cart, long soFar); } // how much to take off

record CheapestFree(int outOf) implements Offer {           // buy two, get the third free
    public long off(List<Pizza> cart, long soFar) {
        return cart.stream().map(Pizza::price).sorted().limit(cart.size() / outOf)
            .mapToLong(Long::longValue).sum();
    }
}
record PercentOff(int percent, long from) implements Offer {        // only for larger orders
    public long off(List<Pizza> cart, long soFar) {
        return soFar < from ? 0 : soFar * percent / 100;
    }
}

record Till(List<Offer> inOrder) {                          // the order is a business decision
    long total(List<Pizza> cart) {
        long total = cart.stream().mapToLong(Pizza::price).sum();
        for (Offer offer : inOrder)
            total -= Math.min(total, offer.off(cart, total));       // never below zero
        return total;
    }
}
```

**An example.** Two large pizzas at ₹530 and a small one at ₹230 cost ₹1,290. The cheapest is free, which leaves ₹1,060. Then 10% off gives ₹954. In the other order you'd get ₹931. So ask which comes first, and write it down.

**Why it's built this way**

- An offer only says how much to take off. The till adds up, and makes sure that the total never goes below zero.
- Toppings are a list and not a class for each one. You'll often see a decorator for every topping, but prices are data. Use a decorator only when behaviour changes.

> **They may ask**
>
> - "Only the best offer counts." Work out each one and take the largest.
> - "Offers change every week." Keep them in a table with a start, an end and a type, and build the list from it.
> - "Show the customer why." Return a line for each offer and not only the total.

### 5.17 File system in memory

**They ask:** "Build a small file system with `mkdir`, `cd`, `pwd` and `ls`. Then a path may contain a star." Candidates have reported it from Uber, Adobe and Rubrik.

**Agree first:** `mkdir` makes all the folders on the way. A star stands for one folder with any name. `cd` needs exactly one folder that fits, and `ls` shows all of them.

```java
class FileSystem {
    private static class Folder {
        final String name;
        final Folder parent;                                // the root is its own parent
        final Map<String, Folder> folders = new TreeMap<>();        // sorted, and so is ls
        final Map<String, String> files = new TreeMap<>();
        Folder(String name, Folder parent) {
            this.name = name;
            this.parent = parent == null ? this : parent;
        }
    }

    private final Folder root = new Folder("", null);
    private Folder here = root;

    void mkdir(String path) {                               // makes all folders on the way too
        Folder at = path.startsWith("/") ? root : here;
        for (String part : path.split("/"))
            at = switch (part) {
                case "", "." -> at;                         // "a//b" is the same as "a/b"
                case ".." -> at.parent;
                case "*" -> throw new IllegalArgumentException("a star isn't a name");
                default -> child(at, part);
            };
    }

    void cd(String path) { here = one(path); }

    String pwd() {
        var names = new ArrayDeque<String>();
        for (Folder f = here; f != root; f = f.parent) names.push(f.name);
        return "/" + String.join("/", names);
    }

    List<String> ls(String path) {                          // folders end with "/"
        return find(path).stream().flatMap(f -> Stream.concat(
            f.folders.keySet().stream().map(name -> name + "/"),
            f.files.keySet().stream())).toList();
    }

    void write(String folder, String name, String text) {
        Folder f = one(folder);
        if (f.folders.containsKey(name)) throw new IllegalArgumentException(name + " is a folder");
        f.files.put(name, text);
    }

    private List<Folder> find(String path) {                // all folders that fit so far
        Set<Folder> now = Set.of(path.startsWith("/") ? root : here);
        for (String part : path.split("/")) {
            var next = new LinkedHashSet<Folder>();
            for (Folder f : now)
                switch (part) {
                    case "", "." -> next.add(f);
                    case ".." -> next.add(f.parent);
                    case "*" -> next.addAll(f.folders.values());        // one step, many ways
                    default -> { if (f.folders.containsKey(part)) next.add(f.folders.get(part)); }
                }
            now = next;
        }
        return List.copyOf(now);
    }

    private Folder one(String path) {
        List<Folder> found = find(path);
        if (found.size() != 1)
            throw new IllegalArgumentException(found.size() + " folders fit " + path);
        return found.get(0);
    }

    private static Folder child(Folder at, String name) {
        if (at.files.containsKey(name)) throw new IllegalArgumentException(name + " is a file");
        return at.folders.computeIfAbsent(name, n -> new Folder(n, at));
    }
}
```

**Why it's built this way**

- With a star, a path can lead to several folders at once. So `find` carries a set of folders from step to step and not just one. All the rest is a normal walk.
- The root is its own parent. So `..` at the top needs no special case.
- `cd` and `write` go through `one`. That's the only place that decides what happens when nothing fits, or too much.

> **They may ask**
>
> - "Move a folder." Walk from the new place up to the root. If you meet the folder itself, refuse, or it would end up inside itself. Then change its parent and both maps.
> - "How big is a folder?" Keep the size in each folder. When a file changes, add the difference to its folder and to every folder above.
> - "`**` stands for any depth." At that step, add every folder below to the set.
> - "Many threads use it." Start with one read-write lock for the whole tree. With a lock for each folder, always lock from the root downwards.

## 6. Threads from scratch

### 6.1 How the round works

You write a queue, a pool or a lock without the ready-made classes. Or you get broken code and repair it. Say the rule you protect before you write a line: "never more than `capacity` items, and nobody waits when there's work."

**A thread isn't sure to see what another one wrote.** It's only sure after one of these steps:

| First thread | Second thread sees everything before it, once it... |
| --- | --- |
| Leaves a `synchronized` block, or unlocks | Enters a block on the same object, or takes the same lock |
| Writes a `volatile` field | Reads that field |
| Calls `start()` on a thread | Runs in that thread |
| Ends | Returns from `join()` on it |
| Puts something in a `BlockingQueue` | Takes it out |

**Four habits that prevent most mistakes:**

1. One lock for each rule. Every read and write of those fields happens under it.
2. Wait in a `while` loop, never in an `if`.
3. Unlock in `finally`.
4. Never call unknown code while you hold a lock. A short, pure rule such as a price is fine. Anything that waits isn't.

### 6.2 A blocking queue

This is the most common one. Two conditions, because writers and readers wait for different things:

```java
class BoundedQueue<T> {
    private final Deque<T> items = new ArrayDeque<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition(), notEmpty = lock.newCondition();

    BoundedQueue(int capacity) { this.capacity = capacity; }

    void put(T item) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.size() == capacity) notFull.await();       // while, never if
            items.addLast(item);
            notEmpty.signal();                              // one item came: wake one reader
        } finally { lock.unlock(); }
    }

    T take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.isEmpty()) notEmpty.await();
            T item = items.pollFirst();
            notFull.signal();                               // one place is free: wake one writer
            return item;
        } finally { lock.unlock(); }
    }
}
```

> **They may ask**
>
> - "Why `while` and not `if`?" Another thread may take the item between the signal and the moment you wake up. Threads can also wake up for no reason.
> - "`signal` or `signalAll`?" One item helps one reader, so `signal` is enough here, because all who wait on that condition want the same. With `synchronized` there's only one group for everybody, and then you need `notifyAll`.
> - "Add a time limit." Use `awaitNanos`. It returns how much time is left, so you can go round the loop again.

### 6.3 A thread pool

With the queue done, a pool is short. Each worker takes a task, runs it and comes back for the next one:

```java
class SmallPool {
    private static final Runnable STOP = () -> {};
    private final BoundedQueue<Runnable> tasks;
    private final List<Thread> workers = new ArrayList<>();
    private boolean closed;

    SmallPool(int threads, int waiting) {
        tasks = new BoundedQueue<>(waiting);
        for (int i = 0; i < threads; i++) {
            Thread worker = new Thread(this::work, "worker-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    synchronized <T> Future<T> submit(Callable<T> work) throws InterruptedException {
        if (closed) throw new RejectedExecutionException("the pool is closed");
        var task = new FutureTask<>(work);                  // carries the result, or the error
        tasks.put(task);                                    // waits when full: the sender slows
        return task;
    }

    private void work() {
        try {
            for (Runnable task = tasks.take(); task != STOP; task = tasks.take()) {
                task.run();
                Thread.interrupted();                       // forget a cancelled task's interrupt
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    /** Finishes all accepted work. */
    void shutDown() throws InterruptedException {
        synchronized (this) {                               // same lock as submit
            if (closed) return;
            closed = true;                                  // nothing can slip in behind STOP
        }
        for (int i = 0; i < workers.size(); i++) tasks.put(STOP);           // one for each worker
        for (Thread worker : workers) worker.join();        // no lock: a task may call submit
    }
}
```

- `FutureTask` catches an error and gives it to whoever calls `get`. Without it, one failing task would kill its worker.
- When the queue is full, `submit` waits. That slows down whoever sends too much work.
- A cancelled task leaves an interrupt behind. Without `Thread.interrupted()`, the next `take` would throw, and the worker would be gone.
- Stopping is the hard part. One stop sign for each worker goes in at the end, so accepted work still gets done. Wait for the workers without holding the lock, or a task that calls `submit` would wait for you while you wait for it.

> [!WARNING]
> A task that adds tasks to its own pool can block everything. The queue is full, all the workers wait for a place in it, and only a worker could make one. Give such work its own pool, or chain it as in 6.5.

> **They may ask**
>
> - "Stop at once." That's the next piece of code.
> - "More threads when it's busy." Start one if the queue stays full, and let extra threads end after a minute without work.
> - "Important tasks first." Use a heap in place of the list. Then make sure that small tasks aren't left waiting forever: raise their priority with age.

**Stop at once.** Rubrik has asked for this. The pool needs a field `private volatile boolean stopping`, and three small changes. `submit` also refuses when `stopping` is set. The worker ends after its task when it's set. And `shutDown` doesn't put any more stop signs then:

```java
/** Interrupts what's running, and returns the tasks that never ran. */
List<Runnable> stopNow() {
    stopping = true;
    workers.forEach(Thread::interrupt);
    var neverRan = new ArrayList<Runnable>(tasks.drain());      // room for a waiting submit
    synchronized (this) { closed = true; }              // that submit has ended now
    neverRan.addAll(tasks.drain());                     // so take its task out as well
    neverRan.removeIf(task -> task == STOP);
    return neverRan;
}
List<T> drain() {                                       // in the queue: take everything out
    lock.lock();
    try {
        var all = new ArrayList<>(items);
        items.clear();
        notFull.signalAll();
        return all;
    } finally { lock.unlock(); }
}
```

The order matters. A `submit` may be waiting for a place while it holds the pool's lock. Emptying the queue lets it finish, and only then can you take the lock. Cancel the tasks that come back, or whoever waits for their result waits forever.

### 6.4 A read-write lock

Many readers at once, or one writer alone. If a new reader could always walk in, a writer might wait forever. So waiting writers go first:

```java
class ReadWriteGate {                                       // many readers, or one writer
    private int readers, writersWaiting;
    private boolean writing;

    synchronized void lockRead() throws InterruptedException {
        while (writing || writersWaiting > 0) wait();       // let waiting writers go first
        readers++;
    }
    synchronized void unlockRead() {
        if (--readers == 0) notifyAll();
    }
    synchronized void lockWrite() throws InterruptedException {
        writersWaiting++;
        try {
            while (writing || readers > 0) wait();
            writing = true;
        } catch (InterruptedException e) {
            notifyAll();                                    // readers may be waiting because of us
            throw e;
        } finally { writersWaiting--; }
    }
    synchronized void unlockWrite() {
        writing = false;
        notifyAll();                                        // readers and writers: they decide
    }
}
```

The line people forget is `notifyAll` when a waiting writer is interrupted. Readers were held back because of it, and nobody else would wake them. Say one limit aloud: a thread that already reads must not ask for a second read lock. If a writer is already waiting, the second request waits for the writer, and the writer waits for the first. Both wait forever.

> **They may ask**
>
> - "Can a reader become a writer?" No, it would wait for itself forever. Unlock, take the write lock, and check again, because somebody may have been faster.
> - "Can readers wait forever now?" Yes, if writers never stop. After each writer, let the readers in that are already waiting.
> - "Many searches, one insert next to them, and deleting alone." A search takes the read lock. An insert first takes a lock for inserts, and then the read lock. A delete takes the write lock. The list must allow one insert next to the searches, for example at its end.

### 6.5 Load many pages at once

**They ask:** "Visit every page of a site with many threads. Load no page twice, and know when you're done."

```java
class Crawler {
    private final Function<String, List<String>> links;     // loads a page, returns its links
    private final Executor pool;
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    Crawler(Function<String, List<String>> links, Executor pool) {
        this.links = links;
        this.pool = pool;
    }

    Set<String> crawl(String start) {
        seen.add(start);
        visit(start).join();                                // done when every page is done
        return seen;
    }

    private CompletableFuture<Void> visit(String page) {
        return CompletableFuture.supplyAsync(() -> links.apply(page), pool)
            .exceptionally(error -> List.of())              // one broken page doesn't stop the rest
            .thenCompose(found -> CompletableFuture.allOf(found.stream()
                .filter(seen::add)                          // true only for the first who adds it
                .map(this::visit)
                .toArray(CompletableFuture<?>[]::new)));
    }
}
```

- `seen.add` looks and adds in one step. Only the first thread gets `true`.
- No thread waits for another, so it works even with a single one. If each task waited for its links instead, a small pool would soon be stuck.
- For a polite crawler, limit how many pages you load from one site at a time. Don't let a thread wait for a busy site, or one slow site stops all the others. Keep a queue for each site, and start its next page when one ends.

> **They may ask**
>
> - "Copy one huge file with several threads." Each thread takes the next chunk number from an `AtomicLong`, and reads and writes with a `FileChannel` at that position. There's no shared position in the file, so nobody waits.

### 6.6 Two locks

**They ask:** "Move money between two accounts, with many threads."

```java
class Wallet {
    final int id;
    private long cents;
    private final Lock lock = new ReentrantLock();
    Wallet(int id, long cents) { this.id = id; this.cents = cents; }

    static boolean move(Wallet from, Wallet to, long cents) {
        if (from == to || cents <= 0) return false;
        Wallet first = from.id < to.id ? from : to, second = first == from ? to : from;
        first.lock.lock();                                  // always the lower id first
        try {
            second.lock.lock();
            try {
                if (from.cents < cents) return false;
                from.cents -= cents;
                to.cents += cents;
                return true;
            } finally { second.lock.unlock(); }
        } finally { first.lock.unlock(); }
    }

    long cents() {
        lock.lock();
        try { return cents; } finally { lock.unlock(); }
    }
}
```

If Ann pays Bob while Bob pays Ann, each thread could hold one lock and wait for the other. A fixed order makes that circle impossible.

### 6.7 Find the mistake

Cover the last two columns. Say what goes wrong, then how you'd repair it.

| Code | What goes wrong | Repair |
| --- | --- | --- |
| `if (queue.isEmpty()) wait();` | It wakes up, and the item is already gone | `while` |
| `notify()` when both readers and writers wait | It may wake the wrong kind, and everyone sleeps | `notifyAll()`, or two conditions |
| `if (!map.containsKey(k)) map.put(k, load(k));` | Two threads both load it | `computeIfAbsent`, or 5.6 for slow loading |
| `volatile int count; count++;` | Two threads read 5, and both write 6 | `AtomicInteger` |
| `if (x == null) synchronized (lock) { if (x == null) x = new X(); }` | Without `volatile`, others may see an object that isn't ready | Make `x` volatile, or create it at start-up |
| `synchronized (Integer.valueOf(id)) {...}` | Small numbers are shared by the whole program. Large ones are a new object each time, so nothing is locked | One lock object for each id, kept in a map |
| `lock.lock(); work(); lock.unlock();` | An exception skips the unlock | `try` and `finally` |
| A task calls `get()` on a task in the same pool | All threads wait, and nobody works | A second pool, or `thenCompose` |
| `Thread.sleep(100)` in a test, then a check | It fails on a slow machine | Wait for a latch or a future |
| `catch (InterruptedException e) {}` | The thread can never be stopped | Set the interrupt flag again, or pass it on |

### 6.8 Jobs that wait for other jobs

**They ask:** "Some jobs need the results of others. Run them on your own pool, as many at a time as possible." Rubrik candidates name this one often. It joins the sort from the DSA guide, 4.11, with your classes from 6.2 and 6.3:

```java
class JobGraph {
    private record Ended(String job, Throwable error) {}

    /** Runs each job once all the jobs it needs have ended. After an error nothing new starts. */
    static void run(Map<String, List<String>> needs, Map<String, Runnable> work, SmallPool pool)
            throws InterruptedException {
        var waitsFor = new HashMap<String, Integer>();
        var unlocks = new HashMap<String, List<String>>();
        var ready = new ArrayDeque<String>();
        needs.forEach((job, before) -> {
            waitsFor.put(job, before.size());
            if (before.isEmpty()) ready.add(job);
            for (String b : before) unlocks.computeIfAbsent(b, k -> new ArrayList<>()).add(job);
        });
        var ended = new BoundedQueue<Ended>(needs.size() + 1);      // room for all: no worker waits
        for (int left = needs.size(), running = 0; left > 0; left--, running--) {
            for (; !ready.isEmpty(); running++)             // only this thread starts jobs
                start(ready.poll(), work, pool, ended);
            if (running == 0) throw new IllegalStateException("some jobs wait for each other");
            Ended e = ended.take();
            if (e.error() != null) throw new IllegalStateException(e.job() + " failed", e.error());
            for (String next : unlocks.getOrDefault(e.job(), List.of()))
                if (waitsFor.merge(next, -1, Integer::sum) == 0) ready.add(next);
        }
    }

    private static void start(String job, Map<String, Runnable> work, SmallPool pool,
                              BoundedQueue<Ended> ended) throws InterruptedException {
        pool.submit(() -> {
            Throwable error = null;
            try { work.get(job).run(); } catch (Throwable e) { error = e; }
            ended.put(new Ended(job, error));               // always, or we'd wait forever
            return null;
        });
    }
}
```

- Only one thread starts jobs and counts. So the maps need no lock.
- The workers only report that a job has ended. The queue has room for all reports, so no worker ever waits there.
- If nothing runs and nothing is ready, but jobs are left, they wait for each other in a circle.

## 7. The machine coding round

Expect them to run it before they read it. A small program that works beats a large one that doesn't.

| Minute | What to do |
| --- | --- |
| 0 to 10 | Read it twice. List the flows, agree the first two, and say what you'll leave out |
| 10 to 20 | Write the empty classes, the interfaces and a `Main` that compiles |
| 20 to 60 | Make one flow work from start to finish. Then the second |
| 60 to 75 | Bad input, full, not found, repeated requests |
| 75 to 85 | A demo in `Main` that prints each step, and three tests |
| 85 to 90 | Read your code as a reviewer. Remove what you don't use |

- Use a few packages: `model`, `service`, `rules` and `store`.
- Keep `Main` as the demo, and put no logic in it.
- Compile every ten minutes. Never have a broken program with 15 minutes to go.
- Don't build a web server or a database unless they ask.

## 8. Debugging, code review and other practical rounds

### 8.1 Debugging

Stripe calls it a bug squash: about an hour in a real open-source library, with a few planted bugs. Amazon has a version with an AI assistant, which is in the AI guide. How you find a bug counts as much as the fix.

| Step | What you do |
| --- | --- |
| 1. Get it running | Find the command for the tests, and the command for one single test. Five minutes |
| 2. Look around | Run every test. Group the failures: three failures often have one cause |
| 3. One bug at a time | Reproduce it with the smallest input. Read the whole error, starting at the first line that's your code |
| 4. Say your guess | "I think the order is wrong. If so, a list of two will show it." Then check, with the debugger or one print |
| 5. Fix the cause | Keep it small. Run that test, then all of them |
| 6. Finish | Say what you'd test next, and where the same mistake could hide |

**What the symptom tells you:**

| What you see | Suspect first |
| --- | --- |
| Fails only sometimes | A race, the clock, random order |
| Fails only after other tests | Shared state: a static field, a file, a cache |
| Wrong at the start or the end | Off by one, an empty input |
| Right once, then wrong | Something isn't reset, or the input was changed |
| Totals slightly off | `double` for money, or division of whole numbers |
| A huge or negative number | Overflow |
| Can't find a key that's there | `equals` and `hashCode`, spaces, capital letters |
| It hangs | A deadlock, a full pool, a call without a timeout |
| Slower as data grows | A loop in a loop, a query in a loop, a missing index |
| Memory keeps growing | A cache or a list that's never cleared |

**Practise: find the six bugs.** Take 15 minutes, and give an input that shows each one.

```java
 1  // Holds up to `limit` values. Each is valid for `ttl` ms, counted from when it was saved.
 2  // When it's full, the value that was saved first makes room.
 3  class TtlCache {
 4      private static final Map<String, String> values = new HashMap<>();
 5      private final Map<String, Integer> savedAt = new HashMap<>();
 6      private final int limit;
 7      private final long ttl;
 8      private final LongSupplier clock;
 9
10      TtlCache(int limit, long ttl, LongSupplier clock) {
11          this.limit = limit;
12          this.ttl = ttl;
13          this.clock = clock;
14      }
15
16      void put(String key, String value) {
17          if (values.size() == limit) {
18              String first = savedAt.keySet().iterator().next();
19              values.remove(first);
20          }
21          values.put(key, value);
22          savedAt.put(key, (int) clock.getAsLong());
23      }
24
25      String get(String key) {
26          if (!values.containsKey(key)) return null;
27          if (clock.getAsLong() - savedAt.get(key) > ttl) return null;
28          return values.get(key);
29      }
30  }
```

**Answers.** Cover these first:

| Line | Try this | Bug and repair |
| --- | --- | --- |
| 4 | Two caches. Save in one, read from the other | `static` shares the values but not `savedAt`, so the read crashes with a `NullPointerException`. Tests pass alone and fail together. Remove it |
| 5 | Limit 2. Save b, then a, then c | A `HashMap` has no order, so a is dropped although b came first. Use a `LinkedHashMap` |
| 17 | Limit 2. Save a and b, then b again | b is already there, but a is dropped. Remove the old b first |
| 19 | Limit 2. Save six keys | The key stays in `savedAt`, so the same one is "first" every time and the cache grows. Remove it from both, or use one map |
| 22 | Use the real time | Milliseconds don't fit in an `int`, so nothing is ever found again. Use `long` |
| 27 | Read exactly at the end of the time | `>` keeps it one moment too long. Use `>=` |

The repaired version keeps everything in one map, so nothing can get out of step:

```java
class FixedTtlCache {
    private record Saved(String value, long at) {}          // one map, so nothing gets out of step

    private final Map<String, Saved> values = new LinkedHashMap<>();        // in the order saved
    private final int limit;
    private final long ttl;
    private final LongSupplier clock;

    FixedTtlCache(int limit, long ttl, LongSupplier clock) {
        this.limit = limit;
        this.ttl = ttl;
        this.clock = clock;
    }

    void put(String key, String value) {
        values.remove(key);                                 // saved again: goes to the back
        if (values.size() == limit) values.remove(values.keySet().iterator().next());
        values.put(key, new Saved(value, clock.getAsLong()));
    }

    String get(String key) {
        Saved saved = values.get(key);
        if (saved == null) return null;
        if (clock.getAsLong() - saved.at() < ttl) return saved.value();
        values.remove(key);
        return null;
    }
}
```

### 8.2 Code review

You get a change of 50 to 200 lines and talk through it for 45 minutes. **Purpose first, then the approach, then the lines.** Three well-argued blockers beat twenty small remarks.

| Look at | Ask yourself |
| --- | --- |
| 1. Design | Does it belong here? Does something like it exist already? |
| 2. Correct | Empty, missing, repeated or huge input? |
| 3. Failure | What if a call times out, or runs twice? |
| 4. Threads | Can two requests get here at once? |
| 5. Security | Who may do this? Is input trusted? Is anything private in the logs? |
| 6. Data | Do old data and old clients still work? Can we undo it? |
| 7. Tests | Would they fail if the code were wrong? |
| 8. Speed | Does it loop or query more as data grows? |

**Say how serious each point is:** *blocker* (must change before we merge), *should* (worth fixing now), *nit* (small, your choice), *question*, and *praise*.

**Practise: review this change.** "Adds coupons to the checkout. A coupon has a number of uses and a last day."

```java
 1  @Service
 2  class CouponService {
 3      @Autowired CouponRepository coupons;
 4      @Autowired OrderRepository orders;
 5      @Autowired ItemRepository items;
 6      private final Log log = Logs.of("coupons");
 7
 8      double apply(String userId, long orderId, String code) {
 9          Order order = orders.findById(orderId).orElseThrow();
10          Coupon coupon = coupons.findByCode(code);
11          if (coupon.uses < coupon.maxUses && LocalDate.now().isBefore(coupon.lastDay)) {
12              double total = 0;
13              for (long itemId : order.itemIds) {
14                  Item item = items.findById(itemId).orElseThrow();
15                  total += item.price * item.count;
16              }
17              order.total = total - total * coupon.percent / 100;
18              coupon.uses++;
19              coupons.save(coupon);
20              orders.save(order);
21              log.info("coupon {} used by {}", code, order.customerEmail);
22          }
23          return order.total;
24      }
25  }
```

**What to say.** Cover this first:

| Line | Comment |
| --- | --- |
| 8, 9 | **Blocker:** `userId` is never used, so any signed-in user can change any order. Check that it's theirs |
| 11, 18 | **Blocker:** two people can use the last coupon at the same moment, because both see one left. Count in the database, in one step: `UPDATE coupons SET uses = uses + 1 WHERE code = ? AND uses < max_uses` |
| 18 | **Blocker:** if the app sends the request again, the coupon is used twice. Save which coupon an order has, and do nothing if it's there already |
| 19, 20 | **Blocker:** if it fails between these lines, a use is gone and the price hasn't changed. One transaction |
| 10 | **Should:** an unknown code gives `null`, and the next line crashes |
| 11 | **Should:** `isBefore` leaves out the last day itself. Use `!isAfter`, and ask whose midnight counts |
| 12, 17 | **Should:** `double` can't hold cents exactly. Use `long`, and agree how to round |
| 14 | **Should:** one query for each item. Load them together |
| 21 | **Should:** e-mail addresses don't belong in the log. Use the order id |
| 23 | **Should:** a refused coupon looks the same as an accepted one. Tell the customer why |
| All | **Should:** add tests for the last use, the last day and the same request twice |
| All | **Praise:** short, and the steps are easy to follow |

Then ask: can two coupons be combined? What happens to a use when the order is cancelled?

**Say it kindly.** "If the list is empty, this throws. Could we return early?" works better than "This is wrong." Talk about the code and never about the person.

### 8.3 Other practical rounds

| Round | What happens | How to prepare |
| --- | --- | --- |
| Integration (Stripe) | You get an unknown API with its documents, and an hour to use it from code | Practise reading documents fast. Know how to send a request, read JSON, handle errors and pages in your language without looking it up |
| Craft demo (Intuit) | You get a project 3 to 14 days before, extend it, and present it | Keep it small and finished. Add tests and a short note on your choices. Expect them to change a requirement live |
| Clean-up | You improve ugly code that works | Write a test for what it does now, before you touch it. Then small steps, and run the test after each one |

## 9. More to practise

Give each one 45 minutes. The last column is what the interviewer is waiting for.

| Problem | Core idea | The hard part |
| --- | --- | --- |
| Parcel lockers | Like the parking lot, plus a code for each parcel | A code works once and runs out after three days. Then someone must empty the locker |
| Meeting rooms | Bookings sorted by start time for each room | Check for overlap and add the booking under one lock |
| Snake and ladder, tic-tac-toe | Players in a queue. Pass in the dice | Find a winner in O(1) by counting for each row, column and diagonal |
| Chess | Each piece knows its moves. The game knows whose turn it is | No move may leave your own king in check |
| Notifications | One interface, a class for each channel, and a queue behind it | Never send twice: a key from the event, the user, the channel and the device |
| Warehouse stock | Reserve first, confirm later | Stock never goes below zero, and unused reservations run out |
| Cricket scoreboard | Every ball is an event. The score is worked out from them | Corrections: change a ball and everything after it stays right |
| Feature flags | Rules in order: user, group, percentage | The same user always gets the same answer: use a hash of the flag's name and the user id, and not a random number |
| Restaurant waitlist | A queue for each party size | Seat the group that came first among those who fit |
| Digital wallet | Two lines for each movement, as in a bank | Lock in one order, never below zero, never twice |
| Cash machine | Notes like the coins in 5.14. A state for each step | The money is out but the account wasn't charged: write the plan down first |
| Leaderboard | Map from player to score, plus a sorted set | Two players with the same score must both stay in the set |
| Library | A book is not the same as a copy of it | Reserving a book when every copy is out |

## 10. Before the interview

### Aim at each company

| Company | Practise these | And remember |
| --- | --- | --- |
| Amazon | 5.10, 5.16, 5.6, 5.11, 5.12, lockers | Talk about running it: what you'd watch, and what wakes someone up at night. Leadership questions come too |
| Uber | 5.2, 5.8, 5.11, 5.17, 5.1 | It has to run and be safe for threads. A token bucket from memory |
| Atlassian | 5.2, 5.15, feature flags | Start small and extend twice. Run a test after every change |
| Rubrik, Databricks | 6.2 to 6.8, 5.5, 5.13, 5.17 | Write it without library classes, then explain which class you'd really use |
| Walmart, Oracle, Goldman Sachs, Adobe | 5.1, 5.4, 5.12, 5.17, stock, scoreboard | Tables and Java questions: 3.7 and 3.8. For Spring, read guide 15 in Development |
| Flipkart, Salesforce | 5.4, 5.11, 5.3 | A full program with a demo. At Salesforce, every method knows which customer it works for |
| Apple, LinkedIn | 5.6, 5.9, 6.2 | An object design, then "now many threads use it" |

These follow what candidates described in public in 2025 and 2026. They're practice, not a prediction.

### You're ready when

- You can go from a blank page to agreed interfaces in 18 minutes.
- You can build any of the first ten designs in 45 minutes without looking.
- You can write the queue in 6.2 in ten minutes, and explain every line.
- You name the race before the interviewer does.
- You can defend every interface, and every place where you chose not to add one.

### Good resources

- *Effective Java*, third edition, by Joshua Bloch: chapters 2 to 4 and 11.
- *Java Concurrency in Practice* by Brian Goetz: older, but still the clearest book on locks.
- [Refactoring.Guru](https://refactoring.guru/design-patterns) for pictures of every pattern.
- [Awesome Low Level Design](https://github.com/ashishps1/awesome-low-level-design) for more problems with solutions.
