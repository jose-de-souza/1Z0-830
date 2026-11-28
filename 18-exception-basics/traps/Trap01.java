// expect: does not compile
// message: exception FileNotFoundException has already been caught
import java.io.FileNotFoundException;
import java.io.IOException;

public class Trap01 {
    static void open(String name) throws IOException {
        throw new FileNotFoundException(name);
    }

    public static void main(String[] args) {
        try {
            open("orders.csv");
        } catch (IOException problem) {
            System.out.println("input or output failed");
        } catch (FileNotFoundException problem) {
            System.out.println("file is missing");
        }
    }
}
