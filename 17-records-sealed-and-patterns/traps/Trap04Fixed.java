// expect: output
// > Money[cents=4500, currency=EUR]
public class Trap04Fixed {
    record Money(long cents, String currency) {
        Money(long cents) {
            this(cents, "EUR");
        }
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500));
    }
}
