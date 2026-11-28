// expect: output
// > [KB-21, MS-10, CB-7]
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Trap04Fixed {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(Stream.of("KB-21", "MS-10").filter(sku -> sku.contains("-")).toList());
        skus.add("CB-7");
        System.out.println(skus);
    }
}
