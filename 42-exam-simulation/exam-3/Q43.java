// objective: Working with Streams and Lambda Expressions
// key: E
// expect: output
// > {in=[kb], out=[hd], usb=[]} {false=3, true=1}
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q43 {
    record Item(String type, String name, int price) {
    }

    public static void main(String[] args) {
        List<Item> items = List.of(new Item("in", "kb", 50), new Item("in", "ms", 20), new Item("out", "hd", 80),
                new Item("usb", "cable", 5));
        Map<String, List<String>> names = items.stream().collect(Collectors.groupingBy(Item::type, TreeMap::new,
                Collectors.filtering(item -> item.price() > 30, Collectors.mapping(Item::name, Collectors.toList()))));
        Map<Boolean, Long> counts = items.stream().collect(Collectors.partitioningBy(item -> item.price() > 60, Collectors.counting()));
        System.out.println(names + " " + counts);
    }
}
