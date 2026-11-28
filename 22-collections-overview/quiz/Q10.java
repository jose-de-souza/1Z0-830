// expect: output
// > true true false true false true
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q10 {
    public static void main(String[] args) {
        List<Integer> list = List.of(1, 2, 3);
        Set<Integer> hashed = Set.of(3, 2, 1);
        Set<Integer> sorted = new TreeSet<>(list);
        Set<Integer> linked = new LinkedHashSet<>(List.of(2, 3, 1));
        System.out.println(hashed.equals(sorted) + " " + sorted.equals(linked) + " " + list.equals(sorted) + " "
                + list.equals(new ArrayList<>(sorted)) + " " + list.equals(new ArrayList<>(linked)) + " "
                + (hashed.hashCode() == linked.hashCode()));
    }
}
