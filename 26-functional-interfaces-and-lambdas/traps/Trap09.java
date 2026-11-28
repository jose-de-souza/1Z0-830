// expect: does not compile
// message: lambda body is not compatible with a void functional interface
import java.util.function.Consumer;

public class Trap09 {
    public static void main(String[] args) {
        Consumer<String> shout = text -> text + "!";
        shout.accept("sale");
    }
}
