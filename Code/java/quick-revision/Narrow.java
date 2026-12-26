/* 6-quick-revision, part 16 */
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;

class BlockingQ<T> {
    private final Deque<T> items = new ArrayDeque<>();
    private final int capacity;
    private final Lock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();
    BlockingQ(int capacity) { this.capacity = capacity; }

    void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (items.size() == capacity) notFull.await();
            items.addLast(item);
            notEmpty.signal();
        } finally { lock.unlock(); }
    }
    T take() throws InterruptedException {
        lock.lock();
        try {
            while (items.isEmpty()) notEmpty.await();
            T item = items.removeFirst();
            notFull.signal();
            return item;
        } finally { lock.unlock(); }
    }
}

class TokenBucket {                      // one for each client
    private final double size, perNano;
    private double tokens;
    private long last;
    TokenBucket(double size, double perSecond, long now) {
        this.size = tokens = size;
        this.perNano = perSecond / 1e9;
        last = now;
    }
    synchronized boolean allow(LongSupplier clock) {
        long now = clock.getAsLong();    // inside the lock
        tokens += (now - last) * perNano;
        tokens = Math.min(size, tokens);
        last = now;
        if (tokens < 1) return false;
        tokens--;
        return true;
    }
}

class Lru<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;
    Lru(int capacity) {
        super(16, 0.75f, true);          // true: order of last use
        this.capacity = capacity;
    }
    @Override
    protected boolean removeEldestEntry(
            Map.Entry<K, V> eldest) {
        return size() > capacity;
    }
}   // even get changes the order, so lock reads as well

class Stock {
    private final AtomicInteger left;
    Stock(int count) { left = new AtomicInteger(count); }
    boolean reserve(int count) {         // never below zero
        if (count < 1)
            throw new IllegalArgumentException("count");
        int now = left.get();
        while (now >= count) {
            if (left.compareAndSet(now, now - count))
                return true;
            now = left.get();            // someone was faster
        }
        return false;
    }
}

class Ratings {
    private record Score(long sum, long count) {
        Score plus(Score s) {
            return new Score(sum + s.sum, count + s.count);
        }
    }
    private final Map<String, Score> byAgent =
        new HashMap<>();

    synchronized void add(String agent, int stars) {
        if (stars < 1 || stars > 5)
            throw new IllegalArgumentException("stars");
        byAgent.merge(agent, new Score(stars, 1),
                      Score::plus);
    }
    synchronized List<String> best(int k) {
        return byAgent.entrySet().stream()
            .sorted(Ratings::compare).limit(k)
            .map(Map.Entry::getKey).toList();
    }
    private static int compare(Map.Entry<String, Score> a,
                               Map.Entry<String, Score> b) {
        Score x = a.getValue(), y = b.getValue();
        int c = Long.compare(y.sum * x.count,
                             x.sum * y.count);
        if (c == 0) c = Long.compare(y.count, x.count);
        return c != 0 ? c : a.getKey().compareTo(b.getKey());
    }   // averages without dividing, then votes, then name
}

// country == IN AND (amount > 500 OR new == yes)
class Rule {
    private final Deque<String> words;
    private Rule(String text) {
        text = text.replace("(", " ( ").replace(")", " ) ");
        words = new ArrayDeque<>(
            List.of(text.trim().split("\\s+")));
    }
    static Predicate<Map<String, String>> parse(
            String text) {
        Rule r = new Rule(text);
        var rule = r.either();
        if (!r.words.isEmpty())
            throw new IllegalArgumentException("extra words");
        return rule;
    }
    private Predicate<Map<String, String>> either() {
        var left = both();               // OR binds loosest
        while (take("OR")) left = left.or(both());
        return left;
    }
    private Predicate<Map<String, String>> both() {
        var left = one();
        while (take("AND")) left = left.and(one());
        return left;
    }
    private Predicate<Map<String, String>> one() {
        if (take("(")) {
            var inner = either();
            if (!take(")"))
                throw new IllegalArgumentException("no )");
            return inner;
        }
        String field = next(), op = next(), value = next();
        return switch (op) {
            case "==" -> row -> value.equals(row.get(field));
            case "!=" -> row -> !value.equals(row.get(field));
            case ">" -> {
                long min = Long.parseLong(value);
                yield row -> row.containsKey(field)
                    && Long.parseLong(row.get(field)) > min;
            }
            default -> throw new IllegalArgumentException(op);
        };
    }
    private boolean take(String word) {
        if (!word.equals(words.peek())) return false;
        words.pop();
        return true;
    }
    private String next() {
        if (words.isEmpty())
            throw new IllegalArgumentException("too short");
        return words.pop();
    }
}

