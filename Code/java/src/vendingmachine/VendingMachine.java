/* LLD guide, section 5.14 */
package vendingmachine;

import java.util.*;

enum Coin {
    TEN(10), FIVE(5), TWO(2), ONE(1);                       // largest first
    final int value;
    Coin(int value) { this.value = value; }
}

class VendingMachine {
    enum Result { SOLD, SOLD_OUT, NOT_ENOUGH_MONEY, NO_CHANGE }
    record Sale(Result result, List<Coin> change) {}
    private static class Slot {
        final int price;
        int count;
        Slot(int price, int count) { this.price = price; this.count = count; }
    }

    private final Map<String, Slot> slots = new HashMap<>();
    private final Map<Coin, Integer> box = new EnumMap<>(Coin.class);       // every coin we hold
    private final List<Coin> inserted = new ArrayList<>();                  // for this customer

    void stock(String code, int price, int count) { slots.put(code, new Slot(price, count)); }
    void fill(Coin coin, int count) { box.merge(coin, count, Integer::sum); }
    void insert(Coin coin) { inserted.add(coin); fill(coin, 1); }

    Sale buy(String code) {
        Slot slot = slots.get(code);
        if (slot == null) throw new IllegalArgumentException("no slot " + code);
        if (slot.count == 0) return new Sale(Result.SOLD_OUT, List.of());
        int paid = inserted.stream().mapToInt(c -> c.value).sum();
        if (paid < slot.price) return new Sale(Result.NOT_ENOUGH_MONEY, List.of());
        List<Coin> change = new ArrayList<>();
        if (!pay(paid - slot.price, 0, change)) return new Sale(Result.NO_CHANGE, List.of());
        change.forEach(c -> fill(c, -1));                   // from here on, nothing can fail
        slot.count--;
        inserted.clear();
        return new Sale(Result.SOLD, change);
    }

    List<Coin> cancel() {                                   // give back exactly what they put in
        List<Coin> back = List.copyOf(inserted);
        back.forEach(c -> fill(c, -1));
        inserted.clear();
        return back;
    }

    /** Tries large coins first, but steps back if that fails: 6 may have to be 2 + 2 + 2. */
    private boolean pay(int left, int at, List<Coin> out) {
        if (left == 0) return true;
        if (at == Coin.values().length) return false;
        Coin coin = Coin.values()[at];
        for (int n = Math.min(left / coin.value, box.getOrDefault(coin, 0)); n >= 0; n--) {
            out.addAll(Collections.nCopies(n, coin));
            if (pay(left - n * coin.value, at + 1, out)) return true;
            out.subList(out.size() - n, out.size()).clear();
        }
        return false;
    }
}
