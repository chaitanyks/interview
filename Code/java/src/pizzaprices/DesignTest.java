package pizzaprices;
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

        var small = new Pizza(20_000, List.of(3_000L)); var large = new Pizza(45_000, List.of(3_000L, 5_000L));
        ok(small.price() == 23_000 && large.price() == 53_000);
        ok(new Till(List.of()).total(List.of(small, large)) == 76_000);
        ok(new Till(List.of(new CheapestFree(3), new PercentOff(10, 100_000))).total(List.of(large, large, small)) == 95_400);
        ok(new Till(List.of(new PercentOff(10, 100_000), new CheapestFree(3))).total(List.of(large, large, small)) == 93_100);
        ok(new Till(List.of(new CheapestFree(3))).total(List.of(large, small)) == 76_000);
        ok(new Till(List.of(new CheapestFree(1), new CheapestFree(1))).total(List.of(large)) == 0 && new Till(List.of(new PercentOff(10, 0))).total(List.of()) == 0);
    }
}
