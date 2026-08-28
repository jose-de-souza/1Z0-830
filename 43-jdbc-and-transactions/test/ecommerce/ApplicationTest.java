package ecommerce;

import dev.education.jpamini.Database;
import dev.education.jpamini.PersistenceException;
import dev.education.jpamini.Repository;
import dev.education.springmini.MiniApplication;
import dev.education.springmini.RunningApplication;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ApplicationTest {
    private static final Pattern ID = Pattern.compile("\\\"id\\\":(\\d+)");

    private ApplicationTest() {
    }

    public static void main(String[] args) throws Exception {
        require(Files.isRegularFile(Path.of("build/libs/jpa-mini.jar")), "jpa-mini.jar built");
        require(Files.isRegularFile(Path.of("build/libs/springboot-mini.jar")), "springboot-mini.jar built");

        int port = availablePort();
        RunningApplication application = MiniApplication.run(EcommerceApplication.class, port, Path.of("web"),
                EcommerceConfiguration.class, CatalogRepository.class, CustomerRepository.class,
                OrderRepository.class, CatalogService.class, CustomerService.class, CheckoutService.class,
                DataInitializer.class, CatalogController.class, CategoryController.class,
                CustomerController.class, OrderController.class, DashboardController.class,
                ApiExceptionAdvice.class);
        try {
            verifyApplication(HttpClient.newHttpClient(), "http://localhost:" + port);
        } finally {
            application.close();
        }
        System.out.println("ApplicationTest passed");
    }

    private static void verifyApplication(HttpClient client, String baseUrl) throws Exception {
        for (String page : new String[] { "/", "/catalog.html", "/customers.html", "/sales.html", "/orders.html" }) {
            HttpResponse<String> response = request(client, "GET", baseUrl + page, "");
            require(response.statusCode() == 200 && response.body().contains("Ecommerce"), "static page " + page);
        }

        require(get(client, baseUrl + "/api/categories").body().contains("Books"), "category seed");
        HttpResponse<String> products = get(client, baseUrl + "/api/products?q=JAVA-21");
        require(products.statusCode() == 200 && products.body().contains("Java 21 Field Guide"), "query binding");
        require(get(client, baseUrl + "/api/products/1").body().contains("\"version\":0"), "path binding");

        String email = "verify-" + System.nanoTime() + "@example.test";
        HttpResponse<String> customer = request(client, "POST", baseUrl + "/api/customers",
                form("name", "Test Customer", "email", email, "tier", "STANDARD", "street", "1 Test Lane",
                        "city", "Recife", "postalCode", "50000", "country", "BR"));
        require(customer.statusCode() == 201 && customer.body().contains("Recife"), "customer registration");
        String customerId = id(customer.body());

        HttpResponse<String> order = request(client, "POST", baseUrl + "/api/orders",
            form("customerId", customerId, "productId", "1", "quantity", "1", "shippingMethod", "EXPRESS"));
        require(order.statusCode() == 201 && order.body().contains("\"lines\":[{\"id\":"), "checkout and order line");
        require(order.body().contains("\"shipping\":14.90"), "checkout shipping rule");
        HttpResponse<String> changedProduct = get(client, baseUrl + "/api/products/1");
        require(changedProduct.body().contains("\"stock\":17") && changedProduct.body().contains("\"version\":1"),
                "stock and optimistic version");
        require(get(client, baseUrl + "/api/orders").body().contains("\"productName\":\"Java 21 Field Guide\""),
                "eager one-to-many loading");

        HttpResponse<String> rejected = request(client, "POST", baseUrl + "/api/orders",
                form("customerId", customerId, "productId", "1", "quantity", "999", "shippingMethod", "STANDARD"));
        require(rejected.statusCode() == 400, "controller advice status");
        require(get(client, baseUrl + "/api/products/1").body().contains("\"stock\":17"), "oversale rollback");

        HttpResponse<String> adjusted = request(client, "PUT", baseUrl + "/api/products/1/stock", form("adjustment", "3"));
        require(adjusted.statusCode() == 200 && adjusted.body().contains("\"stock\":20"), "PUT stock adjustment");
        HttpResponse<String> deleted = request(client, "DELETE", baseUrl + "/api/products/1", "");
        require(deleted.statusCode() == 204, "DELETE status");
        require(get(client, baseUrl + "/api/products/1").statusCode() == 400, "deactivated product hidden by id");
        require(!get(client, baseUrl + "/api/products").body().contains("JAVA-21"), "deactivated product hidden from catalog");
        require(get(client, baseUrl + "/api/dashboard").body().contains("\"orders\":1"), "dashboard aggregation");
        verifyOptimisticConflict();
    }

    private static void verifyOptimisticConflict() {
        Database database = new Database("jdbc:h2:./ecommerce;AUTO_SERVER=TRUE", "sa", "");
        Repository<Product> products = database.repository(Product.class);
        Product stale = products.findById(1L).orElseThrow();
        products.update(stale.withStock(stale.stock() + 1));
        try {
            products.update(stale.withStock(stale.stock() + 2));
            throw new AssertionError("Failed: stale version rejection");
        } catch (PersistenceException expected) {
            require(expected.getMessage().contains("Optimistic update failed"), "optimistic conflict classification");
            require(new ApiExceptionAdvice().conflict(expected).status() == 409, "optimistic conflict HTTP status");
        }
    }

    private static HttpResponse<String> get(HttpClient client, String uri) throws IOException, InterruptedException {
        return request(client, "GET", uri, "");
    }

    private static HttpResponse<String> request(HttpClient client, String method, String uri, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(uri));
        if (method.equals("GET")) {
            builder.GET();
        } else if (method.equals("DELETE")) {
            builder.DELETE();
        } else {
            builder.header("Content-Type", "application/x-www-form-urlencoded")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String id(String json) {
        Matcher matcher = ID.matcher(json);
        require(matcher.find(), "generated id");
        return matcher.group(1);
    }

    private static String form(String... values) {
        StringBuilder body = new StringBuilder();
        for (int index = 0; index < values.length; index += 2) {
            if (!body.isEmpty()) {
                body.append('&');
            }
            body.append(URLEncoder.encode(values[index], StandardCharsets.UTF_8)).append('=')
                    .append(URLEncoder.encode(values[index + 1], StandardCharsets.UTF_8));
        }
        return body.toString();
    }

    private static int availablePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static void require(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }
}