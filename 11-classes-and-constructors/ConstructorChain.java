/** Shows overloaded constructors that hand over to one another with this(...). */
public class ConstructorChain {
    static class Product {
        final String sku;
        final long cents;
        int stock;

        Product(String sku) {
            this(sku, 0);
            System.out.println("1 argument done");
        }

        Product(String sku, long cents) {
            this(sku, cents, 0);
            System.out.println("2 arguments done");
        }

        Product(String sku, long cents, int stock) {
            this.sku = sku;
            this.cents = cents;
            this.stock = stock;
            System.out.println("3 arguments done");
        }

        String describe() {
            return sku + " " + cents + " " + stock;
        }
    }

    public static void main(String[] args) {
        Product sample = new Product("KB-21");
        System.out.println(sample.describe());
        System.out.println(new Product("MS-10", 4_999, 8).describe());
    }
}
