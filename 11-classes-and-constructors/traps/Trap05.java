// expect: does not compile
// message: cannot reference defaultStock before supertype constructor has been called
public class Trap05 {
    static class Product {
        int defaultStock = 10;
        int stock;

        Product() {
            this(defaultStock);
        }

        Product(int stock) {
            this.stock = stock;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Product().stock);
    }
}
