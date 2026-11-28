// expect: throws java.nio.file.FileAlreadyExistsException
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class Trap05 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path order = Files.writeString(root.resolve("order.csv"), "new");
            Path backup = Files.writeString(root.resolve("backup.csv"), "old");
            Files.copy(order, backup);
            System.out.println(Files.readString(backup));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
