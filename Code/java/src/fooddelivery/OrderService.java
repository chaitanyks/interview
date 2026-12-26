/* LLD guide, section 5.11 */
package fooddelivery;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

enum Status {
    PLACED, ACCEPTED, READY, PICKED_UP, DELIVERED, CANCELLED;

    boolean canBecome(Status next) {
        return switch (this) {
            case PLACED -> next == ACCEPTED || next == CANCELLED;
            case ACCEPTED -> next == READY || next == CANCELLED;    // the kitchen may give up
            case READY -> next == PICKED_UP;
            case PICKED_UP -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}

record Place(double x, double y) {
    double to(Place other) { return Math.hypot(x - other.x, y - other.y); }
}

class Rider {
    final String id;
    volatile Place at;                                      // sent by the phone every few seconds
    private String job;                                     // null means free

    Rider(String id, Place at) { this.id = id; this.at = at; }
    synchronized boolean isFree() { return job == null; }
    synchronized boolean take(String orderId) {             // look and take in one step
        if (job != null) return false;
        job = orderId;
        return true;
    }
    synchronized void finish(String orderId) {              // only ends its own job
        if (orderId.equals(job)) job = null;
    }
}

record Order(String id, String customer, Place restaurant, Status status, String riderId,
             int version) {
    Order with(Status status, String riderId) {             // every change gets the next number
        return new Order(id, customer, restaurant, status, riderId, version + 1);
    }
}

interface RiderChoice { List<Rider> bestFirst(Collection<Rider> free, Place from); }

class OrderService {
    static final RiderChoice NEAREST = (free, from) -> {
        record Near(Rider rider, double distance) {}
        return free.stream().map(r -> new Near(r, r.at.to(from)))   // they move: measure once
            .sorted(Comparator.comparingDouble(Near::distance)).map(Near::rider).toList();
    };

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Rider> riders = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> saidNo = new ConcurrentHashMap<>();      // order: riders
    private final RiderChoice choice;
    private final Consumer<Order> changed;                  // tells the customer, the kitchen...

    OrderService(RiderChoice choice, Consumer<Order> changed) {
        this.choice = choice;
        this.changed = changed;
    }

    void addRider(Rider rider) { riders.put(rider.id, rider); }

    void place(String id, String customer, Place restaurant) {
        var order = new Order(id, customer, restaurant, Status.PLACED, null, 1);
        if (orders.putIfAbsent(id, order) == null) changed.accept(order);   // a repeat does nothing
    }

    Order moveTo(String id, Status next) {
        Order now = orders.compute(id, (key, o) -> {        // one change at a time for each order
            if (o == null) throw new NoSuchElementException("order " + id);
            if (next == Status.PICKED_UP && o.riderId() == null)
                throw new IllegalStateException("order " + id + " has no rider yet");
            if (!o.status().canBecome(next))
                throw new IllegalStateException("can't go from " + o.status() + " to " + next);
            return o.with(next, o.riderId());
        });
        if (next == Status.DELIVERED || next == Status.CANCELLED) release(now);
        changed.accept(now);                                // after compute, never inside it
        return now;
    }

    Optional<Rider> assign(String id) {
        Order order = find(id);
        var no = saidNo.getOrDefault(id, Set.of());
        var free = riders.values().stream().filter(r -> r.isFree() && !no.contains(r.id)).toList();
        for (Rider rider : choice.bestFirst(free, order.restaurant())) {
            if (!rider.take(id)) continue;                  // another order was faster
            Order now = orders.computeIfPresent(id, (key, o) ->
                o.riderId() != null || o.status() == Status.CANCELLED ? o
                    : o.with(o.status(), rider.id));
            if (rider.id.equals(now.riderId())) { changed.accept(now); return Optional.of(rider); }
            rider.finish(id);                               // cancelled, or someone else has it
            return Optional.empty();
        }
        return Optional.empty();                            // nobody is free: try again soon
    }

    void decline(String id, String riderId) {               // says no, or doesn't answer in time
        Rider rider = Optional.ofNullable(riders.get(riderId)).orElseThrow();
        Order now = orders.computeIfPresent(id, (key, o) -> {
            if (!riderId.equals(o.riderId()) || o.status().compareTo(Status.PICKED_UP) >= 0)
                return o;                                   // not his job, or he has the food
            saidNo.computeIfAbsent(id, k -> ConcurrentHashMap.newKeySet()).add(riderId);
            return o.with(o.status(), null);
        });
        if (now != null && now.riderId() == null) rider.finish(id);
    }                                                       // then call assign again

    private void release(Order order) {
        if (order.riderId() != null) riders.get(order.riderId()).finish(order.id());
        saidNo.remove(order.id());
    }

    Order find(String id) {
        return Optional.ofNullable(orders.get(id)).orElseThrow();
    }
}
