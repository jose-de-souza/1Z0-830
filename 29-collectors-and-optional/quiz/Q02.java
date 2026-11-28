// expect: output
// > {false=[3], true=[8, 5, 12]} {false=4, true=0} {false=[3, 8, 5, 12]} false
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q02 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(3, 8, 5, 12);
        Map<Boolean, List<Integer>> a = numbers.stream().collect(Collectors.partitioningBy(n -> n > 4));
        Map<Boolean, Long> b = numbers.stream().collect(Collectors.partitioningBy(n -> n > 20, Collectors.counting()));
        Map<Boolean, List<Integer>> c = numbers.stream().collect(Collectors.groupingBy(n -> n > 20));
        System.out.println(a + " " + b + " " + c + " " + c.containsKey(true));
    }
}
