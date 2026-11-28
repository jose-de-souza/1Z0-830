// expect: output
// > 1:IAE 2:ok 3:ok 4:IAE 5:NPE 6:ok
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Q05 {
    public static void main(String[] args) {
        String a = "a";
        String none = null;
        List<String> withNull = new ArrayList<>(Arrays.asList("x", none));
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object made = switch (attempt) {
                    case 1 -> Set.of("a", "b", a);
                    case 2 -> List.of("a", "b", a);
                    case 3 -> Set.copyOf(List.of("a", "b", a));
                    case 4 -> Map.of("k", 1, "k", 2);
                    case 5 -> List.copyOf(withNull);
                    default -> Arrays.asList("a", none);
                };
                System.out.print(attempt + ":ok ");
            } catch (IllegalArgumentException problem) {
                System.out.print(attempt + ":IAE ");
            } catch (NullPointerException problem) {
                System.out.print(attempt + ":NPE ");
            }
        }
        System.out.println();
    }
}
