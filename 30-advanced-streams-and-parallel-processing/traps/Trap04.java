// expect: does not compile
// message: incompatible types: OptionalDouble cannot be converted to double
import java.util.stream.IntStream;

public class Trap04 {
    public static void main(String[] args) {
        double average = IntStream.of(8, 3, 5).average();
        System.out.println(average);
    }
}
