package ecommerce;

import dev.education.jpamini.Database;
import dev.education.springmini.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public final class CustomerRepository {
    private final dev.education.jpamini.Repository<Customer> customers;

    public CustomerRepository(Database database) {
        customers = database.repository(Customer.class);
    }

    public List<Customer> findAll() { return customers.findAll(); }
    public Optional<Customer> findById(long id) { return customers.findById(id); }
    public Customer save(Customer customer) { return customers.insert(customer); }
}