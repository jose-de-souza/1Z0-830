// expect: output
// > KB-21
public class Trap02Fixed {
    static class Product {
        String sku;

        Product() {
            sku = "KB-21";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product().sku);
    }
}
