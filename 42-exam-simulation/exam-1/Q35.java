// objective: Working with Arrays and Collections
// key: E
// expect: output
// > [C, AA] 2 true true
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class Q35 {
    public static void main(String[] args) {
        Set<String> set = new TreeSet<>(Comparator.comparingInt(String::length));
        set.add("AA");
        set.add("BB");
        set.add("C");
        System.out.println(set + " " + set.size() + " " + set.contains("DD") + " " + set.contains("c"));
    }
}
