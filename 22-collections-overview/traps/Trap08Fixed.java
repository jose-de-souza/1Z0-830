// expect: output
// > KB-21
// > 1
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Trap08Fixed {
    public static void main(String[] args) {
        List<String> skus = new ArrayList<>(List.of("KB-21", "MS-10"));
        Iterator<String> iterator = skus.iterator();
        System.out.println(iterator.next());
        iterator.remove();
        System.out.println(skus.size());
    }
}
