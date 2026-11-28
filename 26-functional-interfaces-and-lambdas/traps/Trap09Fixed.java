// expect: output
// > sale!
import java.util.function.Consumer;

public class Trap09Fixed {
    public static void main(String[] args) {
        Consumer<String> shout = text -> System.out.println(text + "!");
        shout.accept("sale");
    }
}
