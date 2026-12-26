package filesearch;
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

        var root = new Dir("root", List.of(new Doc("a.xml", 6_000_000), new Doc("b.txt", 9_000_000),
            new Dir("sub", List.of(new Doc("c.xml", 10), new Doc("d.xml", 7_000_000), new Dir("empty", List.of())))));
        var out = new ArrayList<String>();
        Finder.find(root, Filter.endsWith(".xml").and(Filter.largerThan(5_000_000)), out::add);
        ok(out.equals(List.of("root/a.xml", "root/sub/d.xml"))); out.clear();
        Finder.find(root, Filter.endsWith(".xml").not().or(Filter.largerThan(6_500_000)), out::add);
        ok(out.equals(List.of("root/b.txt", "root/sub/d.xml"))); out.clear();
        Entry deep = new Doc("end.xml", 1);
        for (int i = 0; i < 20_000; i++) deep = new Dir("d", List.of(deep));
        Finder.find((Dir) deep, Filter.endsWith("xml"), out::add);
        ok(out.size() == 1);
    }
}
