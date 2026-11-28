// expect: output
// > false
import java.util.List;

public class Trap06 {
    public static void main(String[] args) {
        List<Integer> quantities = List.of(1, 2, 3, 4);
        int withBonus = quantities.parallelStream().reduce(100, Integer::sum);
        System.out.println(withBonus == 110);
    }
}
