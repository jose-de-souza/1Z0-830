package shop.app;

import shop.core.Sku;
import shop.model.Price;
import shop.pricing.PriceList;

public class Main {
    public static void main(String[] args) {
        Price price = PriceList.priceOf("KB-21");
        Sku sku = price.sku();
        Module app = Main.class.getModule();
        System.out.println(sku.code() + " " + app.canRead(Sku.class.getModule()) + " "
                + app.getDescriptor().requires().size() + " " + Sku.class.getModule().canRead(app));
    }
}
