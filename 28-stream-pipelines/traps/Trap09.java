// expect: does not compile
// message: method max in interface Stream<T> cannot be applied to given types
import java.util.stream.Stream;

public class Trap09 {
    public static void main(String[] args) {
        System.out.println(Stream.of(8, 3, 5).max());
    }
}
