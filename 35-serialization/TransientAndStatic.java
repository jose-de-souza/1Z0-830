import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Shows which fields are left out when an object is written. */
public class TransientAndStatic {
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

    static class Session implements Serializable {
        private static final long serialVersionUID = 1L;
        static String environment = "PRODUCTION";
        static final int LIMIT = 3;

        String user = "ana";
        int attempts = 2;
        transient String token = "SECRET";
        transient int retries = 5;
        transient boolean verified = true;
        transient List<String> cache = new ArrayList<>();

        @Override
        public String toString() {
            return user + " " + attempts + " " + token + " " + retries + " " + verified + " " + cache + " "
                    + environment + " " + LIMIT;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Session session = new Session();
        session.user = "bo";
        session.token = "CHANGED";
        System.out.println(session);

        byte[] bytes = write(session);
        Session.environment = "TEST";
        Session restored = (Session) read(bytes);
        System.out.println(restored);
        System.out.println(new Session());
    }
}
