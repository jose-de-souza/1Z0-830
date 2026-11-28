import java.util.List;
import java.util.stream.Stream;

/** Shows when the steps of a pipeline run, and in which order. */
public class Laziness {
    public static void main(String[] args) {
        Stream<String> pipeline = Stream.of("kb", "ms", "cb")
                .filter(sku -> {
                    System.out.println("filter " + sku);
                    return !sku.equals("ms");
                })
                .map(sku -> {
                    System.out.println("map " + sku);
                    return sku.toUpperCase();
                });
        System.out.println("nothing has run yet");
        List<String> result = pipeline.toList();
        System.out.println(result);

        System.out.println(Stream.of("kb", "ms", "cb", "hd")
                .peek(sku -> System.out.println("looked at " + sku))
                .filter(sku -> sku.contains("s"))
                .findFirst()
                .orElse("none"));

        System.out.println(Stream.of(3, 1, 2)
                .peek(number -> System.out.println("before sorted " + number))
                .sorted()
                .peek(number -> System.out.println("after sorted " + number))
                .limit(2)
                .toList());
    }
}
