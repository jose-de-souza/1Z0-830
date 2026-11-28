import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Uses each intermediate operation once. */
public class IntermediateSteps {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(5, 3, 8, 3, 1, 9, 2);

        System.out.println("filter    " + numbers.stream().filter(number -> number > 2).toList());
        System.out.println("map       " + numbers.stream().map(number -> number * 10).toList());
        System.out.println("map       " + numbers.stream().map(number -> "n" + number).toList());
        System.out.println("distinct  " + numbers.stream().distinct().toList());
        System.out.println("sorted    " + numbers.stream().sorted().toList());
        System.out.println("sorted    " + numbers.stream().sorted(Comparator.reverseOrder()).toList());
        System.out.println("limit     " + numbers.stream().limit(3).toList());
        System.out.println("skip      " + numbers.stream().skip(3).toList());
        System.out.println("skip      " + numbers.stream().skip(10).toList());
        System.out.println("takeWhile " + numbers.stream().takeWhile(number -> number > 2).toList());
        System.out.println("dropWhile " + numbers.stream().dropWhile(number -> number > 2).toList());
        System.out.println("mapToInt  " + numbers.stream().mapToInt(number -> number).sum());
        System.out.println("mapMulti  " + Stream.of("ab", "c").<String>mapMulti((text, output) -> {
            output.accept(text);
            output.accept(text.toUpperCase());
        }).toList());

        System.out.println(numbers.stream().sorted().distinct().skip(1).limit(3).map(number -> number * number)
                .toList());
    }
}
