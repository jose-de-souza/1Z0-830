// expect: output
// > true
public class Trap05Fixed {
    sealed interface Outcome permits Accepted, Rejected {
    }

    record Accepted(String orderId) implements Outcome {
    }

    static final class Rejected implements Outcome {
    }

    public static void main(String[] args) {
        Outcome outcome = new Rejected();
        System.out.println(outcome instanceof Rejected);
    }
}
