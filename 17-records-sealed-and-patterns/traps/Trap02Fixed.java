// expect: output
// > Money[cents=4500, currency=USD]
public class Trap02Fixed {
    record Money(long cents, String currency) {
        Money {
            currency = currency.toUpperCase();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500, "usd"));
    }
}
