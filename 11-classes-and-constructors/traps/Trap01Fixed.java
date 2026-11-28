// expect: output
// > NONE
public class Trap01Fixed {
    static class Product {
        String sku;

        Product() {
            this("NONE");
        }

        Product(String sku) {
            this.sku = sku;
        }
    }

    public static void main(String[] args) {
        Product product = new Product();
        System.out.println(product.sku);
    }
}
