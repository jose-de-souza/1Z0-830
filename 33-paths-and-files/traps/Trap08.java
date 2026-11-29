// expect: throws java.nio.file.NoSuchFileException
// > true
import java.io.IOException;
import java.nio.file.Path;

public class Trap08 {
    public static void main(String[] args) throws IOException {
        Path order = Path.of("no-such-folder-33/order.csv");
        System.out.println(order.toAbsolutePath().isAbsolute());
        System.out.println(order.toRealPath().isAbsolute());
    }
}
