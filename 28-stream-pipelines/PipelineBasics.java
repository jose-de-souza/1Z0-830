import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Builds a pipeline step by step and shows what a stream is not. */
public class PipelineBasics {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("kb-21", "ms-10", "cb-7", "kb-21"));

        List<String> result = skus.stream()
                .filter(sku -> sku.startsWith("k") || sku.startsWith("c"))
                .map(String::toUpperCase)
                .distinct()
                .sorted()
                .toList();
        System.out.println(result + " " + skus);

        Stream<String> source = skus.stream();
        Stream<String> filtered = source.filter(sku -> sku.length() > 4);
        Stream<Integer> lengths = filtered.map(String::length);
        System.out.println(lengths.toList());

        Stream<String> late = skus.stream();
        skus.add("hd-5");
        System.out.println(late.count());

        Stream<String> once = skus.stream();
        System.out.println(once.count());
        try {
            System.out.println(once.count());
        } catch (IllegalStateException problem) {
            System.out.println("a stream can be used once");
        }
        try {
            source.count();
        } catch (IllegalStateException problem) {
            System.out.println("and each step can be continued once");
        }
    }
}
