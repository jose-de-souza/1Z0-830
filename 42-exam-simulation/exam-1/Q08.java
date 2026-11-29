// objective: Using Java I/O API
// key: E
// expect: output
// > BIB KB 0 base 2
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q08 {
    static class Base {
        String label = "base";

        Base() {
            System.out.print("B");
        }
    }

    static class Item extends Base implements Serializable {
        private static final long serialVersionUID = 1L;
        static int version = 1;
        String sku = "KB";
        transient int count = 4;

        Item() {
            System.out.print("I");
        }
    }

    public static void main(String[] args) throws Exception {
        Item item = new Item();
        item.label = "changed";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(item);
        }
        Item.version = 2;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Item copy = (Item) in.readObject();
            System.out.println(" " + copy.sku + " " + copy.count + " " + copy.label + " " + Item.version);
        }
    }
}
