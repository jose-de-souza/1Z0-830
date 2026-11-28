// expect: output
// > [b, a, d, c] 1 -1
import java.util.ArrayList;
import java.util.List;

public class Q01 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("a");
        list.add(0, "b");
        list.add(list.size(), "c");
        String old = list.set(1, "d");
        list.add(1, old);
        System.out.println(list + " " + list.indexOf("a") + " " + list.indexOf("x"));
    }
}
