// objective: Handling Exceptions
// key: B, D
// expect: does not compile
// message: exception EOFException is never thrown in body of corresponding try statement
// message: exception SQLException is never thrown in body of corresponding try statement
// message: unreported exception FileNotFoundException; must be caught or declared to be thrown
import java.io.EOFException;
import java.io.FileNotFoundException;
import java.sql.SQLException;

public class Q03 {
    static void load() throws FileNotFoundException {
    }

    static void a() {
        try { load(); } catch (EOFException e) { System.out.println("failed"); }
    }

    static void b() {
        try { load(); } catch (FileNotFoundException | IllegalStateException e) { System.out.println("failed"); }
    }

    static void c() {
        try { load(); } catch (SQLException e) { System.out.println("failed"); }
    }

    static void d() {
        try { load(); } catch (Exception e) { System.out.println("failed"); }
    }

    static void e() {
        try { load(); } catch (RuntimeException e) { System.out.println("failed"); }
    }

    public static void main(String[] args) {
        b();
    }
}
