// expect: output
// > [a, c, d, b, e] ea ea
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;

public class Q08 {
    public static void main(String[] args) {
        SequencedSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c", "d"));
        set.addLast("b");
        set.add("a");
        SequencedSet<String> back = set.reversed();
        back.addFirst("e");
        System.out.println(set + " " + back.getFirst() + set.getFirst() + " " + set.removeLast() + back.removeLast());
    }
}
