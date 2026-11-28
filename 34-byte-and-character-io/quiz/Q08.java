// expect: output
// > [a3, b-7-2.3, true] true
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Locale;

public class Q08 {
    public static void main(String[] args) throws IOException {
        StringWriter target = new StringWriter();
        PrintWriter writer = new PrintWriter(target);
        writer.print("a");
        writer.println(1 + 2);
        writer.printf(Locale.US, "%s-%d-%.1f", "b", 7, 2.25);
        writer.println();
        writer.print(true);
        writer.close();
        writer.println("after close");
        System.out.println(target.toString().lines().toList() + " " + writer.checkError());
    }
}
