// expect: throws java.lang.NullPointerException
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Trap05 {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("O-500\nO-501\n"));
        int count = 0;
        while (!reader.readLine().isEmpty()) {
            count++;
        }
        System.out.println(count);
    }
}
