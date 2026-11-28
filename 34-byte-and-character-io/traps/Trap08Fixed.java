// expect: output
// > ABCDEF
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Trap08Fixed {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("ABCDEF".getBytes());
        byte[] buffer = new byte[4];
        StringBuilder text = new StringBuilder();
        int count;
        while ((count = input.read(buffer)) != -1) {
            text.append(new String(buffer, 0, count));
        }
        System.out.println(text);
    }
}
