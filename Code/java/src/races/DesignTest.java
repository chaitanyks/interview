package races;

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
        for (int r = 0; r < 200; r++) { var s = new Stock(50); var got = new AtomicInteger(); together(8, id -> { for (int i = 0; i < 10; i++) if (s.reserve(1)) got.incrementAndGet(); }); ok(got.get() == 50 && !s.reserve(1)); }
        fails(() -> new Stock(3).reserve(-5)); fails(() -> new Stock(3).reserve(0));
        var set = new Settings(); together(8, id -> { for (int i = 0; i < 50; i++) set.set(id + ":" + i, "v"); }); for (int i = 0; i < 400; i++) ok("v".equals(set.get(i / 50 + ":" + i % 50)));
        var out = new StringBuffer(); var turns = new Turns(); together(2, id -> { try { if (id == 0) turns.ping(50, () -> out.append("i")); else turns.pong(50, () -> out.append("o")); } catch (InterruptedException e) { throw new RuntimeException(e); } }); ok(out.toString().equals("io".repeat(50)));
        var pool = Executors.newCachedThreadPool(); var svc = new InsightsService(m -> "sum", m -> { throw new IllegalStateException(); }, m -> { nap(30_000); return List.of("late"); }, pool);
        long t = System.nanoTime(); ok(svc.load("m").equals(new Insights("sum", List.of(), List.of())) && System.nanoTime() - t < 20_000_000_000L); pool.shutdownNow();
        var tiny = new ThreadPoolExecutor(1, 1, 1, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1)); var busy = new CountDownLatch(1); tiny.execute(() -> { try { busy.await(); } catch (InterruptedException e) { } });
        ok(new InsightsService(m -> "s", m -> List.of("a"), m -> List.of("r"), tiny).load("m").equals(new Insights("", List.of(), List.of()))); busy.countDown(); tiny.shutdown();
        var row = new AtomicReference<>(new Account("a", 0, 0)); var store = new AccountStore() { public Account find(String id) { return row.get(); } public boolean replace(Account c) { synchronized (row) { if (row.get().version() != c.version()) return false; row.set(new Account(c.id(), c.cents(), c.version() + 1)); return true; } } };
        var acc = new Accounts(store); var gaveUp = new AtomicInteger(); together(4, id -> { for (int i = 0; i < 100; i++) try { acc.change("a", x -> new Account(x.id(), x.cents() + 1, x.version())); } catch (IllegalStateException e) { gaveUp.incrementAndGet(); } }); ok(row.get().cents() + gaveUp.get() == 400);
    }
}
