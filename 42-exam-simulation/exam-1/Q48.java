// objective: Working with Arrays and Collections
// key: D
// expect: output
// > [1]
import java.util.ArrayList;
import java.util.List;

public class Q48 {
    public static void main(String[] args) {
        List<Integer> values = new ArrayList<>(List.of(1, 2, 3));
        values.remove(1);
        values.remove(Integer.valueOf(3));
        values.remove(Integer.valueOf(7));
        System.out.println(values);
    }
}
