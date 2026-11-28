// expect: output
// > true
// > the file does not exist
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Trap08Fixed {
    public static void main(String[] args) throws IOException {
        Path order = Path.of("no-such-folder-33/order.csv");
        System.out.println(order.toAbsolutePath().isAbsolute());
        System.out.println(Files.exists(order) ? order.toRealPath().isAbsolute() : "the file does not exist");
    }
}
