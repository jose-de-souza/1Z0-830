// expect: output
// > I C B A basic 11
public class Q01 {
    static class Product {
        String name = "none";
        int stock;

        Product() {
            this("basic");
            System.out.print("A ");
        }

        Product(String name) {
            this(name, 1);
            System.out.print("B ");
        }

        Product(String name, int stock) {
            this.name = name;
            this.stock += stock;
            System.out.print("C ");
        }

        {
            stock = 10;
            System.out.print("I ");
        }
    }

    public static void main(String[] args) {
        Product product = new Product();
        System.out.println(product.name + " " + product.stock);
    }
}
