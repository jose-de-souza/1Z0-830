import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Collects stream elements into one number or one element. */
public class SummaryCollectors {
    record Sale(String sku, int cents) {
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("KB-21", 1400), new Sale("MS-10", 400), new Sale("HD-5", 1800));
        List<Sale> none = List.of();

        Long count = sales.stream().collect(Collectors.counting());
        Integer sum = sales.stream().collect(Collectors.summingInt(Sale::cents));
        Double average = sales.stream().collect(Collectors.averagingInt(Sale::cents));
        Optional<Sale> largest = sales.stream().collect(Collectors.maxBy(Comparator.comparingInt(Sale::cents)));
        Optional<Sale> smallest = sales.stream().collect(Collectors.minBy(Comparator.comparingInt(Sale::cents)));
        System.out.println(count + " " + sum + " " + average + " " + largest.get().sku() + " "
                + smallest.get().sku());

        System.out.println(none.stream().collect(Collectors.counting()) + " "
                + none.stream().collect(Collectors.summingInt(Sale::cents)) + " "
                + none.stream().collect(Collectors.averagingInt(Sale::cents)) + " "
                + none.stream().collect(Collectors.maxBy(Comparator.comparingInt(Sale::cents))));

        IntSummaryStatistics statistics = sales.stream().collect(Collectors.summarizingInt(Sale::cents));
        System.out.println(statistics.getCount() + " " + statistics.getMin() + " " + statistics.getMax() + " "
                + statistics.getSum() + " " + statistics.getAverage());

        String range = sales.stream().collect(Collectors.teeing(
                Collectors.minBy(Comparator.comparingInt(Sale::cents)),
                Collectors.maxBy(Comparator.comparingInt(Sale::cents)),
                (low, high) -> low.get().cents() + " to " + high.get().cents()));
        System.out.println(range);
    }
}
