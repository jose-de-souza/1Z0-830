// expect: output
// > true false true false true
import java.util.List;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3);
        Stream<Integer> a = numbers.stream().parallel().map(number -> number + 1);
        Stream<Integer> b = numbers.parallelStream().map(number -> number + 1).sequential();
        Stream<Integer> c = numbers.stream().sequential().parallel().sequential().parallel();
        Stream<Integer> d = numbers.stream().filter(number -> number > 1);
        System.out.println(a.isParallel() + " " + b.isParallel() + " " + c.isParallel() + " " + d.isParallel()
                + " " + numbers.parallelStream().unordered().isParallel());
    }
}
