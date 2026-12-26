/* LLD guide, section 5.1: Parking lot */
package parkinglot;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

enum Size { MOTORBIKE, CAR, TRUCK }                         // smallest first

record Vehicle(String plate, Size size) {}
record Spot(int floor, int number, Size size) {}
record Ticket(long id, Vehicle vehicle, Spot spot, Instant from) {}

interface Pricing {                                         // the rule most likely to change
    long cents(Ticket ticket, Instant until);
}


class ParkingLot {
    private static final Comparator<Spot> NEAREST =
        Comparator.comparingInt(Spot::floor).thenComparingInt(Spot::number);

    private final Map<Size, PriorityQueue<Spot>> free = new EnumMap<>(Size.class);
    private final Map<Long, Ticket> open = new HashMap<>();
    private final Set<String> inside = new HashSet<>();
    private final Pricing pricing;
    private final Clock clock;
    private long nextId = 1;

    ParkingLot(List<Spot> spots, Pricing pricing, Clock clock) {
        for (Size size : Size.values()) free.put(size, new PriorityQueue<>(NEAREST));
        for (Spot spot : spots) free.get(spot.size()).add(spot);
        this.pricing = pricing;
        this.clock = clock;
    }

    synchronized Optional<Ticket> enter(Vehicle vehicle) {
        if (inside.contains(vehicle.plate()))
            throw new IllegalStateException(vehicle.plate() + " is already parked");
        for (Size size : Size.values()) {
            if (size.compareTo(vehicle.size()) < 0) continue;       // too small
            Spot spot = free.get(size).poll();
            if (spot == null) continue;                             // full: try the next size up
            Ticket ticket = new Ticket(nextId++, vehicle, spot, clock.instant());
            open.put(ticket.id(), ticket);
            inside.add(vehicle.plate());
            return Optional.of(ticket);
        }
        return Optional.empty();                                    // the lot is full
    }

    synchronized long exit(long ticketId) {
        Ticket ticket = open.get(ticketId);
        if (ticket == null) throw new NoSuchElementException("ticket " + ticketId);
        long cents = pricing.cents(ticket, clock.instant());        // may fail, so do it first
        open.remove(ticketId);                                      // a ticket works once
        inside.remove(ticket.vehicle().plate());
        free.get(ticket.spot().size()).add(ticket.spot());
        return cents;
    }
}


record PerHour(Map<Size, Long> rate) implements Pricing {
    public long cents(Ticket ticket, Instant until) {
        long seconds = Duration.between(ticket.from(), until).toSeconds();
        long hours = Math.max(1, (seconds + 3_599) / 3_600);        // part of an hour counts
        return hours * rate.get(ticket.vehicle().size());
    }
}

record DailyCap(Pricing inner, long cap) implements Pricing {       // decorator: one extra rule
    public long cents(Ticket t, Instant until) {
        long total = 0;
        Instant from = t.from();
        do {                                                        // price each 24 hours alone
            Instant end = from.plus(Duration.ofDays(1));
            if (end.isAfter(until)) end = until;
            var day = new Ticket(t.id(), t.vehicle(), t.spot(), from);
            total += Math.min(cap, inner.cents(day, end));
            from = end;
        } while (from.isBefore(until));
        return total;
    }
}
// Pricing pricing = new DailyCap(new PerHour(rates), 2_000);
