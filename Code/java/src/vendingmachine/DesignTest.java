package vendingmachine;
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

        var m = new VendingMachine(); m.stock("A", 7, 2); m.stock("B", 3, 1);
        m.insert(Coin.FIVE); ok(m.buy("A").result() == VendingMachine.Result.NOT_ENOUGH_MONEY); ok(m.cancel().equals(List.of(Coin.FIVE)));
        m.insert(Coin.TEN); ok(m.buy("A").result() == VendingMachine.Result.NO_CHANGE);
        m.fill(Coin.TWO, 1); m.fill(Coin.ONE, 1); var s = m.buy("A"); ok(s.result() == VendingMachine.Result.SOLD && s.change().equals(List.of(Coin.TWO, Coin.ONE)));
        ok(m.cancel().isEmpty()); fails(IllegalArgumentException.class, () -> m.buy("Z"));
        var six = new VendingMachine(); six.stock("A", 4, 1); six.fill(Coin.FIVE, 1); six.fill(Coin.TWO, 3); six.insert(Coin.TEN);
        ok(six.buy("A").change().equals(List.of(Coin.TWO, Coin.TWO, Coin.TWO))); six.insert(Coin.TEN); ok(six.buy("A").result() == VendingMachine.Result.SOLD_OUT);
        var r = new Random(3);
        for (int round = 0; round < 4000; round++) {                     // change exists exactly when some subset of coins fits
            var v = new VendingMachine(); int price = 1 + r.nextInt(12); v.stock("X", price, 1);
            int[] have = new int[4];
            for (int c = 0; c < 4; c++) { have[c] = r.nextInt(3); v.fill(Coin.values()[c], have[c]); }
            int paid = 0; while (paid < price) { int c = r.nextInt(4); v.insert(Coin.values()[c]); have[c]++; paid += Coin.values()[c].value; }
            boolean can = false; int need = paid - price;
            for (int a = 0; a <= have[0]; a++) for (int b = 0; b <= have[1]; b++) for (int c = 0; c <= have[2]; c++) for (int d = 0; d <= have[3]; d++) can |= 10 * a + 5 * b + 2 * c + d == need;
            var sale = v.buy("X");
            ok((sale.result() == VendingMachine.Result.SOLD) == can);
            if (can) { ok(sale.change().stream().mapToInt(c -> c.value).sum() == need); for (var c : Coin.values()) ok(Collections.frequency(sale.change(), c) <= have[c.ordinal()]); }
            else ok(v.cancel().stream().mapToInt(c -> c.value).sum() == paid);
        }
    }
}
