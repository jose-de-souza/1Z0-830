// expect: output
// > [O-1, O-2, O-3] 4 {NORTH=[BOOK, LAMP], SOUTH=[MUG, BOOK]}
// > 10700 true 6
// > 5000 false 4/6/2 1675.0
// > [O-1, O-2, O-3] #1 #2 #3 O-1
import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class RegionReport {
    record Line(String sku, int quantity, int cents) {
        int revenue() {
            return quantity * cents;
        }
    }

    record Order(String id, String region, List<Line> lines) {
        int revenue() {
            return lines.stream().mapToInt(Line::revenue).sum();
        }
    }

    static List<Line> allLines(List<Order> orders) {
        return orders.stream().flatMap(order -> order.lines().stream()).toList();
    }

    static Map<String, List<String>> skusByRegion(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new,
                        Collectors.flatMapping(order -> order.lines().stream().map(Line::sku), Collectors.toList())));
    }

    static OptionalInt largestRevenue(List<Order> orders) {
        return orders.stream().mapToInt(Order::revenue).max();
    }

    public static void main(String[] args) {
        List<Order> backlog = List.of(new Order("O-1", "NORTH", List.of(new Line("BOOK", 2, 1500))));
        List<Order> current = List.of(
                new Order("O-2", "SOUTH", List.of(new Line("MUG", 1, 1200), new Line("BOOK", 1, 1500))),
                new Order("O-3", "NORTH", List.of(new Line("LAMP", 2, 2500))));
        List<Order> orders = Stream.concat(backlog.stream(), current.stream()).toList();

        System.out.println(orders.stream().map(Order::id).toList() + " " + allLines(orders).size() + " "
                + skusByRegion(orders));

        int sequential = orders.stream().mapToInt(Order::revenue).sum();
        int parallel = orders.parallelStream().map(Order::revenue).reduce(0, Integer::sum);
        int units = orders.parallelStream()
                .reduce(0, (total, order) -> total + order.lines().stream().mapToInt(Line::quantity).sum(),
                        Integer::sum);
        System.out.println(sequential + " " + (sequential == parallel) + " " + units);

        IntSummaryStatistics quantities = allLines(orders).stream().mapToInt(Line::quantity).summaryStatistics();
        System.out.println(largestRevenue(orders).getAsInt() + " " + largestRevenue(List.of()).isPresent() + " "
                + quantities.getCount() + "/" + quantities.getSum() + "/" + quantities.getMax() + " "
                + allLines(orders).stream().mapToInt(Line::cents).average().orElse(0));

        ArrayList<String> ids = orders.parallelStream().map(Order::id)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        System.out.println(ids + " " + IntStream.rangeClosed(1, orders.size()).mapToObj(number -> "#" + number)
                .collect(Collectors.joining(" ")) + " "
                + orders.parallelStream().filter(order -> order.region().equals("NORTH")).findFirst().get().id());
    }
}
