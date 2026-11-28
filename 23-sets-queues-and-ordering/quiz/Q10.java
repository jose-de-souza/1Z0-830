// expect: output
// > [4, 3] [1, 2] [1, 2, 3, 4, 5] true true
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q10 {
    public static void main(String[] args) {
        Set<Integer> a = new LinkedHashSet<>(List.of(4, 1, 3, 2));
        Set<Integer> b = new TreeSet<>(List.of(3, 4, 5));
        Set<Integer> both = new LinkedHashSet<>(a);
        both.retainAll(b);
        Set<Integer> onlyA = new TreeSet<>(a);
        onlyA.removeAll(b);
        b.addAll(a);
        System.out.println(both + " " + onlyA + " " + b + " " + a.containsAll(both) + " "
                + new HashSet<>(both).equals(Set.of(3, 4)));
    }
}
