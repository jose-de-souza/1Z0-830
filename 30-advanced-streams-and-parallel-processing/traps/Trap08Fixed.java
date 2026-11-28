// expect: output
// > true
import java.util.List;
import java.util.stream.Stream;

public class Trap08Fixed {
    public static void main(String[] args) {
        Stream<Integer> stream = List.of(1, 2, 3).stream().map(number -> number * 2).parallel();
        System.out.println(stream.isParallel());
    }
}
