// expect: does not compile
// message: unreported exception IOException; must be caught or declared to be thrown
import java.io.IOException;
import java.util.function.Supplier;

public class Trap07 {
    static String load() throws IOException {
        throw new IOException("offline");
    }

    public static void main(String[] args) {
        Supplier<String> loader = () -> load();
        System.out.println(loader.get());
    }
}
