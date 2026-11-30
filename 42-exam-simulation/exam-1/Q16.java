// objective: Using Java I/O API
// key: A, C, D
// expect: output
// > true false true true false
import java.nio.file.Path;

public class Q16 {
    public static void main(String[] args) {
        Path file = Path.of("data/app.txt");
        boolean a = Path.of("/data/../logs/./app.txt").normalize().equals(Path.of("/logs/app.txt"));
        boolean b = Path.of("/data").resolve("/logs").equals(Path.of("/data/logs"));
        boolean c = Path.of("/data/a").relativize(Path.of("/data/b/c")).equals(Path.of("../b/c"));
        boolean d = file.getParent().getFileName().toString().equals("data");
        boolean e = file.getRoot() != null || file.startsWith("app.txt");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
