// expect: output
// > 3 []
import java.io.IOException;
import java.util.Scanner;

public class Trap04 {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner("3\nKB-21 keyboard\n");
        int quantity = scanner.nextInt();
        String product = scanner.nextLine();
        System.out.println(quantity + " [" + product + "]");
    }
}
