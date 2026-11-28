// expect: output
// > 42
import java.util.function.IntUnaryOperator;

public class Trap04Fixed {
    public static void main(String[] args) {
        IntUnaryOperator doubled = number -> number * 2;
        System.out.println(doubled.applyAsInt(21));
    }
}
