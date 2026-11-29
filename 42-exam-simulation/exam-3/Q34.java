// objective: Handling Exceptions
// key: B, C
// expect: does not compile
// message: unreported exception Exception; must be caught or declared to be thrown
// message: exception IOException is never thrown in body of corresponding try statement
// message: unreported exception IOException; must be caught or declared to be thrown
// message: 3 errors
import java.io.IOException;

public class Q34 {
    void a() {
        throw new Exception("a");
    }

    void b() {
        throw new RuntimeException("b");
    }

    void c() throws IOException {
    }

    void d() {
        try {
            System.out.println("d");
        } catch (IOException e) {
            System.out.println("failed");
        }
    }

    void e() {
        try {
            throw new IOException("e");
        } finally {
            System.out.println("done");
        }
    }

    public static void main(String[] args) {
        new Q34().b();
    }
}
