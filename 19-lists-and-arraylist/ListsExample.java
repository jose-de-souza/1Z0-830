import java.util.ArrayList;
import java.util.List;
/** Builds a mutable list from immutable source values, then inserts and removes data. */
public class ListsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	public static void main(String[] args) {
		List<String> names = new ArrayList<>(List.of("Ada", "Lin"));
		names.add(1, "Sam"); // Insertion shifts later values to preserve list order.
		System.out.println(names.remove("Lin") + " " + names); // Removal result and remaining data flow to output.
	}
}