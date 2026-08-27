import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Wraps in-memory characters in a buffered reader and consumes one line at a time. */
public class CharacterIoExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) throws Exception {
        // String data flows into StringReader, then BufferedReader exposes line-oriented reads.
        try (BufferedReader reader = new BufferedReader(new StringReader("Java\n21"))) {
            System.out.println(reader.readLine() + " " + reader.readLine());
        } // The reader closes automatically here.

        String accented = "caf\u00e9";
        byte[] encoded = accented.getBytes(StandardCharsets.UTF_8);
        try (ByteArrayInputStream input = new ByteArrayInputStream(encoded);
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            input.transferTo(output);
            try (BufferedReader decoded = new BufferedReader(new InputStreamReader(
                    new ByteArrayInputStream(output.toByteArray()), StandardCharsets.UTF_8))) {
            System.out.println("utf8RoundTrip=" + accented.equals(decoded.readLine()));
            }
        }

        ByteArrayOutputStream writtenBytes = new ByteArrayOutputStream();
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                writtenBytes, StandardCharsets.UTF_8))) {
            writer.write("writer bridge");
        }
        System.out.println(writtenBytes.toString(StandardCharsets.UTF_8));

        try (ByteArrayInputStream input = new ByteArrayInputStream(
            "abcdef".getBytes(StandardCharsets.UTF_8))) {
            byte[] buffer = new byte[4];
            input.mark(6);
            int count = input.read(buffer);
            input.reset();
            long skipped = input.skip(2);
            int next = input.read();
            System.out.println("stream mark=" + input.markSupported() + " count=" + count
                + " skipped=" + skipped + " next=" + (char) next);
        }

        try (PrintStream output = new PrintStream(new ByteArrayOutputStream(), true,
            StandardCharsets.UTF_8);
            PrintWriter writer = new PrintWriter(new ByteArrayOutputStream())) {
            output.print("ok");
            writer.print("ok");
            System.out.println("print errors=" + output.checkError() + "/" + writer.checkError());
        }

        try (Scanner scanner = new Scanner("42\nJava I/O\n")) {
            int number = scanner.nextInt();
            String pendingRemainder = scanner.nextLine();
            String followingLine = scanner.nextLine();
            System.out.println("token=" + number + " remainderEmpty="
                    + pendingRemainder.isEmpty() + " line=" + followingLine);
        }

        System.out.println("consoleAttached=" + (System.console() != null));
    }
}