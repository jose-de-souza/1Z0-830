import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

/** Creates, copies, moves and deletes files and folders in a temporary folder. */
public class FileOperations {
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
            Path pending = Files.createDirectory(root.resolve("pending"));
            Path deep = Files.createDirectories(root.resolve("archive/2026/q1"));
            Path order = Files.createFile(pending.resolve("O-1.csv"));
            System.out.println(root.relativize(pending) + " " + root.relativize(deep) + " "
                    + root.relativize(order) + " " + Files.createDirectories(deep).equals(deep));

            try {
                Files.createFile(order);
            } catch (FileAlreadyExistsException problem) {
                System.out.println("createFile: the file exists");
            }
            try {
                Files.createDirectory(root.resolve("a/b"));
            } catch (NoSuchFileException problem) {
                System.out.println("createDirectory: the parent is missing");
            }

            Files.writeString(order, "O-1,READY");
            Path copy = Files.copy(order, deep.resolve("O-1-copy.csv"));
            System.out.println(root.relativize(copy) + " " + Files.readString(copy) + " " + Files.exists(order));
            try {
                Files.copy(order, copy);
            } catch (FileAlreadyExistsException problem) {
                System.out.println("copy: the target exists");
            }
            Files.writeString(order, "O-1,SHIPPED");
            Files.copy(order, copy, StandardCopyOption.REPLACE_EXISTING);
            System.out.println(Files.readString(copy));

            Path moved = Files.move(order, deep.resolve("O-1.csv"));
            System.out.println(root.relativize(moved) + " " + Files.exists(order) + " " + Files.exists(moved));

            Path copiedFolder = Files.copy(root.resolve("archive"), root.resolve("archive-copy"));
            System.out.println(Files.isDirectory(copiedFolder) + " " + Files.exists(copiedFolder.resolve("2026")));

            try {
                Files.delete(root.resolve("archive"));
            } catch (DirectoryNotEmptyException problem) {
                System.out.println("delete: the folder is not empty");
            }
            try {
                Files.delete(order);
            } catch (NoSuchFileException problem) {
                System.out.println("delete: no such file");
            }
            System.out.println(Files.deleteIfExists(order) + " " + Files.deleteIfExists(moved) + " "
                    + Files.exists(moved));
        } finally {
            deleteTree(root);
        }
    }
}
