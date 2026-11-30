// objective: Using Java I/O API
// key: C
// expect: output
// > 6 3 2 2 false
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q27 {
    static long count(Stream<Path> paths) {
        try (paths) {
            return paths.count();
        }
    }

    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("exam");
        Files.createDirectories(root.resolve("a").resolve("b"));
        Files.writeString(root.resolve("a").resolve("x.txt"), "1");
        Files.writeString(root.resolve("a").resolve("b").resolve("y.txt"), "22");
        Files.writeString(root.resolve("z.log"), "333");
        long all = count(Files.walk(root));
        long near = count(Files.walk(root, 1));
        long text = count(Files.find(root, 5, (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".txt")));
        long listed = count(Files.list(root));
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
        System.out.println(all + " " + near + " " + text + " " + listed + " " + Files.exists(root));
    }
}
