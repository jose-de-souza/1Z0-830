// expect: output
// > [5, 20]
import java.util.ArrayList;
import java.util.List;

public class Trap02Fixed {
    public static void main(String[] args) {
        List<Integer> quantities = new ArrayList<>(List.of(5, 10, 20));
        quantities.remove(Integer.valueOf(10));
        System.out.println(quantities);
    }
}
