package ecommerce;

import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RestController;

@RestController
@RequestMapping("/api/dashboard")
public final class DashboardController {
    private final CatalogService catalog;
    private final CustomerService customers;
    private final CheckoutOperations checkout;

    public DashboardController(CatalogService catalog, CustomerService customers, CheckoutOperations checkout) {
        this.catalog = catalog;
        this.customers = customers;
        this.checkout = checkout;
    }

    @GetMapping("")
    public HttpResponse dashboard() {
        return HttpResponse.json(200, Json.dashboard(catalog.products(""), customers.customers(), checkout.orders()));
    }
}