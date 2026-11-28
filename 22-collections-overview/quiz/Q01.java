// expect: output
// > [c, a, c, b] [c, a, b] [a, b, c] [c, a, c, b]
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

public class Q01 {
    public static void main(String[] args) {
        List<Collection<String>> all = List.of(new ArrayList<>(), new LinkedHashSet<>(), new TreeSet<>(),
                new ArrayDeque<>());
        for (Collection<String> collection : all) {
            for (String item : new String[] {"c", "a", "c", "b"}) {
                collection.add(item);
            }
            System.out.print(collection + " ");
        }
        System.out.println();
    }
}
