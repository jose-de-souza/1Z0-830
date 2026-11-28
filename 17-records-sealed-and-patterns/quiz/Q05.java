// expect: throws java.lang.NullPointerException
// > other
public class Q05 {
    sealed interface Outcome permits Accepted, Rejected {
    }

    record Accepted() implements Outcome {
    }

    record Rejected() implements Outcome {
    }

    static String label(Outcome outcome) {
        return switch (outcome) {
            case Accepted accepted -> "ok";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new Rejected()));
        System.out.println(label(null));
        System.out.println("end");
    }
}
