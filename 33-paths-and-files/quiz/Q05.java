// expect: output
// > 1:a.txt 2:FileAlreadyExistsException 3:NoSuchFileException 4:y 5:false 6:FileAlreadyExistsException 7:a.txt false
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import java.nio.file.FileSystemException;

public class Q05 {
    public static void main(String[] args) throws IOException {
        Path root = Files.createTempDirectory("unit33-");
        try {
            Path file = root.resolve("a.txt");
            Path folder = root.resolve("x/y");
            for (int attempt = 1; attempt <= 7; attempt++) {
                try {
                    Object result = switch (attempt) {
                        case 1 -> Files.createFile(file).getFileName();
                        case 2 -> Files.createFile(file).getFileName();
                        case 3 -> Files.createDirectory(folder).getFileName();
                        case 4 -> Files.createDirectories(folder).getFileName();
                        case 5 -> Files.deleteIfExists(root.resolve("b.txt"));
                        case 6 -> Files.copy(file, folder).getFileName();
                        default -> Files.move(file, folder.resolve("a.txt")).getFileName();
                    };
                    System.out.print(attempt + ":" + result + " ");
                } catch (FileSystemException problem) {
                    System.out.print(attempt + ":" + problem.getClass().getSimpleName() + " ");
                }
            }
            System.out.println(Files.exists(file));
        } finally {
            try (Stream<Path> paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
