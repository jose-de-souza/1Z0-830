// expect: output
// > [HD-5, KB-21] [] 4300 0
// > KB-21 1800 false
// > true true 2 [MS-10, KB-21]
// > [W1, W2, W3, W4] HD-5
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class OrderReport {
    record Line(String sku, String category, int quantity, int cents) {
        int subtotal() {
            return quantity * cents;
        }
    }

    static List<String> skusOver(List<Line> lines, int minimum) {
        return lines.stream()
                .filter(line -> line.subtotal() >= minimum)
                .map(Line::sku)
                .distinct()
                .sorted()
                .toList();
    }

    static int total(List<Line> lines) {
        return lines.stream().map(Line::subtotal).reduce(0, Integer::sum);
    }

    static Optional<Line> largest(List<Line> lines, String category) {
        return lines.stream()
                .filter(line -> line.category().equals(category))
                .max(Comparator.comparingInt(Line::subtotal));
    }

    public static void main(String[] args) {
        List<Line> lines = List.of(new Line("KB-21", "ACCESSORY", 2, 700), new Line("MS-10", "ACCESSORY", 1, 400),
                new Line("KB-21", "ACCESSORY", 1, 700), new Line("HD-5", "STORAGE", 3, 600));

        System.out.println(skusOver(lines, 1000) + " " + skusOver(lines, 5000) + " " + total(lines) + " "
                + total(List.of()));
        System.out.println(largest(lines, "ACCESSORY").get().sku() + " " + largest(lines, "STORAGE").get().subtotal()
                + " " + largest(lines, "SOFTWARE").isPresent());
        System.out.println(lines.stream().anyMatch(line -> line.quantity() > 2) + " "
                + lines.stream().allMatch(line -> line.cents() >= 400) + " "
                + lines.stream().map(Line::category).distinct().count() + " "
                + lines.stream().skip(1).limit(2).map(Line::sku).toList());
        System.out.println(Stream.iterate(1, week -> week + 1)
                .map(week -> "W" + week)
                .limit(lines.size())
                .toList() + " "
                + lines.stream().sorted(Comparator.comparing(Line::subtotal).reversed()).map(Line::sku).findFirst()
                        .orElse("none"));
    }
}
