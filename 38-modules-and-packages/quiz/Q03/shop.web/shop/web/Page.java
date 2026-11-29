package shop.web;

import shop.model.Price;
import shop.stock.Level;

public class Page {
    private Page() {
    }

    public static Price price() {
        return new Price(1400);
    }

    public static Level level() {
        return new Level(3);
    }
}
