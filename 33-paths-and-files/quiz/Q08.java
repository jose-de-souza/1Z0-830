// expect: output
// > 2 6 3 2
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Files.createDirectories(root.resolve("a/b"));
            Files.writeString(root.resolve("one.txt"), "x");
            Files.writeString(root.resolve("a/two.txt"), "x");
            Files.writeString(root.resolve("a/b/three.txt"), "x");
            long listed;
            long walked;
            long walkedOne;
            long found;
            try (Stream<Path> stream = Files.list(root)) {
                listed = stream.count();
            }
            try (Stream<Path> stream = Files.walk(root)) {
                walked = stream.count();
            }
            try (Stream<Path> stream = Files.walk(root, 1)) {
                walkedOne = stream.count();
            }
            try (Stream<Path> stream = Files.find(root, 2, (path, attributes) -> attributes.isRegularFile())) {
                found = stream.count();
            }
            System.out.println(listed + " " + walked + " " + walkedOne + " " + found);
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
