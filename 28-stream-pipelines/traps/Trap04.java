// expect: throws java.lang.UnsupportedOperationException
import java.util.List;
import java.util.stream.Stream;

public class Trap04 {
    public static void main(String[] args) {
        List<String> skus = Stream.of("KB-21", "MS-10").filter(sku -> sku.contains("-")).toList();
        skus.add("CB-7");
        System.out.println(skus);
    }
}
