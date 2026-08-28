import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Stateless stream operations for sales reporting. */
public final class OrderAnalytics {
    public List<String> concatenateIds(
            List<SalesOrder> backlog, List<SalesOrder> current) {
        return Stream.concat(backlog.stream(), current.stream())
                .map(SalesOrder::orderId)
                .toList();
    }

    public List<OrderLine> flattenLines(List<SalesOrder> orders) {
        return orders.stream()
                .flatMap(order -> order.lines().stream())
                .toList();
    }

    public int sequentialRevenue(List<SalesOrder> orders) {
        return orders.stream().mapToInt(SalesOrder::revenueCents).sum();
    }

    public int parallelRevenue(List<SalesOrder> orders) {
        return orders.parallelStream()
                .mapToInt(SalesOrder::revenueCents)
                .reduce(0, Math::addExact);
    }

    public Map<String, Integer> revenueByCategory(List<SalesOrder> orders) {
        return flattenLines(orders).stream().collect(Collectors.groupingBy(
                OrderLine::category,
                LinkedHashMap::new,
                Collectors.summingInt(OrderLine::revenueCents)));
    }

    public Map<Boolean, Long> countByExpedited(List<SalesOrder> orders) {
        return orders.stream().collect(Collectors.partitioningBy(
                SalesOrder::expedited, Collectors.counting()));
    }

    public Map<String, List<String>> skusByRegion(List<SalesOrder> orders) {
        return orders.stream().collect(Collectors.groupingBy(
                SalesOrder::region,
                LinkedHashMap::new,
                Collectors.flatMapping(
                        order -> order.lines().stream().map(OrderLine::sku),
                        Collectors.toList())));
    }

    public Map<String, Integer> unitsBySku(List<SalesOrder> orders) {
        return flattenLines(orders).stream().collect(Collectors.toMap(
                OrderLine::sku,
                OrderLine::quantity,
                Math::addExact,
                LinkedHashMap::new));
    }

    public Map<String, SalesOrder> uniqueByRegion(List<SalesOrder> orders) {
        return orders.stream().collect(Collectors.toMap(
                SalesOrder::region, Function.identity()));
    }

    public OptionalInt largestOrderRevenue(List<SalesOrder> orders) {
        return orders.stream().mapToInt(SalesOrder::revenueCents).max();
    }

    public IntSummaryStatistics quantityStatistics(List<SalesOrder> orders) {
        return flattenLines(orders).stream()
                .mapToInt(OrderLine::quantity)
                .summaryStatistics();
    }

    public SplitInspection inspectSplit(List<SalesOrder> orders) {
        Spliterator<SalesOrder> remainder = orders.spliterator();
        long originalEstimate = remainder.estimateSize();
        boolean ordered = remainder.hasCharacteristics(Spliterator.ORDERED);
        Spliterator<SalesOrder> split = remainder.trySplit();
        long splitEstimate = split == null ? 0 : split.estimateSize();
        long remainderEstimate = remainder.estimateSize();
        List<String> traversal = new ArrayList<>();
        if (split != null) {
            split.forEachRemaining(order -> traversal.add(order.orderId()));
        }
        remainder.forEachRemaining(order -> traversal.add(order.orderId()));
        return new SplitInspection(
                originalEstimate, splitEstimate, remainderEstimate, ordered, traversal);
    }
}