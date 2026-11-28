// expect: output
// > 4500
public class Trap01Fixed {
    record Money(long cents, String currency) {
    }

    public static void main(String[] args) {
        Money price = new Money(4_500, "USD");
        System.out.println(price.cents());
    }
}
