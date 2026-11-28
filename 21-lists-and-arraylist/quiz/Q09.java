// expect: output
// > zb a [b, C, a, 1] b4
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Q09 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("b", "C", "a", "1"));
        String[] array = list.toArray(new String[0]);
        Collections.sort(list);
        list.addFirst("z");
        System.out.println(list.getFirst() + list.getLast() + " " + list.reversed().get(1) + " "
                + Arrays.toString(array) + " " + list.removeLast() + list.size());
    }
}
