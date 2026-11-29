// expect: does not compile
// message: no suitable constructor found for BufferedReader(ByteArrayInputStream)
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class Trap06 {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new ByteArrayInputStream("O-500".getBytes()));
        System.out.println(reader.readLine());
    }
}
