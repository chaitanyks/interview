package parkinglot;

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
        var now = new Instant[]{Instant.EPOCH}; var clock = new Clock() { public ZoneId getZone() { return ZoneOffset.UTC; } public Clock withZone(ZoneId z) { return this; } public Instant instant() { return now[0]; } };
        var rates = Map.of(Size.MOTORBIKE, 50L, Size.CAR, 100L, Size.TRUCK, 200L); var pricing = new DailyCap(new PerHour(rates), 2_000);
        var lot = new ParkingLot(List.of(new Spot(1, 2, Size.CAR), new Spot(1, 1, Size.CAR), new Spot(0, 9, Size.TRUCK)), pricing, clock);
        var a = lot.enter(new Vehicle("a", Size.CAR)).get(); ok(a.spot().number() == 1); fails(() -> lot.enter(new Vehicle("a", Size.CAR))); ok(lot.enter(new Vehicle("b", Size.MOTORBIKE)).get().spot().number() == 2 && lot.enter(new Vehicle("c", Size.CAR)).get().spot().size() == Size.TRUCK && lot.enter(new Vehicle("d", Size.CAR)).isEmpty());
        now[0] = Instant.EPOCH.plusSeconds(3660); ok(lot.exit(a.id()) == 200); fails(() -> lot.exit(a.id())); ok(lot.enter(new Vehicle("d", Size.CAR)).get().spot().number() == 1);
        LongUnaryOperator price = s -> pricing.cents(new Ticket(1, new Vehicle("z", Size.CAR), new Spot(1, 1, Size.CAR), Instant.EPOCH), Instant.EPOCH.plusSeconds(s));
        ok(price.applyAsLong(0) == 100 && price.applyAsLong(1) == 100 && price.applyAsLong(3600) == 100 && price.applyAsLong(3601) == 200 && price.applyAsLong(3659) == 200);
        ok(price.applyAsLong(20 * 3600) == 2000 && price.applyAsLong(24 * 3600) == 2000 && price.applyAsLong(25 * 3600) == 2100 && price.applyAsLong(48 * 3600) == 4000 && price.applyAsLong(48 * 3600 + 1) == 4100 && price.applyAsLong(72 * 3600 + 7200) == 6200);
        var spots = IntStream.range(0, 100).mapToObj(i -> new Spot(i / 10, i, Size.CAR)).toList(); for (int r = 0; r < 50; r++) { var l = new ParkingLot(spots, pricing, clock); var used = ConcurrentHashMap.<Spot>newKeySet(); together(6, id -> { for (int i = 0; i < 50; i++) l.enter(new Vehicle(id + ":" + i, Size.CAR)).ifPresent(x -> { if (!used.add(x.spot())) throw new AssertionError(); }); }); ok(used.size() == 100); }
    }
}
