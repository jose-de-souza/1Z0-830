import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Filters, transforms, and selects list data through one lazy stream pipeline.
 *
 * <p>Input integers flow from {@code values}, through an even-number filter,
 * through a squaring transformation, into an Optional, and finally to output.</p>
 */
public class StreamsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    /** Runs the pipeline and prints either its first result or a fallback value. */
    public static void main(String[] args) {
        // List.of creates an immutable source collection containing four Integer values.
        List<Integer> values = List.of(1, 2, 3, 4);

        // This declaration describes the pipeline. No list value is processed until findFirst runs.
        Optional<Integer> firstEvenSquare = values.stream()
                // filter keeps only inputs whose remainder after division by two is zero: 2 and 4.
                .filter(value -> value % 2 == 0)
                // map replaces each kept value: 2 becomes 4 and 4 becomes 16.
                .map(value -> value * value)
                // findFirst is terminal: it starts the pipeline and wraps the first mapped result, 4.
                .findFirst();

        // The Optional contains 4 here, so orElse returns 4 instead of the fallback -1.
        // println converts that chosen integer into console text.
        System.out.println(firstEvenSquare.orElse(-1));

        List<Integer> window = Stream.iterate(1, value -> value <= 8, value -> value + 1)
            .dropWhile(value -> value < 3)
            .takeWhile(value -> value < 7)
            .toList();
        List<Integer> expanded = window.stream().<Integer>mapMulti((value, output) -> {
            output.accept(value);
            if (value % 2 == 0) output.accept(-value);
        }).toList();
        long generated = Stream.generate(() -> "tick").limit(3).count();
        System.out.println("window=" + window + " expanded=" + expanded
            + " generated=" + generated);
    }
}