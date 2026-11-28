// expect: output
// > Ada in Paris
// > Bob without address
// > Cy in null
public class Q08 {
    record Address(String city) {
    }

    record Customer(String name, Address address) {
    }

    static String city(Object value) {
        return switch (value) {
            case Customer(String name, Address(String city)) -> name + " in " + city;
            case Customer(String name, var address) -> name + " without address";
            default -> "unknown";
        };
    }

    public static void main(String[] args) {
        System.out.println(city(new Customer("Ada", new Address("Paris"))));
        System.out.println(city(new Customer("Bob", null)));
        System.out.println(city(new Customer("Cy", new Address(null))));
    }
}
