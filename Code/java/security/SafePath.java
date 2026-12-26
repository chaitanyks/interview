import java.io.IOException;
import java.nio.file.Path;

/** Files that users may name, but only inside one folder. */
class SafePath {
    static Path inside(Path folder, String name) throws IOException {
        Path root = folder.toRealPath();
        Path file = root.resolve(name).toRealPath();     // follows ".." and links. The file must exist
        if (!file.startsWith(root)) throw new IllegalArgumentException("outside the folder");
        return file;                                     // "../../etc/passwd" doesn't get through
    }
}
