// expect: output
// > 3 0 null 3c
import java.util.List;
import java.util.function.IntFunction;

public class Q06 {
    public static void main(String[] args) {
        IntFunction<int[]> numbers = int[]::new;
        IntFunction<String[]> texts = String[]::new;
        int[] made = numbers.apply(3);
        String[] empty = texts.apply(2);
        String[] copied = List.of("a", "b", "c").toArray(String[]::new);
        System.out.println(made.length + " " + made[0] + " " + empty[1] + " " + copied.length + copied[2]);
    }
}
