package sharetrading;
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

        var b = new OrderBook();
        ok(b.add(1, Side.SELL, 105, 10).isEmpty() && b.add(2, Side.SELL, 103, 5).isEmpty() && b.add(3, Side.SELL, 103, 5).isEmpty() && b.add(4, Side.BUY, 100, 7).isEmpty());
        ok(b.add(5, Side.BUY, 104, 8).equals(List.of(new Trade(5, 2, 103, 5), new Trade(5, 3, 103, 3))));
        ok(b.cancel(3) && !b.cancel(3) && !b.cancel(2) && !b.cancel(99));
        ok(b.add(6, Side.SELL, 99, 10).equals(List.of(new Trade(4, 6, 100, 7)))); fails(IllegalArgumentException.class, () -> b.add(6, Side.BUY, 1, 1)); fails(IllegalArgumentException.class, () -> b.add(9, Side.BUY, 1, 0));
        ok(b.add(7, Side.BUY, 200, 100).equals(List.of(new Trade(7, 6, 99, 3), new Trade(7, 1, 105, 10))));
        var r = new Random(5);
        for (int round = 0; round < 1500; round++) {                     // compare with a plain list
            var book = new OrderBook(); record O(long id, Side side, long price, long[] left) {} var open = new ArrayList<O>();
            for (long id = 0; id < 40; id++) {
                if (r.nextInt(6) == 0 && id > 0) { long c = r.nextInt((int) id); ok(book.cancel(c) == open.removeIf(o -> o.id() == c)); continue; }
                Side side = r.nextBoolean() ? Side.BUY : Side.SELL; long price = 95 + r.nextInt(10), left = 1 + r.nextInt(9);
                var want = new ArrayList<Trade>(); long q = left;
                while (q > 0) {
                    O best = null;
                    for (O o : open) if (o.side() != side && (side == Side.BUY ? o.price() <= price : o.price() >= price))
                        if (best == null || (side == Side.BUY ? o.price() < best.price() : o.price() > best.price())) best = o;
                    if (best == null) break;
                    long n = Math.min(q, best.left()[0]); q -= n; best.left()[0] -= n;
                    want.add(side == Side.BUY ? new Trade(id, best.id(), best.price(), n) : new Trade(best.id(), id, best.price(), n));
                    if (best.left()[0] == 0) open.remove(best);
                }
                if (q > 0) open.add(new O(id, side, price, new long[]{q}));
                ok(book.add(id, side, price, left).equals(want));
            }
        }
    }
}
