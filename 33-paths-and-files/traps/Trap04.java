// expect: throws java.nio.file.NoSuchFileException
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.nio.file.NoSuchFileException;

public class Trap04 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Files.createDirectory(root.resolve("archive/2026"));
            System.out.println(Files.isDirectory(root.resolve("archive/2026")));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
