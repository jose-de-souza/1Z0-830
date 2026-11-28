package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    int sum() {
        int total = a;
        total += b;
        total += c;
        total += d;
        return total;
    }

    public static void main(String[] args) {
        System.out.println(new Main().sum());
    }
}
