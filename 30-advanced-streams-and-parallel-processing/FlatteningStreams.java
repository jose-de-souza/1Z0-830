import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Joins several streams into one, end to end and from the inside out. */
public class FlatteningStreams {
    record Order(String id, String region, List<String> skus) {
    }

    public static void main(String[] args) {
        List<Order> backlog = List.of(new Order("O-1", "NORTH", List.of("BOOK")));
        List<Order> current = List.of(new Order("O-2", "SOUTH", List.of("MUG", "BOOK")),
                new Order("O-3", "NORTH", List.of()), new Order("O-4", "NORTH", List.of("LAMP")));

        List<Order> orders = Stream.concat(backlog.stream(), current.stream()).toList();
        System.out.println(orders.stream().map(Order::id).toList());

        Stream<List<String>> lists = orders.stream().map(Order::skus);
        Stream<String> skus = orders.stream().flatMap(order -> order.skus().stream());
        System.out.println(lists.count() + " " + skus.toList());

        System.out.println(orders.stream().flatMap(order -> order.skus().stream()).distinct().sorted().toList()
                + " " + Stream.of("a-b", "c").flatMap(text -> Stream.of(text.split("-"))).toList() + " "
                + Stream.of(List.of(1, 2), List.<Integer>of(), List.of(3)).flatMap(List::stream).toList());

        Map<String, List<String>> skusByRegion = orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new,
                        Collectors.flatMapping(order -> order.skus().stream(), Collectors.toList())));
        System.out.println(skusByRegion);
    }
}
