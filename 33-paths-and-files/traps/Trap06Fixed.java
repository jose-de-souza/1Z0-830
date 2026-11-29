// expect: output
// > false
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Trap06Fixed {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path archive = Files.createDirectory(root.resolve("archive"));
            Path order = Files.writeString(archive.resolve("order.csv"), "x");
            Files.delete(order);
            Files.delete(archive);
            System.out.println(Files.exists(archive));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
