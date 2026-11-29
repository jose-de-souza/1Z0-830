package shop.web;

import shop.stock.api.Stock;
import shop.stock.internal.Counter;

public class Main {
    public static void main(String[] args) {
        System.out.println(Stock.available("KB-21") + Counter.count("KB-21"));
    }
}
