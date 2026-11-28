// expect: output
// > [20, 10, 40] true 2
import java.util.ArrayList;
import java.util.List;

public class Q10 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(0, 20, 10, 40, 40));
        for (int index = 0; index < list.size(); index++) {
            if (list.get(index) % 20 == 0) {
                list.remove(index);
            }
        }
        System.out.println(list + " " + list.contains(20) + " " + list.indexOf(40));
    }
}
