package shop.checkout;

import shop.model.Price;
import shop.pricing.PriceList;

/** Names the type Price although its own descriptor does not require shop.model. */
public class Main {
    public static void main(String[] args) {
        Price price = PriceList.priceOf("KB-21");
        Module checkout = Main.class.getModule();
        System.out.println(price + " " + checkout.canRead(PriceList.class.getModule()) + " "
                + checkout.canRead(Price.class.getModule()));
        System.out.println(checkout.getDescriptor().requires().stream()
                .map(required -> required.name()).sorted().toList());
    }
}
