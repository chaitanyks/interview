/* LLD guide, section 3.5: Threads: name the race first */
package races;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class Stock {
    private final AtomicInteger left;
    Stock(int count) { left = new AtomicInteger(count); }

    boolean reserve(int count) {
        if (count < 1) throw new IllegalArgumentException("count");      // -5 would add stock
        int now = left.get();
        while (now >= count) {
            if (left.compareAndSet(now, now - count)) return true;  // still the same: done
            now = left.get();                               // somebody did: look again
        }
        return false;                                       // not enough left
    }
}


class Settings {                                            // many reads, rare changes
    private volatile Map<String, String> current = Map.of();        // never changed, only replaced

    String get(String key) { return current.get(key); }     // no lock, always a complete version

    synchronized void set(String key, String value) {
        var copy = new HashMap<>(current);
        copy.put(key, value);
        current = Map.copyOf(copy);                         // readers switch over in one step
    }
}


class Turns {                                               // prints ping, pong, ping, pong ...
    private final Semaphore ping = new Semaphore(1), pong = new Semaphore(0);

    void ping(int times, Runnable print) throws InterruptedException {
        play(times, print, ping, pong);
    }
    void pong(int times, Runnable print) throws InterruptedException {
        play(times, print, pong, ping);
    }

    private void play(int times, Runnable print, Semaphore mine, Semaphore other)
            throws InterruptedException {
        for (int i = 0; i < times; i++) {
            mine.acquire();
            print.run();
            other.release();                                // hand the turn over
        }
    }
}


record Insights(String summary, List<String> actions, List<String> records) {}

class InsightsService {
    private final Function<String, String> summaries;
    private final Function<String, List<String>> actions, records;
    private final Executor pool;

    InsightsService(Function<String, String> summaries, Function<String, List<String>> actions,
                    Function<String, List<String>> records, Executor pool) {
        this.summaries = summaries;
        this.actions = actions;
        this.records = records;
        this.pool = pool;
    }

    Insights load(String email) {                           // start all three before we wait
        var summary = part(() -> summaries.apply(email), "");
        var nextSteps = part(() -> actions.apply(email), List.<String>of());
        var related = part(() -> records.apply(email), List.<String>of());
        return new Insights(summary.join(), nextSteps.join(), related.join());
    }

    private <T> CompletableFuture<T> part(Supplier<T> work, T fallback) {
        try {
            return CompletableFuture.supplyAsync(work, pool)
                .completeOnTimeout(fallback, 300, TimeUnit.MILLISECONDS)    // too slow
                .exceptionally(error -> fallback);                          // failed
        } catch (RejectedExecutionException e) {            // the pool is full: go on without it
            return CompletableFuture.completedFuture(fallback);
        }
    }
}


record Account(String id, long cents, int version) {}

interface AccountStore {
    Account find(String id);
    /** UPDATE account SET ..., version = version + 1 WHERE id = ? AND version = ? */
    boolean replace(Account changed);                       // false if the version has moved on
}

class Accounts {
    private final AccountStore store;
    Accounts(AccountStore store) { this.store = store; }

    void change(String id, UnaryOperator<Account> edit) {
        for (int attempt = 0; attempt < 5; attempt++)
            if (store.replace(edit.apply(store.find(id)))) return;  // read again on every try
        throw new IllegalStateException("too many people are changing account " + id);
    }
}
