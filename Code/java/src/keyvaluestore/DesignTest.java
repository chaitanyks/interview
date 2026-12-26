package keyvaluestore;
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

        var s = new KeyValueStore();
        s.set("a", "1"); s.begin(); s.set("a", "2"); s.delete("b"); s.begin(); s.delete("a");
        ok(s.get("a").isEmpty()); ok(s.rollback()); ok(s.get("a").get().equals("2")); ok(s.commit()); ok(s.get("a").get().equals("2")); ok(!s.commit() && !s.rollback());
        var r = new Random(1);
        for (int round = 0; round < 3000; round++) {                     // compare with full copies
            var store = new KeyValueStore(); var copies = new ArrayDeque<Map<String, String>>(); copies.push(new HashMap<>());
            for (int i = 0; i < 40; i++) {
                String k = "" + (char) ('a' + r.nextInt(3)), v = "" + r.nextInt(9);
                switch (r.nextInt(6)) {
                    case 0, 1 -> { store.set(k, v); copies.peek().put(k, v); }
                    case 2 -> { store.delete(k); copies.peek().remove(k); }
                    case 3 -> { store.begin(); copies.push(new HashMap<>(copies.peek())); }
                    case 4 -> { ok(store.rollback() == copies.size() > 1); if (copies.size() > 1) copies.pop(); }
                    default -> { ok(store.commit() == copies.size() > 1); if (copies.size() > 1) { var top = copies.pop(); copies.pop(); copies.push(top); } }
                }
                for (String q : List.of("a", "b", "c")) ok(Objects.equals(store.get(q).orElse(null), copies.peek().get(q)));
            }
        }
    }
}
