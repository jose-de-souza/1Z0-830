// expect: throws java.lang.IllegalArgumentException
import java.util.Set;

public class Trap01 {
    public static void main(String[] args) {
        String again = "KB-21";
        Set<String> skus = Set.of("KB-21", "MS-10", again);
        System.out.println(skus.size());
    }
}
