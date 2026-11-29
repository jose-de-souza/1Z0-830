package shop.pricing;

import shop.model.Price;
import shop.tax.Rate;

public class Calculator {
    private Calculator() {
    }

    public static Price price() {
        return new Price(500);
    }

    public static Rate rate() {
        return new Rate(19);
    }
}
