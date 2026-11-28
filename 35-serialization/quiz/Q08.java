// expect: output
// > Z9 moved A1 moved
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q08 {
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

    static class Shelf {
        String zone = "A";

        Shelf() {
            zone = zone + "1";
        }
    }

    static class Box extends Shelf implements Serializable {
        String label = "new";

        Box() {
            label = label + "!";
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Box box = new Box();
        box.zone = "Z9";
        box.label = "moved";
        Box restored = (Box) read(write(box));
        System.out.println(box.zone + " " + box.label + " " + restored.zone + " " + restored.label);
    }
}
