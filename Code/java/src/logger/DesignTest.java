package logger;
import java.time.*; import java.util.*; import java.util.concurrent.*; import java.util.concurrent.atomic.*; import java.util.function.*; import java.util.stream.*;
public class DesignTest {
    static void ok(boolean b) { run.Main.count++; if (!b) throw new AssertionError(); }
    static void fails(Class<? extends Exception> kind, Runnable r) { try { r.run(); } catch (Exception e) { ok(kind.isInstance(e)); return; } ok(false); }
    static void together(int n, IntConsumer work) throws Exception {
        var gate = new CyclicBarrier(n); var errors = new ConcurrentLinkedQueue<Throwable>(); var all = new ArrayList<Thread>();
        for (int i = 0; i < n; i++) { int id = i; var t = new Thread(() -> { try { gate.await(); work.accept(id); } catch (Throwable e) { errors.add(e); } }); all.add(t); t.start(); }
        for (var t : all) t.join();
        if (!errors.isEmpty()) throw new AssertionError(errors.peek());
    }
    public static void test() throws Exception {

        var seen = Collections.synchronizedList(new ArrayList<Line>()); var clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
        try (var log = new Logger(Level.INFO, 10_000, List.of(x -> { throw new IllegalStateException("broken"); }, seen::add), clock)) {
            log.log(Level.DEBUG, () -> { throw new AssertionError("built for nothing"); });
            log.log(Level.INFO, () -> "one"); log.level(Level.DEBUG); log.log(Level.DEBUG, () -> "two");
        }
        ok(seen.stream().map(Line::text).toList().equals(List.of("one", "two"))); ok(seen.get(0).thread().equals(Thread.currentThread().getName()));
        for (int round = 0; round < 40; round++) {                       // a slow disk: every warning arrives, info may be dropped and is counted
            var out = Collections.synchronizedList(new ArrayList<String>()); var all = new Logger(Level.DEBUG, 8, List.of(x -> { Thread.onSpinWait(); out.add(x.text()); }), clock);
            together(6, id -> { for (int i = 0; i < 200; i++) all.log(id < 3 ? Level.WARN : Level.INFO, () -> id < 3 ? "w" : "i"); });
            all.close();
            ok(Collections.frequency(out, "w") == 600 && Collections.frequency(out, "i") + all.dropped() == 600);
            if (round == 0) { long before = all.dropped(); for (int i = 0; i < 9; i++) all.log(Level.ERROR, () -> "late"); ok(all.dropped() > before); }       // closed: no hang
        }
        var file = new StringBuilder(); var held = new ArrayList<String>(); var ends = new AtomicInteger();                                    // a file that holds its lines until it's closed
        class Buffered implements Output { public void write(Line x) { held.add(x.text()); } public void close() { held.forEach(file::append); ends.incrementAndGet(); } }
        class Broken implements Output { public void write(Line x) { } public void close() { throw new IllegalStateException("no disk"); } }
        var saves = new Logger(Level.INFO, 10, List.of(new Broken(), new Buffered()), clock); saves.log(Level.INFO, () -> "a"); saves.log(Level.WARN, () -> "b"); saves.close(); ok(file.toString().equals("ab")); saves.close(); ok(ends.get() == 1 && saves.dropped() == 1);
    }
}
