// expect: does not compile
// message: Unexpected @FunctionalInterface annotation
// message: multiple non-overriding abstract methods found in interface Rule
public class Trap02 {
    @FunctionalInterface
    interface Rule {
        boolean test(int cents);

        String name();
    }

    public static void main(String[] args) {
        Rule cheap = cents -> cents < 1000;
        System.out.println(cheap.test(500));
    }
}
