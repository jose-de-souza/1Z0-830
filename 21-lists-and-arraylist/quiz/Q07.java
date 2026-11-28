// expect: output
// > true false false false true false
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q07 {
    public static void main(String[] args) {
        List<Integer> a = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> b = Arrays.asList(1, 2, 3);
        List<Integer> c = List.of(3, 2, 1);
        List<Long> d = List.of(1L, 2L, 3L);
        System.out.println(a.equals(b) + " " + a.equals(c) + " " + a.equals(d) + " " + (a == b)
                + " " + a.equals(c.reversed()) + " " + a.contains(1L));
    }
}
