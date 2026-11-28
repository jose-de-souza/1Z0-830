import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** Combines paths with resolve, relativize and normalize. */
public class PathOperations {
    public static void main(String[] args) throws IOException {
        Path base = Path.of("exports/2026");
        System.out.println(base.resolve("orders.csv") + " " + base.resolve("q1/orders.csv") + " "
                + base.resolve("/tmp/orders.csv") + " " + base.resolve("") + " "
                + base.resolveSibling("2027") + " " + base.resolve("..").resolve("2027"));

        Path from = Path.of("exports/2026");
        Path to = Path.of("exports/archive/old.csv");
        System.out.println(from.relativize(to) + " " + to.relativize(from) + " " + from.relativize(from).toString()
                .isEmpty() + " " + Path.of("/a/b").relativize(Path.of("/a/c")) + " "
                + from.resolve(from.relativize(to)).normalize());
        try {
            from.relativize(Path.of("/data/orders.csv"));
        } catch (IllegalArgumentException problem) {
            System.out.println("relativize needs two paths of the same kind");
        }

        System.out.println(Path.of("exports/./2026/../archive/old.csv").normalize() + " "
                + Path.of("../exports/../../orders.csv").normalize() + " " + Path.of("a/b/../..").normalize()
                .toString().isEmpty() + " " + Path.of("/a/../../b").normalize() + " "
                + Path.of("a/./b").equals(Path.of("a/b")) + " "
                + Path.of("a/./b").normalize().equals(Path.of("a/b")));

        Path missing = Path.of("no-such-folder/../no-such-file.txt");
        System.out.println(missing.toAbsolutePath().isAbsolute() + " " + missing.normalize() + " "
                + missing.toAbsolutePath().endsWith(missing));
        try {
            missing.toRealPath();
        } catch (NoSuchFileException problem) {
            System.out.println("toRealPath needs an existing file");
        }

        Path folder = Files.createTempDirectory("unit33-");
        Path real = folder.resolve("x/..").resolve("orders.csv");
        Files.createDirectory(folder.resolve("x"));
        Files.createFile(folder.resolve("orders.csv"));
        System.out.println(real.toRealPath().getFileName() + " " + real.toRealPath().equals(
                folder.toRealPath().resolve("orders.csv")));
        Files.delete(folder.resolve("orders.csv"));
        Files.delete(folder.resolve("x"));
        Files.delete(folder);
    }
}
