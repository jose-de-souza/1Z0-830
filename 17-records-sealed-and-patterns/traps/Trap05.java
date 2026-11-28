// expect: does not compile
// message: sealed, non-sealed or final modifiers expected
public class Trap05 {
    sealed interface Outcome permits Accepted, Rejected {
    }

    record Accepted(String orderId) implements Outcome {
    }

    static class Rejected implements Outcome {
    }

    public static void main(String[] args) {
        Outcome outcome = new Rejected();
        System.out.println(outcome instanceof Rejected);
    }
}
