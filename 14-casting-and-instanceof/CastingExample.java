/** Narrows an Object safely with pattern matching before using String behavior. */
public class CastingExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	public static void main(String[] args) {
		Object value = "Java";
		// text exists only when the runtime object matches String.
		if (value instanceof String text) System.out.println(text.toUpperCase());
	}
}