import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Scanner;

/** Reads typed input from System.in. The input is supplied by the program so that the output is fixed. */
public class ConsoleInput {
    public static void main(String[] args) throws IOException {
        System.setIn(new ByteArrayInputStream("2 boxes\nNIGHT BATCH\nyes\n".getBytes()));
        Scanner scanner = new Scanner(System.in);
        int count = scanner.nextInt();
        String word = scanner.next();
        String restOfLine = scanner.nextLine();
        String label = scanner.nextLine();
        System.out.println(count + " " + word + " [" + restOfLine + "] [" + label + "] " + scanner.hasNextInt() + " "
                + scanner.hasNext() + " " + scanner.next() + " " + scanner.hasNextLine());

        System.setIn(new ByteArrayInputStream("2\nNIGHT BATCH\n".getBytes()));
        Scanner second = new Scanner(System.in);
        int number = second.nextInt();
        String empty = second.nextLine();
        String line = second.nextLine();
        System.out.println(number + " [" + empty + "] [" + line + "]");

        System.setIn(new ByteArrayInputStream("first line\n42\n".getBytes()));
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String first = reader.readLine();
        int parsed = Integer.parseInt(reader.readLine());
        System.out.println(first + " " + (parsed + 1) + " " + reader.readLine());
    }
}
