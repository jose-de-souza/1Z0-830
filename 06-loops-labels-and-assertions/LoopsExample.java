/** Demonstrates nested-loop control with a label and a development assertion. */
public class LoopsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) {
		int total = 0;
		// A labeled continue skips the rest of row two when column reaches two.
		outer: for (int row = 1; row <= 3; row++) {
			for (int column = 1; column <= 3; column++) {
				if (row == 2 && column == 2) continue outer;
				total++;
			}
		}
		// This check runs only when assertions are enabled.
		assert total > 0;
		System.out.println(total);
	}
}