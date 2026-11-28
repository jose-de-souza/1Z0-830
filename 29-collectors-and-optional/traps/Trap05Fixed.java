// expect: output
// > 2
import java.util.List;
import java.util.stream.Collectors;

public class Trap05Fixed {
    public static void main(String[] args) {
        long count = List.of("KB-21", "MS-10").stream().collect(Collectors.counting());
        System.out.println(count);
    }
}
