import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Lists one folder, walks a tree of folders, and searches it. */
public class Listing {
    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    static List<String> names(Path root, Stream<Path> paths) {
        return paths.map(path -> root.relativize(path).toString())
                .map(name -> name.isEmpty() ? "." : name)
                .sorted()
                .toList();
    }

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Files.createDirectories(root.resolve("archive/2026"));
            Files.createDirectory(root.resolve("pending"));
            Files.writeString(root.resolve("readme.txt"), "x");
            Files.writeString(root.resolve("pending/O-1.csv"), "x");
            Files.writeString(root.resolve("archive/O-0.csv"), "x");
            Files.writeString(root.resolve("archive/2026/O-2.csv"), "xyz");

            try (Stream<Path> list = Files.list(root)) {
                System.out.println("list:   " + names(root, list));
            }
            try (Stream<Path> walk = Files.walk(root)) {
                System.out.println("walk:   " + names(root, walk));
            }
            try (Stream<Path> walk = Files.walk(root, 1)) {
                System.out.println("walk 1: " + names(root, walk));
            }
            try (Stream<Path> walk = Files.walk(root, 0)) {
                System.out.println("walk 0: " + names(root, walk));
            }
            try (Stream<Path> found = Files.find(root, 2,
                    (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".csv"))) {
                System.out.println("find 2: " + names(root, found));
            }
            try (Stream<Path> found = Files.find(root, Integer.MAX_VALUE,
                    (path, attributes) -> attributes.size() > 1 && attributes.isRegularFile())) {
                System.out.println("find:   " + names(root, found));
            }
            try (Stream<Path> walk = Files.walk(root)) {
                System.out.println(walk.filter(Files::isDirectory).count());
            }
        } finally {
            deleteTree(root);
        }
    }
}
