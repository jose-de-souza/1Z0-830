package shop.web;

import shop.stock.api.Stock;

public class Main {
    public static void main(String[] args) {
        System.out.println(Stock.available("KB-21"));
    }
}
