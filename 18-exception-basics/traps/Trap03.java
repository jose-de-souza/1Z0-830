// expect: does not compile
// message: Alternatives in a multi-catch statement cannot be related by subclassing
import java.io.FileNotFoundException;
import java.io.IOException;

public class Trap03 {
    static void open(String name) throws IOException {
        throw new FileNotFoundException(name);
    }

    public static void main(String[] args) {
        try {
            open("orders.csv");
        } catch (FileNotFoundException | IOException problem) {
            System.out.println("failed: " + problem.getMessage());
        }
    }
}
