import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Shows two comparators that are legal Java and still wrong. */
public class InconsistentComparators {
    public static void main(String[] args) {
        Set<String> byLength = new TreeSet<>(Comparator.comparing(String::length));
        byLength.addAll(List.of("AA", "BB", "C"));
        Set<String> plain = Set.of("BB", "C");
        System.out.println(byLength + " " + byLength.contains("BB") + " " + plain.contains("AA") + " "
                + byLength.equals(plain) + " " + plain.equals(byLength));

        Comparator<Integer> bySubtraction = (first, second) -> first - second;
        Comparator<Integer> safe = Integer::compare;
        List<Integer> numbers = new ArrayList<>(List.of(Integer.MAX_VALUE, -2, 1));
        numbers.sort(bySubtraction);
        System.out.println(numbers);
        numbers.sort(safe);
        System.out.println(numbers);
        System.out.println(bySubtraction.compare(Integer.MAX_VALUE, -2) + " " + safe.compare(Integer.MAX_VALUE, -2));
    }
}
