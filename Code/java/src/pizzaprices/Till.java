/* LLD guide, section 5.16 */
package pizzaprices;

import java.util.*;

record Pizza(long base, List<Long> toppings) {              // prices in paise, never in double
    long price() { return base + toppings.stream().mapToLong(Long::longValue).sum(); }
}

interface Offer { long off(List<Pizza> cart, long soFar); } // how much to take off

record CheapestFree(int outOf) implements Offer {           // buy two, get the third free
    public long off(List<Pizza> cart, long soFar) {
        return cart.stream().map(Pizza::price).sorted().limit(cart.size() / outOf)
            .mapToLong(Long::longValue).sum();
    }
}
record PercentOff(int percent, long from) implements Offer {        // only for larger orders
    public long off(List<Pizza> cart, long soFar) {
        return soFar < from ? 0 : soFar * percent / 100;
    }
}

record Till(List<Offer> inOrder) {                          // the order is a business decision
    long total(List<Pizza> cart) {
        long total = cart.stream().mapToLong(Pizza::price).sum();
        for (Offer offer : inOrder)
            total -= Math.min(total, offer.off(cart, total));       // never below zero
        return total;
    }
}
