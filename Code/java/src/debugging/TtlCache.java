/* LLD guide, section 8.1 */
package debugging;

import java.util.*;
import java.util.function.LongSupplier;

/** The exercise: exactly what the guide prints, with line numbers added there. */
// Holds up to `limit` values. Each is valid for `ttl` ms, counted from when it was saved.
// When it's full, the value that was saved first makes room.
class TtlCache {
    private static final Map<String, String> values = new HashMap<>();
    private final Map<String, Integer> savedAt = new HashMap<>();
    private final int limit;
    private final long ttl;
    private final LongSupplier clock;

    TtlCache(int limit, long ttl, LongSupplier clock) {
        this.limit = limit;
        this.ttl = ttl;
        this.clock = clock;
    }

    void put(String key, String value) {
        if (values.size() == limit) {
            String first = savedAt.keySet().iterator().next();
            values.remove(first);
        }
        values.put(key, value);
        savedAt.put(key, (int) clock.getAsLong());
    }

    String get(String key) {
        if (!values.containsKey(key)) return null;
        if (clock.getAsLong() - savedAt.get(key) > ttl) return null;
        return values.get(key);
    }
}

class FixedTtlCache {
    private record Saved(String value, long at) {}          // one map, so nothing gets out of step

    private final Map<String, Saved> values = new LinkedHashMap<>();        // in the order saved
    private final int limit;
    private final long ttl;
    private final LongSupplier clock;

    FixedTtlCache(int limit, long ttl, LongSupplier clock) {
        this.limit = limit;
        this.ttl = ttl;
        this.clock = clock;
    }

    void put(String key, String value) {
        values.remove(key);                                 // saved again: goes to the back
        if (values.size() == limit) values.remove(values.keySet().iterator().next());
        values.put(key, new Saved(value, clock.getAsLong()));
    }

    String get(String key) {
        Saved saved = values.get(key);
        if (saved == null) return null;
        if (clock.getAsLong() - saved.at() < ttl) return saved.value();
        values.remove(key);
        return null;
    }
}
