// expect: throws java.lang.IllegalArgumentException
import java.nio.file.Path;

public class Trap02 {
    public static void main(String[] args) {
        Path relative = Path.of("exports/2026");
        Path absolute = Path.of("/data/exports/2026/orders.csv");
        System.out.println(relative.relativize(absolute));
    }
}
