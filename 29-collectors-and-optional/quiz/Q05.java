// expect: does not compile
// message: Map<Integer, Integer> c = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
// message: Map<String, List<String>> e = words.stream().collect(Collectors.partitioningBy(String::isEmpty));
// message: int g = words.stream().collect(Collectors.averagingInt(String::length));
// message: 3 errors
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q05 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear");
        Map<Integer, List<String>> a = words.stream().collect(Collectors.groupingBy(String::length));
        Map<Integer, Long> b = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        Map<Integer, Integer> c = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        Map<Boolean, List<String>> d = words.stream().collect(Collectors.partitioningBy(String::isEmpty));
        Map<String, List<String>> e = words.stream().collect(Collectors.partitioningBy(String::isEmpty));
        Double f = words.stream().collect(Collectors.averagingInt(String::length));
        int g = words.stream().collect(Collectors.averagingInt(String::length));
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
