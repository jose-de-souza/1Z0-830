import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Splits stream elements into the two groups true and false. */
public class Partitioning {
    public static void main(String[] args) {
        List<Integer> cents = List.of(1400, 400, 1800, 700);

        Map<Boolean, List<Integer>> byValue = cents.stream()
                .collect(Collectors.partitioningBy(amount -> amount >= 1000));
        System.out.println(byValue + " " + byValue.get(true));

        Map<Boolean, Long> counts = cents.stream()
                .collect(Collectors.partitioningBy(amount -> amount >= 1000, Collectors.counting()));
        Map<Boolean, Integer> sums = cents.stream()
                .collect(Collectors.partitioningBy(amount -> amount >= 1000, Collectors.summingInt(amount -> amount)));
        System.out.println(counts + " " + sums);

        Map<Boolean, List<Integer>> allSmall = cents.stream()
                .collect(Collectors.partitioningBy(amount -> amount > 5000));
        Map<Boolean, List<Integer>> grouped = cents.stream()
                .collect(Collectors.groupingBy(amount -> amount > 5000));
        Map<Boolean, List<Integer>> ofNothing = List.<Integer>of().stream()
                .collect(Collectors.partitioningBy(amount -> amount > 5000));
        System.out.println(allSmall + " " + grouped + " " + ofNothing);
    }
}
