// expect: output
// > false
import java.util.List;
import java.util.stream.Stream;

public class Trap08 {
    public static void main(String[] args) {
        Stream<Integer> stream = List.of(1, 2, 3).stream().parallel().map(number -> number * 2).sequential();
        System.out.println(stream.isParallel());
    }
}
