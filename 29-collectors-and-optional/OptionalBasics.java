import java.util.NoSuchElementException;
import java.util.Optional;

/** Creates Optional objects and takes their values out in every available way. */
public class OptionalBasics {
    static String fallback() {
        System.out.print("[fallback computed] ");
        return "NONE";
    }

    public static void main(String[] args) {
        Optional<String> full = Optional.of("KB-21");
        Optional<String> empty = Optional.empty();
        Optional<String> fromNull = Optional.ofNullable(null);
        Optional<String> fromValue = Optional.ofNullable("MS-10");
        System.out.println(full + " " + empty + " " + fromNull + " " + fromValue);
        System.out.println(full.isPresent() + " " + full.isEmpty() + " " + empty.isPresent() + " "
                + empty.isEmpty() + " " + empty.equals(fromNull) + " " + full.equals(Optional.of("KB-21")));

        System.out.println(full.get() + " " + full.orElseThrow() + " " + full.orElse("NONE") + " "
                + empty.orElse("NONE") + " " + empty.orElse(null));

        System.out.println(full.orElse(fallback()));
        System.out.println(full.orElseGet(() -> fallback()));
        System.out.println(empty.orElseGet(() -> fallback()));

        full.ifPresent(value -> System.out.println("present: " + value));
        empty.ifPresent(value -> System.out.println("never printed"));
        empty.ifPresentOrElse(value -> System.out.println("never printed"),
                () -> System.out.println("nothing there"));

        try {
            empty.get();
        } catch (NoSuchElementException problem) {
            System.out.println("get: " + problem.getMessage());
        }
        try {
            empty.orElseThrow(() -> new IllegalStateException("no sku"));
        } catch (IllegalStateException problem) {
            System.out.println("orElseThrow: " + problem.getMessage());
        }
        try {
            Optional.of(null);
        } catch (NullPointerException problem) {
            System.out.println("Optional.of rejects null");
        }
    }
}
