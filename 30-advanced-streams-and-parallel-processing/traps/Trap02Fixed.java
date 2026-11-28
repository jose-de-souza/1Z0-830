// expect: output
// > [W1, W2, W3]
import java.util.List;
import java.util.stream.IntStream;

public class Trap02Fixed {
    public static void main(String[] args) {
        List<String> labels = IntStream.rangeClosed(1, 3).mapToObj(number -> "W" + number).toList();
        System.out.println(labels);
    }
}
