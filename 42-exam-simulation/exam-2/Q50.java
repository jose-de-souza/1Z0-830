// objective: Using Java I/O API
// key: A, B
// expect: output
// > true true false false false
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

public class Q50 {
    public static void main(String[] args) throws IOException {
        boolean a = new BufferedReader(new StringReader("a\n\nb")).lines().count() == 3;
        boolean b = new ByteArrayInputStream(new byte[] {65, 66}).read() == 'A';
        boolean c = new BufferedReader(new StringReader("")).readLine() != null;
        boolean d = new ByteArrayInputStream(new byte[0]).read() == 0;
        boolean e = "é".getBytes(StandardCharsets.UTF_8).length == 1;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
