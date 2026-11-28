// expect: output
// > constructor runs
// > readObject runs
// > SHIPPED
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Trap05Fixed {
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
        String status;

        Order() {
            status = "NEW";
            System.out.println("constructor runs");
        }

        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            System.out.println("readObject runs");
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Order order = new Order();
        order.status = "SHIPPED";
        Order restored = (Order) read(write(order));
        System.out.println(restored.status);
    }
}
