// expect: output
// > true false false true moved
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q09 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path source = Files.createDirectory(root.resolve("source"));
            Files.writeString(source.resolve("a.txt"), "x");
            Path target = Files.copy(source, root.resolve("target"));
            Path moved = Files.move(source, root.resolve("moved"));
            System.out.println(Files.isDirectory(target) + " " + Files.exists(target.resolve("a.txt")) + " "
                    + Files.exists(source) + " " + Files.exists(moved.resolve("a.txt")) + " "
                    + root.relativize(moved));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
