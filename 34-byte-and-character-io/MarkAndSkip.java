import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;

/** Moves back and forward in a stream with mark, reset and skip. */
public class MarkAndSkip {
    public static void main(String[] args) throws IOException {
        InputStream input = new ByteArrayInputStream("HDR|O-500".getBytes());
        System.out.println(input.markSupported() + " " + (char) input.read());
        input.mark(100);
        System.out.println((char) input.read() + "" + (char) input.read());
        input.reset();
        System.out.println((char) input.read() + " " + input.skip(2) + " " + (char) input.read() + " "
                + input.skip(100) + " " + input.read());

        BufferedReader reader = new BufferedReader(new StringReader("first\nsecond\nthird"));
        reader.mark(100);
        String first = reader.readLine();
        reader.reset();
        System.out.println(first + " " + reader.readLine() + " " + reader.skip(3) + " " + reader.readLine() + " "
                + reader.markSupported());

        InputStream noMark = new InputStream() {
            @Override
            public int read() {
                return -1;
            }
        };
        System.out.println(noMark.markSupported());
        try {
            noMark.reset();
        } catch (IOException problem) {
            System.out.println("reset without support: " + problem.getMessage());
        }
    }
}
