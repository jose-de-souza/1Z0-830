import java.util.List;
import java.util.Optional;

/** Transforms the value inside an Optional without taking it out. */
public class OptionalChains {
    record Customer(String name, String email) {
        Optional<String> emailAddress() {
            return Optional.ofNullable(email);
        }
    }

    static Optional<Customer> find(String name) {
        return switch (name) {
            case "ana" -> Optional.of(new Customer("ana", "ana@example.com"));
            case "bo" -> Optional.of(new Customer("bo", null));
            default -> Optional.empty();
        };
    }

    public static void main(String[] args) {
        Optional<String> sku = Optional.of("kb-21");
        Optional<String> none = Optional.empty();

        System.out.println(sku.map(String::toUpperCase) + " " + sku.map(String::length) + " "
                + none.map(String::toUpperCase) + " " + sku.map(text -> (String) null));

        System.out.println(sku.filter(text -> text.startsWith("kb")) + " "
                + sku.filter(text -> text.startsWith("ms")) + " " + none.filter(text -> true));

        System.out.println(find("ana").map(Customer::emailAddress) + " "
                + find("ana").flatMap(Customer::emailAddress) + " " + find("bo").flatMap(Customer::emailAddress)
                + " " + find("cy").flatMap(Customer::emailAddress));

        System.out.println(none.or(() -> Optional.of("fallback")) + " " + sku.or(() -> Optional.of("fallback"))
                + " " + sku.stream().count() + " " + none.stream().count());

        for (String name : List.of("ana", "bo", "cy")) {
            String text = find(name)
                    .flatMap(Customer::emailAddress)
                    .filter(email -> email.contains("@"))
                    .map(email -> email.substring(email.indexOf('@') + 1))
                    .orElse("no domain");
            System.out.print(name + ": " + text + "; ");
        }
        System.out.println();
    }
}
