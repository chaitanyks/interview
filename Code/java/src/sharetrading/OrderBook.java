/* LLD guide, section 5.12 */
package sharetrading;

import java.util.*;

enum Side { BUY, SELL }
record Trade(long buyId, long sellId, long price, long quantity) {}

class OrderBook {                                           // one share, used by one thread
    private static class Order {
        final long id, price;
        final Side side;
        long left;                                          // what is still to be traded
        Order(long id, Side side, long price, long left) {
            this.id = id; this.side = side; this.price = price; this.left = left;
        }
    }

    // price -> orders at that price, oldest first
    private final TreeMap<Long, LinkedHashMap<Long, Order>> buys =
        new TreeMap<>(Comparator.reverseOrder());           // the highest offer first
    private final TreeMap<Long, LinkedHashMap<Long, Order>> sells = new TreeMap<>();
    private final Map<Long, Order> open = new HashMap<>();

    List<Trade> add(long id, Side side, long price, long quantity) {
        if (quantity <= 0 || open.containsKey(id))
            throw new IllegalArgumentException("order " + id);
        Order mine = new Order(id, side, price, quantity);
        var other = side == Side.BUY ? sells : buys;
        List<Trade> trades = new ArrayList<>();
        while (mine.left > 0 && !other.isEmpty()) {
            long best = other.firstKey();
            if (side == Side.BUY ? best > price : best < price) break;      // no deal at this price
            Order theirs = other.get(best).values().iterator().next();      // the oldest one
            long amount = Math.min(mine.left, theirs.left);
            mine.left -= amount;
            theirs.left -= amount;
            trades.add(side == Side.BUY ? new Trade(id, theirs.id, best, amount)
                                        : new Trade(theirs.id, id, best, amount));
            if (theirs.left == 0) cancel(theirs.id);        // done: take it off the book
        }
        if (mine.left > 0) {                                // the rest waits for someone
            book(side).computeIfAbsent(price, p -> new LinkedHashMap<>()).put(id, mine);
            open.put(id, mine);
        }
        return trades;
    }

    boolean cancel(long id) {
        Order order = open.remove(id);
        if (order == null) return false;                    // unknown, or traded already
        var level = book(order.side).get(order.price);
        level.remove(id);
        if (level.isEmpty()) book(order.side).remove(order.price);
        return true;
    }

    private TreeMap<Long, LinkedHashMap<Long, Order>> book(Side side) {
        return side == Side.BUY ? buys : sells;
    }
}
