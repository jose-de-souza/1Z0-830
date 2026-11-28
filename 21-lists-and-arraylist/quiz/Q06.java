// expect: output
// > a b [a, c]
import java.util.ArrayList;
import java.util.List;

public class Q06 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("a", "b", "c"));
        for (String item : list) {
            System.out.print(item + " ");
            if (item.equals("b")) {
                list.remove(item);
            }
        }
        System.out.println(list);
    }
}
