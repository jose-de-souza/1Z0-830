// expect: output
// > 65 255 0 66 | -1 0
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q01 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream(new byte[] {65, -1, 0, 66});
        StringBuilder values = new StringBuilder();
        int value;
        while ((value = input.read()) != -1) {
            values.append(value).append(" ");
        }
        System.out.println(values + "| " + input.read() + " " + input.available());
    }
}
