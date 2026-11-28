// expect: output
// > [3]
import java.util.ArrayList;
import java.util.List;

public class Q02 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(3, 2, 1, 0));
        list.remove(2);
        list.remove(Integer.valueOf(2));
        short index = 1;
        list.remove(index);
        System.out.println(list);
    }
}
