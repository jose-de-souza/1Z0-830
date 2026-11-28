// expect: output
// > file is missing
import java.io.FileNotFoundException;
import java.io.IOException;

public class Trap01Fixed {
    static void open(String name) throws IOException {
        throw new FileNotFoundException(name);
    }

    public static void main(String[] args) {
        try {
            open("orders.csv");
        } catch (FileNotFoundException problem) {
            System.out.println("file is missing");
        } catch (IOException problem) {
            System.out.println("input or output failed");
        }
    }
}
