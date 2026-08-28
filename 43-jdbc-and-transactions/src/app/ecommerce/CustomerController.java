package ecommerce;

import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.PathVariable;
import dev.education.springmini.PostMapping;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RequestParam;
import dev.education.springmini.ResponseStatus;
import dev.education.springmini.RestController;

@RestController
@RequestMapping("/api/customers")
public final class CustomerController {
    private final CustomerService customers;

    public CustomerController(CustomerService customers) { this.customers = customers; }

    @GetMapping("")
    public HttpResponse customers() { return HttpResponse.json(200, Json.customers(customers.customers())); }

    @GetMapping("/{id}")
    public HttpResponse customer(@PathVariable("id") long id) {
        return HttpResponse.json(200, Json.customer(customers.customer(id)));
    }

    @PostMapping("")
    @ResponseStatus(201)
    public HttpResponse register(@RequestParam("name") String name, @RequestParam("email") String email,
            @RequestParam("tier") CustomerTier tier, @RequestParam("street") String street,
            @RequestParam("city") String city, @RequestParam("postalCode") String postalCode,
            @RequestParam("country") String country) {
        Customer customer = customers.register(name, email, tier, new Address(street, city, postalCode, country));
        return HttpResponse.json(200, Json.customer(customer));
    }
}