// expect: output
// > [kb, ms, KB, MS]
import java.util.ArrayList;
import java.util.List;

public class Trap07Fixed {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("kb", "ms"));
        skus.addAll(skus.stream().map(String::toUpperCase).toList());
        System.out.println(skus);
    }
}
