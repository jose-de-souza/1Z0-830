// expect: output
// > 2
import java.util.List;
import java.util.Set;

public class Trap01Fixed {
    public static void main(String[] args) {
        String again = "KB-21";
        Set<String> skus = Set.copyOf(List.of("KB-21", "MS-10", again));
        System.out.println(skus.size());
    }
}
