// expect: output
// > pending/O-400.csv O-400.csv 2 ../archive/2026
// > [O-400,READY, O-400,SHIPPED] 26
// > [archive/2026/O-400.csv, archive/2026/O-401.csv, pending/O-400.csv] false true archive/2026
// > [archive, pending] true false
// > false false [archive/2026/O-400.csv, archive/2026/O-401.csv]
// > true
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class ExportFolder {
    static List<String> csvFiles(Path root) throws IOException {
        try (Stream<Path> paths = Files.find(root, Integer.MAX_VALUE,
                (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".csv"))) {
            return paths.map(path -> root.relativize(path).toString()).sorted().toList();
        }
    }

    static void deleteTree(Path root) throws IOException {
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("export-");
        try {
            Path pending = Files.createDirectory(root.resolve("pending"));
            Path archive = Files.createDirectories(root.resolve("archive/2026"));
            Path first = Files.writeString(pending.resolve("O-400.csv"), "O-400,READY\n");
            Path second = Files.writeString(pending.resolve("O-401.csv"), "O-401,HOLD\n");
            System.out.println(root.relativize(first) + " " + first.getFileName() + " "
                    + root.relativize(first).getNameCount() + " " + pending.relativize(archive));

            Files.writeString(first, "O-400,SHIPPED\n", StandardOpenOption.APPEND);
            System.out.println(Files.readAllLines(first) + " " + Files.size(first));

            Path copy = Files.copy(first, archive.resolve("O-400.csv"));
            Path moved = Files.move(second, archive.resolve(second.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            System.out.println(csvFiles(root) + " " + Files.exists(second) + " " + Files.isSameFile(copy,
                    pending.resolve("../archive/2026/O-400.csv")) + " " + root.relativize(moved).getParent());

            try (Stream<Path> entries = Files.list(root)) {
                System.out.println(entries.map(path -> path.getFileName().toString()).sorted().toList() + " "
                        + Files.isDirectory(archive) + " " + Files.isRegularFile(archive));
            }
            Files.delete(first);
            Files.delete(pending);
            System.out.println(Files.exists(pending) + " " + Files.deleteIfExists(pending) + " " + csvFiles(root));
        } finally {
            deleteTree(root);
        }
        System.out.println(Files.notExists(root));
    }
}
