// expect: output
// > Money[cents=4500, currency=USD] scale 2
public class Trap03Fixed {
    record Money(long cents, String currency) {
        private static final int SCALE = 2;
    }

    public static void main(String[] args) {
        System.out.println(new Money(4_500, "USD") + " scale " + Money.SCALE);
    }
}
