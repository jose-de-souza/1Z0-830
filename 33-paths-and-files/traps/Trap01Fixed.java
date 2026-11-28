// expect: output
// > exports/2026/orders.csv
import java.nio.file.Path;

public class Trap01Fixed {
    public static void main(String[] args) {
        Path exports = Path.of("exports/2026");
        System.out.println(exports.resolve("orders.csv"));
    }
}
