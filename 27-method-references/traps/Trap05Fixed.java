// expect: output
// > KB-21
import java.util.function.BinaryOperator;

public class Trap05Fixed {
    public static void main(String[] args) {
        BinaryOperator<String> addSuffix = String::concat;
        System.out.println(addSuffix.apply("KB", "-21"));
    }
}
