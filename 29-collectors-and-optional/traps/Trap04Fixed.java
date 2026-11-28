// expect: output
// > KB-21 0
import java.util.Optional;

public class Trap04Fixed {
    static int reservations = 0;

    static String reserveNewSku() {
        reservations++;
        return "NEW-" + reservations;
    }

    public static void main(String[] args) {
        Optional<String> existing = Optional.of("KB-21");
        String sku = existing.orElseGet(() -> reserveNewSku());
        System.out.println(sku + " " + reservations);
    }
}
