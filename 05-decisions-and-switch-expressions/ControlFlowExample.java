/** Routes a day through a switch expression, then sums selected loop values. */
public class ControlFlowExample {
    enum Status { READY, WAITING }

    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        int day = 6;
        // Execution selects exactly one switch rule and assigns its yielded text.
        String kind = switch (day) {
            case 1, 2, 3, 4, 5 -> "weekday";
            case 6, 7 -> "weekend";
            default -> throw new IllegalArgumentException("Invalid day: " + day);
        };
        String action = switch (Status.READY) {
            case READY -> "run";
            case WAITING -> "pause";
        };
        int total = 0;
        // Data flow: only values other than three reach the accumulator.
        for (int number = 1; number <= 4; number++) {
            if (number == 3) continue;
            total += number;
        }
        System.out.println(kind + ": " + total + " action=" + action);
    }
}