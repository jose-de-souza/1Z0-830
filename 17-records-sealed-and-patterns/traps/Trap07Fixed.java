// expect: output
// > a large amount
public class Trap07Fixed {
    record Money(long cents, String currency) {
    }

    static String label(Object value) {
        return switch (value) {
            case Money(long cents, String currency) when cents >= 10_000 -> "a large amount";
            case Money money -> "an amount";
            default -> "something else";
        };
    }

    public static void main(String[] args) {
        System.out.println(label(new Money(18_900, "EUR")));
    }
}
