// expect: output
// > 1
public class Trap03Fixed {
    static class Product {
        String sku;
        int stock;

        Product(String sku) {
            this(sku, 0);
            stock = 1;
        }

        Product(String sku, int stock) {
            this.sku = sku;
            this.stock = stock;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product("KB-21").stock);
    }
}
