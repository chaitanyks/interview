package debugging;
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

        long[] now = {0}; LongSupplier clock = () -> now[0];
        { var a = new TtlCache(3, 100, clock); a.put("k", "v"); var b = new TtlCache(3, 100, clock); boolean broke = false; try { broke = b.get("k") != null; } catch (NullPointerException e) { broke = true; } ok(broke); wipe(); }     // bug: static
        { var a = new TtlCache(3, 100, clock); a.put("k", "v"); now[0] = 100; ok(a.get("k") != null); now[0] = 0; wipe(); }                                        // bug: > ttl
        { now[0] = 1_800_000_000_000L; var a = new TtlCache(3, 100, clock); a.put("k", "v"); ok(a.get("k") == null); now[0] = 0; wipe(); }                          // bug: int
        { var a = new TtlCache(2, 100, clock); a.put("a", "1"); a.put("b", "2"); a.put("b", "3"); ok(a.get("a") == null); wipe(); }                                 // bug: update evicts another
        { var a = new TtlCache(2, 100, clock); a.put("b", "1"); a.put("a", "2"); a.put("c", "3"); ok(a.get("b") != null && a.get("a") == null); wipe(); }         // bug: HashMap order
        { var a = new TtlCache(2, 100, clock); for (String k : "a b c d e f".split(" ")) a.put(k, k); long alive = Stream.of("a b c d e f".split(" ")).filter(k -> a.get(k) != null).count(); ok(alive > 2); wipe(); }      // bug: savedAt keeps the old key
        { var a = new FixedTtlCache(3, 100, clock); a.put("k", "v"); ok(new FixedTtlCache(3, 100, clock).get("k") == null); now[0] = 99; ok(a.get("k").equals("v")); now[0] = 100; ok(a.get("k") == null); now[0] = 0; }
        { now[0] = 1_800_000_000_000L; var a = new FixedTtlCache(3, 100, clock); a.put("k", "v"); ok(a.get("k").equals("v")); now[0] = 0; }
        var r = new Random(6);
        for (int round = 0; round < 3000; round++) {                     // fixed version against a plain list
            now[0] = 0; var c = new FixedTtlCache(3, 20, clock); record E(String k, String v, long at) {} var all = new ArrayList<E>();
            for (int i = 0; i < 40; i++) {
                now[0] += r.nextInt(6); String k = "" + r.nextInt(6);
                if (r.nextBoolean()) { String v = "" + i; all.removeIf(e -> e.k().equals(k)); if (all.size() == 3) all.remove(0); all.add(new E(k, v, now[0])); c.put(k, v); }
                else { var hit = all.stream().filter(e -> e.k().equals(k)).findFirst().orElse(null); String want = null; if (hit != null) { if (now[0] - hit.at() < 20) want = hit.v(); else all.remove(hit); } ok(Objects.equals(c.get(k), want)); }
            }
        }
    }
    static void wipe() throws Exception { var f = TtlCache.class.getDeclaredField("values"); f.setAccessible(true); ((Map<?, ?>) f.get(null)).clear();
    }
}
