// expect: does not compile
// message: constructor Product in class Product cannot be applied to given types
public class Trap01 {
    static class Product {
        String sku;

        Product(String sku) {
            this.sku = sku;
        }
    }

    public static void main(String[] args) {
        Product product = new Product();
        System.out.println(product.sku);
    }
}
