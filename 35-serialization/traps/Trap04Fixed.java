// expect: output
// > 2 2
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Trap04Fixed {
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

    static class Counter implements Serializable {
        static int created = 0;
        int number;
        int createdWhenWritten;

        Counter() {
            number = ++created;
            createdWhenWritten = created;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        new Counter();
        byte[] bytes = write(new Counter());
        Counter.created = 0;
        Counter restored = (Counter) read(bytes);
        Counter.created = restored.createdWhenWritten;
        System.out.println(restored.number + " " + Counter.created);
    }
}
