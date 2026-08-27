/** Makes class initialization and per-object field initialization observable. */
public class StaticInitializationExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	// This initializer runs once when the class is initialized.
	private static final int BASE = initialize();
	// This initializer runs for each object and reads the already initialized static value.
	private final int id = BASE + 1;
	static int initialize() { System.out.println("static initialization"); return 40; }
	public static void main(String[] args) { System.out.println(new StaticInitializationExample().id); }
}