package shop.app;

import shop.model.Price;
import shop.stock.Level;
import shop.web.Page;

public class Main {
    public static void main(String[] args) {
        Price price = Page.price();
        Level level = Page.level();
        System.out.println(price.cents() + level.units());
    }
}
