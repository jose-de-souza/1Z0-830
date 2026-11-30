package shop.app;

import shop.model.Price;
import shop.pricing.Calculator;
import shop.tax.Rate;

public class Main {
    public static void main(String[] args) {
        Price price = Calculator.price();
        Rate rate = Calculator.rate();
        System.out.println(price + " " + rate);
    }
}
