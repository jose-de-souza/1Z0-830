// expect: output
// > [c, d, e, f] 8 2
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class Q06 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path file = root.resolve("log.txt");
            Files.writeString(file, "a\nb\n");
            Files.writeString(file, "c\n");
            Files.writeString(file, "d\n", StandardOpenOption.APPEND);
            Files.write(file, List.of("e", "f"), StandardOpenOption.APPEND);
            long withF;
            try (Stream<String> lines = Files.lines(file)) {
                withF = lines.filter(line -> line.compareTo("d") > 0).count();
            }
            System.out.println(Files.readAllLines(file) + " " + Files.readString(file).length() + " " + withF);
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
