import java.util.List;

/** Runs lazy and terminal stream operations over order lines. */
public final class OrderStreamApplication {
    private OrderStreamApplication() {
    }

    public static void main(String[] args) {
        List<OrderLine> lines = List.of(
                new OrderLine("KB-21", "ACCESSORY", 2, 700),
                new OrderLine("MS-10", "ACCESSORY", 1, 400),
                new OrderLine("KB-21", "ACCESSORY", 1, 700),
                new OrderLine("HD-5", "STORAGE", 3, 600));
        var analytics = new OrderStreamAnalytics();

        System.out.println("High value: " + analytics.highValueSkus(lines, 1_000));
        System.out.println("Total cents: " + analytics.totalCents(lines));
        System.out.println("Expanded: " + analytics.expandedSkus(lines));
        System.out.println("Shipping window: " + analytics.shippingWindow());
        System.out.println("Generated labels: " + analytics.generatedLabels());
        System.out.println("Any storage: "
                + lines.stream().anyMatch(line -> line.category().equals("STORAGE")));
        System.out.println("First accessory: " + lines.stream()
                .filter(line -> line.category().equals("ACCESSORY"))
                .map(OrderLine::sku)
                .findFirst()
                .orElse("NONE"));

        var consumed = lines.stream();
        System.out.println("Consumed count: " + consumed.count());
        try {
            consumed.findAny();
        } catch (IllegalStateException exception) {
            System.out.println("Reuse rejected");
        }
    }
}