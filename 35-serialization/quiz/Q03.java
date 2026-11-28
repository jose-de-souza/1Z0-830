// expect: output
// > Base Middle Leaf | | Base | done
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q03 {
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

    static class Base {
        Base() {
            System.out.print("Base ");
        }
    }

    static class Middle extends Base implements Serializable {
        Middle() {
            System.out.print("Middle ");
        }
    }

    static class Leaf extends Middle {
        Leaf() {
            System.out.print("Leaf ");
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Leaf leaf = new Leaf();
        System.out.print("| ");
        byte[] bytes = write(leaf);
        System.out.print("| ");
        read(bytes);
        System.out.println("| done");
    }
}
