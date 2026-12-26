/* 6-quick-revision, part 16 */
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

class CircuitBreaker {
    private final int limit;             // failures in a row
    private final long rest;             // nanoseconds
    private final LongSupplier clock;
    private int failures, round;
    private long openedAt;
    private boolean open, trial;

    CircuitBreaker(int limit, Duration rest,
                   LongSupplier clock) {
        this.limit = limit;
        this.rest = rest.toNanos();
        this.clock = clock;
    }
    <T> T call(Supplier<T> work, Supplier<T> fallback) {
        int mine = enter();
        if (mine < 0) return fallback.get();
        T result = null;
        boolean ok = false;
        try {
            result = work.get();         // no lock held here
            ok = true;
        } catch (RuntimeException e) {   // plan B comes below
        } finally { finished(mine, ok); }     // Errors too
        return ok ? result : fallback.get();
    }
    private synchronized int enter() {   // -1: don't call
        if (!open) return round;
        if (trial || clock.getAsLong() - openedAt < rest)
            return -1;
        trial = true;                    // half open: one test
        return ++round;
    }
    private synchronized void finished(int mine,
                                       boolean ok) {
        if (mine != round) return;       // an old call
        trial = false;
        failures = ok ? 0 : failures + 1;
        open = failures >= limit;        // or open again
        if (open) {
            openedAt = clock.getAsLong();
            round++;
        }
    }
}

class Pool<T> {
    private final Semaphore free;
    private final Deque<T> idle =
        new ConcurrentLinkedDeque<>();
    private final Supplier<T> open;
    private final Predicate<T> healthy;
    private final Consumer<T> close;

    Pool(int size, Supplier<T> open,
         Predicate<T> healthy, Consumer<T> close) {
        free = new Semaphore(size);
        this.open = open;
        this.healthy = healthy;
        this.close = close;
    }

    // Pass the work in: nobody forgets to give it back.
    <R> R use(Duration wait, Function<T, R> work)
            throws InterruptedException {
        if (!free.tryAcquire(wait.toNanos(),
                             TimeUnit.NANOSECONDS))
            throw new IllegalStateException("all are busy");
        try {
            T c = idle.pollFirst();
            if (c != null && !healthy.test(c)) {
                close.accept(c);
                c = null;
            }
            if (c == null) c = open.get();
            boolean ok = false;
            try {
                R result = work.apply(c);
                ok = true;
                return result;
            } finally {
                if (ok) idle.addFirst(c);
                else close.accept(c);    // or it leaks
            }
        } finally {
            free.release();              // always, or the pool shrinks
        }
    }
}

class InTurn {                           // threads 0 to n - 1
    private final int threads;
    private int turn;
    InTurn(int threads) { this.threads = threads; }

    synchronized void run(int me, Runnable print)
            throws InterruptedException {
        while (turn != me) wait();
        try { print.run(); }
        finally {                        // even if it fails
            turn = (turn + 1) % threads;
            notifyAll();                 // notify: wrong one
        }
    }
}

