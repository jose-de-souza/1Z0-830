// expect: throws java.lang.IllegalStateException
// > KB
import java.util.List;
import java.util.stream.Stream;

public class Q07 {
    public static void main(String[] args) {
        Stream<String> stream = List.of("kb", "ms").stream();
        Stream<String> upper = stream.map(String::toUpperCase);
        System.out.println(upper.findFirst().get());
        System.out.println(stream.count());
    }
}
