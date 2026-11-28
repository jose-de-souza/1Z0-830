// expect: output
// > 4 4 2 -1 IJGH
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class Q02 {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("ABCDEFGHIJ".getBytes());
        byte[] buffer = new byte[4];
        int first = input.read(buffer);
        int second = input.read(buffer);
        int third = input.read(buffer);
        int fourth = input.read(buffer);
        System.out.println(first + " " + second + " " + third + " " + fourth + " " + new String(buffer));
    }
}