class NewDesignTests {
    static int failures;
    static void soft(String what, BooleanSupplier ok) { if (!ok.getAsBoolean()) { failures++; System.out.println("FAILED " + what); } }
    static void hold(CountDownLatch l) { try { l.await(); } catch (InterruptedException e) { } }
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }
    static void fails(Runnable r, String what) { try { r.run(); } catch (IllegalArgumentException e) { return; } throw new AssertionError(what); }

    public static void main(String[] a) throws Exception {
        // breaker
        long[] now = {0};
        var b = new CircuitBreaker(3, Duration.ofNanos(100), () -> now[0]);
        int[] calls = {0};
        Supplier<String> bad = () -> { calls[0]++; throw new RuntimeException("down"); }, good = () -> { calls[0]++; return "ok"; }, plan = () -> "plan B";
        for (int i = 0; i < 3; i++) check(b.call(bad, plan).equals("plan B"), "fallback");
        check(calls[0] == 3 && b.call(good, plan).equals("plan B") && calls[0] == 3, "open: no call goes out");
        now[0] = 100;
        check(b.call(bad, plan).equals("plan B") && calls[0] == 4, "one test call");
        check(b.call(good, plan).equals("plan B") && calls[0] == 4, "failed test: open again");
        now[0] = 199; check(b.call(good, plan).equals("plan B"), "rest starts again after a failed test");
        now[0] = 200; check(b.call(good, plan).equals("ok") && b.call(good, plan).equals("ok"), "closed again");
        b.call(bad, plan); b.call(bad, plan); b.call(good, plan); b.call(bad, plan); b.call(bad, plan);
        check(b.call(good, plan).equals("ok"), "only failures in a row count");
        // while the test call runs, everybody else gets the fallback
        for (int i = 0; i < 3; i++) b.call(bad, plan);
        now[0] = 1000;
        var inside = new CountDownLatch(1); var go = new CountDownLatch(1);
        var slow = CompletableFuture.supplyAsync(() -> b.call(() -> { inside.countDown(); try { go.await(); } catch (InterruptedException e) { } return "ok"; }, plan));
        inside.await(); check(b.call(good, plan).equals("plan B"), "one test at a time"); go.countDown();
        check(slow.get().equals("ok") && b.call(good, plan).equals("ok"), "closes after the test");
        // an Error during the test call must not lock everybody out for ever
        var c2 = new CircuitBreaker(1, Duration.ofNanos(10), () -> now[0]); c2.call(bad, plan); now[0] += 10;
        try { c2.call(() -> { throw new StackOverflowError(); }, plan); check(false, "the Error is passed on"); } catch (StackOverflowError e) { }
        check(c2.call(good, plan).equals("plan B"), "open again after an Error"); now[0] += 10; check(c2.call(good, plan).equals("ok"), "and tested again later");
        // a fallback that throws must not count as a failure of the service twice
        var c1 = new CircuitBreaker(2, Duration.ofNanos(10), () -> now[0]);
        try { c1.call(bad, () -> { throw new IllegalStateException(); }); } catch (IllegalStateException e) { }
        check(c1.call(good, plan).equals("ok"), "fallback errors are not counted");

        // pool
        var made = new AtomicInteger(); var closed = new AtomicInteger(); var using = new AtomicInteger(); var most = new AtomicInteger();
        var pool = new Pool<int[]>(4, () -> { made.incrementAndGet(); return new int[1]; }, x -> true, x -> closed.incrementAndGet());
        var ex = Executors.newFixedThreadPool(32); var fs = new ArrayList<Future<?>>();
        for (int i = 0; i < 2000; i++) { int n = i; fs.add(ex.submit(() -> pool.use(Duration.ofSeconds(20), x -> {
            most.accumulateAndGet(using.incrementAndGet(), Math::max); check(++x[0] == 1, "used by one thread"); Thread.yield(); x[0]--; using.decrementAndGet();
            if (n % 7 == 0) throw new RuntimeException("work failed"); return 1; }))); }
        int failed = 0; for (var f : fs) try { f.get(); } catch (ExecutionException e) { check(e.getCause().getMessage().equals("work failed"), "" + e); failed++; }
        check(failed == 286 && most.get() <= 4, "limit kept: " + most + " failed " + failed);
        for (int i = 0; i < 4; i++) check(pool.use(Duration.ofMillis(100), x -> 5) == 5, "no slot was lost");
        check(closed.get() == 286 && made.get() - closed.get() <= 4, "closes what failed: opened " + made + ", closed " + closed);
        var broken = new Pool<String>(1, () -> { if (made.incrementAndGet() % 2 == 0) throw new IllegalStateException("no database"); return "c"; }, x -> false, x -> { });
        int okays = 0; for (int i = 0; i < 6; i++) try { broken.use(Duration.ofMillis(50), x -> x); okays++; } catch (IllegalStateException e) { check(e.getMessage().equals("no database"), e.getMessage()); }
        check(okays == 3, "a failed open gives the slot back");

        var life = new ArrayList<String>(); var sick = new AtomicBoolean(); var next = new AtomicInteger();
        var small = new Pool<Integer>(1, () -> { int id = next.incrementAndGet(); life.add("open " + id); return id; }, x -> !sick.get(), x -> life.add("close " + x));
        check(small.use(Duration.ofMillis(50), x -> x) == 1 && small.use(Duration.ofMillis(50), x -> x) == 1, "used again");
        sick.set(true); check(small.use(Duration.ofMillis(50), x -> x) == 2, "a sick one is replaced"); sick.set(false);
        try { small.use(Duration.ofMillis(50), x -> { throw new RuntimeException("boom"); }); } catch (RuntimeException e) { check(e.getMessage().equals("boom"), "" + e); }
        try { small.use(Duration.ofMillis(50), x -> { throw new StackOverflowError(); }); } catch (StackOverflowError e) { }
        small.use(Duration.ofMillis(50), x -> x); soft("life of a connection: " + life, () -> life.equals(List.of("open 1", "close 1", "open 2", "close 2", "open 3", "close 3", "open 4")));

        // breaker: calls that were on their way before it opened
        var b2 = new CircuitBreaker(2, Duration.ofNanos(10), () -> now[0]); var old = new CountDownLatch(1); var started = new CountDownLatch(1);
        var late = CompletableFuture.supplyAsync(() -> b2.call(() -> { started.countDown(); hold(old); return "ok"; }, plan)); started.await();
        b2.call(bad, plan); b2.call(bad, plan); now[0] += 10;
        var test = new CountDownLatch(1); var testing = new CountDownLatch(1);
        var trial = CompletableFuture.supplyAsync(() -> b2.call(() -> { testing.countDown(); hold(test); throw new RuntimeException("still down"); }, plan)); testing.await();
        old.countDown(); check(late.get().equals("ok"), "the old call still gets its answer");
        soft("an old call can't close the breaker", () -> b2.call(good, plan).equals("plan B"));
        test.countDown(); trial.get(); soft("the failed test opens it again", () -> b2.call(good, plan).equals("plan B"));
        // a slow fallback must not hide the failure
        var b3 = new CircuitBreaker(1, Duration.ofSeconds(60), System::nanoTime); var slowPlan = new CountDownLatch(1); var inPlan = new CountDownLatch(1);
        var first = CompletableFuture.supplyAsync(() -> b3.call(bad, () -> { inPlan.countDown(); hold(slowPlan); return "plan B"; })); inPlan.await();
        soft("counts before the fallback", () -> b3.call(good, plan).equals("plan B")); slowPlan.countDown(); first.get();

        // turns: one that fails
        var failing = new InTurn(2); var done = new AtomicInteger();
        var one = new Thread(() -> { try { failing.run(0, () -> { throw new IllegalStateException(); }); } catch (IllegalStateException | InterruptedException e) { done.incrementAndGet(); } });
        var two = new Thread(() -> { try { failing.run(1, done::incrementAndGet); } catch (InterruptedException e) { } }); one.setDaemon(true); two.setDaemon(true); one.start(); two.start(); one.join(500); two.join(500);
        soft("a failing thread passes the turn on", () -> done.get() == 2);

        // turns
        var out = new StringBuffer(); var turns = new InTurn(3); var ts = new ArrayList<Thread>();
        for (int me = 0; me < 3; me++) { int m = me; var th = new Thread(() -> { try { for (int i = 0; i < 200; i++) turns.run(m, () -> out.append(m)); } catch (InterruptedException e) { } }); ts.add(th); th.start(); }
        for (var th : ts) th.join(5000);
        check(out.toString().equals("012".repeat(200)), "turns");

        ex.shutdown();
        System.out.println(failures == 0 ? "new Java code: all tests passed" : failures + " tests failed"); System.exit(0);
    }
}
