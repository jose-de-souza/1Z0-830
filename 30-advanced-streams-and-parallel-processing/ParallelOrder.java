import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Shows which operations keep the encounter order in a parallel stream. */
public class ParallelOrder {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.rangeClosed(1, 20).boxed().toList();

        numbers.parallelStream().filter(number -> number <= 5).forEachOrdered(number -> System.out.print(number));
        System.out.println();

        List<Integer> seen = new ArrayList<>();
        numbers.parallelStream().filter(number -> number <= 5).forEachOrdered(seen::add);
        System.out.println(seen);

        System.out.println(numbers.parallelStream().filter(number -> number > 7).findFirst().get() + " "
                + numbers.parallelStream().limit(3).toList() + " " + numbers.parallelStream().skip(17).toList()
                + " " + numbers.parallelStream().takeWhile(number -> number < 4).toList());

        System.out.println(numbers.parallelStream().map(number -> number % 10).distinct()
                .collect(Collectors.toList()) + " "
                + numbers.parallelStream().sorted((first, second) -> second - first).limit(2).toList());

        int anyOfThem = numbers.parallelStream().filter(number -> number > 7).findAny().get();
        long unorderedCount = numbers.parallelStream().unordered().limit(3).count();
        System.out.println((anyOfThem > 7) + " " + unorderedCount);
    }
}
