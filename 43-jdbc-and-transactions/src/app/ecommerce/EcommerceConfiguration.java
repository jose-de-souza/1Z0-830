package ecommerce;

import dev.education.jpamini.Database;
import dev.education.springmini.Bean;
import dev.education.springmini.Configuration;
import dev.education.springmini.TransactionManager;
import java.util.function.Supplier;

@Configuration
public final class EcommerceConfiguration {
    public EcommerceConfiguration() {
    }

    @Bean
    public Database database() {
        Database database = new Database("jdbc:h2:./ecommerce;AUTO_SERVER=TRUE", "sa", "");
        database.createTables(Category.class, Customer.class, Product.class, PurchaseOrder.class, OrderLine.class);
        return database;
    }

    @Bean
    public TransactionManager transactionManager(Database database) {
        return new TransactionManager() {
            @Override
            public <T> T execute(Supplier<T> work) {
                return database.transaction(session -> work.get());
            }
        };
    }
}