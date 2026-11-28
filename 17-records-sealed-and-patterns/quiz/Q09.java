// expect: does not compile
// message: the switch expression does not cover all possible input values
// message: 1 error
public class Q09 {
    sealed interface Outcome permits Accepted, Rejected, Review {
    }

    record Accepted() implements Outcome {
    }

    record Rejected() implements Outcome {
    }

    static non-sealed class Review implements Outcome {
    }

    static final class FraudReview extends Review {
    }

    static String label(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "accepted";
            case Rejected rejected -> "rejected";
            case FraudReview fraud -> "fraud review";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new FraudReview()));
    }
}
