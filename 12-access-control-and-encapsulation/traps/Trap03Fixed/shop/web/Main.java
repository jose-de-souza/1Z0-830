package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    Main(int units) {
        super(units);
    }

    void correct(Main other) {
        other.adjust(-1);
        adjust(-1);
    }

    public static void main(String[] args) {
        Main mine = new Main(5);
        Main yours = new Main(9);
        mine.correct(yours);
        System.out.println(mine.units() + " " + yours.units());
    }
}
