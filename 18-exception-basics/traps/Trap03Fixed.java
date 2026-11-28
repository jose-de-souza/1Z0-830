// expect: output
// > failed: orders.csv
import java.io.FileNotFoundException;
import java.io.IOException;

public class Trap03Fixed {
    static void open(String name) throws IOException {
        throw new FileNotFoundException(name);
    }

    public static void main(String[] args) {
        try {
            open("orders.csv");
        } catch (IOException problem) {
            System.out.println("failed: " + problem.getMessage());
        }
    }
}
