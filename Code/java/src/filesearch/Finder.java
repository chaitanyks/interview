/* LLD guide, section 5.10 */
package filesearch;

import java.util.*;
import java.util.function.Consumer;

sealed interface Entry permits Doc, Dir {}
record Doc(String name, long bytes) implements Entry {}
record Dir(String name, List<Entry> inside) implements Entry {}

interface Filter {
    boolean matches(Doc doc);

    default Filter and(Filter other) { return doc -> matches(doc) && other.matches(doc); }
    default Filter or(Filter other) { return doc -> matches(doc) || other.matches(doc); }
    default Filter not() { return doc -> !matches(doc); }

    static Filter largerThan(long bytes) { return doc -> doc.bytes() > bytes; }
    static Filter endsWith(String ending) { return doc -> doc.name().endsWith(ending); }
}

class Finder {
    private record Todo(String path, Dir dir) {}

    /** Reports each match at once, so nothing piles up and the user sees it straight away. */
    static void find(Dir root, Filter filter, Consumer<String> found) {
        var todo = new ArrayDeque<Todo>();                  // our own stack: depth can't hurt us
        todo.push(new Todo(root.name(), root));
        while (!todo.isEmpty()) {
            Todo now = todo.pop();
            for (Entry entry : now.dir().inside()) {
                if (entry instanceof Dir d) todo.push(new Todo(now.path() + "/" + d.name(), d));
                else if (entry instanceof Doc doc && filter.matches(doc))
                    found.accept(now.path() + "/" + doc.name());
            }
        }
    }
}
// Filter wanted = Filter.endsWith(".xml").and(Filter.largerThan(5_000_000));
