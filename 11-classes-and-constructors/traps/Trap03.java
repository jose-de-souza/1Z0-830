// expect: does not compile
// message: call to this must be first statement in constructor
public class Trap03 {
    static class Product {
        String sku;
        int stock;

        Product(String sku) {
            stock = 1;
            this(sku, 0);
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
