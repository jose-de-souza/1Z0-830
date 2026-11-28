// expect: output
// > joined 1a 1b 2c [b, c]
import java.util.List;
import java.util.stream.Stream;

public class Q02 {
    public static void main(String[] args) {
        Stream<String> first = Stream.of("a", "b").peek(letter -> System.out.print("1" + letter + " "));
        Stream<String> second = Stream.of("c", "d").peek(letter -> System.out.print("2" + letter + " "));
        Stream<String> both = Stream.concat(first, second);
        System.out.print("joined ");
        List<String> result = both.skip(1).limit(2).toList();
        System.out.println(result);
    }
}