class NarrowTests {
    static int failures;
    static void soft(Runnable r, String what) { try { r.run(); } catch (IllegalArgumentException e) { return; } failures++; System.out.println("FAILED " + what); }
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
    static void fails(Runnable r, String what) { try { r.run(); } catch (IllegalArgumentException e) { return; } throw new AssertionError(what); }
    public static void main(String[] a) throws Exception {
        var q = new BlockingQ<Integer>(3); var got = new ConcurrentSkipListSet<Integer>(); var ex = Executors.newFixedThreadPool(8); var fs = new ArrayList<Future<?>>();
        for (int p = 0; p < 4; p++) { int b = p * 1000; fs.add(ex.submit(() -> { for (int i = 0; i < 1000; i++) q.put(b + i); return 0; })); fs.add(ex.submit(() -> { for (int i = 0; i < 1000; i++) check(got.add(q.take()), "twice"); return 0; })); }
        for (var f : fs) f.get(20, TimeUnit.SECONDS); check(got.size() == 4000, "queue lost items");
        long[] now = {0}; var b = new TokenBucket(2, 1, 0); LongSupplier c = () -> now[0];
        check(b.allow(c) && b.allow(c) && !b.allow(c), "burst"); now[0] = 999_000_000L; check(!b.allow(c), "too early"); now[0] = 1_000_000_001L; check(b.allow(c) && !b.allow(c), "refill"); now[0] = 100_000_000_000L; check(b.allow(c) && b.allow(c) && !b.allow(c), "never above the size");
        var l = new Lru<Integer, String>(2); l.put(1, "a"); l.put(2, "b"); l.get(1); l.put(3, "c"); check(l.containsKey(1) && !l.containsKey(2) && l.size() == 2, "lru");
        var s = new Stock(1000); var won = new AtomicInteger(); fs.clear(); for (int i = 0; i < 8; i++) fs.add(ex.submit(() -> { for (int j = 0; j < 500; j++) if (s.reserve(3)) won.incrementAndGet(); })); for (var f : fs) f.get(); check(won.get() == 333 && !s.reserve(2) && s.reserve(1) && !s.reserve(1), "stock"); soft(() -> s.reserve(-5), "never adds stock"); soft(() -> s.reserve(0), "zero makes no sense");
        soft(() -> Rule.parse("amount > lots"), "a number is checked while reading the rule");
        var r = new Ratings(); r.add("ann", 5); r.add("bob", 4); r.add("bob", 5); r.add("cat", 5); r.add("cat", 5); r.add("dan", 5); check(r.best(10).equals(List.of("cat", "ann", "dan", "bob")) && r.best(1).equals(List.of("cat")) && r.best(0).isEmpty(), "" + r.best(9)); fails(() -> r.add("x", 0), "zero stars");
        var rule = Rule.parse("country == IN AND (amount > 500 OR new == yes)");
        check(rule.test(Map.of("country", "IN", "amount", "501")) && !rule.test(Map.of("country", "IN", "amount", "500")) && rule.test(Map.of("country", "IN", "amount", "1", "new", "yes")) && !rule.test(Map.of("country", "US", "amount", "900")), "rule");
        var o = Rule.parse("a == 1 OR b == 1 AND c == 1"); check(o.test(Map.of("a", "1")) && !o.test(Map.of("b", "1")) && o.test(Map.of("b", "1", "c", "1")) && Rule.parse("a != 1").test(Map.of()), "order");
        for (String w : List.of("", "a ==", "a == 1 b", "(a == 1", "a ~ 1", "AND a == 1")) fails(() -> Rule.parse(w), "should fail: " + w);
        ex.shutdown(); System.out.println(failures == 0 ? "narrow Java code: all tests passed" : failures + " tests failed");
    }
}
