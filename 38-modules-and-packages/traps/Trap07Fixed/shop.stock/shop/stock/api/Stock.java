package shop.stock.api;

public class Stock {
    private Stock() {
    }

    public static void main(String[] args) {
        System.out.println(available("KB-21"));
    }

    public static int available(String sku) {
        return sku.length();
    }
}
