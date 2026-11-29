// objective: Handling Exceptions
// key: E
// expect: does not compile
// message: exception FileNotFoundException has already been caught
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q47 {
    static void read(String name) throws IOException {
        if (name.isEmpty()) {
            throw new FileNotFoundException("no name");
        }
        throw new IOException("unreadable");
    }

    public static void main(String[] args) {
        try {
            read("");
        } catch (IOException e) {
            System.out.println("io " + e.getMessage());
        } catch (FileNotFoundException e) {
            System.out.println("missing " + e.getMessage());
        } finally {
            System.out.println("done");
        }
    }
}
