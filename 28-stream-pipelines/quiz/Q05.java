// expect: output
// > true false true false true false false 0
import java.util.List;
import java.util.stream.Stream;

public class Q05 {
    public static void main(String[] args) {
        List<Integer> none = List.of();
        List<Integer> some = List.of(3, 6);
        System.out.println(none.stream().allMatch(number -> number > 5) + " "
                + none.stream().anyMatch(number -> number > 5) + " "
                + none.stream().noneMatch(number -> number > 5) + " "
                + some.stream().allMatch(number -> number > 5) + " "
                + some.stream().anyMatch(number -> number > 5) + " "
                + some.stream().noneMatch(number -> number > 5) + " "
                + Stream.empty().findFirst().isPresent() + " " + none.stream().count());
    }
}
