import java.util.List;

/** Runs collector compositions and explicit Optional policies. */
public final class OrderReportApplication {
    private OrderReportApplication() {
    }

    public static void main(String[] args) {
        List<OrderSale> sales = List.of(
                new OrderSale("O-100", "ACCESSORY", "KB-21", 2, 700),
                new OrderSale("O-100", "ACCESSORY", "MS-10", 1, 400),
                new OrderSale("O-101", "STORAGE", "HD-5", 3, 600),
                new OrderSale("O-102", "ACCESSORY", "KB-21", 1, 700));
        var reports = new OrderReportService();

        System.out.println("Revenue: " + reports.revenueByCategory(sales));
        System.out.println("SKUs: " + reports.skusByCategory(sales));
        System.out.println("Value partitions: " + reports.lineCountsByValue(sales, 1_000));
        System.out.println("Nested counts: " + reports.lineCountsByCategoryAndSku(sales));
        System.out.println("Order totals: " + reports.totalsByOrder(sales));

        var statistics = reports.subtotalStatistics(sales);
        System.out.println("Statistics: " + statistics.getCount() + "/"
                + statistics.getMin() + "/" + statistics.getMax() + "/"
                + statistics.getSum());
        System.out.println("Orders: " + reports.joinedOrderIds(sales));

        String highest = reports.highestValueLine(sales)
                .map(OrderSale::orderId)
                .orElse("NONE");
        System.out.println("Highest order: " + highest);
        System.out.println("Missing category: " + reports.firstSkuInCategory(sales, "BOOK")
                .orElseGet(() -> "NONE"));

        String eager = reports.firstSkuInCategory(sales, "ACCESSORY")
                .orElse(fallbackSku());
        System.out.println("Eager result: " + eager);
        String lazy = reports.firstSkuInCategory(sales, "ACCESSORY")
                .orElseGet(OrderReportApplication::fallbackSku);
        System.out.println("Lazy result: " + lazy);
    }

    private static String fallbackSku() {
        System.out.println("Fallback evaluated");
        return "NONE";
    }
}