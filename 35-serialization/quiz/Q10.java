// expect: output
// > bruno 5 null 9
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q10 {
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

    static class Cart implements Serializable {
        String owner = "ana";
        transient int itemCount = 2;
        transient String note = "gift";

        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            itemCount = owner.length();
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Cart cart = new Cart();
        cart.owner = "bruno";
        cart.itemCount = 9;
        Cart restored = (Cart) read(write(cart));
        System.out.println(restored.owner + " " + restored.itemCount + " " + restored.note + " " + cart.itemCount);
    }
}
