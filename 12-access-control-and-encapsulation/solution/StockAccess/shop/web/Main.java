package shop.web;

import shop.stock.Deliveries;
import shop.stock.Product;

public class Main {
    public static void main(String[] args) {
        Product keyboard = new Product("KB-21", 5);
        new Deliveries().deliver(keyboard, 3);
        System.out.println(keyboard.units());
        System.out.println(keyboard.reserve(6) + " " + keyboard.units());
        System.out.println(keyboard.reserve(4) + " " + keyboard.units());
    }
}
