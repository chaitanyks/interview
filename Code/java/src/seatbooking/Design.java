/* LLD guide, section 5.3: Seat booking */
package seatbooking;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Show {
    private record Mark(String holdId, Instant until) {}    // until is null once the seat is sold

    private final Set<String> seats;
    private final Map<String, Mark> taken = new HashMap<>();        // not in here means free
    private final Clock clock;

    Show(Set<String> seats, Clock clock) {
        this.seats = Set.copyOf(seats);
        this.clock = clock;
    }

    synchronized boolean hold(String holdId, Set<String> wanted, Duration time) {
        if (wanted.isEmpty() || !seats.containsAll(wanted))
            throw new IllegalArgumentException("no such seat");
        Instant now = clock.instant();
        for (String seat : wanted)                          // check every seat before taking any
            if (isTaken(seat, now) && !isHeldBy(holdId, seat)) return false;
        for (String seat : wanted) taken.put(seat, new Mark(holdId, now.plus(time)));
        return true;                                        // all of them, or none
    }

    synchronized boolean confirm(String holdId, Set<String> wanted) {
        Instant now = clock.instant();
        for (String seat : wanted)                          // the hold may have run out
            if (!isTaken(seat, now) || !taken.get(seat).holdId().equals(holdId)) return false;
        for (String seat : wanted) taken.put(seat, new Mark(holdId, null));
        return true;
    }

    synchronized void release(String holdId) {              // never touches a sold seat
        taken.values().removeIf(m -> m.holdId().equals(holdId) && m.until() != null);
    }

    private boolean isTaken(String seat, Instant now) {
        Mark mark = taken.get(seat);
        return mark != null && (mark.until() == null || now.isBefore(mark.until()));
    }
    private boolean isHeldBy(String holdId, String seat) {  // the same request again: it's his own
        return taken.get(seat).until() != null && taken.get(seat).holdId().equals(holdId);
    }
}


class Declined extends RuntimeException {}

interface Payments {
    void charge(String key, long cents);                    // the same key never charges twice
    void refund(String key);
}

class BookingService {
    enum Result { BOOKED, SEATS_TAKEN, DECLINED, TOO_LATE, IN_PROGRESS }

    private static final Duration HOLD = Duration.ofMinutes(5);
    private final Payments payments;
    private final Map<String, Result> finished = new ConcurrentHashMap<>(); // a table in real life
    private final Set<String> running = ConcurrentHashMap.newKeySet();

    BookingService(Payments payments) { this.payments = payments; }

    Result book(Show show, String bookingId, Set<String> seats, long cents) {
        if (!running.add(bookingId)) return Result.IN_PROGRESS;     // one at a time for each id
        try { return bookOnce(show, bookingId, seats, cents); }
        finally { running.remove(bookingId); }
    }

    private Result bookOnce(Show show, String bookingId, Set<String> seats, long cents) {
        Result before = finished.get(bookingId);
        if (before != null) return before;                  // the same request again: same answer
        if (!show.hold(bookingId, seats, HOLD)) return Result.SEATS_TAKEN;
        try {
            payments.charge(bookingId, cents);              // slow, so we hold no lock here
        } catch (Declined e) {
            show.release(bookingId);
            return finish(bookingId, Result.DECLINED);
        }
        if (show.confirm(bookingId, seats)) return finish(bookingId, Result.BOOKED);
        payments.refund(bookingId);                         // paid after the hold ran out
        return finish(bookingId, Result.TOO_LATE);
    }

    private Result finish(String bookingId, Result result) {
        finished.put(bookingId, result);
        return result;
    }
}
