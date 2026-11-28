import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Collects stream elements into lists, sets and one string. */
public class BasicCollectors {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10", "KB-21", "CB-7");

        List<String> list = skus.stream().filter(sku -> sku.length() > 4).collect(Collectors.toList());
        list.add("added later");
        Set<String> set = skus.stream().collect(Collectors.toSet());
        TreeSet<String> sorted = skus.stream().collect(Collectors.toCollection(TreeSet::new));
        LinkedList<String> linked = skus.stream().collect(Collectors.toCollection(LinkedList::new));
        System.out.println(list + " " + set.size() + " " + sorted + " " + linked.getLast());

        List<String> fixed = skus.stream().collect(Collectors.toUnmodifiableList());
        List<String> alsoFixed = skus.stream().toList();
        try {
            fixed.add("x");
        } catch (UnsupportedOperationException problem) {
            System.out.println(alsoFixed.size() + " toUnmodifiableList and toList() cannot be changed");
        }

        System.out.println(skus.stream().collect(Collectors.joining()) + " | "
                + skus.stream().collect(Collectors.joining(", ")) + " | "
                + skus.stream().distinct().collect(Collectors.joining(", ", "[", "]")) + " | "
                + new ArrayList<String>().stream().collect(Collectors.joining(", ", "[", "]")));
    }
}
