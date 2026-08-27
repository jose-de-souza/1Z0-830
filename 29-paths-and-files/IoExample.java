import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileVisitResult;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Demonstrates common NIO.2 path, file, attribute, and traversal operations. */
public class IoExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) throws IOException {
        Path directory = Files.createTempDirectory("beginner-java-");
        try {
            Path first = Files.writeString(directory.resolve("first.txt"), "Java 21",
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Path nested = Files.createDirectory(directory.resolve("nested"));
            Files.writeString(nested.resolve("second.txt"), "NIO.2");
            Path copied = Files.copy(first, directory.resolve("copied.txt"),
                StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
            Path archive = Files.createDirectory(directory.resolve("archive"));
            Path moved = Files.move(first, archive.resolve("moved.txt"),
                StandardCopyOption.REPLACE_EXISTING);

            Path resolved = directory.resolve("nested").resolve("second.txt");
            System.out.println("resolved=" + directory.relativize(resolved));

            try (var entries = Files.list(directory)) {
            System.out.println("list=" + entries.map(path -> path.getFileName().toString())
                .sorted().toList());
            }

            try (var matches = Files.find(directory, 3,
                (path, attributes) -> attributes.isRegularFile()
                    && path.getFileName().toString().endsWith(".txt"))) {
            System.out.println("find=" + matches.map(directory::relativize)
                .map(Path::toString).sorted().toList());
            }

            BasicFileAttributes attributes = Files.readAttributes(copied,
                BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            System.out.println("copied=" + Files.readString(copied)
                + " size=" + attributes.size()
                + " regular=" + attributes.isRegularFile());
            System.out.println("moved=" + directory.relativize(moved)
                + " originalExists=" + Files.exists(first, LinkOption.NOFOLLOW_LINKS));

            List<String> visits = new ArrayList<>();
            Files.walkFileTree(directory, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult preVisitDirectory(Path path, BasicFileAttributes attrs) {
                    visits.add("pre:" + directory.relativize(path));
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {
                    visits.add("file:" + directory.relativize(path));
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path path, IOException failure) {
                    visits.add("post:" + directory.relativize(path));
                    return FileVisitResult.CONTINUE;
                }
            });
            System.out.println("visitor=" + visits);
        } finally { // Cleanup executes whether reading succeeded or failed.
            try (var paths = Files.walk(directory)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }
}