package ecommerce;

import dev.education.springmini.MiniApplication;
import dev.education.springmini.RunningApplication;
import dev.education.springmini.SpringBootApplication;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public final class EcommerceApplication {
    /** Every class the container manages. A test may start the application with another list. */
    public static final List<Class<?>> BEANS = List.of(
            EcommerceConfiguration.class, CatalogRepository.class, CustomerRepository.class,
            OrderRepository.class, CardSimulator.class, CatalogService.class, CustomerService.class,
            CheckoutService.class, DataInitializer.class, CatalogController.class, CategoryController.class,
            CustomerController.class, OrderController.class, DashboardController.class,
            ApiExceptionAdvice.class);

    public EcommerceApplication() {
    }

    /** Starts the server on the given port; port 0 lets the system choose a free one. */
    public static RunningApplication start(int port, List<Class<?>> beans) {
        return MiniApplication.run(EcommerceApplication.class, port, Path.of("web"),
                beans.toArray(Class<?>[]::new));
    }

    public static void main(String[] args) {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        RunningApplication application = start(port, BEANS);
        System.out.println("Ecommerce: http://localhost:" + application.port());
    }
}
