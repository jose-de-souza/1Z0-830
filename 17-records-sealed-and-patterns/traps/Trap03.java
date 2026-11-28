// expect: does not compile
// message: field declaration must be static
public class Trap03 {
    record Money(long cents, String currency) {
        private int scale = 2;
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500, "USD"));
    }
}
