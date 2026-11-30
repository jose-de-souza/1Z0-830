// objective: Using Java I/O API
// key: B
// expect: output
// > 5 2 archive y.txt false
import java.nio.file.Path;

public class Q44 {
    public static void main(String[] args) {
        Path path = Path.of("orders", "..", "archive", ".", "x.txt");
        Path clean = path.normalize();
        System.out.println(path.getNameCount() + " " + clean.getNameCount() + " " + clean.getName(0) + " "
                + clean.resolveSibling("y.txt").getFileName() + " " + clean.isAbsolute());
    }
}
