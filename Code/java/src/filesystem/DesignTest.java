package filesystem;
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

        var fs = new FileSystem(); ok(fs.pwd().equals("/")); fs.mkdir("/a/b/c"); fs.mkdir("a/x/c"); fs.mkdir("/z"); ok(fs.ls("/").equals(List.of("a/", "z/")) && fs.ls("/a").equals(List.of("b/", "x/")));
        fs.cd("/a/b/c"); ok(fs.pwd().equals("/a/b/c")); fs.cd(".."); ok(fs.pwd().equals("/a/b")); fs.cd("../../../.."); ok(fs.pwd().equals("/")); fs.cd("a/./b//c/"); ok(fs.pwd().equals("/a/b/c")); fs.cd("/"); ok(fs.pwd().equals("/"));
        fs.write("/a/b/c", "one.txt", "1"); fs.write("/a/x/c", "two.txt", "2"); ok(fs.ls("/a/*/c").equals(List.of("one.txt", "two.txt")) && fs.ls("/*/*").equals(List.of("c/", "c/")) && fs.ls("/*/nothing").isEmpty());
        fs.cd("/*/b"); ok(fs.pwd().equals("/a/b")); fails(IllegalArgumentException.class, () -> fs.cd("/a/*")); fails(IllegalArgumentException.class, () -> fs.cd("/no")); ok(fs.pwd().equals("/a/b"));
        fails(IllegalArgumentException.class, () -> fs.mkdir("/a/*")); fails(IllegalArgumentException.class, () -> fs.mkdir("/a/b/c/one.txt/d")); fails(IllegalArgumentException.class, () -> fs.write("/a", "b", "x"));
        fs.cd("/a/*/.."); ok(fs.pwd().equals("/a"));                                                         // both ways lead back to one folder
        var r = new Random(3); String[] names = {"a", "b", "c"};
        for (int round = 0; round < 400; round++) {                      // against a plain set of paths
            var f = new FileSystem(); var all = new TreeSet<String>(List.of(""));
            for (int i = 0; i < 12; i++) { var path = new StringBuilder(); for (int k = r.nextInt(3) + 1; k > 0; k--) { path.append("/").append(names[r.nextInt(3)]); all.add(path.toString()); } f.mkdir(path.toString()); }
            for (int i = 0; i < 20; i++) {
                var parts = new ArrayList<String>(); for (int k = r.nextInt(4); k > 0; k--) parts.add(r.nextInt(3) == 0 ? "*" : names[r.nextInt(3)]);
                var want = new ArrayList<String>();
                for (String p : all) { var own = p.isEmpty() ? List.<String>of() : List.of(p.substring(1).split("/")); boolean fits = own.size() == parts.size(); for (int k = 0; fits && k < own.size(); k++) fits = parts.get(k).equals("*") || parts.get(k).equals(own.get(k)); if (fits) for (String q : all) if (q.startsWith(p + "/") && q.indexOf('/', p.length() + 1) < 0) want.add(q.substring(p.length() + 1) + "/"); }
                var got = new ArrayList<>(f.ls("/" + String.join("/", parts))); Collections.sort(got); Collections.sort(want); ok(got.equals(want));
            }
        }
    }
}
