// expect: does not compile
// message: incompatible types: inference variable U has incompatible bounds
import java.util.Optional;

public class Trap07 {
    static Optional<String> zoneOf(String sku) {
        return sku.startsWith("KB") ? Optional.of("A") : Optional.empty();
    }

    public static void main(String[] args) {
        Optional<String> sku = Optional.of("KB-21");
        Optional<String> zone = sku.map(code -> zoneOf(code));
        System.out.println(zone.orElse("none"));
    }
}
