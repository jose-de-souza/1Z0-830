// expect: throws java.lang.NullPointerException
import java.util.Set;
import java.util.TreeSet;

public class Trap06 {
    public static void main(String[] args) {
        Set<String> skus = new TreeSet<>();
        skus.add("KB-21");
        skus.add(null);
        System.out.println(skus);
    }
}
