package ecommerce;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

final class Json {
    private Json() {
    }

    static String products(List<Product> products) {
        return products.stream().map(Json::product).collect(Collectors.joining(",", "[", "]"));
    }

    static String product(Product product) {
        return object(
                number("id", product.id()), text("sku", product.sku()), text("name", product.name()),
                text("description", product.description()), number("categoryId", product.categoryId()),
                decimal("price", product.price()), number("stock", product.stock()),
                raw("active", product.active().toString()), number("version", product.version()));
    }

    static String categories(List<Category> categories) {
        return categories.stream().map(category -> object(number("id", category.id()), text("name", category.name())))
                .collect(Collectors.joining(",", "[", "]"));
    }

    static String customers(List<Customer> customers) {
        return customers.stream().map(Json::customer).collect(Collectors.joining(",", "[", "]"));
    }

    static String customer(Customer customer) {
        return object(number("id", customer.id()), text("name", customer.name()), text("email", customer.email()),
                text("tier", customer.tier().name()), text("city", customer.address().city()),
                text("country", customer.address().country()), text("registeredAt", customer.registeredAt().toString()));
    }

    static String orders(List<PurchaseOrder> orders) {
        return orders.stream().map(Json::order).collect(Collectors.joining(",", "[", "]"));
    }

    static String order(PurchaseOrder order) {
        String lines = order.lines().stream().map(Json::line).collect(Collectors.joining(",", "[", "]"));
        return object(number("id", order.id()), number("customerId", order.customerId()),
                text("status", order.status().name()), text("paymentStatus", order.paymentStatus().name()),
                text("shippingMethod", order.shippingMethod()), decimal("subtotal", order.subtotal()),
                decimal("shipping", order.shipping()), decimal("total", order.total()),
                text("createdAt", order.createdAt().toString()), raw("lines", lines));
    }

    static String dashboard(List<Product> products, List<Customer> customers, List<PurchaseOrder> orders) {
        BigDecimal revenue = orders.stream().map(PurchaseOrder::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        int units = products.stream().mapToInt(Product::stock).sum();
        long lowStock = products.stream().filter(product -> product.stock() < 8).count();
        return object(number("products", products.size()), number("customers", customers.size()),
                number("orders", orders.size()), number("units", units), number("lowStock", lowStock),
                decimal("revenue", revenue));
    }

    static String error(String message) {
        return object(text("error", message));
    }

    private static String line(OrderLine line) {
        return object(number("id", line.id()), number("productId", line.productId()), text("sku", line.sku()),
                text("productName", line.productName()), decimal("unitPrice", line.unitPrice()),
                number("quantity", line.quantity()), decimal("lineTotal", line.lineTotal()));
    }

    private static String object(String... properties) {
        return "{" + String.join(",", properties) + "}";
    }

    private static String text(String name, String value) {
        return quote(name) + ":" + quote(value);
    }

    private static String number(String name, Number value) {
        return quote(name) + ":" + value;
    }

    private static String decimal(String name, BigDecimal value) {
        return quote(name) + ":" + value.toPlainString();
    }

    private static String raw(String name, String value) {
        return quote(name) + ":" + value;
    }

    private static String quote(String value) {
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }
}