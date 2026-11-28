// expect: output
// > [KB-21, null]
import java.util.LinkedHashSet;
import java.util.Set;

public class Trap06Fixed {
    public static void main(String[] args) {
        Set<String> skus = new LinkedHashSet<>();
        skus.add("KB-21");
        skus.add(null);
        System.out.println(skus);
    }
}
