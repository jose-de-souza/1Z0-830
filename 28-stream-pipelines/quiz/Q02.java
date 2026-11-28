// expect: output
// > Bkb Bms Bcb 3 3
import java.util.List;
import java.util.stream.Stream;

public class Q02 {
    public static void main(String[] args) {
        List<String> skus = List.of("kb", "ms", "cb");
        Stream<String> first = skus.stream().peek(sku -> System.out.print("A" + sku + " "));
        Stream<String> second = skus.stream().filter(sku -> {
            System.out.print("B" + sku + " ");
            return true;
        });
        long third = skus.stream().peek(sku -> System.out.print("C" + sku + " ")).count();
        System.out.println(third + " " + second.count());
    }
}
