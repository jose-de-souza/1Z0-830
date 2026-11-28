package shop.web;

import shop.stock.Restock;
import shop.stock.StockItem;

public class Main {
    public static void main(String[] args) {
        StockItem keyboard = new StockItem(5);
        new Restock().deliver(keyboard, 3);
        System.out.println(keyboard.units());
    }
}
