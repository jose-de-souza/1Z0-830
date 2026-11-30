package ecommerce;

import static ecommerce.Shop.count;
import static ecommerce.Shop.ok;
import static ecommerce.Shop.require;
import static ecommerce.Shop.value;

import dev.education.jpamini.Database;
import dev.education.jpamini.PersistenceException;
import dev.education.jpamini.Repository;
import dev.education.springmini.RunningApplication;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Starts the whole application on a free port with a database that lives in memory only, and
 * uses it as a browser would. Every run begins with the same data and leaves no file behind.
 */
public final class ApplicationTest {
    private ApplicationTest() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("ecommerce.db", "jdbc:h2:mem:application-test;DB_CLOSE_DELAY=-1");
        try (RunningApplication application = EcommerceApplication.start(0, EcommerceApplication.BEANS)) {
            Shop shop = new Shop(application.port());
            pagesAndSeedData(shop);
            String customerId = customerRegistration(shop);
            String firstOrderId = checkoutCommits(shop, customerId);
            rejectedBeforeAnyWrite(shop, customerId);
            declinedPaymentRollsBack(shop, customerId, firstOrderId);
            invalidRequests(shop);
            catalogChanges(shop);
            staleUpdateIsRejected();
        }
        System.out.println("ApplicationTest passed");
    }

    private static void pagesAndSeedData(Shop shop) throws Exception {
        for (String page : List.of("/", "/catalog.html", "/customers.html", "/sales.html", "/orders.html")) {
            HttpResponse<String> response = shop.get(page);
            require(response.statusCode() == 200 && response.body().contains("Ecommerce"), "page " + page);
        }
        require(shop.get("/styles.css").statusCode() == 200, "stylesheet");
        require(shop.get("/../Build.java").statusCode() == 404, "nothing outside the web folder is served");
        require(shop.get("/api/categories").body().contains("Books"), "categories");
        HttpResponse<String> found = shop.get("/api/products?q=JAVA-21");
        require(found.statusCode() == 200 && count(found.body(), "sku") == 1
                && found.body().contains("Java 21 Field Guide"), "search by query parameter");
        String product = shop.get("/api/products/1").body();
        require(value(product, "stock").equals("18") && value(product, "version").equals("0"),
                "product 1 starts with 18 in stock at version 0");
        ok("the five pages are served, and the first start filled the catalog");
    }

    private static String customerRegistration(Shop shop) throws Exception {
        HttpResponse<String> customer = shop.post("/api/customers", "name", " Test Customer ",
                "email", "Test@Example.test", "tier", "STANDARD", "street", "1 Test Lane", "city", "Recife",
                "postalCode", "50000", "country", "br");
        require(customer.statusCode() == 201, "201 Created");
        require(value(customer.body(), "name").equals("\"Test Customer\"")
                && value(customer.body(), "email").equals("\"test@example.test\"")
                && value(customer.body(), "country").equals("\"BR\""), "name, email and country are normalized");
        ok("a customer is registered, with the embedded address stored and read back");
        return value(customer.body(), "id");
    }

    private static String checkoutCommits(Shop shop, String customerId) throws Exception {
        HttpResponse<String> order = shop.post("/api/orders", "customerId", customerId, "productId", "1",
                "quantity", "1", "shippingMethod", "EXPRESS");
        require(order.statusCode() == 201, "201 Created");
        require(value(order.body(), "subtotal").equals("44.90") && value(order.body(), "shipping").equals("14.90")
                && value(order.body(), "total").equals("59.80"), "subtotal, express shipping and total");
        String product = shop.get("/api/products/1").body();
        require(value(product, "stock").equals("17") && value(product, "version").equals("1"),
                "stock went from 18 to 17 and the version from 0 to 1");
        String orders = shop.get("/api/orders").body();
        require(count(orders, "total") == 1 && value(orders, "productName").equals("\"Java 21 Field Guide\"")
                && value(orders, "quantity").equals("1"), "the order is read back with its line");
        ok("checkout commits the order, its line and the new stock together");
        return value(order.body(), "id");
    }

    /** The service refuses these before it writes anything, so there is nothing to roll back. */
    private static void rejectedBeforeAnyWrite(Shop shop, String customerId) throws Exception {
        HttpResponse<String> tooMany = shop.post("/api/orders", "customerId", customerId, "productId", "1",
                "quantity", "18", "shippingMethod", "STANDARD");
        require(tooMany.statusCode() == 400
                && value(tooMany.body(), "error").equals("\"Insufficient stock for Java 21 Field Guide\""),
                "18 of 17 in stock is refused with 400");
        HttpResponse<String> zero = shop.post("/api/orders", "customerId", customerId, "productId", "1",
                "quantity", "0", "shippingMethod", "STANDARD");
        require(zero.statusCode() == 400, "quantity 0 is refused with 400");
        HttpResponse<String> nobody = shop.post("/api/orders", "customerId", "999", "productId", "1",
                "quantity", "1", "shippingMethod", "STANDARD");
        require(nobody.statusCode() == 400, "an unknown customer is refused with 400");
        ok("a sale that breaks a rule is refused with 400 before anything is written");
    }

    /**
     * Twelve field guides cost 538.80, more than the card simulator accepts. The payment is asked
     * for last: by then the order and its line are inserted and the stock is updated, all in the
     * transaction. The decline must take the three of them back.
     */
    private static void declinedPaymentRollsBack(Shop shop, String customerId, String firstOrderId)
            throws Exception {
        HttpResponse<String> declined = shop.post("/api/orders", "customerId", customerId, "productId", "1",
                "quantity", "12", "shippingMethod", "STANDARD");
        require(declined.statusCode() == 402 && value(declined.body(), "error").contains("Payment declined"),
                "402 Payment Required");
        String product = shop.get("/api/products/1").body();
        require(value(product, "stock").equals("17") && value(product, "version").equals("1"),
                "stock and version are as before the declined sale");
        String orders = shop.get("/api/orders").body();
        require(count(orders, "total") == 1 && count(orders, "productName") == 1,
                "still one order with one line");

        // The proof that the order row had been written: the database handed out the next id for
        // it. A rollback takes the row back, never the number, so the next order skips one.
        HttpResponse<String> next = shop.post("/api/orders", "customerId", customerId, "productId", "2",
                "quantity", "1", "shippingMethod", "STANDARD");
        require(next.statusCode() == 201, "the next sale succeeds");
        long first = Long.parseLong(firstOrderId);
        require(Long.parseLong(value(next.body(), "id")) == first + 2,
                "the declined order had used id " + (first + 1));
        ok("a declined payment rolls back the order, its line and the stock that were already written");
    }

    private static void invalidRequests(Shop shop) throws Exception {
        require(shop.get("/api/nothing").statusCode() == 404, "unknown route");
        require(shop.get("/api/products/abc").statusCode() == 400, "a path variable that is no number");
        require(shop.post("/api/products", "sku", "x-1", "name", "X", "description", "X", "categoryId", "1",
                "price", "1.999", "stock", "1").statusCode() == 400, "a price with three decimals");
        require(shop.post("/api/products", "sku", "java-21", "name", "Copy", "description", "Copy",
                "categoryId", "1", "price", "1.00", "stock", "1").statusCode() == 409, "a SKU that exists");
        ok("wrong requests get 404, 400 or 409, never a stack trace");
    }

    private static void catalogChanges(Shop shop) throws Exception {
        HttpResponse<String> adjusted = shop.put("/api/products/1/stock", "adjustment", "3");
        require(adjusted.statusCode() == 200 && value(adjusted.body(), "stock").equals("20"), "PUT adds 3");
        require(shop.delete("/api/products/1").statusCode() == 204, "DELETE answers 204");
        require(shop.get("/api/products/1").statusCode() == 400, "a deactivated product is not found by id");
        require(!shop.get("/api/products").body().contains("JAVA-21"), "nor listed in the catalog");
        String dashboard = shop.get("/api/dashboard").body();
        require(value(dashboard, "orders").equals("2") && value(dashboard, "products").equals("2")
                && value(dashboard, "revenue").equals("79.20"), "dashboard: 2 orders, 2 products, 79.20");
        ok("stock is adjusted, a product is deactivated, and the dashboard counts follow");
    }

    /** Two updates from the same reading: the second one finds a newer version and must fail. */
    private static void staleUpdateIsRejected() {
        Database database = new Database(EcommerceConfiguration.url(), "sa", "");
        Repository<Product> products = database.repository(Product.class);
        Product read = products.findById(2L).orElseThrow();
        products.update(read.withStock(read.stock() + 1));
        try {
            products.update(read.withStock(read.stock() + 2));
            throw new AssertionError("Failed: the stale update went through");
        } catch (PersistenceException expected) {
            require(expected.getMessage().contains("Optimistic update failed"), "the message names the cause");
            require(new ApiExceptionAdvice().conflict(expected).status() == 409, "the advice answers 409");
        }
        require(products.findById(2L).orElseThrow().stock() == read.stock() + 1, "only the first update counts");
        ok("an update from a stale version is rejected");
    }
}
