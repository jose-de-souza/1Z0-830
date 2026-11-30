package ecommerce;

import static ecommerce.Shop.ok;
import static ecommerce.Shop.require;
import static ecommerce.Shop.value;

import dev.education.springmini.RunningApplication;
import java.net.http.HttpResponse;

/** The second lab: a new annotation in the library, and a route of the application that uses it. */
public final class PriceTest {
    private PriceTest() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("ecommerce.db", "jdbc:h2:mem:price-test;DB_CLOSE_DELAY=-1");
        try (RunningApplication application = EcommerceApplication.start(0, EcommerceApplication.BEANS)) {
            Shop shop = new Shop(application.port());
            shop.post("/api/orders", "customerId", "1", "productId", "2", "quantity", "1",
                    "shippingMethod", "STANDARD");

            HttpResponse<String> changed = shop.patch("/api/products/2/price", "price", "13.5");
            require(changed.statusCode() == 200 && value(changed.body(), "price").equals("13.50"),
                    "PATCH answers 200 with the new price, written with two decimals");
            require(value(changed.body(), "version").equals("2") && value(changed.body(), "stock").equals("8"),
                    "version 1 was the sale, version 2 is the new price; the stock is untouched");
            require(value(shop.get("/api/orders").body(), "unitPrice").equals("12.50"),
                    "the order line of the earlier sale keeps the old price");
            ok("PATCH /api/products/{id}/price changes the price and nothing else");

            require(shop.patch("/api/products/2/price", "price", "0").statusCode() == 400, "a price of zero");
            require(shop.patch("/api/products/2/price", "price", "1.999").statusCode() == 400, "three decimals");
            require(shop.patch("/api/products/99/price", "price", "1.00").statusCode() == 400, "an unknown product");
            require(shop.put("/api/products/2/price", "price", "1.00").statusCode() == 404, "PUT on the same path");
            ok("a wrong price is refused with 400, and the route answers PATCH only");
        }
        System.out.println("PriceTest passed");
    }
}
