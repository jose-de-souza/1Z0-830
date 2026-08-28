import java.util.List;
import java.util.stream.Stream;

/** Runs deterministic sequential and parallel order analytics. */
public final class OrderAnalyticsApplication {
    private OrderAnalyticsApplication() {
    }

    public static void main(String[] args) {
        List<SalesOrder> backlog = List.of(new SalesOrder(
                "O-1200", "NORTH", false,
                List.of(new OrderLine("BOOK", "MEDIA", 2, 1500))));
        List<SalesOrder> current = List.of(
                new SalesOrder("O-1201", "SOUTH", true, List.of(
                        new OrderLine("MUG", "HOME", 1, 1200),
                        new OrderLine("BOOK", "MEDIA", 1, 1500))),
                new SalesOrder("O-1202", "NORTH", false, List.of(
                        new OrderLine("LAMP", "HOME", 2, 2500))));
        List<SalesOrder> orders = Stream.concat(backlog.stream(), current.stream()).toList();

        var analytics = new OrderAnalytics();
        System.out.println("Ids: " + analytics.concatenateIds(backlog, current));
        System.out.println("Lines: count=" + analytics.flattenLines(orders).size()
                + " unitsBySku=" + analytics.unitsBySku(orders));
        System.out.println("Collectors: category="
                + analytics.revenueByCategory(orders)
                + " expedited=" + analytics.countByExpedited(orders));
        System.out.println("Nested: " + analytics.skusByRegion(orders));

        int sequential = analytics.sequentialRevenue(orders);
        int parallel = analytics.parallelRevenue(orders);
        System.out.println("Reduction: sequential=" + sequential
                + " parallel=" + parallel);

        var maximum = analytics.largestOrderRevenue(orders);
        var emptyMaximum = analytics.largestOrderRevenue(List.of());
        var statistics = analytics.quantityStatistics(orders);
        System.out.println("Primitive: max=" + maximum.orElse(-1)
                + " empty=" + emptyMaximum.isEmpty()
                + " stats=" + statistics.getCount() + "/"
                + statistics.getSum() + "/" + statistics.getMax());

        try {
            analytics.uniqueByRegion(orders);
        } catch (IllegalStateException exception) {
            System.out.println("Duplicate key: " + exception.getClass().getSimpleName());
        }

        System.out.println("Split: " + analytics.inspectSplit(orders));
    }
}