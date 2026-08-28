package ecommerce;

import dev.education.springmini.MiniApplication;
import dev.education.springmini.SpringBootApplication;
import java.nio.file.Path;

@SpringBootApplication
public final class EcommerceApplication {
    public EcommerceApplication() {
    }

    public static void main(String[] args) {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        MiniApplication.run(EcommerceApplication.class, port, Path.of("web"),
                EcommerceConfiguration.class, CatalogRepository.class, CustomerRepository.class,
                OrderRepository.class, CatalogService.class, CustomerService.class, CheckoutService.class,
                DataInitializer.class, CatalogController.class, CategoryController.class,
                CustomerController.class, OrderController.class, DashboardController.class,
                ApiExceptionAdvice.class);
        System.out.println("Ecommerce: http://localhost:" + port);
    }
}