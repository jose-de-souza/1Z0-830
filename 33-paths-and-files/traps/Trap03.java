// expect: output
// > false
import java.nio.file.Path;

public class Trap03 {
    public static void main(String[] args) {
        Path first = Path.of("exports/./2026/../2026/orders.csv");
        Path second = Path.of("exports/2026/orders.csv");
        System.out.println(first.equals(second));
    }
}
