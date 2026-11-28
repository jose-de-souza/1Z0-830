// expect: output
// > [2, 4]
import java.util.stream.Stream;

public class Trap07 {
    public static void main(String[] args) {
        System.out.println(Stream.iterate(1, number -> number + 1)
                .limit(4)
                .filter(number -> number % 2 == 0)
                .toList());
    }
}
