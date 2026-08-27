/** Demonstrates numeric conversion, operator families, and evaluation order. */
public class OperatorsExample {
	private static int evaluations;

    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
	* was sent to another method.
     */
	public static void main(String[] args) {
		byte value = 10;
		// Arithmetic promotes byte to int before producing the result.
		int promoted = value + 1;
		int number = 257;
		// The explicit cast retains only the low eight bits of number.
		byte narrowed = (byte) number;
		int bits = 0b1010;
		System.out.println(promoted + " " + narrowed + " " + (number > 0));
		System.out.println("bitwise xor=" + (bits ^ 0b0110) + " complement=" + ~bits
				+ " left=" + (bits << 1) + " signed=" + (-8 >> 1)
				+ " unsigned=" + (-8 >>> 1));
		boolean skipped = false && evaluated();
		boolean eager = false & evaluated();
		String ternary = number > 300 ? "large" : number > 200 ? "medium" : "small";
		System.out.println("boolean skipped=" + skipped + " eager=" + eager
				+ " evaluations=" + evaluations + " ternary=" + ternary);
	}

	private static boolean evaluated() {
		evaluations++;
		return true;
	}
}