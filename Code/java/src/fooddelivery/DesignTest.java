package fooddelivery;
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

        var told = new ConcurrentLinkedQueue<Order>();
        var s = new OrderService(OrderService.NEAREST, told::add);
        s.addRider(new Rider("far", new Place(9, 9))); s.addRider(new Rider("near", new Place(1, 0)));
        s.place("o1", "ann", new Place(0, 0)); s.place("o1", "ann", new Place(0, 0)); ok(told.size() == 1);
        fails(IllegalStateException.class, () -> s.moveTo("o1", Status.READY)); fails(NoSuchElementException.class, () -> s.moveTo("x", Status.READY)); fails(NoSuchElementException.class, () -> s.assign("x"));
        s.moveTo("o1", Status.ACCEPTED); s.moveTo("o1", Status.READY); fails(IllegalStateException.class, () -> s.moveTo("o1", Status.PICKED_UP));
        ok(s.assign("o1").get().id.equals("near") && s.find("o1").riderId().equals("near") && s.assign("o1").isEmpty());
        s.place("o2", "bob", new Place(0, 0)); ok(s.assign("o2").get().id.equals("far")); s.place("o3", "cat", new Place(0, 0)); ok(s.assign("o3").isEmpty());
        s.moveTo("o2", Status.CANCELLED); ok(s.assign("o3").get().id.equals("far")); ok(s.assign("o2").isEmpty());
        s.moveTo("o1", Status.PICKED_UP); s.moveTo("o1", Status.DELIVERED); fails(IllegalStateException.class, () -> s.moveTo("o1", Status.CANCELLED));
        for (int round = 0; round < 400; round++) {                      // many orders, few riders, some cancelled at the same moment
            var x = new OrderService(OrderService.NEAREST, o -> { }); var riders = new ArrayList<Rider>();
            for (int i = 0; i < 4; i++) { var rider = new Rider("r" + i, new Place(i, i)); riders.add(rider); x.addRider(rider); }
            for (int i = 0; i < 8; i++) x.place("o" + i, "c", new Place(0, 0));
            together(12, id -> { if (id < 8) x.assign("o" + id); else x.moveTo("o" + (id - 8), Status.CANCELLED); });
            var used = new HashSet<String>(); long busy = riders.stream().filter(q -> !q.isFree()).count();
            for (int i = 0; i < 8; i++) { var o = x.find("o" + i); if (o.riderId() != null && o.status() != Status.CANCELLED) ok(used.add(o.riderId())); }
            ok(used.size() == busy);                                     // nobody is stuck and nobody has two jobs
        }
        var says = new ConcurrentLinkedQueue<Order>(); var t = new OrderService(OrderService.NEAREST, says::add); t.addRider(new Rider("n", new Place(1, 0))); t.addRider(new Rider("m", new Place(2, 0))); t.addRider(new Rider("f", new Place(9, 9)));      // a rider says no
        t.place("a", "ann", new Place(0, 0)); ok(t.assign("a").get().id.equals("n")); t.decline("a", "m"); ok(t.find("a").riderId().equals("n")); t.decline("a", "n"); ok(t.find("a").riderId() == null && t.assign("a").get().id.equals("m")); t.decline("a", "m"); ok(t.assign("a").get().id.equals("f")); t.decline("a", "f"); ok(t.assign("a").isEmpty());
        t.place("b", "bob", new Place(0, 0)); ok(t.assign("b").get().id.equals("n")); t.moveTo("b", Status.ACCEPTED); t.moveTo("b", Status.READY); t.moveTo("b", Status.PICKED_UP); t.decline("b", "n"); ok(t.find("b").riderId().equals("n")); t.moveTo("b", Status.DELIVERED); fails(NoSuchElementException.class, () -> t.decline("b", "ghost"));
        t.place("c", "cat", new Place(0, 0)); ok(t.assign("c").get().id.equals("n"));                       // free again after the delivery, and allowed for other orders
        var versions = says.stream().filter(o -> o.id().equals("b")).map(Order::version).toList(); ok(versions.equals(List.of(1, 2, 3, 4, 5, 6)));
        for (int round = 0; round < 2000; round++) {                     // two threads change one order: the newest version is the state it's really in
            var last = new ConcurrentHashMap<String, Order>(); var u = new OrderService(OrderService.NEAREST, o -> last.merge(o.id(), o, (x, y) -> x.version() > y.version() ? x : y)); u.addRider(new Rider("r", new Place(0, 0))); u.addRider(new Rider("q", new Place(1, 1)));
            u.place("o", "c", new Place(0, 0)); together(3, id -> { if (id == 0) { u.moveTo("o", Status.ACCEPTED); u.moveTo("o", Status.READY); } else if (id == 1) u.assign("o"); else { u.decline("o", "r"); u.decline("o", "q"); } });
            var o = u.find("o"); ok(o.riderId() == null || last.get("o").version() == o.version()); ok(last.get("o").status() == Status.READY || o.riderId() == null);
        }
    }
}
