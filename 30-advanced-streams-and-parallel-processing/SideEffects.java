import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.stream.Collectors;

/** Shows what the lambdas of a pipeline must not do. */
public class SideEffects {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("kb", "ms", "cb"));

        try {
            skus.stream().forEach(sku -> {
                if (sku.equals("kb")) {
                    skus.add("hd");
                }
            });
        } catch (ConcurrentModificationException problem) {
            System.out.println("the source was changed while the pipeline ran: " + skus);
        }

        List<String> filledFromOutside = new ArrayList<>();
        skus.stream().map(String::toUpperCase).forEach(filledFromOutside::add);
        List<String> collected = skus.stream().map(String::toUpperCase).collect(Collectors.toList());
        List<String> collectedInParallel = skus.parallelStream().map(String::toUpperCase)
                .collect(Collectors.toList());
        System.out.println(filledFromOutside + " " + collected.equals(filledFromOutside) + " "
                + collectedInParallel.equals(collected));

        int[] position = {0};
        List<String> numbered = skus.stream().map(sku -> ++position[0] + ":" + sku).toList();
        System.out.println(numbered);
    }
}
