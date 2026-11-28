// expect: does not compile
// message: cannot assign a value to final variable currency
public class Trap02 {
    record Money(long cents, String currency) {
        Money {
            this.currency = currency.toUpperCase();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500, "usd"));
    }
}
