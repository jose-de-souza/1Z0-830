// expect: output
// > delayed by 30 minutes
public class Trap06Fixed {
    sealed interface Outcome permits Accepted, Rejected, Delayed {
    }

    record Accepted(String orderId) implements Outcome {
    }

    record Rejected(String reason) implements Outcome {
    }

    record Delayed(int minutes) implements Outcome {
    }

    static String format(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "accepted " + accepted.orderId();
            case Rejected rejected -> "rejected: " + rejected.reason();
            case Delayed delayed -> "delayed by " + delayed.minutes() + " minutes";
        };
    }

    public static void main(String[] args) {
        System.out.println(format(new Delayed(30)));
    }
}
