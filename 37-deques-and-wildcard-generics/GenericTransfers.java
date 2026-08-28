import java.util.ArrayList;
import java.util.List;

/** Generic producer/consumer operations used by fulfillment reporting. */
public final class GenericTransfers {
    private GenericTransfers() {
    }

    public static <T> void copy(
            List<? extends T> source, List<? super T> destination) {
        destination.addAll(source);
    }

    public static double total(List<? extends Number> values) {
        double result = 0;
        for (Number value : values) {
            result += value.doubleValue();
        }
        return result;
    }

    public static <T extends Comparable<? super T>> T greatest(
            List<? extends T> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("values must not be empty");
        }
        T greatest = values.getFirst();
        for (T value : values) {
            if (value.compareTo(greatest) > 0) {
                greatest = value;
            }
        }
        return greatest;
    }

    @SafeVarargs
    public static <T> List<T> combine(List<? extends T>... sources) {
        List<T> result = new ArrayList<>();
        for (List<? extends T> source : sources) {
            result.addAll(source);
        }
        return List.copyOf(result);
    }
}