// expect: output
// > 4 5 4 true
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Trap07Fixed {
    public static void main(String[] args) throws IOException {
        String name = "café";
        byte[] bytes = name.getBytes(StandardCharsets.UTF_8);
        String decoded = new String(bytes, StandardCharsets.UTF_8);
        System.out.println(name.length() + " " + bytes.length + " " + decoded.length() + " " + decoded.equals(name));
    }
}
