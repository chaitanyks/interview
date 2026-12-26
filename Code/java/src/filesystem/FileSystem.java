/* LLD guide, section 5.17 */
package filesystem;

import java.util.*;
import java.util.stream.Stream;

class FileSystem {
    private static class Folder {
        final String name;
        final Folder parent;                                // the root is its own parent
        final Map<String, Folder> folders = new TreeMap<>();        // sorted, and so is ls
        final Map<String, String> files = new TreeMap<>();
        Folder(String name, Folder parent) {
            this.name = name;
            this.parent = parent == null ? this : parent;
        }
    }

    private final Folder root = new Folder("", null);
    private Folder here = root;

    void mkdir(String path) {                               // makes all folders on the way too
        Folder at = path.startsWith("/") ? root : here;
        for (String part : path.split("/"))
            at = switch (part) {
                case "", "." -> at;                         // "a//b" is the same as "a/b"
                case ".." -> at.parent;
                case "*" -> throw new IllegalArgumentException("a star isn't a name");
                default -> child(at, part);
            };
    }

    void cd(String path) { here = one(path); }

    String pwd() {
        var names = new ArrayDeque<String>();
        for (Folder f = here; f != root; f = f.parent) names.push(f.name);
        return "/" + String.join("/", names);
    }

    List<String> ls(String path) {                          // folders end with "/"
        return find(path).stream().flatMap(f -> Stream.concat(
            f.folders.keySet().stream().map(name -> name + "/"),
            f.files.keySet().stream())).toList();
    }

    void write(String folder, String name, String text) {
        Folder f = one(folder);
        if (f.folders.containsKey(name)) throw new IllegalArgumentException(name + " is a folder");
        f.files.put(name, text);
    }

    private List<Folder> find(String path) {                // all folders that fit so far
        Set<Folder> now = Set.of(path.startsWith("/") ? root : here);
        for (String part : path.split("/")) {
            var next = new LinkedHashSet<Folder>();
            for (Folder f : now)
                switch (part) {
                    case "", "." -> next.add(f);
                    case ".." -> next.add(f.parent);
                    case "*" -> next.addAll(f.folders.values());        // one step, many ways
                    default -> { if (f.folders.containsKey(part)) next.add(f.folders.get(part)); }
                }
            now = next;
        }
        return List.copyOf(now);
    }

    private Folder one(String path) {
        List<Folder> found = find(path);
        if (found.size() != 1)
            throw new IllegalArgumentException(found.size() + " folders fit " + path);
        return found.get(0);
    }

    private static Folder child(Folder at, String name) {
        if (at.files.containsKey(name)) throw new IllegalArgumentException(name + " is a file");
        return at.folders.computeIfAbsent(name, n -> new Folder(n, at));
    }
}
