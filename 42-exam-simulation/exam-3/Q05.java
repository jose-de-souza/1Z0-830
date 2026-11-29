// objective: Working with Arrays and Collections
// key: D
// expect: output
// > true false [c, a] 1 5 [1, 3]
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q05 {
    public static void main(String[] args) {
        Set<String> hash = new HashSet<>();
        boolean first = hash.add("a");
        boolean second = hash.add("a");
        Set<String> linked = new LinkedHashSet<>(List.of("c", "a", "b"));
        linked.retainAll(Set.of("a", "c", "x"));
        TreeSet<Integer> tree = new TreeSet<>(List.of(5, 1, 3));
        System.out.println(first + " " + second + " " + linked + " " + tree.first() + " " + tree.ceiling(4) + " "
                + tree.headSet(3, true));
    }
}
