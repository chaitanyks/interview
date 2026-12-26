package loadingcache;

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
        long[] now = {0}; var loads = new AtomicInteger(); var c = new LoadingCache<String, String>(2, 100, () -> now[0], k -> { loads.incrementAndGet(); if (k.equals("bad")) throw new IllegalStateException(); return k + "!"; });
        ok(c.get("a").equals("a!") && c.get("a").equals("a!") && loads.get() == 1); now[0] = 100; c.get("a"); ok(loads.get() == 2); c.get("b"); c.get("a"); c.get("c"); c.get("a"); ok(loads.get() == 4); c.get("b"); ok(loads.get() == 5); fails(() -> c.get("bad")); fails(() -> c.get("bad"));
        for (int r = 0; r < 100; r++) { var n = new AtomicInteger(); var x = new LoadingCache<String, Integer>(9, 1000, () -> 0, k -> { nap(1); return n.incrementAndGet(); }); together(16, id -> x.get("k")); ok(n.get() == 1); }
        var broken = new LoadingCache<String, String>(9, 1000, () -> 0, k -> { nap(40); throw new StackOverflowError(); }); var ended = new AtomicInteger();
        together(8, id -> { try { broken.get("k"); } catch (StackOverflowError | CompletionException e) { ended.incrementAndGet(); } }); ok(ended.get() == 8);
    }
}
