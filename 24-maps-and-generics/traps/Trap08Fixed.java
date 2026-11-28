// expect: output
// > 3
import java.util.List;

public class Trap08Fixed {
    static int countCodes(List<String> codes) {
        return codes.size();
    }

    static int countQuantities(List<Integer> quantities) {
        return quantities.size();
    }

    public static void main(String[] args) {
        System.out.println(countCodes(List.of("KB-21")) + countQuantities(List.of(1, 2)));
    }
}
