// expect: output
// > 2
import java.util.List;

public class Trap05Fixed {
    static int count(List<?> items) {
        return items.size();
    }

    public static void main(String[] args) {
        List<String> codes = List.of("KB-21", "MS-10");
        System.out.println(count(codes));
    }
}
