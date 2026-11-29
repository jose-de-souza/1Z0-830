// expect: does not compile
// message: Named is not a functional interface
// message: Marker is not a functional interface
// message: 2 errors
import java.util.function.Supplier;

public class Q03 {
    @FunctionalInterface
    interface Priced {
        int cents();

        boolean equals(Object other);
    }

    @FunctionalInterface
    interface Named extends Priced {
        String name();
    }

    @FunctionalInterface
    interface Marker {
        default int cents() {
            return 0;
        }
    }

    @FunctionalInterface
    interface Source<T> extends Supplier<T> {
        static <T> Source<T> of(T value) {
            return () -> value;
        }
    }

    @FunctionalInterface
    interface Offer extends Priced {
        @Override
        int cents();

        default String label() {
            return cents() + " cents";
        }
    }

    public static void main(String[] args) {
        Offer offer = () -> 500;
        System.out.println(offer.label() + " " + Source.of("KB").get());
    }
}
