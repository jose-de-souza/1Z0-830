// expect: output
// > null
public class Trap02 {
    static class Product {
        String sku;

        void Product() {
            sku = "KB-21";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product().sku);
    }
}
