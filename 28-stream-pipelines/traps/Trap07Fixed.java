// expect: output
// > [2, 4, 6, 8]
import java.util.stream.Stream;

public class Trap07Fixed {
    public static void main(String[] args) {
        System.out.println(Stream.iterate(1, number -> number + 1)
                .filter(number -> number % 2 == 0)
                .limit(4)
                .toList());
    }
}
