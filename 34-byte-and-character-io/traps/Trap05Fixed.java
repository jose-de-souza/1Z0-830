// expect: output
// > 2
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Trap05Fixed {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("O-500\nO-501\n"));
        int count = 0;
        while (reader.readLine() != null) {
            count++;
        }
        System.out.println(count);
    }
}
