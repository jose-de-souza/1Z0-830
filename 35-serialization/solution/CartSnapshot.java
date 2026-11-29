// expect: output
// > ana 3 5 true false
// > restored by Audit() | created by Cart() | 0
// > true false true
// > cannot write CartSnapshot$PriceService
// > rejected: a cart needs a customer
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

public class CartSnapshot {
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

    record Line(String sku, int quantity) implements Serializable {
        Line {
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive");
            }
        }
    }

    static class Audit {
        String origin = "unknown";

        Audit() {
            origin = "restored by Audit()";
        }
    }

    static class PriceService {
    }

    static class Cart extends Audit implements Serializable {
        private static final long serialVersionUID = 1L;
        static int cartsCreated = 0;

        private final String customer;
        private final ArrayList<Line> lines = new ArrayList<>();
        private transient PriceService prices = new PriceService();
        private transient int unitCount;

        Cart(String customer) {
            this.customer = customer;
            origin = "created by Cart()";
            cartsCreated++;
        }

        void add(Line line) {
            lines.add(line);
            unitCount += line.quantity();
        }

        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            if (customer == null || customer.isBlank()) {
                throw new InvalidObjectException("a cart needs a customer");
            }
            prices = new PriceService();
            for (Line line : lines) {
                unitCount += line.quantity();
            }
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Cart cart = new Cart("ana");
        Line keyboard = new Line("KB-21", 2);
        cart.add(keyboard);
        cart.add(new Line("MS-10", 1));
        cart.add(keyboard);

        byte[] bytes = write(cart);
        Cart.cartsCreated = 0;
        Cart restored = (Cart) read(bytes);
        System.out.println(restored.customer + " " + restored.lines.size() + " " + restored.unitCount + " "
                + (restored.prices != null) + " " + (restored == cart));
        System.out.println(restored.origin + " | " + cart.origin + " | " + Cart.cartsCreated);
        System.out.println((restored.lines.get(0) == restored.lines.get(2)) + " "
                + (restored.lines.get(0) == keyboard) + " " + restored.lines.get(0).equals(keyboard));

        try {
            write(new PriceService());
        } catch (NotSerializableException problem) {
            System.out.println("cannot write " + problem.getMessage());
        }
        try {
            read(write(new Cart(" ")));
        } catch (InvalidObjectException problem) {
            System.out.println("rejected: " + problem.getMessage());
        }
    }
}
