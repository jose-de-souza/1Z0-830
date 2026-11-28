// expect: output
// > 2
import java.util.List;

public class Trap08Fixed {
    @SafeVarargs
    final int count(List<String>... groups) {
        return groups.length;
    }

    public static void main(String[] args) {
        System.out.println(new Trap08Fixed().count(List.of("KB-21"), List.of("MS-10")));
    }
}
