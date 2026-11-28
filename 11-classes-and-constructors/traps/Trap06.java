// expect: output
// > 9999
public class Trap06 {
    static class Product {
        long cents;

        Product(long cents) {
            this.cents = cents;
        }
    }

    public static void main(String[] args) {
        Product original = new Product(12_999);
        Product discounted = original;
        discounted.cents = 9_999;
        System.out.println(original.cents);
    }
}
