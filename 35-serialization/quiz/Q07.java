// expect: output
// > 11 12 0 sale
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q07 {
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

    static int calls = 0;

    record Price(int cents) implements Serializable {
        Price {
            calls++;
            if (cents < 0) {
                cents = 0;
            }
        }
    }

    static class Tag implements Serializable {
        final String text;

        Tag(String text) {
            calls += 10;
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        byte[] bytes = write(new Price(-5), new Tag("sale"));
        int afterWriting = calls;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            Price price = (Price) input.readObject();
            Tag tag = (Tag) input.readObject();
            System.out.println(afterWriting + " " + calls + " " + price.cents() + " " + tag.text);
        }
    }
}
