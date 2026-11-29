// objective: Using Java I/O API
// key: B
// expect: output
// > 0 2 ab7-xtrue 13kb false
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Scanner;

public class Q30 {
    public static void main(String[] args) throws IOException {
        StringWriter out = new StringWriter();
        BufferedWriter buffered = new BufferedWriter(out);
        buffered.write("ab");
        int before = out.toString().length();
        buffered.flush();
        int after = out.toString().length();
        PrintWriter printer = new PrintWriter(out);
        printer.printf("%d-%s", 7, "x");
        printer.print(true);
        printer.flush();
        Scanner scanner = new Scanner("12 kb 3.5");
        int number = scanner.nextInt();
        String word = scanner.next();
        System.out.println(before + " " + after + " " + out + " " + (number + 1) + word + " " + scanner.hasNextInt());
    }
}
