import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Reads and writes whole files with one call each. */
public class ReadWrite {
    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path file = root.resolve("orders.csv");
            Files.writeString(file, "O-1,READY\nO-2,HOLD\n");
            String text = Files.readString(file);
            List<String> lines = Files.readAllLines(file);
            System.out.println(text.length() + " " + lines + " " + lines.size() + " " + Files.size(file));

            Files.writeString(file, "O-3,NEW\n");
            System.out.println(Files.readAllLines(file));
            Files.writeString(file, "O-4,NEW\n", StandardOpenOption.APPEND);
            Files.write(file, List.of("O-5,NEW", "O-6,HOLD"), StandardOpenOption.APPEND);
            System.out.println(Files.readAllLines(file));

            try (Stream<String> stream = Files.lines(file)) {
                System.out.println(stream.filter(line -> line.endsWith("NEW")).count());
            }

            try {
                Files.writeString(file, "x", StandardOpenOption.CREATE_NEW);
            } catch (FileAlreadyExistsException problem) {
                System.out.println("CREATE_NEW: the file exists");
            }
            try {
                Files.writeString(root.resolve("other.csv"), "x", StandardOpenOption.APPEND);
            } catch (NoSuchFileException problem) {
                System.out.println("APPEND alone does not create a file");
            }
            try {
                Files.readString(root.resolve("missing.csv"));
            } catch (NoSuchFileException problem) {
                System.out.println("reading a missing file throws");
            }

            byte[] bytes = Files.readAllBytes(file);
            Files.write(root.resolve("copy.csv"), bytes);
            System.out.println(bytes.length + " " + Files.mismatch(file, root.resolve("copy.csv")));
        } finally {
            deleteTree(root);
        }
    }
}
