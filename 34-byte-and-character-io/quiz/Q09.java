// expect: output
// > 5 6 5 6 true false
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Q09 {
    public static void main(String[] args) throws IOException {
        String text = "naïve";
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        byte[] latin = text.getBytes(StandardCharsets.ISO_8859_1);
        String wrong = new String(utf8, StandardCharsets.ISO_8859_1);
        String right = new String(latin, StandardCharsets.ISO_8859_1);
        System.out.println(text.length() + " " + utf8.length + " " + latin.length + " " + wrong.length() + " "
                + right.equals(text) + " " + wrong.equals(text));
    }
}
