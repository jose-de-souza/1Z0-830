import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

/** Uses collect with its three functions instead of a ready-made collector. */
public class GeneralCollect {
    public static void main(String[] args) {
        List<String> words = List.of("kb", "mouse", "hub", "kb");

        ArrayList<String> list = words.stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        TreeSet<String> set = words.stream().collect(TreeSet::new, TreeSet::add, TreeSet::addAll);
        StringBuilder text = words.stream().collect(StringBuilder::new, StringBuilder::append, StringBuilder::append);
        System.out.println(list + " " + set + " " + text);

        ArrayList<Integer> lengths = words.parallelStream()
                .collect(() -> new ArrayList<>(), (result, word) -> result.add(word.length()),
                        (left, right) -> left.addAll(right));
        StringBuilder parallelText = words.parallelStream()
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append);
        System.out.println(lengths + " " + parallelText);

        ArrayList<String> ofNothing = Stream.<String>empty().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        System.out.println(ofNothing);
    }
}
