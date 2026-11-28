// expect: throws java.util.ConcurrentModificationException
import java.util.ArrayList;
import java.util.List;

public class Trap07 {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("kb", "ms"));
        skus.stream().forEach(sku -> skus.add(sku.toUpperCase()));
        System.out.println(skus);
    }
}
