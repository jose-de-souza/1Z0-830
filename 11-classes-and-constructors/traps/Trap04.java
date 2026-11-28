// expect: does not compile
// message: recursive constructor invocation
public class Trap04 {
    static class Product {
        String sku;

        Product() {
            this("NONE");
        }

        Product(String sku) {
            this();
            this.sku = sku;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product().sku);
    }
}
