// expect: throws java.lang.NullPointerException
// > not accepted
public class Trap08 {
    sealed interface Outcome permits Accepted, Rejected {
    }

    record Accepted(String orderId) implements Outcome {
    }

    record Rejected(String reason) implements Outcome {
    }

    static String format(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "accepted";
            default -> "not accepted";
        };
    }

    public static void main(String[] args) {
        System.out.println(format(new Rejected("stock")));
        System.out.println(format(null));
    }
}
