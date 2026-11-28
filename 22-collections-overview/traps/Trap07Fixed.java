// expect: output
// > KB-21
import java.util.LinkedHashSet;
import java.util.Set;

public class Trap07Fixed {
    public static void main(String[] args) {
        LinkedHashSet<String> skus = new LinkedHashSet<>(Set.of("KB-21"));
        System.out.println(skus.getFirst());
    }
}
