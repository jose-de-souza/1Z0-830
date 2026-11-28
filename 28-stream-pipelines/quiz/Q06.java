// expect: output
// > 16 zyx Optional[5] Optional.empty 1 2
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        System.out.println(Stream.of(1, 2, 3).reduce(10, (a, b) -> a + b) + " "
                + Stream.of("x", "y", "z").reduce("", (a, b) -> b + a) + " "
                + Stream.of(5).reduce((a, b) -> a * b) + " "
                + Stream.<Integer>empty().reduce((a, b) -> a * b) + " "
                + Stream.<Integer>empty().reduce(1, (a, b) -> a * b) + " "
                + Stream.of(4, 9, 2).reduce(Integer::min).get());
    }
}
