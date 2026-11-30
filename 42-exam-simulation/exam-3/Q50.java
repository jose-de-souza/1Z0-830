// objective: Working with Streams and Lambda Expressions
// key: C
// expect: output
// > kb3 ms2 hd1 duplicate
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q50 {
    public static void main(String[] args) {
        List<String> words = List.of("kb", "ms", "hd", "kb", "kb", "ms");
        Map<String, Long> counts = words.stream().collect(Collectors.groupingBy(word -> word, Collectors.counting()));
        String top = counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> entry.getKey() + entry.getValue())
                .collect(Collectors.joining(" "));
        String result;
        try {
            words.stream().collect(Collectors.toMap(word -> word, String::length));
            result = "map";
        } catch (IllegalStateException e) {
            result = "duplicate";
        }
        System.out.println(top + " " + result);
    }
}
