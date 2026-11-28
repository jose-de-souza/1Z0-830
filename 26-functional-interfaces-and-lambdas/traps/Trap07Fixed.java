// expect: output
// > fallback, because: offline
import java.io.IOException;
import java.util.function.Supplier;

public class Trap07Fixed {
    static String load() throws IOException {
        throw new IOException("offline");
    }

    public static void main(String[] args) {
        Supplier<String> loader = () -> {
            try {
                return load();
            } catch (IOException problem) {
                return "fallback, because: " + problem.getMessage();
            }
        };
        System.out.println(loader.get());
    }
}
