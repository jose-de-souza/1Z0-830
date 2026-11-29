import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;

/** Shows how records are read, and where the version number of a class comes from. */
public class RecordsAndVersions {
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

    static int constructorCalls = 0;

    record Line(String sku, int quantity) implements Serializable {
        Line {
            constructorCalls++;
            if (quantity < 0) {
                throw new IllegalArgumentException("negative quantity");
            }
        }
    }

    static class Parcel implements Serializable {
        private static final long serialVersionUID = 42L;
        final int grams;

        Parcel(int grams) {
            constructorCalls++;
            this.grams = grams;
        }
    }

    static class Token implements Serializable {
        private static final long serialVersionUID = 1L;
        final String value;
        transient int uses;

        Token(String value) {
            this.value = value;
        }

        private void writeObject(ObjectOutputStream output) throws IOException {
            output.defaultWriteObject();
            output.writeInt(uses + 100);
        }

        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            uses = input.readInt();
            if (value == null || value.isBlank()) {
                throw new InvalidObjectException("a token needs a value");
            }
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        byte[] line = write(new Line("KB-21", 2));
        byte[] parcel = write(new Parcel(500));
        System.out.println("constructor calls while writing: " + constructorCalls);
        Line restoredLine = (Line) read(line);
        System.out.println("after reading the record: " + constructorCalls + " " + restoredLine);
        Parcel restoredParcel = (Parcel) read(parcel);
        System.out.println("after reading the class: " + constructorCalls + " " + restoredParcel.grams);

        System.out.println(ObjectStreamClass.lookup(Parcel.class).getSerialVersionUID() + " "
                + ObjectStreamClass.lookup(Line.class).getSerialVersionUID());

        Token token = new Token("T-1");
        token.uses = 5;
        Token restoredToken = (Token) read(write(token));
        System.out.println(restoredToken.value + " " + restoredToken.uses);
    }
}
