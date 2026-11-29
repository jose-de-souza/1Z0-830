// expect: output
// > true rule
public class Trap02Fixed {
    @FunctionalInterface
    interface Rule {
        boolean test(int cents);

        default String name() {
            return "rule";
        }
    }

    public static void main(String[] args) {
        Rule cheap = cents -> cents < 1000;
        System.out.println(cheap.test(500) + " " + cheap.name());
    }
}
