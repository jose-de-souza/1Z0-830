// expect: output
// > 1 1 3 true false
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q06 {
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

    static class Stock implements Serializable {
        int quantity = 1;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Stock stock = new Stock();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(stock);
            stock.quantity = 2;
            output.writeObject(stock);
            output.reset();
            stock.quantity = 3;
            output.writeObject(stock);
            stock.quantity = 4;
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Stock a = (Stock) input.readObject();
            Stock b = (Stock) input.readObject();
            Stock c = (Stock) input.readObject();
            System.out.println(a.quantity + " " + b.quantity + " " + c.quantity + " " + (a == b) + " " + (b == c));
        }
    }
}
