package ecommerce;

import dev.education.springmini.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public final class CustomerService {
    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public List<Customer> customers() { return customers.findAll(); }

    public Customer customer(long id) {
        return customers.findById(id).orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
    }

    public Customer register(String name, String email, CustomerTier tier, Address address) {
        if (!email.contains("@")) throw new IllegalArgumentException("Enter a valid email address");
        Address normalized = new Address(address.street().strip(), address.city().strip(),
                address.postalCode().strip(), address.country().strip().toUpperCase(Locale.ROOT));
        return customers.save(new Customer(null, name.strip(), email.strip().toLowerCase(Locale.ROOT),
                tier, normalized, LocalDateTime.now()));
    }
}