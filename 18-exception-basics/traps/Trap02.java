// expect: does not compile
// message: exception IOException is never thrown in body of corresponding try statement
import java.io.IOException;

public class Trap02 {
    public static void main(String[] args) {
        try {
            System.out.println("no file is touched here");
        } catch (IOException problem) {
            System.out.println("caught");
        }
    }
}
