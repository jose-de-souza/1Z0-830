// expect: output
// > 262 7 -1
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q06 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("0123456789".getBytes());
        input.skip(2);
        input.mark(10);
        char a = (char) input.read();
        input.skip(3);
        char b = (char) input.read();
        input.reset();
        char c = (char) input.read();
        long skipped = input.skip(50);
        System.out.println(a + "" + b + c + " " + skipped + " " + input.read());
    }
}
