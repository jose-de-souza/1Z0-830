// expect: output
// > exports/2026
import java.nio.file.Path;

public class Trap07Fixed {
    public static void main(String[] args) {
        Path folder = Path.of("exports");
        folder = folder.resolve("2026");
        System.out.println(folder);
    }
}
