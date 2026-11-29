// expect: throws java.io.NotSerializableException
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Trap02 {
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

    static class Printer {
    }

    static class Order implements Serializable {
        final String id = "O-600";
        final Printer printer = new Printer();
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Order restored = (Order) read(write(new Order()));
        System.out.println(restored.id + " " + restored.printer);
    }
}
