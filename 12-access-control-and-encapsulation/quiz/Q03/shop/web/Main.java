package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    int test(StockItem plain, Main web) {
        int first = b;
        int second = this.b;
        int third = web.b;
        int fourth = plain.b;
        return first + second + third + fourth;
    }

    public static void main(String[] args) {
        System.out.println(new Main().test(new StockItem(), new Main()));
    }
}
