package elevator;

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
        var car = new Car(0); car.request(3); car.request(1); var opened = new ArrayList<Integer>(); for (int i = 0; i < 12; i++) if (car.step()) opened.add(car.floor()); ok(opened.equals(List.of(1, 3)) && car.isIdle() && car.floor() == 3);
        car.request(5); car.step(); car.request(0); opened.clear(); for (int i = 0; i < 20; i++) if (car.step()) opened.add(car.floor()); ok(opened.equals(List.of(5, 0)));
        ok(Dispatch.NEAREST.choose(List.of(new Car(9), new Car(4)), 5).floor() == 4);
    }
}
