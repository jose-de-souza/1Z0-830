// expect: does not compile
// message: variable sku might not have been initialized
// message: 1 error
public class Q07 {
    static class Item {
        static final int MAX;
        final String sku;
        final int units = 1;
        final long price;

        static {
            MAX = 99;
        }

        {
            price = 500;
        }

        Item(String sku) {
            this.sku = sku;
        }

        Item(int count) {
        }
    }

    public static void main(String[] args) {
        System.out.println(new Item("KB").sku + " " + Item.MAX);
    }
}
