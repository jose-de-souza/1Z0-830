// expect: output
// > ABCDEFCD
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Trap08 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("ABCDEF".getBytes());
        byte[] buffer = new byte[4];
        StringBuilder text = new StringBuilder();
        while (input.read(buffer) != -1) {
            text.append(new String(buffer));
        }
        System.out.println(text);
    }
}
