// expect: output
// > no no ok ok ok ok no ok
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Q04 {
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

    static class Plain {
    }

    static class Holder implements Serializable {
        Plain plain = new Plain();
    }

    static class SafeHolder implements Serializable {
        transient Plain plain = new Plain();
    }

    static class Child extends SafeHolder {
    }

    record Point(int x, int y) implements Serializable {
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        List<Plain> plains = new ArrayList<>(List.of(new Plain()));
        Object[] candidates = {new Plain(), new Holder(), new SafeHolder(), new Child(), new Point(1, 2),
            new Point[] {new Point(3, 4)}, plains, new ArrayList<String>(List.of("x"))};
        StringBuilder result = new StringBuilder();
        for (Object candidate : candidates) {
            try {
                write(candidate);
                result.append("ok ");
            } catch (NotSerializableException problem) {
                result.append("no ");
            }
        }
        System.out.println(result.toString().strip());
    }
}
