// expect: output
// > 12999
public class Trap06Fixed {
    static class Product {
        long cents;

        Product(long cents) {
            this.cents = cents;
        }

        Product(Product other) {
            this(other.cents);
        }
    }

    public static void main(String[] args) {
        Product original = new Product(12_999);
        Product discounted = new Product(original);
        discounted.cents = 9_999;
        System.out.println(original.cents);
    }
}
