// expect: does not compile
// message: method map in interface IntStream cannot be applied to given types
// message: bad return type in lambda expression
import java.util.List;
import java.util.stream.IntStream;

public class Trap02 {
    public static void main(String[] args) {
        List<String> labels = IntStream.rangeClosed(1, 3).map(number -> "W" + number).toList();
        System.out.println(labels);
    }
}
