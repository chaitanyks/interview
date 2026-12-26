package pubsub;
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

        var t = new Topic(4);
        ok(t.poll("g", 5, 5).isEmpty());
        ok(t.publish("k", "0") == 0 && t.publish("k", "1") == 1);
        ok(t.poll("g", 5, 0).size() == 2 && t.poll("g", 1, 0).get(0).body().equals("0"));      // not committed: same again
        t.commit("g", 0); ok(t.poll("g", 5, 0).get(0).offset() == 1); t.commit("g", 0); ok(t.poll("g", 5, 0).get(0).offset() == 1);
        for (int i = 2; i < 9; i++) t.publish("k", "" + i);
        ok(t.poll("slow", 9, 0).stream().map(Message::offset).toList().equals(List.of(5L, 6L, 7L, 8L)));
        fails(IllegalArgumentException.class, () -> t.commit("g", 9));
        for (int round = 0; round < 30; round++) {                       // two groups each see every message once, in order
            var topic = new Topic(100_000); int total = 2000;
            var got = new ConcurrentHashMap<String, List<Long>>();
            together(6, id -> {
                if (id < 4) for (int i = 0; i < total / 4; i++) topic.publish("k", id + ":" + i);
                else try {
                    String g = "g" + id; var mine = new ArrayList<Long>(); got.put(g, mine);
                    while (mine.size() < total) for (Message m : topic.poll(g, 50, 1000)) { mine.add(m.offset()); topic.commit(g, m.offset()); }
                } catch (InterruptedException e) { throw new RuntimeException(e); }
            });
            var want = LongStream.range(0, total).boxed().toList();
            ok(got.get("g4").equals(want) && got.get("g5").equals(want));
        }
        var late = new Topic(10); long start = System.nanoTime();
        new Thread(() -> { try { Thread.sleep(30); } catch (InterruptedException e) { } late.publish("k", "x"); }).start();
        ok(late.poll("g", 1, 5000).size() == 1 && System.nanoTime() - start < 2_000_000_000L);
    }
}
