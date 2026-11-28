// expect: output
// > 3 4 [a, b, c] [2, 0, 2] 3
import java.util.List;
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        List<List<String>> boxes = List.of(List.of("b", "a"), List.of(), List.of("c", "a"));
        System.out.println(boxes.stream().count() + " " + boxes.stream().flatMap(List::stream).count() + " "
                + boxes.stream().flatMap(List::stream).distinct().sorted().toList() + " "
                + boxes.stream().map(List::size).toList() + " "
                + Stream.of("x y", "z").flatMap(text -> Stream.of(text.split(" "))).count());
    }
}
