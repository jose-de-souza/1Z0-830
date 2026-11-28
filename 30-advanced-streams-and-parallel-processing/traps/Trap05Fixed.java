// expect: output
// > 0
import java.util.List;

public class Trap05Fixed {
    public static void main(String[] args) {
        List<Integer> quantities = List.of();
        System.out.println(quantities.stream().mapToInt(Integer::intValue).max().orElse(0));
    }
}
