// expect: does not compile
// message: cannot find symbol
// message: method getCents()
public class Trap01 {
    record Money(long cents, String currency) {
    }

    public static void main(String[] args) {
        Money price = new Money(4_500, "USD");
        System.out.println(price.getCents());
    }
}
