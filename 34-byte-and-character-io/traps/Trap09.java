// expect: throws java.io.IOException
// > O-500
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Trap09 {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("O-500\nO-501\n"));
        try (reader) {
            System.out.println(reader.readLine());
        }
        System.out.println(reader.readLine());
    }
}
