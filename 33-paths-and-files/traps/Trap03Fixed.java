// expect: output
// > true
import java.nio.file.Path;

public class Trap03Fixed {
    public static void main(String[] args) {
        Path first = Path.of("exports/./2026/../2026/orders.csv");
        Path second = Path.of("exports/2026/orders.csv");
        System.out.println(first.normalize().equals(second));
    }
}
