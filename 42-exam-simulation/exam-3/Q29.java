// objective: Using Java I/O API
// key: A, B, D
// expect: output
// > true true false true false
import java.nio.file.Files;
import java.nio.file.Path;

public class Q29 {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("exam");
        Path empty = Files.createFile(folder.resolve("empty.txt"));
        boolean a = Files.isDirectory(folder) && !Files.isDirectory(empty);
        boolean b = Files.size(empty) == 0;
        boolean c = Files.exists(folder.resolve("none.txt"));
        boolean d = Files.readString(empty).isEmpty() && Files.readAllLines(empty).isEmpty();
        boolean e = Files.isRegularFile(folder) || Files.notExists(empty);
        Files.delete(empty);
        Files.delete(folder);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
