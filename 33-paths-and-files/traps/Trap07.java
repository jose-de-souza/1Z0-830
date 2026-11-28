// expect: output
// > exports
import java.nio.file.Path;

public class Trap07 {
    public static void main(String[] args) {
        Path folder = Path.of("exports");
        folder.resolve("2026");
        folder.normalize();
        System.out.println(folder);
    }
}
