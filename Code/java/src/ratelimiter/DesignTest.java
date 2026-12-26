package ratelimiter;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

public class DesignTest {
    static void ok(boolean b) { run.Main.count++; if (!b) throw new AssertionError(); }
    static void fails(Runnable r) { try { r.run(); } catch (RuntimeException e) { ok(true); return; } ok(false); }
    static void nap(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
    static void together(int n, IntConsumer work) throws Exception {
        var gate = new CyclicBarrier(n); var errors = new ConcurrentLinkedQueue<Throwable>(); var all = new ArrayList<Thread>();
        for (int i = 0; i < n; i++) { int id = i; var t = new Thread(() -> { try { gate.await(); work.accept(id); } catch (Throwable e) { errors.add(e); } }); all.add(t); t.start(); }
        for (var t : all) t.join();
        if (!errors.isEmpty()) throw new AssertionError(errors.peek());
    }

    public static void test() throws Exception {
        long[] now = {0}; var tb = new TokenBucketLimiter(3, 1, () -> now[0]); ok(tb.allow("a") && tb.allow("a") && tb.allow("a") && !tb.allow("a") && tb.allow("b")); now[0] = 1_000_000_001L; ok(tb.allow("a") && !tb.allow("a")); now[0] = 99_000_000_000L; ok(tb.allow("a") && tb.allow("a") && tb.allow("a") && !tb.allow("a"));
        now[0] = 0; var sw = new SlidingWindowLimiter(2, 100, () -> now[0]); ok(sw.allow("a") && sw.allow("a") && !sw.allow("a")); now[0] = 99; ok(!sw.allow("a")); now[0] = 100; ok(sw.allow("a"));
        for (int r = 0; r < 100; r++) for (RateLimiter l : List.of(new TokenBucketLimiter(50, 0, () -> 0), new SlidingWindowLimiter(50, 10, () -> 0))) { var got = new AtomicInteger(); together(8, id -> { for (int i = 0; i < 20; i++) if (l.allow("x")) got.incrementAndGet(); }); ok(got.get() == 50); }
        now[0] = 0; var idle = new TokenBucketLimiter(2, 1, () -> now[0]); for (int i = 0; i < 1000; i++) idle.allow("c" + i); now[0] = 500_000_000L; idle.sweep(); ok(size(idle) == 1000); now[0] = 2_000_000_000L; idle.sweep(); ok(size(idle) == 0); ok(idle.allow("c1") && idle.allow("c1") && !idle.allow("c1"));
        for (int r = 0; r < 3000; r++) { var strict = new TokenBucketLimiter(5, 0, () -> 0); var got = new AtomicInteger(); together(6, id -> { for (int i = 0; i < 12; i++) if (id < 2) strict.sweep(); else if (strict.allow("x")) got.incrementAndGet(); }); ok(got.get() == 5); }
    }
    static int size(TokenBucketLimiter l) throws Exception { var f = TokenBucketLimiter.class.getDeclaredField("buckets"); f.setAccessible(true); return ((Map<?, ?>) f.get(l)).size();
    }
}
