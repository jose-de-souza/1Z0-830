import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

/** Writes formatted text with PrintStream and PrintWriter. */
public class Printing {
    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(bytes);
        stream.print("Order ");
        stream.print(500);
        stream.print(' ');
        stream.println(true);
        stream.printf(Locale.US, "%s costs %.2f%n", "KB-21", 12.5);
        stream.format(Locale.US, "%5d|%-5s|%05d", 42, "ab", 42);
        stream.close();
        System.out.println(bytes.toString().lines().toList() + " " + stream.checkError());

        StringWriter text = new StringWriter();
        PrintWriter writer = new PrintWriter(text);
        writer.println("READY");
        writer.print(3.0);
        writer.print((Object) null);
        writer.write("!");
        writer.flush();
        System.out.println(text.toString().lines().toList() + " " + writer.checkError());

        System.out.println(System.out.getClass().getSimpleName() + " " + System.err.getClass().getSimpleName() + " "
                + (System.in instanceof java.io.InputStream));
        PrintStream closed = new PrintStream(new ByteArrayOutputStream());
        closed.close();
        closed.println("no exception is thrown for this");
        System.out.println(closed.checkError());
    }
}
