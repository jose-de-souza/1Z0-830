// expect: output
// > Porto true Lisbon true false
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q05 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Address implements Serializable {
        String city = "Lisbon";
    }

    static class Customer implements Serializable {
        Address billing;
        Address shipping;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Customer customer = new Customer();
        customer.billing = new Address();
        customer.shipping = customer.billing;
        Customer restored = (Customer) read(write(customer));
        restored.billing.city = "Porto";

        byte[] twoObjects = write(customer, customer.billing);
        Object first;
        Object second;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(twoObjects))) {
            first = input.readObject();
            second = input.readObject();
        }
        System.out.println(restored.shipping.city + " " + (restored.billing == restored.shipping) + " "
                + customer.billing.city + " " + (((Customer) first).billing == second) + " "
                + (restored.billing == second));
    }
}
