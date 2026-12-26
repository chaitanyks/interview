/* LLD guide, section 5.8 */
package keyvaluestore;

import java.util.*;

class KeyValueStore {
    private final Map<String, String> saved = new HashMap<>();
    private final Deque<Map<String, Optional<String>>> open = new ArrayDeque<>();   // newest first

    Optional<String> get(String key) {
        for (var changes : open) {
            Optional<String> change = changes.get(key);
            if (change != null) return change;              // an empty one means "deleted"
        }
        return Optional.ofNullable(saved.get(key));
    }

    void set(String key, String value) { change(key, Optional.of(value)); }
    void delete(String key) { change(key, Optional.empty()); }

    void begin() { open.push(new HashMap<>()); }
    boolean rollback() { return open.poll() != null; }      // just forget the newest changes
    boolean commit() {
        var changes = open.poll();
        if (changes == null) return false;                  // nothing was open
        changes.forEach(this::change);                      // goes to the level below
        return true;
    }

    private void change(String key, Optional<String> value) {
        if (!open.isEmpty()) open.peek().put(key, value);
        else if (value.isPresent()) saved.put(key, value.get());
        else saved.remove(key);
    }
}
