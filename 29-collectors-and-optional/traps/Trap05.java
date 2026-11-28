// expect: does not compile
// message: incompatible types: inferred type does not conform to upper bound(s)
import java.util.List;
import java.util.stream.Collectors;

public class Trap05 {
    public static void main(String[] args) {
        int count = List.of("KB-21", "MS-10").stream().collect(Collectors.counting());
        System.out.println(count);
    }
}
