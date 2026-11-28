// expect: output
// > 5.333333333333333
import java.util.stream.IntStream;

public class Trap04Fixed {
    public static void main(String[] args) {
        double average = IntStream.of(8, 3, 5).average().orElse(0);
        System.out.println(average);
    }
}
