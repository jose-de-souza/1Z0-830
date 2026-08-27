/** Shows private state flowing through a validating public behavior boundary. */
public class EncapsulationExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) {
		Temperature temperature = new Temperature();
		temperature.setCelsius(21); // Validation occurs before the state changes.
		System.out.println(temperature.celsius());
	}
	/** Stores only physically valid Celsius values. */
	static final class Temperature {
		private int celsius;
		void setCelsius(int value) { if (value < -273) throw new IllegalArgumentException("below absolute zero"); celsius = value; }
		int celsius() { return celsius; }
	}
}