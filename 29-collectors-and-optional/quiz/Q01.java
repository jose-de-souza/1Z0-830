// expect: output
// > {3=4, 4=2, 5=1} {3=acef, 4=bd, 5=g}
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q01 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear", "cat", "deer", "elk", "fox", "goose");
        Map<Integer, Long> counts = words.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.counting()));
        Map<Integer, String> joined = words.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new,
                        Collectors.mapping(word -> word.substring(0, 1), Collectors.joining())));
        System.out.println(counts + " " + joined);
    }
}
