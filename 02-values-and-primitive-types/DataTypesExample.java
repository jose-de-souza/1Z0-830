/** Demonstrates primitive values, an inferred local, and formatting their derived output. */
public class DataTypesExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        // Source values enter as primitive locals.
        int whole = 7;
        double quotient = whole / 2.0;
        char initial = 'J';
        boolean ready = whole > 0 && initial == 'J';
        var message = "Java " + 21;
        int binary = 0b1010;
        int octal = 012;
        int hexadecimal = 0xA;
        long grouped = 1_000_000L;

        // Data flow: the values above become formatting arguments and one output line.
        System.out.printf("%s: %d / 2 = %.1f, ready=%b%n", message, whole, quotient, ready);
        System.out.println("radix values=" + binary + "," + octal + "," + hexadecimal
            + " grouped=" + grouped);
    }
}
