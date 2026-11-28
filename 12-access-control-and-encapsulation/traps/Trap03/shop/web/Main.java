package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    Main(int units) {
        super(units);
    }

    void correct(StockItem other) {
        other.adjust(-1);
    }

    public static void main(String[] args) {
        Main mine = new Main(5);
        mine.correct(new StockItem(9));
        System.out.println(mine.units());
    }
}
