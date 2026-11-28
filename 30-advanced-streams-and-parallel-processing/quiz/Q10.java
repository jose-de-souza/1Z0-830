// expect: output
// > {N=[2, 5, 3], S=[1]} {N=2, S=2} 11 2
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q10 {
    record Order(String region, List<Integer> quantities) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(new Order("N", List.of(2, 5)), new Order("S", List.of(1)),
                new Order("N", List.of(3)), new Order("S", List.of()));
        Map<String, List<Integer>> a = orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new,
                        Collectors.flatMapping(order -> order.quantities().stream(), Collectors.toList())));
        Map<String, Long> b = orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new, Collectors.counting()));
        int c = orders.stream().flatMap(order -> order.quantities().stream()).mapToInt(Integer::intValue).sum();
        System.out.println(a + " " + b + " " + c + " "
                + orders.stream().mapToInt(order -> order.quantities().size()).max().getAsInt());
    }
}
