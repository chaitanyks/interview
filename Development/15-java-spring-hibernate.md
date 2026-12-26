# Java, Spring Boot and Hibernate

> For Walmart, Goldman Sachs, Oracle and every team that writes Java. The questions that go deeper, a complete service, and the traps with proof. Everything ran on Java 21 with Spring Boot 4.2. The quick questions are in part 5 of `6-quick-revision` and in 3.8 of the LLD guide.

**Contents**

- [1. What has changed since 2022](#1-what-has-changed-since-2022)
- [2. Java questions that go deeper](#2-java-questions-that-go-deeper)
  - [2.1 Inside a HashMap](#21-inside-a-hashmap)
  - [2.2 Who sees what: the memory model](#22-who-sees-what-the-memory-model)
  - [2.3 Traps](#23-traps)
  - [2.4 Memory](#24-memory)
  - [2.5 Streams: the usual tasks](#25-streams-the-usual-tasks)
  - [2.6 Several calls at once](#26-several-calls-at-once)
- [3. A service with Spring Boot](#3-a-service-with-spring-boot)
  - [3.1 The data](#31-the-data)
  - [3.2 The rules](#32-the-rules)
  - [3.3 Calling another service](#33-calling-another-service)
  - [3.4 The addresses](#34-the-addresses)
- [4. Transactions: what surprises people](#4-transactions-what-surprises-people)
- [5. Hibernate](#5-hibernate)
- [6. Hazelcast](#6-hazelcast)
- [7. Batch jobs and data migration](#7-batch-jobs-and-data-migration)
- [8. Security with Spring](#8-security-with-spring)
- [9. "What do you do when...?"](#9-what-do-you-do-when)
- [10. Questions they ask](#10-questions-they-ask)
- [11. Practise: 2 hours](#11-practise-2-hours)

## 1. What has changed since 2022

Haven't used Java and Spring for some years? Say that openly, and show that you know what's new:

| Then | Now |
| --- | --- |
| Java 8 or 11 | Java 25 is the current version with long support. New: records, sealed types, `switch` with patterns, text blocks, virtual threads |
| Spring Boot 2 | Version 4.2. Free support for all 3.x versions ended in June 2026. Version 3 needed Java 17, and `javax` became `jakarta` |
| `RestTemplate`, `WebClient` | `RestClient`: simple calls that wait. Fine with virtual threads |
| Spring Retry, Resilience4j | `@Retryable` and `@ConcurrencyLimit` are part of Spring itself. For a circuit breaker you still need a library |
| Thousands of waiting threads, or reactive code | `spring.threads.virtual.enabled=true` |

## 2. Java questions that go deeper

### 2.1 Inside a HashMap

- 16 buckets at first. It doubles when it's 75% full, so with the 13th entry. The number of buckets is always a power of two, so finding the bucket is one fast step.
- Several keys in one bucket form a list. With more than eight, it becomes a tree, if there are at least 64 buckets. So the worst case is O(log n) and not O(n).
- **Never change a key** that's in the map. Its hash changes, and nobody finds it any more.
- `ConcurrentHashMap` locks only one bucket for a write, and none for a read. `null` isn't allowed. `map.merge(key, 1, Integer::sum)` counts safely. `get` and then `put` doesn't.

### 2.2 Who sees what: the memory model

Each core has its own cache, and the compiler may change the order of your lines. Another thread sees your change **for sure** only if there's a *happens-before* between the two:

| You do | Then this one sees everything you did before |
| --- | --- |
| Leave a `synchronized` block, or `unlock()` | Who takes the same lock next |
| Write a `volatile` field | Who reads it afterwards |
| Start a thread | The new thread |
| End a thread | Who called `join()` on it |
| Finish the constructor, with all fields `final` | Everyone who gets the object |

### 2.3 Traps

| Code | What happens |
| --- | --- |
| `Integer a = 128, b = 128; a == b` | False. Only -128 to 127 are shared |
| `list.remove(1)`, a list of numbers | Removes the **position** 1. The value: `remove(Integer.valueOf(1))` |
| `Arrays.asList(1, 2).add(3)` | An error: its length is fixed |
| `new BigDecimal("1.0").equals(new BigDecimal("1.00"))` | False. Use `compareTo` |
| `Math.abs(Integer.MIN_VALUE)` | Still negative |
| `return` in `finally` | Wins over the first `return`, and swallows the exception |
| `Stream.of(1, 2).peek(this::save)` | Does nothing. A stream only runs with an end, such as `forEach` |
| A `ThreadLocal` in a pool | The next task sees the value of the one before. Call `remove()` in `finally` |

### 2.4 Memory

| Part | What's in it, and what goes wrong |
| --- | --- |
| Heap | Objects. New ones first, and the survivors move to the old part. `OutOfMemoryError: Java heap space` |
| Metaspace | Loaded classes. Grows when classes are loaded again and again |
| Stack | One for each thread. `StackOverflowError` after deep recursion |
| Outside | Buffers, threads, native libraries. The container is killed, although the heap is fine |

**Settings to know:** `-Xmx` or `-XX:MaxRAMPercentage`, `-XX:+HeapDumpOnOutOfMemoryError`, `-Xlog:gc*`. G1 is the usual collector. ZGC has pauses under a millisecond and needs a bit more CPU and memory.

### 2.5 Streams: the usual tasks

```java
static Map<String, Double> averagePerDept(List<Person> people) {
    return people.stream().collect(groupingBy(Person::dept, averagingLong(Person::salary)));
}

static Map<String, Optional<Person>> bestPaid(List<Person> people) {
    return people.stream()
        .collect(groupingBy(Person::dept, maxBy(comparingLong(Person::salary))));
}

static OptionalLong secondHighest(List<Person> people) {            // equal salaries count once
    return people.stream().mapToLong(Person::salary).distinct()
        .boxed().sorted(reverseOrder()).skip(1).mapToLong(x -> x).findFirst();
}

static Optional<Character> firstWithoutARepeat(String text) {         // linked: keeps the order
    Map<Character, Long> count = text.chars().mapToObj(c -> (char) c)
        .collect(groupingBy(Function.identity(), LinkedHashMap::new, counting()));
    return count.entrySet().stream()
        .filter(e -> e.getValue() == 1).map(Map.Entry::getKey).findFirst();
}

static Collection<List<String>> anagrams(List<String> words) {
    return words.stream().collect(groupingBy(
        w -> w.chars().sorted().mapToObj(c -> "" + (char) c).collect(joining()))).values();
}

static List<String> mostCommon(List<String> words, int k) {            // then by the alphabet
    return words.stream().collect(groupingBy(w -> w, counting())).entrySet().stream()
        .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
            .thenComparing(Map.Entry.comparingByKey()))
        .limit(k).map(Map.Entry::getKey).toList();
}

static Map<String, Long> salaries(List<Person> people) {  // or a second Asha throws
    return people.stream().collect(toMap(Person::name, Person::salary, Long::sum));
}

static Map<Boolean, List<Integer>> evenAndOdd(int n) {
    return IntStream.rangeClosed(1, n).boxed().collect(partitioningBy(i -> i % 2 == 0));
}
```

### 2.6 Several calls at once

```java
static View load(Supplier<String> customer, Supplier<List<String>> orders,
                 Supplier<List<String>> tips, Executor pool) {
    var a = CompletableFuture.supplyAsync(customer, pool);
    var b = CompletableFuture.supplyAsync(orders, pool);
    var c = CompletableFuture.supplyAsync(tips, pool)
        .completeOnTimeout(List.of(), 300, TimeUnit.MILLISECONDS)      // too slow: without tips
        .exceptionally(e -> List.of());                                // broken: without tips
    return CompletableFuture.allOf(a, b, c).orTimeout(2, TimeUnit.SECONDS)
        .thenApply(x -> new View(a.join(), b.join(), c.join())).join();
}
```

**What they check:** all three start before anyone waits. The unimportant part may be missing. There's a limit for the whole. And the pool is your own: without it, everything shares the small common pool.

## 3. A service with Spring Boot

The same order service as in guide 14, so you can compare the two languages.

### 3.1 The data

```java
@Entity
@Table(name = "orders",
       uniqueConstraints = @UniqueConstraint(columnNames = {"customerId", "requestKey"}))
public class Order {
    public enum Status { NEW, PAID, SENT, CANCELLED }

    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7) private UUID id;   // sorted by time
    @Version private Integer version;                   // two changes at once: the second one fails
    private String customerId;
    private String requestKey;                              // against repeats
    @Enumerated(EnumType.STRING) private Status status = Status.NEW;     // as text, not a number
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true) @JoinColumn(name = "order_id")
    private List<Item> items = new ArrayList<>();           // lazy: loaded only when you touch it

    protected Order() {}                                    // Hibernate needs this one

    public Order(String customerId, String requestKey, List<Item> items) {
        this.customerId = customerId;
        this.requestKey = requestKey;
        this.items.addAll(items);
    }

    public boolean cancel() {
        if (status == Status.SENT) return false;
        status = Status.CANCELLED;
        return true;
    }

    public UUID getId() { return id; }
    public Status getStatus() { return status; }
    public List<Item> getItems() { return List.copyOf(items); }
}
public interface Orders extends JpaRepository<Order, UUID> {
    Optional<Order> findByCustomerIdAndRequestKey(String customerId, String requestKey);

    @Query("""
        select new shop.OrderView(o.id, o.status, sum(i.cents * i.pieces))
        from Order o join o.items i where o.id = :id group by o.id, o.status""")
    Optional<OrderView> view(UUID id);                      // one query, and only what's needed

    @Query("select o from Order o join fetch o.items where o.customerId = :customerId")
    List<Order> withItems(String customerId);          // the orders and their items in one query
}
```

### 3.2 The rules

```java
@Service
public class Checkout {
    public record Placed(UUID id, boolean isNew) {}
    public record Cancelled(UUID id) {}

    private final Orders orders;
    private final Prices prices;
    private final ApplicationEventPublisher events;

    Checkout(Orders orders, Prices prices, ApplicationEventPublisher events) {
        this.orders = orders;
        this.prices = prices;
        this.events = events;
    }

    /** No transaction here, on purpose: it calls another service, and that may take seconds. */
    public Placed place(NewOrder request, String key) {
        var items = request.items().stream()
            .map(i -> new Item(i.product(), i.pieces(), prices.of(i.product()))).toList();
        try {
            var order = orders.saveAndFlush(new Order(request.customerId(), key, items));
            return new Placed(order.getId(), true);
        } catch (DataIntegrityViolationException e) {       // the unique index says no: a repeat
            return orders.findByCustomerIdAndRequestKey(request.customerId(), key)
                .map(first -> new Placed(first.getId(), false)).orElseThrow(() -> e);
        }
    }

    @Transactional
    public boolean cancel(UUID id) {
        var order = orders.findById(id).orElseThrow(NotFound::new);
        if (!order.cancel()) return false;
        events.publishEvent(new Cancelled(id));
        return true;                                    // no save(): Hibernate sees the change
    }
}
```

**Three things to say aloud:**

- **No transaction around a call to another service.** It holds a connection all the time. Ten slow calls, and the pool is empty.
- **Catch the error of the unique index outside the transaction.** After such an error, the transaction is broken, and Hibernate's memory of the objects too.
- **The mail goes out after the commit.** `Mailer` listens with `@TransactionalEventListener`, so a rollback sends nothing. If the program dies between the commit and the mail, it's lost. If that's not allowed, write it into an *outbox* table in the same transaction.

### 3.3 Calling another service

```java
@Component
class Prices {
    record Price(long cents) {}
    private final RestClient http;

    Prices(RestClient.Builder builder, @Value("${prices.url}") String url) {
        http = builder.baseUrl(url).build();
    }

    @Retryable(includes = RestClientException.class, excludes = HttpClientErrorException.class,
               maxRetries = 2, delay = 100, multiplier = 2, jitter = 50)
    public long of(String product) {
        try {
            return http.get().uri("/v1/prices/{product}", product)
                .retrieve().body(Price.class).cents();
        } catch (HttpClientErrorException.NotFound e) {
            throw new UnknownProduct(product);
        }
    }
}
```

A 404 isn't repeated, because it would still be a 404. The time limits are in the settings:

```ini
spring.jpa.open-in-view=false
spring.jpa.hibernate.ddl-auto=validate
spring.threads.virtual.enabled=true
spring.http.clients.connect-timeout=1s
spring.http.clients.read-timeout=2s
server.shutdown=graceful
```

`open-in-view=false`: by default, the database connection stays open until the answer has been sent, and lazy loading hides in your views. `validate` only checks the tables. Changes come from Flyway or Liquibase, and never from `update` in production.

### 3.4 The addresses

```java
@RestController
@RequestMapping("/v1/orders")
class OrderController {
    private final Orders orders;
    private final Checkout checkout;

    OrderController(Orders orders, Checkout checkout) {
        this.orders = orders;
        this.checkout = checkout;
    }

    @GetMapping("/{id}")
    OrderView get(@PathVariable UUID id) {
        return orders.view(id).orElseThrow(NotFound::new);
    }

    @PostMapping
    ResponseEntity<Map<String, UUID>> place(@RequestHeader("Idempotency-Key") String key,
                                            @Valid @RequestBody NewOrder body) {
        var placed = checkout.place(body, key);
        var answer = Map.of("id", placed.id());
        if (!placed.isNew()) return ResponseEntity.ok(answer);         // the same as the first time
        return ResponseEntity.created(URI.create("/v1/orders/" + placed.id())).body(answer);
    }

    @PostMapping("/{id}/cancel")
    ResponseEntity<?> cancel(@PathVariable UUID id) {
        if (checkout.cancel(id)) return ResponseEntity.noContent().build();
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Already on its way");
        return ResponseEntity.of(problem).build();
    }
}
@RestControllerAdvice
class Errors extends ResponseEntityExceptionHandler {   // Spring's own errors get the same form
    @ExceptionHandler
    ProblemDetail on(NotFound e) { return ProblemDetail.forStatus(404); }

    @ExceptionHandler
    ProblemDetail on(UnknownProduct e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(422), "Unknown product");
    }

    @ExceptionHandler
    ProblemDetail on(OptimisticLockingFailureException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Somebody was faster");
    }
}
public record NewOrder(@NotBlank String customerId, @NotEmpty List<@Valid NewItem> items) {
    public record NewItem(@NotBlank String product, @Min(1) @Max(100) int pieces) {}
}
```

## 4. Transactions: what surprises people

Each line was tested. The tests are in `Code\spring`.

| What you do | What happens |
| --- | --- |
| Call a `@Transactional` method from the same class | **No transaction.** Spring's proxy stands in front of the object, and the call never passes it. Move the method into another class |
| Throw a checked exception | **It commits.** Only unchecked ones roll back, unless you write `rollbackFor = Exception.class` |
| Change a loaded object, and call no `save()` | It's saved anyway at the commit (*dirty checking*) |
| `REQUIRES_NEW` inside a transaction | Needs a **second** connection while the first one waits. With a small pool, everything stands still |
| Catch an exception from an inner `@Transactional` method | Too late: the whole transaction is already marked for a rollback. You get `UnexpectedRollbackException` |
| `@Async` on the method that you call | Another thread, so another transaction, or none |
| Two people change one row | With `@Version`, the second one gets an `OptimisticLockingFailureException`. Answer 409, or read again and repeat |
| `readOnly = true` | Hibernate doesn't look for changes, so it's faster. And the call can go to a copy of the database |

## 5. Hibernate

| Topic | What to know |
| --- | --- |
| N+1 | 5 orders, and their items in a loop: 6 queries. With `join fetch`: 1. Turn on the statistics, and check the number in a test |
| Lazy or eager? | `@ManyToOne` is eager by default, so write `fetch = LAZY`. `@OneToMany` is lazy |
| `LazyInitializationException` | You touched a lazy list after the transaction. Fetch it in the query, or build the answer inside |
| Only reading? | Ask for a record, as in `view` above. No objects to look after, and only the columns you need |
| Join fetch and pages | Older versions load everything and cut the page in memory. The current one (7.4) puts the limit into a subquery. In an old project: first the ids of the page, then the objects |
| Two lists with `join fetch` | Each row of one comes with each row of the other. Load the second one in its own query |
| Many inserts | `hibernate.jdbc.batch_size=50`, and `SEQUENCE` for the ids. With `IDENTITY` there are no batches. Every 50 rows `flush()` and `clear()` |
| `equals` for entities | Compare the id, or a natural key. Not all fields, and never a lazy list |
| Second-level cache | For data that hardly changes, such as countries. Everything else gets old |

## 6. Hazelcast

In short: **a map that's spread over the memory of several servers.** Each server can be a part of the cluster, inside your own application.

| They ask | Short answer |
| --- | --- |
| How is the data spread? | The key's hash gives one of 271 partitions, and each server owns some of them. If one comes or goes, only some partitions move |
| What if a server dies? | One other server has a copy of its partitions and takes over. That's one copy by default |
| Is it consistent? | Not when the network splits. Then both sides go on, and later they're merged. Locks and counters that survive this (*CP subsystem*) need the paid version |
| Two servers change one entry? | `map.lock(key)`. Better: an *entry processor*, which runs the change where the entry lives, so nothing travels |
| How is reading faster still? | A *near cache*: a copy in your own memory. It can be slightly old |
| Hazelcast or Redis? | Inside your Java program and with Java objects. Or its own server, for all languages, and more widely known |

## 7. Batch jobs and data migration

Expect "How did you make sure that nothing got lost?"

| Topic | Say this |
| --- | --- |
| The job runs on three servers | Only one may win: a row with a lock and an end time (ShedLock), or the scheduler of the platform |
| It died after 600,000 of a million rows | Work in pieces of 1,000. Save the last id in the same transaction as the piece. Then go on from there |
| One bad row | Put it aside with the reason, and go on. Stop if there are more than, say, 1% |
| Nothing lost, nothing twice | Count and add up on both sides, for each day and each type. A key from the old system, unique in the new one |
| Without a standstill | First a copy of everything, then all changes since then, then compare, then switch. Keep the way back open for a few days |
| Moving encrypted data | Read with the old key, write with the new one, and store the number of the key in each row. Never write plain text into a log |
| It must be done by 6 in the morning | Measure rows per second. Split by ranges of ids, load in batches, drop unneeded indexes during a first load |
| A report on a schedule or on demand | The same code for both. A request puts it into a queue, and the answer is 202 with an address. The same input gives the same report, with the time and version of the data in it |

## 8. Security with Spring

- Every request passes a chain of **filters**. `SecurityFilterChain` says who may use which address. Forget nothing: at the end, `anyRequest().authenticated()`.
- For an API behind a sign-in service: `oauth2ResourceServer(o -> o.jwt(...))`. It checks the signature, who made the token, for whom, and until when.
- `@PreAuthorize("hasRole('AUDITOR')")` guards a method. It has the same trap as `@Transactional`: calls from the same class pass by.
- Roles aren't enough. Check that the order belongs to this customer, on every request. See guide 10.
- CSRF protection is on by default. Switch it off only for an API that's called with tokens and never with cookies.

## 9. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| "Connection is not available, request timed out" | Who holds the connections? Calls to other services inside a transaction, `open-in-view`, slow queries. A larger pool comes last |
| Requests hang, the CPU is idle | Three thread dumps. All in the same place: that's it. Usually a pool or a missing time limit |
| `OutOfMemoryError` at night | The heap dump shows the largest thing. Often one job loads a whole table: read it in pages |
| It's slow after each start | Classes, JIT, empty caches. Class data sharing (CDS), a warm-up before the traffic, a readiness check |
| A bean isn't found, or two are | Outside the scanned packages, or `@Qualifier` is missing. `--debug` shows what was configured, and why not |
| Two beans need each other | Your design has a circle. Take the common part out, into a third one |
| Tests take 15 minutes | Spring starts again for each different setting. The same settings everywhere, fewer `@MockitoBean`, and plain unit tests for rules |
| After the upgrade, a date in JSON looks different | Jackson 3 came with version 4 and has other defaults. A test for the exact JSON finds it before your customers do |

## 10. Questions they ask

| They ask | Short answer |
| --- | --- |
| `@Component`, `@Service`, `@Repository`? | The same thing with different names. `@Repository` also translates database errors |
| `@Bean` or `@Component`? | For classes that aren't yours, or need steps to build. For your own |
| How does auto-configuration work? | It looks at what's on the class path and in the settings. Your own bean always wins |
| How long does a bean live? | One for the whole program. Others: a new one each time, one per request |
| Filter or interceptor? | Before Spring's part, for everything. Or around the controller, and it knows which method will run |
| `Runnable` or `Callable`? | No result. Or a result, and it may throw |
| `wait` or `sleep`? | Gives the lock back. Or keeps it |
| `Comparable` and `equals` don't agree. So what? | A `TreeSet` uses only the comparison. Two different objects with 0 count as one |
| Fail-fast or fail-safe iterators? | `ArrayList` throws if somebody changes it. `CopyOnWriteArrayList` shows you the old state |
| What is a class loader? | Loads classes when they're first needed, and asks its parent first. The same class from two loaders is two classes |
| Pinned virtual threads? | Before Java 24, waiting inside `synchronized` also held the real thread. Now it's rare, for example in native code |
| Reactive or virtual threads? | Virtual threads: normal code, easy to debug. Reactive when you have streams that must slow each other down |

## 11. Practise: 2 hours

You need Java 21, see `0-set-up`. The Maven wrapper loads everything else.

1. Run `.\mvnw.cmd test` in `Code\spring`. Then remove `rollbackFor` in `Traps.java`, and see which test fails.
2. Write the first five stream tasks without looking.
3. Move the call to `prices` inside a transaction. What happens with 20 requests at once, a pool of 5 and an answer after 2 seconds? Work it out on paper.
4. Add an address with the orders of a customer, page by page, without N+1.
5. Explain in two minutes how you'd move 200 million rows from an old bank system.
