// expect: output
// > written
// > north
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Trap06Fixed {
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

    static class Depot {
        final String name;

        Depot() {
            this("north");
        }

        Depot(String name) {
            this.name = name;
        }
    }

    static class Order extends Depot implements Serializable {
        Order() {
            super("north");
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        byte[] bytes = write(new Order());
        System.out.println("written");
        Order restored = (Order) read(bytes);
        System.out.println(restored.name);
    }
}
