/** Shows the scopes of inferred locals, loop locals, and block locals. */
public class ScopeVarExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	public static void main(String[] args) {
		var message = "local inference"; // Inferred once as String.
		for (var index = 0; index < 2; index++) { // Inferred once as int.
			String visibleOnlyHere = message + index;
			System.out.println(visibleOnlyHere); // The block-local value leaves as output.
		}
	}
}