package ecommerce;

import dev.education.springmini.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public final class DataInitializer {
    public DataInitializer(CatalogRepository catalog, CustomerRepository customers) {
        if (catalog.categories().isEmpty()) {
            Category books = catalog.save(new Category(null, "Books"));
            Category tools = catalog.save(new Category(null, "Developer Tools"));
            catalog.save(new Product(null, "JAVA-21", "Java 21 Field Guide",
                    "A desk reference for language, APIs, concurrency, and the JVM.", books.id(),
                    new BigDecimal("44.90"), 18, true, 0));
            catalog.save(new Product(null, "DB-NOTE", "Database Notebook",
                    "A durable grid notebook for schemas, queries, and execution plans.", tools.id(),
                    new BigDecimal("12.50"), 9, true, 0));
            catalog.save(new Product(null, "API-CARD", "HTTP API Reference Cards",
                    "A compact deck covering methods, status codes, caching, and headers.", tools.id(),
                    new BigDecimal("18.00"), 6, true, 0));
        }
        if (customers.findAll().isEmpty()) {
            customers.save(new Customer(null, "Ada Lovelace", "ada@example.test", CustomerTier.GOLD,
                    new Address("12 Analytical Way", "London", "SW1A 1AA", "GB"), LocalDateTime.now()));
            customers.save(new Customer(null, "Grace Hopper", "grace@example.test", CustomerTier.SILVER,
                    new Address("7 Compiler Lane", "Arlington", "22201", "US"), LocalDateTime.now()));
        }
    }
}