// expect: output
// > A
import java.util.Optional;

public class Trap07Fixed {
    static Optional<String> zoneOf(String sku) {
        return sku.startsWith("KB") ? Optional.of("A") : Optional.empty();
    }

    public static void main(String[] args) {
        Optional<String> sku = Optional.of("KB-21");
        Optional<String> zone = sku.flatMap(code -> zoneOf(code));
        System.out.println(zone.orElse("none"));
    }
}
