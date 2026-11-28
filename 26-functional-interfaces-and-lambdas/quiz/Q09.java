// expect: output
// > outer inner
import java.util.function.Supplier;

public class Q09 {
    private final String name = "outer";

    @Override
    public String toString() {
        return name;
    }

    Supplier<String> asLambda() {
        return () -> this.toString();
    }

    Supplier<String> asAnonymousClass() {
        return new Supplier<String>() {
            @Override
            public String get() {
                return this.toString();
            }

            @Override
            public String toString() {
                return "inner";
            }
        };
    }

    public static void main(String[] args) {
        Q09 quiz = new Q09();
        System.out.println(quiz.asLambda().get() + " " + quiz.asAnonymousClass().get());
    }
}
