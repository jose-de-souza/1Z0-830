// expect: output
// > 19 pens [] [last line here] false
import java.io.IOException;
import java.util.Scanner;

public class Q07 {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner("12 pens\n7\nlast line here\n");
        int first = scanner.nextInt();
        String word = scanner.next();
        int second = scanner.nextInt();
        String rest = scanner.nextLine();
        String line = scanner.nextLine();
        System.out.println((first + second) + " " + word + " [" + rest + "] [" + line + "] " + scanner.hasNext());
    }
}
