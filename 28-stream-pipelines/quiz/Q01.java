// expect: output
// > Fa Ma Fbb Fc Mc 2
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        long count = Stream.of("a", "bb", "c", "dd", "e")
                .filter(text -> {
                    System.out.print("F" + text + " ");
                    return text.length() == 1;
                })
                .map(text -> {
                    System.out.print("M" + text + " ");
                    return text.toUpperCase();
                })
                .limit(2)
                .count();
        System.out.println(count);
    }
}
