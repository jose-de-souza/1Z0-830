import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
/** Sends list elements through a stream pipeline using method references. */
public class MethodReferencesExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	public static void main(String[] args) {
		// Source strings flow through uppercase mapping, then each result reaches println.
		List.of("java", "se").stream().map(String::toUpperCase).forEach(System.out::println);
        Function<String, Integer> staticReference = Integer::parseInt;
        Function<String, String> boundReference = "OCP "::concat;
        Function<String, String> unboundReference = String::toUpperCase;
        Supplier<ArrayList<String>> constructorReference = ArrayList::new;
        var values = constructorReference.get();
        values.add(boundReference.apply("21"));
        System.out.println("forms=" + staticReference.apply("21") + ","
                + unboundReference.apply("java") + "," + values);
	}
}