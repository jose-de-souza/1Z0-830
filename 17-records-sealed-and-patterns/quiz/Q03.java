// expect: does not compile
// message: cannot inherit from final Accepted
// message: not listed in its 'permits' clause
// message: 2 errors
public class Q03 {
    sealed interface Outcome permits Accepted, Rejected, Review {
    }

    record Accepted() implements Outcome {
    }

    static final class Rejected implements Outcome {
    }

    static non-sealed class Review implements Outcome {
    }

    static class FraudReview extends Review {
    }

    static final class Late implements Outcome {
    }

    static final class Paused extends Accepted {
    }

    public static void main(String[] args) {
        Outcome outcome = new FraudReview();
        System.out.println(outcome instanceof Review);
    }
}
