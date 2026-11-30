// objective: Using Java I/O API
// key: B
// expect: output
// > true false true null refused
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q09 {
    record Tag(String name) implements Serializable {
    }

    static class Box implements Serializable {
        private static final long serialVersionUID = 1L;
        Tag first;
        Tag second;
        transient Tag third = new Tag("t");
        Object extra;
    }

    static byte[] write(Object value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        return bytes.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Box box = new Box();
        box.first = box.second = new Tag("a");
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(write(box)))) {
            Box copy = (Box) in.readObject();
            System.out.print((copy.first == copy.second) + " " + (copy.first == box.first) + " "
                    + copy.first.equals(box.first) + " " + copy.third + " ");
        }
        box.extra = new Thread();
        try {
            write(box);
            System.out.println("written");
        } catch (NotSerializableException e) {
            System.out.println("refused");
        }
    }
}
