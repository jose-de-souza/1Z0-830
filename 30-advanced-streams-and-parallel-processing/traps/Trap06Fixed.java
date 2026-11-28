// expect: output
// > true
import java.util.List;

public class Trap06Fixed {
    public static void main(String[] args) {
        List<Integer> quantities = List.of(1, 2, 3, 4);
        int withBonus = 100 + quantities.parallelStream().reduce(0, Integer::sum);
        System.out.println(withBonus == 110);
    }
}
