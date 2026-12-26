package jobscheduler;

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
        var log = new ConcurrentLinkedQueue<String>(); var lost = new ConcurrentLinkedQueue<Throwable>(); var tries = new AtomicInteger(); var done = new CountDownLatch(4);
        try (var s = new Scheduler(2, Duration.ofMillis(5), e -> { lost.add(e); done.countDown(); })) {
            s.schedule(() -> { log.add("late"); done.countDown(); }, Duration.ofMillis(120)); s.schedule(() -> { log.add("soon"); done.countDown(); }, Duration.ofMillis(10)); long c = s.schedule(() -> log.add("never"), Duration.ofMillis(60)); ok(s.cancel(c) && !s.cancel(c));
            s.schedule(() -> { if (tries.incrementAndGet() < 3) throw new IllegalStateException("again"); done.countDown(); }, Duration.ZERO); s.schedule(() -> { throw new IllegalStateException("always"); }, Duration.ZERO); ok(done.await(10, TimeUnit.SECONDS));
        } ok(List.copyOf(log).equals(List.of("soon", "late")) && tries.get() == 3 && lost.size() == 1);
        var runs = new AtomicInteger(); var told = new ConcurrentLinkedQueue<Throwable>(); var started = new CountDownLatch(1); var go = new CountDownLatch(1); var s2 = new Scheduler(1, Duration.ofMillis(2), told::add);
        long id = s2.schedule(() -> { runs.incrementAndGet(); started.countDown(); try { go.await(); } catch (InterruptedException e) { } throw new IllegalStateException("x"); }, Duration.ZERO);
        started.await(); ok(s2.cancel(id) && !s2.cancel(id)); go.countDown(); nap(80); ok(runs.get() == 1 && told.isEmpty());
        s2.schedule(() -> { throw new AssertionError("an error and not an exception"); }, Duration.ZERO); for (int i = 0; i < 2000 && told.isEmpty(); i++) nap(10); ok(told.size() == 1);
        var over = new CountDownLatch(1); long fine = s2.schedule(over::countDown, Duration.ZERO); over.await(); for (int w = 0; w < 1000 && isLive(s2, fine); w++) nap(1); ok(!s2.cancel(fine)); s2.close(); fails(() -> s2.schedule(() -> { }, Duration.ZERO));
        {   // cancelled while it waits for a thread: it must not run any more
            var s = new Scheduler(1, Duration.ofMillis(1), e -> { }); var busy = new CountDownLatch(1); var free = new CountDownLatch(1); var ran = new AtomicInteger(); s.schedule(() -> { busy.countDown(); try { free.await(); } catch (InterruptedException e) { } }, Duration.ZERO); busy.await();
            long due = s.schedule(ran::incrementAndGet, Duration.ZERO); nap(40); ok(s.cancel(due)); free.countDown(); nap(40); ok(ran.get() == 0); s.close(); }
        for (int r = 0; r < 30; r++) {   // many threads schedule and cancel: each job runs once, or it was cancelled
            var s = new Scheduler(3, Duration.ofMillis(1), e -> { }); var ran = new AtomicInteger(); var gone = new AtomicInteger(); var ends = new CountDownLatch(1);
            together(6, who -> { for (int i = 0; i < 50; i++) { long job = s.schedule(ran::incrementAndGet, Duration.ofNanos(i * 20_000L)); if (who % 2 == 0 && s.cancel(job)) gone.incrementAndGet(); } });
            s.schedule(ends::countDown, Duration.ofMillis(20)); ok(ends.await(60, TimeUnit.SECONDS)); for (int w = 0; w < 10_000 && ran.get() + gone.get() < 300; w++) nap(1); nap(2); ok(ran.get() <= 300 && ran.get() + gone.get() >= 300); s.close(); }
    }
    static boolean isLive(Scheduler s, long id) throws Exception { var m = Scheduler.class.getDeclaredMethod("isLive", long.class); m.setAccessible(true); return (boolean) m.invoke(s, id);
    }
}
