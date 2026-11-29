import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

/** Shows that writing an object writes everything it refers to. */
public class ObjectGraphs {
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

    static class Customer implements Serializable {
        private static final long serialVersionUID = 1L;
        String city;

        Customer(String city) {
            this.city = city;
        }
    }

    static class Order implements Serializable {
        private static final long serialVersionUID = 1L;
        final String id;
        final Customer customer;
        final ArrayList<String> skus = new ArrayList<>();
        final int[] quantities = {2, 1};

        Order(String id, Customer customer) {
            this.id = id;
            this.customer = customer;
        }
    }

    static class Connection {
    }

    @SuppressWarnings("serial")
    static class Session implements Serializable {
        private static final long serialVersionUID = 1L;
        final String user = "ana";
        final Connection connection = new Connection();
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Customer customer = new Customer("Lisbon");
        Order first = new Order("O-600", customer);
        Order second = new Order("O-601", customer);
        first.skus.add("KB-21");

        Order[] restored = (Order[]) read(write((Object) new Order[] {first, second}));
        System.out.println(restored[0].id + " " + restored[0].skus + " " + restored[0].quantities[0] + " "
                + restored[1].customer.city);
        System.out.println((restored[0].customer == restored[1].customer) + " "
                + (restored[0].customer == customer));
        restored[0].customer.city = "Porto";
        System.out.println(restored[1].customer.city + " " + customer.city);

        Order alone = (Order) read(write(first));
        Order aloneToo = (Order) read(write(second));
        System.out.println(alone.customer == aloneToo.customer);

        try {
            write(new Session());
        } catch (NotSerializableException problem) {
            System.out.println("not serializable: " + problem.getMessage());
        }
        try {
            write(new Connection());
        } catch (NotSerializableException problem) {
            System.out.println("not serializable: " + problem.getMessage());
        }
    }
}
