// expect: output
// > KB-21 2 false false true
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q01 {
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

    static class Item implements Serializable {
        String sku;
        int quantity;

        Item(String sku, int quantity) {
            this.sku = sku;
            this.quantity = quantity;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Item original = new Item("KB-21", 2);
        byte[] bytes = write(original);
        original.quantity = 9;
        Item restored = (Item) read(bytes);
        Item again = (Item) read(bytes);
        System.out.println(restored.sku + " " + restored.quantity + " " + (restored == original) + " "
                + (restored == again) + " " + restored.sku.equals(again.sku));
    }
}
