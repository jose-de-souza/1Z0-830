// expect: output
// > 0 3 3 5 abcde
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class Q05 {
    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(target));
        writer.write("abc");
        int first = target.size();
        writer.flush();
        int second = target.size();
        writer.write("de");
        int third = target.size();
        writer.close();
        System.out.println(first + " " + second + " " + third + " " + target.size() + " " + target);
    }
}
