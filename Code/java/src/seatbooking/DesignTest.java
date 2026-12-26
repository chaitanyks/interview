package seatbooking;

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
        var seats = Set.of("A1", "A2", "A3"); var refunds = new ArrayList<String>(); var show = new Show(seats, clock); var mode = new int[1];
        var svc = new BookingService(new Payments() { public void charge(String k, long c) { if (mode[0] == 1) throw new Declined(); if (mode[0] == 2) now[0] = now[0].plusSeconds(301); } public void refund(String k) { refunds.add(k); } });
        ok(svc.book(show, "1", Set.of("A1"), 5) == BookingService.Result.BOOKED && svc.book(show, "2", Set.of("A1", "A2"), 5) == BookingService.Result.SEATS_TAKEN); mode[0] = 1; ok(svc.book(show, "3", Set.of("A2"), 5) == BookingService.Result.DECLINED); mode[0] = 2; ok(svc.book(show, "4", Set.of("A2"), 5) == BookingService.Result.TOO_LATE && refunds.equals(List.of("4"))); mode[0] = 0; ok(svc.book(show, "5", Set.of("A2", "A3"), 5) == BookingService.Result.BOOKED); fails(() -> show.hold("x", Set.of("Z"), Duration.ofMinutes(1)));
        ok(svc.book(show, "4", Set.of("A2"), 5) == BookingService.Result.TOO_LATE && svc.book(show, "1", Set.of("A1"), 5) == BookingService.Result.BOOKED && svc.book(show, "3", Set.of("A2"), 5) == BookingService.Result.DECLINED && refunds.size() == 1);
        var free = new Show(seats, clock); ok(svc.book(free, "4", Set.of("A3"), 5) == BookingService.Result.TOO_LATE && free.hold("n", seats, Duration.ofMinutes(1)));
        for (int r = 0; r < 200; r++) { int round = r; var s = new Show(seats, clock); var won = new AtomicInteger(); together(6, id -> { if (svc.book(s, "b" + round + ":" + id, Set.of("A1", "A2"), 1) == BookingService.Result.BOOKED) won.incrementAndGet(); }); ok(won.get() == 1); }
        {   // the same request again while the first one is still paying, and its hold has ended: never a refund and a booking
            var s = new Show(seats, clock); var inside = new CountDownLatch(1); var go = new CountDownLatch(1); var back = new AtomicInteger(); var calls = new AtomicInteger();
            var b = new BookingService(new Payments() { public void charge(String k, long c) { if (calls.incrementAndGet() == 1) { inside.countDown(); try { go.await(); } catch (InterruptedException e) { } } } public void refund(String k) { back.incrementAndGet(); } });
            var first = new AtomicReference<BookingService.Result>(); var th = new Thread(() -> first.set(b.book(s, "same", Set.of("A1"), 5))); th.start(); inside.await(); now[0] = now[0].plusSeconds(360);
            ok(b.book(s, "same", Set.of("A1"), 5) == BookingService.Result.IN_PROGRESS); go.countDown(); th.join(); ok(first.get() == BookingService.Result.TOO_LATE && back.get() == 1 && b.book(s, "same", Set.of("A1"), 5) == BookingService.Result.TOO_LATE); }
        {   // a timeout, then the same request again: it's his own hold
            var s = new Show(seats, clock); var calls = new AtomicInteger(); var b = new BookingService(new Payments() { public void charge(String k, long c) { if (calls.incrementAndGet() == 1) throw new IllegalStateException("timeout"); } public void refund(String k) { } });
            fails(() -> b.book(s, "t", Set.of("A1"), 5)); ok(b.book(s, "other", Set.of("A1"), 5) == BookingService.Result.SEATS_TAKEN && b.book(s, "t", Set.of("A1"), 5) == BookingService.Result.BOOKED && !s.hold("t", Set.of("A1"), Duration.ofMinutes(1))); fails(() -> b.book(s, "none", Set.of(), 5)); }
    }
}
