// expect: output
// > bo null 0 false 5
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q02 {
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

    static class Login implements Serializable {
        static int logins = 1;
        String user = "ana";
        transient String password = "secret";
        transient int failures = 3;
        transient boolean admin = true;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Login login = new Login();
        login.user = "bo";
        byte[] bytes = write(login);
        Login.logins = 5;
        Login restored = (Login) read(bytes);
        System.out.println(restored.user + " " + restored.password + " " + restored.failures + " " + restored.admin
                + " " + Login.logins);
    }
}
