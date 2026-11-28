// expect: throws java.lang.IllegalStateException
// > 2
import java.util.stream.Stream;

public class Trap01 {
    public static void main(String[] args) {
        Stream<String> skus = Stream.of("KB-21", "MS-10");
        System.out.println(skus.count());
        System.out.println(skus.toList());
    }
}
