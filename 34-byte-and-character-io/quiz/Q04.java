// expect: output
// > 3 3 null -1
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

public class Q04 {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new StringReader("a\n\nbc\n"));
        int lines = 0;
        int characters = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            lines++;
            characters += line.length();
        }
        System.out.println(lines + " " + characters + " " + reader.readLine() + " " + reader.read());
    }
}
