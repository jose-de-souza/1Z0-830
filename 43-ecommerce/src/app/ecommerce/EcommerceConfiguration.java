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

    /** The database file ecommerce.mv.db in the current folder, shared with the H2 console. */
    public static final String DEFAULT_URL = "jdbc:h2:./ecommerce;AUTO_SERVER=TRUE";

    /** The JDBC URL in use: the system property ecommerce.db if it is set, otherwise the file. */
    public static String url() {
        return System.getProperty("ecommerce.db", DEFAULT_URL);
    }

    @Bean
    public Database database() {
        Database database = new Database(url(), "sa", "");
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