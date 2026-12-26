/* LLD guide, section 3.4: Patterns worth knowing well */
package patterns;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Lead { boolean open = true; int calls; } class Order { boolean paid; int items; } record Receipt(String key) {} class PaymentTimeout extends RuntimeException { private static final long serialVersionUID = 1; }
interface VendorClient { int pay(String key, String amount); }
interface Action {
    boolean applies(Lead lead);
    void run(Lead lead);
}

class Actions {
    private final Map<String, Action> byName;               // built from configuration at start-up
    Actions(Map<String, Action> byName) { this.byName = Map.copyOf(byName); }

    boolean run(String name, Lead lead) {                   // new actions never change this method
        Action action = byName.get(name);
        if (action == null) throw new IllegalArgumentException("unknown action " + name);
        if (!action.applies(lead)) return false;
        action.run(lead);
        return true;
    }
}


enum Status {
    PLACED, PAID, SHIPPED, DELIVERED, CANCELLED;

    private static final Map<Status, Set<Status>> NEXT = Map.of(
        PLACED, Set.of(PAID, CANCELLED),
        PAID, Set.of(SHIPPED, CANCELLED),
        SHIPPED, Set.of(DELIVERED),
        DELIVERED, Set.of(),
        CANCELLED, Set.of());

    Status moveTo(Status next) {                            // every change goes through here
        if (!NEXT.get(this).contains(next))
            throw new IllegalStateException("can't go from " + this + " to " + next);
        return next;
    }
}


interface Command { void run(); void undo(); }

class History {
    private final Deque<Command> done = new ArrayDeque<>(), undone = new ArrayDeque<>();

    void run(Command c) { c.run(); done.push(c); undone.clear(); }  // new work ends redo
    boolean undo() {
        if (done.isEmpty()) return false;
        Command c = done.peek();
        c.undo();                                           // if this fails, nothing is lost
        undone.push(done.pop());
        return true;
    }
    boolean redo() {
        if (undone.isEmpty()) return false;
        Command c = undone.peek();
        c.run();
        done.push(undone.pop());
        return true;
    }
}


interface Check { Optional<String> problem(Order order); }          // empty means it passed

record Checks(List<Check> inOrder) implements Check {               // put cheap checks first
    public Optional<String> problem(Order order) {
        return inOrder.stream().map(c -> c.problem(order)).flatMap(Optional::stream).findFirst();
    }
}


interface Gateway { Receipt charge(String key, long cents); }

record Retrying(Gateway inner, int attempts) implements Gateway {
    public Receipt charge(String key, long cents) {
        for (int i = 1; ; i++) {
            try { return inner.charge(key, cents); }        // same key, so repeating is safe
            catch (PaymentTimeout e) { if (i >= attempts) throw e; }
        }
    }
}

record Timed(Gateway inner, LongConsumer report) implements Gateway {
    public Receipt charge(String key, long cents) {
        long start = System.nanoTime();
        try { return inner.charge(key, cents); }
        finally { report.accept(System.nanoTime() - start); }
    }
}
// Gateway gateway = new Timed(new Retrying(new CardGateway(), 3), metrics::record);


class VendorGateway implements Gateway {                    // the only class that knows the vendor
    private final VendorClient vendor;
    VendorGateway(VendorClient vendor) { this.vendor = vendor; }

    public Receipt charge(String key, long cents) {
        String amount = BigDecimal.valueOf(cents, 2).toPlainString();       // 1999 -> "19.99"
        int code = vendor.pay(key, amount);
        if (code != 0) throw new IllegalStateException("vendor said " + code);
        return new Receipt(key);
    }
}


interface Item { String name(); long bytes(); }

record TextFile(String name, long bytes) implements Item {}
record Folder(String name, List<Item> items) implements Item {
    public long bytes() { return items.stream().mapToLong(Item::bytes).sum(); }     // same for both
}


record Search(String text, int page, int size, Set<String> tags) {
    Search {                                                // checks run however it is built
        if (text.isBlank()) throw new IllegalArgumentException("text is empty");
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("bad page");
        tags = Set.copyOf(tags);
    }
    static Builder of(String text) { return new Builder(text); }

    static class Builder {
        private final String text;
        private int page = 0, size = 20;                    // sensible defaults
        private Set<String> tags = Set.of();
        private Builder(String text) { this.text = text; }
        Builder page(int page) { this.page = page; return this; }
        Builder size(int size) { this.size = size; return this; }
        Builder tags(String... tags) { this.tags = Set.copyOf(List.of(tags)); return this; }
        Search build() { return new Search(text, page, size, tags); }
    }
}
// Search s = Search.of("parking").page(2).tags("java", "design").build();
