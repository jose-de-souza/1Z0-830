// expect: throws java.lang.UnsupportedOperationException
// > KB-21
import java.util.Iterator;
import java.util.List;

public class Trap08 {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10");
        Iterator<String> iterator = skus.iterator();
        System.out.println(iterator.next());
        iterator.remove();
        System.out.println(skus.size());
    }
}
