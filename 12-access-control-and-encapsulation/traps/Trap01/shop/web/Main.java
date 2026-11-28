package shop.web;

import shop.stock.StockItem;

public class Main {
    public static void main(String[] args) {
        StockItem keyboard = new StockItem(5);
        keyboard.receive(3);
        System.out.println(keyboard.units());
    }
}
