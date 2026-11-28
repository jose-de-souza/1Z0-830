import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Combines all elements of a stream into one value. */
public class Reduction {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(4, 1, 3);

        int sum = numbers.stream().reduce(0, (total, number) -> total + number);
        int product = numbers.stream().reduce(1, (total, number) -> total * number);
        int max = numbers.stream().reduce(Integer.MIN_VALUE, Integer::max);
        String joined = Stream.of("a", "b", "c").reduce("", String::concat);
        String traced = Stream.of("a", "b", "c").reduce(">", (text, letter) -> "(" + text + letter + ")");
        System.out.println(sum + " " + product + " " + max + " " + joined + " " + traced);

        Optional<Integer> withoutStart = numbers.stream().reduce(Integer::sum);
        Optional<Integer> ofNothing = Stream.<Integer>empty().reduce(Integer::sum);
        int withStart = Stream.<Integer>empty().reduce(0, Integer::sum);
        System.out.println(withoutStart + " " + withoutStart.get() + " " + ofNothing + " " + withStart + " "
                + Stream.of(7).reduce((first, second) -> first * 100 + second));

        System.out.println(numbers.stream().mapToInt(Integer::intValue).sum() + " "
                + numbers.stream().mapToInt(Integer::intValue).max().getAsInt() + " "
                + numbers.stream().mapToInt(Integer::intValue).average().getAsDouble());
    }
}
