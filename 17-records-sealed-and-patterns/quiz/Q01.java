// expect: output
// > Money[cents=500, currency=EUR] true false
public class Q01 {
    record Money(long cents, String currency) {
        Money {
            currency = currency.toUpperCase();
        }

        Money(long cents) {
            this(cents, "eur");
        }
    }

    public static void main(String[] args) {
        Money first = new Money(500);
        Money second = new Money(500, "EUR");
        System.out.println(first + " " + first.equals(second) + " " + (first == second));
    }
}
