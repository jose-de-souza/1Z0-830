// expect: output
// > [Cb, kb, MS] true false true 2
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q05 {
    public static void main(String[] args) {
        Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        set.addAll(List.of("kb", "MS", "KB", "ms", "Cb"));
        System.out.println(set + " " + set.contains("CB") + " " + set.add("Kb") + " " + set.remove("mS") + " "
                + set.size());
    }
}
