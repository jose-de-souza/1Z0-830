package shop.web;

import shop.stock.Shelf;

public class Main {
    public static void main(String[] args) {
        Shelf first = Shelf.of(3);
        Shelf second = new Shelf(3);
        shop.stock.Audit.note("created");
        int size = first.size();
        System.out.println(size);
    }
}
