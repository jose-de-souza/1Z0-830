// expect: output
// > SM-01 | Unnamed | 0 | 0
// > KB-21 | Keyboard | 12999 | 7
// > KB-21 | Keyboard | 12999 | 14
// > true false
/** Model solution of the practice lab. */
public class ProductCatalog {
    static class Product {
        static final String DEFAULT_NAME = "Unnamed";
        private final String sku;
        private final String name;
        private final long cents;
        private int stock;

        Product(String sku) {
            this(sku, DEFAULT_NAME, 0);
        }

        Product(String sku, String name, long cents) {
            this(sku, name, cents, 0);
        }

        Product(String sku, String name, long cents, int stock) {
            if (sku == null || sku.isBlank() || cents < 0 || stock < 0) {
                throw new IllegalArgumentException("invalid product");
            }
            this.sku = sku;
            this.name = name;
            this.cents = cents;
            this.stock = stock;
        }

        Product(Product other) {
            this(other.sku, other.name, other.cents, other.stock);
        }

        Product receive(int quantity) {
            stock += quantity;
            return this;
        }

        String describe() {
            return sku + " | " + name + " | " + cents + " | " + stock;
        }
    }

    public static void main(String[] args) {
        Product sample = new Product("SM-01");
        Product keyboard = new Product("KB-21", "Keyboard", 12_999, 4);
        Product alias = keyboard;
        Product copy = new Product(keyboard);

        alias.receive(2).receive(1);
        copy.receive(10);

        System.out.println(sample.describe());
        System.out.println(keyboard.describe());
        System.out.println(copy.describe());
        System.out.println((alias == keyboard) + " " + (copy == keyboard));
    }
}
