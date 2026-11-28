// expect: output
// > 2
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Trap01 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream(new byte[] {10, 20, -1, 30, 40});
        int count = 0;
        byte value;
        while ((value = (byte) input.read()) != -1) {
            count++;
        }
        System.out.println(count);
    }
}
