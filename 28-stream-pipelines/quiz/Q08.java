// expect: output
// > bdacDC[d, c]
import java.util.Comparator;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) {
        System.out.println(Stream.of("b", "d", "a", "c")
                .peek(letter -> System.out.print(letter))
                .sorted(Comparator.reverseOrder())
                .peek(letter -> System.out.print(letter.toUpperCase()))
                .limit(2)
                .toList());
    }
}
