// expect: output
// > orders.csv
import java.nio.file.Path;

public class Trap02Fixed {
    public static void main(String[] args) {
        Path folder = Path.of("/data/exports/2026");
        Path absolute = Path.of("/data/exports/2026/orders.csv");
        System.out.println(folder.relativize(absolute));
    }
}
