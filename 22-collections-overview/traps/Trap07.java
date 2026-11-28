// expect: does not compile
// message: cannot find symbol
// message: method get(int)
import java.util.LinkedHashSet;
import java.util.Set;

public class Trap07 {
    public static void main(String[] args) {
        Set<String> skus = new LinkedHashSet<>(Set.of("KB-21"));
        System.out.println(skus.get(0));
    }
}
