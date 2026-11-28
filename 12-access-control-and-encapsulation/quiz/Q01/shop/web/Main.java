package shop.web;

import shop.stock.StockItem;

public class Main {
    public static void main(String[] args) {
        StockItem item = new StockItem();
        int total = item.a;
        total += item.b;
        total += item.c;
        total += item.d;
        System.out.println(total);
    }
}
