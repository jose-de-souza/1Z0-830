import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Shows that a sorted set decides what a duplicate is with its comparator, not with equals. */
public class SortedSetDuplicates {
    public static void main(String[] args) {
        List<String> codes = List.of("AA", "BB", "C", "aa");

        Set<String> hashed = new HashSet<>(codes);
        Set<String> natural = new TreeSet<>(codes);
        Set<String> byLength = new TreeSet<>(Comparator.comparing(String::length));
        byLength.addAll(codes);
        Set<String> ignoringCase = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ignoringCase.addAll(codes);

        System.out.println(hashed.size() + " " + natural + " " + byLength + " " + ignoringCase);
        System.out.println(byLength.add("ZZ") + " " + byLength.contains("ZZ") + " " + byLength.contains("zz") + " "
                + byLength.remove("QQ") + " " + byLength);
    }
}
