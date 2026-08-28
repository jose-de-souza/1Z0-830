import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Manages order export files with NIO.2 path and traversal APIs. */
public final class OrderExportFileService {
    public ExportWorkspace createWorkspace() throws IOException {
        Path root = Files.createTempDirectory("order-export-");
        Path pending = Files.createDirectory(root.resolve("pending"));
        Path archive = Files.createDirectory(root.resolve("archive"));
        Path ignored = Files.createDirectory(root.resolve("ignored"));
        return new ExportWorkspace(root, pending, archive, ignored);
    }

    public Path writePending(ExportWorkspace workspace, String fileName, String content)
            throws IOException {
        return Files.writeString(
                workspace.pending().resolve(fileName),
                content,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }

    public Path copyToArchive(ExportWorkspace workspace, Path source, String fileName)
            throws IOException {
        return Files.copy(
                source,
                workspace.archive().resolve(fileName),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.COPY_ATTRIBUTES);
    }

    public Path moveToArchive(ExportWorkspace workspace, Path source) throws IOException {
        return Files.move(
                source,
                workspace.archive().resolve(source.getFileName()),
                StandardCopyOption.REPLACE_EXISTING);
    }

    public List<String> listRoot(ExportWorkspace workspace) throws IOException {
        try (var paths = Files.list(workspace.root())) {
            return paths.map(path -> path.getFileName().toString())
                    .sorted()
                    .toList();
        }
    }

    public List<String> findCsvFiles(ExportWorkspace workspace, int maximumDepth)
            throws IOException {
        try (var paths = Files.find(
                workspace.root(),
                maximumDepth,
                (path, attributes) -> attributes.isRegularFile()
                        && path.getFileName().toString().endsWith(".csv"))) {
            return paths.map(workspace.root()::relativize)
                    .map(OrderExportFileService::portable)
                    .sorted()
                    .toList();
        }
    }

    public BasicFileAttributes attributes(Path path) throws IOException {
        return Files.readAttributes(
                path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
    }

    public VisitSummary summarizeWithoutIgnored(ExportWorkspace workspace) throws IOException {
        var directories = new ArrayList<String>();
        var files = new ArrayList<String>();
        Files.walkFileTree(workspace.root(), new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attrs) {
                String relative = portable(workspace.root().relativize(directory));
                directories.add(relative.isEmpty() ? "." : relative);
                if (directory.equals(workspace.ignored())) {
                    return FileVisitResult.SKIP_SUBTREE;
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                files.add(portable(workspace.root().relativize(file)));
                return FileVisitResult.CONTINUE;
            }
        });
        directories.sort(Comparator.naturalOrder());
        files.sort(Comparator.naturalOrder());
        return new VisitSummary(List.copyOf(directories), List.copyOf(files));
    }

    public void deleteTree(Path root) throws IOException {
        if (Files.notExists(root)) {
            return;
        }
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs)
                    throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException failure)
                    throws IOException {
                if (failure != null) {
                    throw failure;
                }
                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static String portable(Path path) {
        return path.toString().replace('\\', '/');
    }

    public record VisitSummary(List<String> directories, List<String> files) {
    }
}