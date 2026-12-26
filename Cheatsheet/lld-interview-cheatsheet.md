# LLD interview cheat sheet (Java)

> Low-level design round. 45 minutes of work, in a round of 60. Code is Java 17.

**Contents**

- [Run the round](#run-the-round)
- [Ask first](#ask-first)
- [SOLID](#solid)
- [Relationships](#relationships)
- [Follow-up questions](#follow-up-questions)
- [Which pattern?](#which-pattern)
- [Concurrency in Java](#concurrency-in-java)
- [Classic problems](#classic-problems)
- [Where code goes](#where-code-goes)
- [Common mistakes](#common-mistakes)
- [Code to know by heart](#code-to-know-by-heart)
  - [Strategy: a rule you can swap](#strategy-a-rule-you-can-swap)
  - [Factory: no switch on type](#factory-no-switch-on-type)
  - [Observer: safe with threads](#observer-safe-with-threads)
  - [Decorator: retry, added from outside](#decorator-retry-added-from-outside)
  - [Transfer: always lock in the same order](#transfer-always-lock-in-the-same-order)
  - [State: vending machine](#state-vending-machine)
  - [Booking: hold seats, then confirm](#booking-hold-seats-then-confirm)
  - [Singleton: prefer passing it in](#singleton-prefer-passing-it-in)
  - [Splitting a bill: shares that add up](#splitting-a-bill-shares-that-add-up)
  - [Rate limiter: token bucket](#rate-limiter-token-bucket)
  - [Producer-consumer: blocking queue](#producer-consumer-blocking-queue)

## Run the round

| Step | Min | What you produce |
| --- | --- | --- |
| 1. Clarify | 5 | Main flows, limits, what to leave out |
| 2. Model | 5 | Entities, their states, who owns what |
| 3. Interfaces | 8 | Service methods, interfaces for the rules |
| 4. Code | 20 | One flow end to end, then the rest |
| 5. Stress it | 7 | Races, failures, one new requirement |

Machine coding (90 minutes or more): same order, but it must run. Keep data in memory and leave time for a demo.

## Ask first

- Which two or three flows must work? What can I skip?
- How many threads? One process or several?
- Is memory enough, or must data survive a restart?
- Which rules will change: pricing, matching, limits?
- What happens on failure, timeout or cancellation?

## SOLID

| Principle | Warning sign | Fix |
| --- | --- | --- |
| Single responsibility | One class, several reasons to change | Split it by reason |
| Open/closed | A `switch` on type that keeps growing | An interface, one class per case |
| Liskov substitution | An override that throws "not supported" | Smaller interface, or composition |
| Interface segregation | Classes full of empty methods | Several small interfaces |
| Dependency inversion | `new MySqlRepo()` inside a service | Pass in an interface |

## Relationships

| Relationship | UML | In Java |
| --- | --- | --- |
| Is a | Hollow triangle | `extends`, `implements` |
| Owns | Filled diamond | Created inside, never shared |
| Has, doesn't own | Hollow diamond | Passed to the constructor |
| Knows about | Plain line | A field, or just an id |
| Uses for one call | Dashed arrow | A method parameter |

## Follow-up questions

| They ask | A good answer |
| --- | --- |
| Can you add a type? | New class behind the same interface |
| Two servers? | Database unique key or version column |
| What if it restarts? | Save each state change, then reload |
| What about retries? | Idempotency key, so it runs once |
| Can it go faster? | One lock per show, not one for all |
| How do you test it? | Pass in a fake clock and repository |

## Which pattern?

| When you hear | Pattern | Seen in |
| --- | --- | --- |
| Several ways to do one thing | Strategy | Pricing, matching |
| Behaviour depends on status | State, or a table | Orders, trips, elevator |
| Create a type from input | Factory | Channels, file readers |
| Tell others when it changes | Observer | Alerts, order updates |
| Undo, queue or retry actions | Command | Editor, scheduler |
| Extras from outside | Decorator | Retry, timing, logging |
| Try handlers in order | Chain of Responsibility | Validation, approvals |
| Many optional fields | Builder | Requests, reports |
| Fit a third-party API | Adapter | Payment gateways |
| One simple way in | Facade | Booking service |
| A tree of parts | Composite | File system, menu |
| Same steps, new details | Template Method | Exporters, games |
| Cache or guard an object | Proxy | Lazy image, access |
| Exactly one instance | Singleton | Config, registry |

## Concurrency in Java

| Need | Use | Remember |
| --- | --- | --- |
| Shared state | `synchronized` | Check and update under one lock |
| Give up waiting | `ReentrantLock` | `tryLock` said yes: unlock in `finally`. If not, don't |
| Share a map | `ConcurrentHashMap` | `merge` is atomic; get then put is not |
| Hand over work | `BlockingQueue` | Give it a size limit |
| At most n at once | `Semaphore` | Release in `finally` |
| Wait for n jobs | `CountDownLatch` | It works only once |
| Run tasks | `ExecutorService` | Shut it down at the end |
| Tasks that wait | Virtual threads (21) | One per task, never a pool |
| Repeat a task | Scheduled executor | An exception stops it |
| Count | `AtomicInteger` | Covers one variable only |
| Stop flag | `volatile boolean` | Not for counters |
| Several servers | Unique key, row lock or version column | A Java lock covers one JVM |

## Classic problems

| Problem | Classes and patterns | The hard part |
| --- | --- | --- |
| Parking lot | Spot, Ticket, Lot. Strategy for the price | A heap of free spots per size. Price first, then free it |
| Movie tickets | Show, Seat, Booking. State | Hold all or none, with an end time. Pay outside the lock. Paid too late: refund |
| Elevator | Car, Request, Dispatcher. Strategy | Finish one direction first. Keep stops in a `TreeSet` |
| Splitwise | Expense, Split, Ledger. Strategy | Shares must add up exactly. Store net balances |
| Vending machine | Slot, Inventory, Payment. State | Refund if the item or the change runs out |

| Problem | Classes and patterns | The hard part |
| --- | --- | --- |
| ATM | Session, Account, Dispenser. State | Largest note first can fail. No cash out: reverse it |
| Cab booking | Rider, Driver, Trip. Strategy, State | `compareAndSet` on an enum, never on text |
| Rate limiter | Limiter, Bucket. Strategy | One lock per user. Read the clock inside the lock |
| LRU cache | Cache, EvictionPolicy. Strategy | `get` changes the order, so reads need the lock too |
| Logger | Logger, Output, Formatter | One background writer. At the end, write what's left and close |
| Pub-sub | Topic, Subscriber. Observer | A slow subscriber must not block the rest: a queue each |
| Task scheduler | Task, Worker. Command | A heap by due time. Look again before you run it: cancelled? |
| File search | Finder, Filter. Strategy | Join filters with and, or, not. Own stack for deep folders |
| File system | Folder, file. Composite | A star fits many folders |
| Pizza prices | Pizza, Offer, Till. Strategy | Which offer goes first? |
| Loading cache | Cache, loader, map of futures | One thread loads, the rest wait. If it fails, tell them |
| Food delivery | Order, Rider. Allowed moves | Two orders want one rider. He says no: remember that |
| Share trading | OrderBook, Order, Trade | Best price, then oldest. One thread for each share |
| Parcel lockers | Locker, Parcel, Code | A code works once and ends after three days |
| Key-value store | A map of changes per open transaction | A deleted key needs its own mark |
| Snake | A queue of cells and a set | Move the tail first |
| Chess | Board, Piece, Move. Factory, Command | Undo. No move may leave your own king in check |

## Where code goes

| Layer | What goes in it |
| --- | --- |
| Entity | State, plus the rules that protect it |
| Service | One method per use case |
| Repository | An interface over storage; start with a map |
| Strategy | A rule that is likely to change |

## Common mistakes

- Coding before the scope is agreed.
- One `Manager` class that does everything.
- A subclass for every value, like `RedCar`. Use a field.
- `double` for money, `String` for status. Use `long` cents and an `enum`.
- Handing out your internal list. Return `List.copyOf(...)`.
- Overriding `equals` without `hashCode`. Use a `record`.
- Calling listeners or a payment API while holding a lock.
- `Instant.now()` deep in the logic. Pass in a `Clock`.
- Retrying a payment without an idempotency key.
- Going quiet. Say which trade-off you made and why.

## Code to know by heart

### Strategy: a rule you can swap

```java
interface Pricing { long cents(Ticket t); } // never double
record ExitGate(Pricing pricing) {     // the caller chooses
    long charge(Ticket t) { return pricing.cents(t); }
}
// new ExitGate(t -> 250L * t.hours())
```

### Factory: no switch on type

```java
record ChannelFactory(
        Map<String, Supplier<Channel>> makers) {
    Channel create(String type) {
        var maker = makers.get(type);
        if (maker == null)
            throw new IllegalArgumentException(type);
        return maker.get();
    }
}
// new ChannelFactory(Map.of("sms", Sms::new))
```

### Observer: safe with threads

```java
class Publisher {
    private final List<Consumer<Event>> listeners =
        new CopyOnWriteArrayList<>();
    Runnable subscribe(Consumer<Event> l) {
        listeners.add(l);
        return () -> listeners.remove(l);  // unsubscribe
    }
    void publish(Event e) {         // loops over a snapshot
        for (var l : listeners) {
            try { l.accept(e); }    // failures are isolated
            catch (RuntimeException ex) { log(ex); }
        }
    }
}
```

### Decorator: retry, added from outside

```java
record Retry(Gateway inner, int tries) implements Gateway {
    public Receipt charge(String key, long cents) {
        for (int i = 1; ; i++) {
            try { return inner.charge(key, cents); }
            catch (PaymentTimeout e) {  // same key: safe
                if (i >= tries) throw e;
            }
        }
    }
}
// new Timed(new Retry(new CardGateway(), 3))
```

### Transfer: always lock in the same order

```java
boolean transfer(Account from, Account to, long cents) {
    if (cents <= 0 || from.id == to.id) return false;
    Account a = from.id < to.id ? from : to;  // lower id
    Account b = a == from ? to : from;        // higher id
    synchronized (a) {
        synchronized (b) {
            if (from.cents < cents) return false;
            from.cents -= cents;
            to.cents += cents;
            return true;
        }
    }
}
```

### State: vending machine

```java
enum State {
    IDLE {
        State insertCoin(Machine m) {
            return m.stock > 0 ? PAID : super.insertCoin(m);
        }
    },
    PAID {
        State dispense(Machine m) {
            m.stock--;
            return IDLE;
        }
    };
    State insertCoin(Machine m) {   // not now: give it back
        m.coinsBack++;
        return this;
    }
    State dispense(Machine m) { return this; }
}
class Machine {
    int stock, coinsBack;
    private State state = State.IDLE;
    Machine(int stock) { this.stock = stock; }
    void insertCoin() { state = state.insertCoin(this); }
    void dispense() { state = state.dispense(this); }
}
```

### Booking: hold seats, then confirm

```java
class Show {                        // now = clock.millis()
    private record Hold(String user, long until) {}
    private final Map<String, Hold> seats = new HashMap<>();
    Show(List<String> ids) {
        for (var id : ids) seats.put(id, new Hold("", 0));
    }
    synchronized boolean hold(String user, List<String> ids,
                              long now) {
        if (!seats.keySet().containsAll(ids))
            throw new IllegalArgumentException("no seat");
        for (var id : ids)        // check and take together
            if (seats.get(id).until() > now) return false;
        for (var id : ids)
            seats.put(id, new Hold(user, now + 300_000));
        return true;                // all of them, or none
    }
    synchronized boolean book(String user, List<String> ids,
                              long now) {
        for (var id : ids) {        // the hold may be over
            Hold h = seats.get(id);
            if (!h.user().equals(user) || h.until() <= now)
                return false;
        }
        for (var id : ids)
            seats.put(id, new Hold(user, Long.MAX_VALUE));
        return true;
    }
    synchronized void release(String user) {
        seats.replaceAll((id, h) ->   // never a sold seat
            !h.user().equals(user)
                || h.until() == Long.MAX_VALUE
                ? h : new Hold("", 0));
    }
}
```

### Singleton: prefer passing it in

```java
class Registry {
    private Registry() {}
    private static class Holder {   // loaded on first use
        static final Registry INSTANCE = new Registry();
    }
    static Registry get() { return Holder.INSTANCE; }
}                                   // or a one-value enum
```

### Splitting a bill: shares that add up

```java
long[] split(long total, int n) {
    if (total < 0 || n < 1)
        throw new IllegalArgumentException();
    long[] parts = new long[n];
    for (int i = 0; i < n; i++)     // spread the remainder
        parts[i] = total / n + (i < total % n ? 1 : 0);
    return parts;
}
```

### Rate limiter: token bucket

```java
class TokenBucket {
    private final double size, perSecond;
    private final LongSupplier clock;   // System::nanoTime
    private double tokens;
    private long last;
    TokenBucket(double size, double perSecond,
                LongSupplier clock) {
        this.size = size;
        this.perSecond = perSecond;
        this.clock = clock;
        tokens = size;
        last = clock.getAsLong();
    }
    synchronized boolean allow() {
        long now = clock.getAsLong();   // inside the lock
        double gained = (now - last) / 1e9 * perSecond;
        tokens = Math.min(size, tokens + gained);
        last = now;
        if (tokens < 1) return false;
        tokens--;
        return true;
    }
}
// One per user, in a map. Remove full ones in compute().
```

### Producer-consumer: blocking queue

```java
class BoundedQueue<T> {
    private final Queue<T> items = new ArrayDeque<>();
    private final int capacity;
    BoundedQueue(int capacity) { this.capacity = capacity; }
    synchronized void put(T x) throws InterruptedException {
        while (items.size() == capacity) wait();
        items.add(x);
        notifyAll();
    }
    synchronized T take() throws InterruptedException {
        while (items.isEmpty()) wait();  // while, never if
        T x = items.remove();
        notifyAll();
        return x;
    }
}                                   // or ArrayBlockingQueue
```
