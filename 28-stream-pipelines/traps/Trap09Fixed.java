// expect: output
// > 8
import java.util.Comparator;
import java.util.stream.Stream;

public class Trap09Fixed {
    public static void main(String[] args) {
        System.out.println(Stream.of(8, 3, 5).max(Comparator.naturalOrder()).get());
    }
}
