import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Creates streams from collections, arrays, values and functions. */
public class StreamSources {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10", "CB-7");
        String[] array = {"KB-21", "MS-10", "CB-7"};

        System.out.println(skus.stream().count() + " " + Arrays.stream(array).count() + " "
                + Stream.of("a", "b").count() + " " + Stream.of(array).count() + " " + Stream.empty().count());

        Map<String, Integer> stock = Map.of("KB-21", 10);
        System.out.println(stock.keySet().stream().count() + " " + stock.entrySet().stream().count() + " "
                + "a,b,c".chars().count() + " " + "x\ny".lines().count());

        System.out.println(Stream.iterate(1, number -> number * 2).limit(5).toList() + " "
                + Stream.iterate(1, number -> number < 50, number -> number * 3).toList() + " "
                + Stream.generate(() -> "x").limit(3).toList());

        System.out.println(IntStream.range(1, 4).boxed().toList() + " "
                + IntStream.rangeClosed(1, 4).boxed().toList() + " " + IntStream.of(7, 8).sum());

        int[] numbers = {1, 2, 3};
        System.out.println(Stream.of(numbers).count() + " " + Arrays.stream(numbers).count() + " "
                + Arrays.stream(array, 1, 3).toList());
    }
}
