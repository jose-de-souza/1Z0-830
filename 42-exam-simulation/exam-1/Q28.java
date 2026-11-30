// objective: Working with Streams and Lambda Expressions
// key: A
// expect: output
// > A:high 2
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q28 {
    record Order(String id, int total) {
    }

    public static void main(String[] args) {
        var totals = Stream.of(new Order("B", 200), new Order("A", 100), new Order("A", 300))
                .collect(Collectors.toMap(Order::id, Order::total, Integer::sum, TreeMap::new));
        var entry = totals.firstEntry();
        var text = switch (entry.getValue()) {
            case Integer value when value > 300 -> entry.getKey() + ":high";
            default -> entry.getKey() + ":" + entry.getValue();
        };
        System.out.println(text + " " + totals.size());
    }
}
