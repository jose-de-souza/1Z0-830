// expect: throws java.lang.IllegalArgumentException
// > [1, 3, 4] [5, 7] [3, 4, 5] 5
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

public class Q02 {
    public static void main(String[] args) {
        TreeSet<Integer> all = new TreeSet<>(List.of(1, 3, 5, 7, 9));
        SortedSet<Integer> head = all.headSet(5);
        SortedSet<Integer> tail = all.tailSet(5);
        SortedSet<Integer> middle = all.subSet(3, 7);
        all.add(4);
        tail.remove(9);
        System.out.println(head + " " + tail + " " + middle + " " + all.size());
        head.add(6);
        System.out.println(all);
    }
}
