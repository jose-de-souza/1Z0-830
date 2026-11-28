// expect: output
// > [1, 3, 9, 27] [1, 3, 9, 27] [8, 10] 9 14 zz
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q10 {
    public static void main(String[] args) {
        System.out.println(Stream.iterate(1, n -> n * 3).limit(4).toList() + " "
                + Stream.iterate(1, n -> n < 30, n -> n * 3).toList() + " "
                + Stream.iterate(2, n -> n + 2).skip(3).limit(2).toList() + " "
                + IntStream.range(2, 5).sum() + " " + IntStream.rangeClosed(2, 5).sum() + " "
                + Stream.generate(() -> "z").limit(2).reduce("", String::concat));
    }
}
