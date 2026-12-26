/* LLD guide, section 5.6: A cache that loads its own values */
package loadingcache;

import java.math.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.function.*;
import java.util.stream.*;

class LoadingCache<K, V> {
    private record Saved<V>(V value, long expires) {}

    private final long ttlNanos;
    private final LongSupplier clock;
    private final Function<K, V> loader;
    private final Map<K, Saved<V>> entries;                 // guarded by this
    private final ConcurrentHashMap<K, CompletableFuture<V>> loading = new ConcurrentHashMap<>();

    LoadingCache(int capacity, long ttlNanos, LongSupplier clock, Function<K, V> loader) {
        this.ttlNanos = ttlNanos;
        this.clock = clock;
        this.loader = loader;
        this.entries = new LinkedHashMap<>(16, 0.75f, true) {       // true: least recent first
            @Override protected boolean removeEldestEntry(Map.Entry<K, Saved<V>> eldest) {
                return size() > capacity;
            }
        };
    }

    V get(K key) {
        V cached = lookUp(key);
        if (cached != null) return cached;
        var mine = new CompletableFuture<V>();
        var other = loading.putIfAbsent(key, mine);
        if (other != null) return other.join();             // someone is loading it: share theirs
        try {
            V value = lookUp(key);                          // they may have finished just before us
            if (value == null) store(key, value = loader.apply(key));       // slow, so no lock
            mine.complete(value);
            return value;
        } catch (Throwable e) {                             // errors too, or others wait forever
            mine.completeExceptionally(e);
            throw e;
        } finally {
            loading.remove(key, mine);
        }
    }

    private synchronized V lookUp(K key) {                  // a read changes the order: lock it too
        Saved<V> s = entries.get(key);
        if (s == null) return null;
        if (clock.getAsLong() - s.expires() < 0) return s.value();
        entries.remove(key);
        return null;
    }

    private synchronized void store(K key, V value) {
        entries.put(key, new Saved<>(value, clock.getAsLong() + ttlNanos));
    }
}
