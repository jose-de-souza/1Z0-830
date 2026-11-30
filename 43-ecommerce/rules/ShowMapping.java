import dev.education.jpamini.Database;
import ecommerce.Customer;
import ecommerce.Product;

public class ShowMapping {
    public static void main(String[] args) {
        Database.sqlFor(Product.class).forEach(System.out::println);
        System.out.println();
        System.out.println(Database.sqlFor(Customer.class).getFirst());
    }
}
