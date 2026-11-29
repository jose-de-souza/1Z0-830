import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/** Shows which constructors run when an object is read. */
public class ConstructorsAndInheritance {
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

    static class Warehouse {
        String zone = "initial zone";

        Warehouse() {
            System.out.println("  Warehouse() runs");
            zone = "zone from the constructor";
        }
    }

    static class Order extends Warehouse implements Serializable {
        private static final long serialVersionUID = 1L;
        String status = "initial status";
        int checks;

        Order() {
            System.out.println("  Order() runs");
            status = "status from the constructor";
            checks = 1;
        }
    }

    static class ExpressOrder extends Order {
        private static final long serialVersionUID = 1L;
        String courier = "bike";

        ExpressOrder() {
            System.out.println("  ExpressOrder() runs");
        }
    }

    static class Depot {
        final String name;

        Depot(String name) {
            this.name = name;
        }
    }

    static class DepotOrder extends Depot implements Serializable {
        private static final long serialVersionUID = 1L;

        DepotOrder() {
            super("north");
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        System.out.println("creating:");
        ExpressOrder order = new ExpressOrder();
        order.zone = "changed zone";
        order.status = "changed status";
        order.checks = 7;
        order.courier = "van";
        byte[] bytes = write(order);

        System.out.println("reading:");
        ExpressOrder restored = (ExpressOrder) read(bytes);
        System.out.println(restored.zone + " | " + restored.status + " | " + restored.checks + " | "
                + restored.courier);
        System.out.println((restored instanceof Serializable) + " " + (new Warehouse() instanceof Serializable));

        byte[] depot = write(new DepotOrder());
        try {
            read(depot);
        } catch (InvalidClassException problem) {
            System.out.println("InvalidClassException: " + problem.getMessage());
        }
    }
}
