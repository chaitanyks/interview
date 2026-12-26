package patterns;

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
        var ran = new ArrayList<Lead>(); var actions = new Actions(Map.of("call", new Action() { public boolean applies(Lead l) { return l.open; } public void run(Lead l) { ran.add(l); } }));
        var lead = new Lead(); ok(actions.run("call", lead) && ran.size() == 1); lead.open = false; ok(!actions.run("call", lead)); fails(() -> actions.run("x", lead));
        ok(Status.PLACED.moveTo(Status.PAID) == Status.PAID); fails(() -> Status.SHIPPED.moveTo(Status.CANCELLED)); fails(() -> Status.DELIVERED.moveTo(Status.PAID));
        var text = new StringBuilder(); var h = new History(); class Add implements Command { final String s; Add(String s) { this.s = s; } public void run() { text.append(s); } public void undo() { text.setLength(text.length() - s.length()); } }
        h.run(new Add("ab")); h.run(new Add("c")); ok(h.undo() && text.toString().equals("ab") && h.redo() && text.toString().equals("abc") && h.undo()); h.run(new Add("d")); ok(!h.redo() && text.toString().equals("abd"));
        var asked = new AtomicInteger(); var checks = new Checks(List.of(o -> o.items == 0 ? Optional.of("empty") : Optional.empty(), o -> { asked.incrementAndGet(); return Optional.empty(); }));
        ok(checks.problem(new Order()).get().equals("empty") && asked.get() == 0); var full = new Order(); full.items = 1; ok(checks.problem(full).isEmpty() && asked.get() == 1);
        var tries = new AtomicInteger(); Gateway flaky = (k, c) -> { if (tries.incrementAndGet() < 3) throw new PaymentTimeout(); return new Receipt(k); }; var time = new ArrayList<Long>();
        ok(new Timed(new Retrying(flaky, 3), time::add).charge("k", 5).key().equals("k") && tries.get() == 3 && time.size() == 1); tries.set(-9); fails(() -> new Retrying(flaky, 3).charge("k", 5)); tries.set(-9); fails(() -> new Retrying(flaky, 0).charge("k", 5)); ok(tries.get() == -8);
        var stuck = new History(); var works = new boolean[]{false}; stuck.run(new Command() { public void run() { } public void undo() { if (!works[0]) throw new IllegalStateException("not now"); } }); fails(stuck::undo); works[0] = true; ok(stuck.undo() && !stuck.undo() && stuck.redo());
        ok(Search.of("p").tags("java", "java").build().tags().equals(Set.of("java")));
        var sent = new ArrayList<String>(); ok(new VendorGateway((k, a) -> { sent.add(a); return 0; }).charge("k", 1999).key().equals("k") && sent.equals(List.of("19.99"))); fails(() -> new VendorGateway((k, a) -> 7).charge("k", 1));
        ok(new Folder("a", List.of(new TextFile("x", 3), new Folder("b", List.of(new TextFile("y", 4))))).bytes() == 7);
        ok(Search.of("p").page(2).tags("java").build().equals(new Search("p", 2, 20, Set.of("java")))); fails(() -> Search.of(" ").build()); fails(() -> Search.of("p").size(101).build());
    }
}
