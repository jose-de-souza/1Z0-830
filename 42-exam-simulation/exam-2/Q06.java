// objective: Working with Streams and Lambda Expressions
// key: B, D
// expect: output
// > false true false true false
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        boolean a = Stream.of(1, 2, 3).allMatch(n -> n > 1);
        boolean b = Stream.<Integer>empty().allMatch(n -> n > 1);
        boolean c = Stream.of(1, 2, 3).noneMatch(n -> n > 2);
        boolean d = Stream.of(3, 1, 2).sorted().findFirst().get() == 1;
        boolean e = Stream.of(1, 2, 3).filter(n -> n > 3).findAny().isPresent();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
