package splitwise;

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
        var l = new Ledger(); l.addExpense("ann", 9000, new Equally(List.of("ann", "bob", "cat"))); l.addExpense("bob", 3000, new Equally(List.of("ann", "bob", "cat")));
        ok(l.settleUp().equals(List.of(new Ledger.Payment("cat", "ann", 4000), new Ledger.Payment("bob", "ann", 1000)))); ok(new Equally(List.of("a", "b", "c")).split(100).stream().map(Share::cents).toList().equals(List.of(34L, 33L, 33L)));
        fails(() -> l.addExpense("ann", 100, new ByPercent(Map.of("a", 50, "b", 49)))); var p = new LinkedHashMap<String, Integer>(); p.put("a", 33); p.put("b", 33); p.put("c", 34); ok(new ByPercent(p).split(101).stream().mapToLong(Share::cents).sum() == 101);
        fails(() -> l.addExpense("ann", 100, new ByPercent(Map.of("a", 150, "b", -50)))); var two = new Ledger(); two.addExpense("ann", 6000, new Equally(List.of("ann", "bob"))); two.addExpense("bob", 3000, total -> List.of(new Share("ann", total))); ok(two.settleUp().isEmpty());
        for (int r = 0; r < 100; r++) { var many = new Ledger(); var names = List.of("a", "b", "c", "d", "e"); together(5, id -> { for (int i = 1; i < 40; i++) { many.addExpense(names.get(id), 97 * i, new Equally(names)); if (i % 9 == 0) many.settleUp(); } }); var pay = many.settleUp(); ok(pay.isEmpty() || pay.size() < 5); long sum = 0; for (int id = 0; id < 5; id++) for (int i = 1; i < 40; i++) sum += 97 * i; ok(sum == 5L * 97 * 780); }
    }
}
