import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Writes objects to a stream of bytes and reads them back. */
public class RoundTrip {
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

    static class Order implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String id;
        private final int cents;
        private final ArrayList<String> skus;

        Order(String id, int cents, ArrayList<String> skus) {
            this.id = id;
            this.cents = cents;
            this.skus = skus;
        }

        @Override
        public String toString() {
            return id + " " + cents + " " + skus;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Order original = new Order("O-600", 1200, new ArrayList<>(List.of("KB-21", "MS-10")));
        byte[] bytes = write(original);
        Object restored = read(bytes);
        Order order = (Order) restored;
        System.out.println(order + " | " + (order == original) + " " + order.equals(original) + " "
                + restored.getClass().getSimpleName() + " " + (bytes.length > 0));

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(target)) {
            output.writeObject("first");
            output.writeInt(42);
            output.writeObject(original);
            output.writeObject(null);
            output.writeUTF("last");
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(target.toByteArray()))) {
            String first = (String) input.readObject();
            int number = input.readInt();
            Order second = (Order) input.readObject();
            Object nothing = input.readObject();
            String last = input.readUTF();
            System.out.println(first + " " + number + " " + second.id + " " + nothing + " " + last);
            try {
                input.readObject();
            } catch (EOFException problem) {
                System.out.println("the end of the stream is an EOFException");
            }
        }
    }
}
