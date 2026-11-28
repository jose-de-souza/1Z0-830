// expect: output
// > OptionalDouble[2.5] OptionalDouble.empty 0 OptionalInt[4] 9 32
import java.util.stream.IntStream;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(IntStream.of(4, 1).average() + " " + IntStream.empty().average() + " "
                + IntStream.empty().sum() + " " + IntStream.of(4, 1).max() + " "
                + IntStream.empty().min().orElse(9) + " " + IntStream.rangeClosed(1, 3).summaryStatistics().getMax()
                + IntStream.range(1, 3).count());
    }
}
