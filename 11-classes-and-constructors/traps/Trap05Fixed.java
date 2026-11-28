// expect: output
// > 10
public class Trap05Fixed {
    static class Product {
        static final int DEFAULT_STOCK = 10;
        int stock;

        Product() {
            this(DEFAULT_STOCK);
        }

        Product(int stock) {
            this.stock = stock;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product().stock);
    }
}
