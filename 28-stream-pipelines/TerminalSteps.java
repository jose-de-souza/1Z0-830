import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Uses each terminal operation once, on a stream with elements and on an empty one. */
public class TerminalSteps {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10", "CB-7", "HD-5");

        skus.stream().forEach(sku -> System.out.print(sku + " "));
        System.out.println();
        System.out.println(skus.stream().count() + " " + skus.stream().toList().size() + " "
                + Arrays.toString(skus.stream().toArray()) + " " + skus.stream().toArray(String[]::new).length);

        Optional<String> smallest = skus.stream().min(Comparator.naturalOrder());
        Optional<String> longest = skus.stream().max(Comparator.comparing(String::length));
        Optional<String> first = skus.stream().filter(sku -> sku.contains("-1")).findFirst();
        System.out.println(smallest.get() + " " + longest.get() + " " + first.get() + " " + first.isPresent());

        System.out.println(skus.stream().anyMatch(sku -> sku.startsWith("K")) + " "
                + skus.stream().allMatch(sku -> sku.contains("-")) + " "
                + skus.stream().noneMatch(sku -> sku.isEmpty()));

        System.out.println(Stream.<String>empty().anyMatch(sku -> true) + " "
                + Stream.<String>empty().allMatch(sku -> false) + " "
                + Stream.<String>empty().noneMatch(sku -> true) + " " + Stream.<String>empty().count() + " "
                + Stream.<String>empty().findFirst() + " " + Stream.<String>empty().findFirst().isPresent() + " "
                + Stream.<String>empty().max(Comparator.naturalOrder()).orElse("none") + " "
                + Stream.<String>empty().toList());
    }
}
