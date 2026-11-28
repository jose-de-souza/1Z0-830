// expect: output
// > 2
// > [KB-21, MS-10]
import java.util.List;

public class Trap01Fixed {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10");
        System.out.println(skus.stream().count());
        System.out.println(skus.stream().toList());
    }
}
