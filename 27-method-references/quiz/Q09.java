// expect: output
// > ABabbccc AaBbbccc cccbbAaB
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q09 {
    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("bb", "a", "ccc", "A", "B"));
        codes.sort(String::compareTo);
        String natural = String.join("", codes);
        codes.sort(String::compareToIgnoreCase);
        String ignoringCase = String.join("", codes);
        codes.sort(Comparator.comparing(String::length).reversed());
        System.out.println(natural + " " + ignoringCase + " " + String.join("", codes));
    }
}
