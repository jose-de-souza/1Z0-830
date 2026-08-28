import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Computes order analytics through reusable stream-producing methods. */
public final class OrderStreamAnalytics {
    public List<String> highValueSkus(List<OrderLine> lines, int minimumCents) {
        return lines.stream()
                .filter(line -> line.subtotalCents() >= minimumCents)
                .map(OrderLine::sku)
                .distinct()
                .sorted()
                .toList();
    }

    public int totalCents(List<OrderLine> lines) {
        return lines.stream()
                .mapToInt(OrderLine::subtotalCents)
                .reduce(0, Integer::sum);
    }

    public List<String> expandedSkus(List<OrderLine> lines) {
        return lines.stream()
                .<String>mapMulti((line, output) -> {
                    for (int count = 0; count < line.quantity(); count++) {
                        output.accept(line.sku());
                    }
                })
                .toList();
    }

    public List<Integer> shippingWindow() {
        return IntStream.rangeClosed(1, 8)
                .dropWhile(day -> day < 3)
                .takeWhile(day -> day < 7)
                .boxed()
                .toList();
    }

    public long generatedLabels() {
        return Stream.generate(() -> "LABEL")
                .limit(3)
                .count();
    }
}