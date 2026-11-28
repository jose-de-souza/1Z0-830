// expect: output
// > 1:2 2:1 3:1 4:NPE 5:NPE
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

public class Q09 {
    public static void main(String[] args) {
        List<Collection<String>> all = List.of(new ArrayList<>(), new HashSet<>(), new LinkedHashSet<>(),
                new TreeSet<>(), new ArrayDeque<>());
        int attempt = 0;
        for (Collection<String> collection : all) {
            attempt++;
            try {
                collection.add(null);
                collection.add(null);
                System.out.print(attempt + ":" + collection.size() + " ");
            } catch (NullPointerException problem) {
                System.out.print(attempt + ":NPE ");
            }
        }
        System.out.println();
    }
}
