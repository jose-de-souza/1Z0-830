// expect: output
// > sent a
// > log empty
// > main empty
import java.io.IOException;

public class Q09 {
    static void send(String text) throws IOException {
        try {
            if (text.isEmpty()) {
                throw new IOException("empty");
            }
            System.out.println("sent " + text);
        } catch (Exception problem) {
            System.out.println("log " + problem.getMessage());
            throw problem;
        }
    }

    public static void main(String[] args) {
        try {
            send("a");
            send("");
            send("c");
        } catch (IOException problem) {
            System.out.println("main " + problem.getMessage());
        }
    }
}
