package ecommerce;

import static ecommerce.Shop.ok;
import static ecommerce.Shop.require;
import static ecommerce.Shop.value;

import dev.education.springmini.RunningApplication;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/** The lab's two proofs: a cancelled order gives everything back, and a failed cancel changes nothing. */
public final class CancelTest {
    private CancelTest() {
    }

    public static void main(String[] args) throws Exception {
        cancelGivesEverythingBack();
        refusedRefundChangesNothing();
        System.out.println("CancelTest passed");
    }

    private static void cancelGivesEverythingBack() throws Exception {
        System.setProperty("ecommerce.db", "jdbc:h2:mem:cancel-test;DB_CLOSE_DELAY=-1");
        try (RunningApplication application = EcommerceApplication.start(0, EcommerceApplication.BEANS)) {
            Shop shop = new Shop(application.port());
            String orderId = sellTwoNotebooks(shop);

            HttpResponse<String> cancelled = shop.post("/api/orders/" + orderId + "/cancel");
            require(cancelled.statusCode() == 200 && value(cancelled.body(), "status").equals("\"CANCELLED\"")
                    && value(cancelled.body(), "paymentStatus").equals("\"REFUNDED\""), "200, CANCELLED and REFUNDED");
            // The sale took the product from version 0 to 1, the cancel from 1 to 2.
            String product = shop.get("/api/products/2").body();
            require(value(product, "stock").equals("9") && value(product, "version").equals("2"),
                    "the two notebooks are back in stock");
            require(value(shop.get("/api/orders").body(), "status").equals("\"CANCELLED\""), "the change is stored");
            ok("a cancelled order is marked, refunded and back in stock");

            require(shop.post("/api/orders/" + orderId + "/cancel").statusCode() == 400, "cancelling twice");
            require(shop.post("/api/orders/999/cancel").statusCode() == 400, "an order that does not exist");
            require(value(shop.get("/api/products/2").body(), "stock").equals("9"), "stock is given back once only");
            ok("an order is cancelled once only");
        }
    }

    /**
     * The application is started with another payment provider: the same list of classes, with
     * RefusingGateway in the place of CardSimulator. The container gives CheckoutService the one
     * PaymentGateway it finds. The refund comes last, after the order and the stock are updated.
     */
    private static void refusedRefundChangesNothing() throws Exception {
        System.setProperty("ecommerce.db", "jdbc:h2:mem:refused-refund-test;DB_CLOSE_DELAY=-1");
        List<Class<?>> beans = new ArrayList<>(EcommerceApplication.BEANS);
        beans.set(beans.indexOf(CardSimulator.class), RefusingGateway.class);
        try (RunningApplication application = EcommerceApplication.start(0, beans)) {
            Shop shop = new Shop(application.port());
            String orderId = sellTwoNotebooks(shop);

            HttpResponse<String> refused = shop.post("/api/orders/" + orderId + "/cancel");
            require(refused.statusCode() == 402, "402 Payment Required");
            String order = shop.get("/api/orders").body();
            require(value(order, "status").equals("\"PAID\"") && value(order, "paymentStatus").equals("\"CAPTURED\""),
                    "the order is still paid");
            // Version 1 is the sale. The cancel had raised it to 2 inside the transaction.
            String product = shop.get("/api/products/2").body();
            require(value(product, "stock").equals("7") && value(product, "version").equals("1"),
                    "the stock is still sold");
            ok("a refused refund rolls back the cancelled order and the returned stock");
        }
    }

    private static String sellTwoNotebooks(Shop shop) throws Exception {
        HttpResponse<String> order = shop.post("/api/orders", "customerId", "1", "productId", "2",
                "quantity", "2", "shippingMethod", "STANDARD");
        require(order.statusCode() == 201 && value(shop.get("/api/products/2").body(), "stock").equals("7"),
                "two of nine notebooks are sold");
        return value(order.body(), "id");
    }
}
