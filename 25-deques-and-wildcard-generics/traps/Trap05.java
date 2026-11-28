// expect: does not compile
// message: List<String> cannot be converted to List<Object>
import java.util.List;

public class Trap05 {
    static int count(List<Object> items) {
        return items.size();
    }

    public static void main(String[] args) {
        List<String> codes = List.of("KB-21", "MS-10");
        System.out.println(count(codes));
    }
}
