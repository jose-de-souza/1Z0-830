import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Builds deterministic sales reports with composed collectors. */
public final class OrderReportService {
    public Map<String, Integer> revenueByCategory(List<OrderSale> sales) {
        return sales.stream().collect(Collectors.groupingBy(
                OrderSale::category,
                LinkedHashMap::new,
                Collectors.summingInt(OrderSale::subtotalCents)));
    }

    public Map<String, Set<String>> skusByCategory(List<OrderSale> sales) {
        return sales.stream().collect(Collectors.groupingBy(
                OrderSale::category,
                LinkedHashMap::new,
                Collectors.mapping(OrderSale::sku, Collectors.toCollection(TreeSet::new))));
    }

    public Map<Boolean, Long> lineCountsByValue(List<OrderSale> sales, int minimumCents) {
        return sales.stream().collect(Collectors.partitioningBy(
                sale -> sale.subtotalCents() >= minimumCents,
                Collectors.counting()));
    }

    public Map<String, Map<String, Long>> lineCountsByCategoryAndSku(List<OrderSale> sales) {
        return sales.stream().collect(Collectors.groupingBy(
                OrderSale::category,
                LinkedHashMap::new,
                Collectors.groupingBy(
                        OrderSale::sku,
                        LinkedHashMap::new,
                        Collectors.counting())));
    }

    public Map<String, Integer> totalsByOrder(List<OrderSale> sales) {
        return sales.stream().collect(Collectors.toMap(
                OrderSale::orderId,
                OrderSale::subtotalCents,
                Integer::sum,
                LinkedHashMap::new));
    }

    public IntSummaryStatistics subtotalStatistics(List<OrderSale> sales) {
        return sales.stream().collect(Collectors.summarizingInt(OrderSale::subtotalCents));
    }

    public String joinedOrderIds(List<OrderSale> sales) {
        return sales.stream()
                .map(OrderSale::orderId)
                .distinct()
                .collect(Collectors.joining(", ", "[", "]"));
    }

    public Optional<OrderSale> highestValueLine(List<OrderSale> sales) {
        return sales.stream().max(Comparator.comparingInt(OrderSale::subtotalCents));
    }

    public Optional<String> firstSkuInCategory(List<OrderSale> sales, String category) {
        return sales.stream()
                .filter(sale -> sale.category().equals(category))
                .map(OrderSale::sku)
                .findFirst();
    }
}