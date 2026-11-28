import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Creates parallel streams and shows which results stay the same. */
public class ParallelBasics {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.rangeClosed(1, 20).boxed().toList();

        System.out.println(numbers.stream().isParallel() + " " + numbers.parallelStream().isParallel() + " "
                + numbers.stream().parallel().isParallel() + " "
                + numbers.parallelStream().sequential().isParallel());

        Stream<Integer> mixed = numbers.stream().parallel().filter(number -> number > 5).sequential();
        Stream<Integer> mixedBack = numbers.stream().sequential().map(number -> number + 1).parallel();
        System.out.println(mixed.isParallel() + " " + mixedBack.isParallel());

        List<Integer> sequential = numbers.stream().filter(number -> number % 3 == 0).map(number -> number * 2)
                .toList();
        List<Integer> parallel = numbers.parallelStream().filter(number -> number % 3 == 0)
                .map(number -> number * 2).toList();
        System.out.println(sequential + " " + sequential.equals(parallel));

        System.out.println(numbers.parallelStream().mapToInt(Integer::intValue).sum() + " "
                + numbers.parallelStream().count() + " " + numbers.parallelStream().max(Integer::compare).get()
                + " " + numbers.parallelStream().anyMatch(number -> number == 13) + " "
                + numbers.parallelStream().map(String::valueOf).collect(Collectors.joining(",")).length());
    }
}
