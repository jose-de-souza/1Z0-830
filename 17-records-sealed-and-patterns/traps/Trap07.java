// expect: does not compile
// message: this case label is dominated by a preceding case label
public class Trap07 {
    record Money(long cents, String currency) {
    }

    static String label(Object value) {
        return switch (value) {
            case Money money -> "an amount";
            case Money(long cents, String currency) when cents >= 10_000 -> "a large amount";
            default -> "something else";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new Money(18_900, "EUR")));
    }
}
