// expect: output
// > true true false true 5 false true true
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Q07 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path folder = Files.createDirectory(root.resolve("data"));
            Path file = Files.writeString(folder.resolve("a.txt"), "12345");
            Path other = folder.resolve("../data/a.txt");
            Path missing = folder.resolve("b.txt");
            System.out.println(Files.isRegularFile(file) + " " + Files.isDirectory(folder) + " "
                    + Files.isRegularFile(missing) + " " + Files.notExists(missing) + " " + Files.size(file) + " "
                    + file.equals(other) + " " + Files.isSameFile(file, other) + " "
                    + file.equals(other.normalize()));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
