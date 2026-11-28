// expect: output
// > 30 10 50 null null 10 50 30
import java.util.List;
import java.util.TreeSet;

public class Q01 {
    public static void main(String[] args) {
        TreeSet<Integer> set = new TreeSet<>(List.of(50, 10, 30));
        System.out.println(set.floor(30) + " " + set.lower(30) + " " + set.ceiling(31) + " " + set.higher(50)
                + " " + set.floor(5) + " " + set.first() + " " + set.pollLast() + " " + set.last());
    }
}
