import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.stream.Stream;

/** Asks what a path refers to and reads the properties of a file. */
public class Attributes {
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
            Path folder = Files.createDirectory(root.resolve("pending"));
            Path file = Files.writeString(folder.resolve("O-1.csv"), "O-1,READY");
            Path missing = folder.resolve("O-9.csv");

            System.out.println("file:    " + Files.exists(file) + " " + Files.notExists(file) + " "
                    + Files.isRegularFile(file) + " " + Files.isDirectory(file) + " " + Files.isReadable(file) + " "
                    + Files.isSymbolicLink(file));
            System.out.println("folder:  " + Files.exists(folder) + " " + Files.isRegularFile(folder) + " "
                    + Files.isDirectory(folder));
            System.out.println("missing: " + Files.exists(missing) + " " + Files.notExists(missing) + " "
                    + Files.isRegularFile(missing) + " " + Files.isDirectory(missing));

            BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class);
            System.out.println(Files.size(file) + " " + attributes.size() + " " + attributes.isRegularFile() + " "
                    + attributes.isDirectory() + " " + (attributes.lastModifiedTime() != null) + " "
                    + Files.getLastModifiedTime(file).equals(attributes.lastModifiedTime()));

            Path sameFile = folder.resolve("../pending/./O-1.csv");
            System.out.println(file.equals(sameFile) + " " + Files.isSameFile(file, sameFile) + " "
                    + Files.isSameFile(missing, missing));
            try {
                Files.isSameFile(file, missing);
            } catch (NoSuchFileException problem) {
                System.out.println("isSameFile looks at the files, and one is missing");
            }
            try {
                Files.size(missing);
            } catch (NoSuchFileException problem) {
                System.out.println("size of a missing file throws");
            }
        } finally {
            deleteTree(root);
        }
    }
}
