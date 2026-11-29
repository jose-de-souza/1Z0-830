package shop.checkout;

import shop.model.Price;
import shop.pricing.PriceList;

public class Main {
    public static void main(String[] args) {
        Price price = PriceList.priceOf("KB-21");
        System.out.println(price.cents());
    }
}
