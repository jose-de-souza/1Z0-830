// expect: output
// > 8, 3, 5
import java.util.List;
import java.util.stream.Collectors;

public class Trap08Fixed {
    public static void main(String[] args) {
        String text = List.of(8, 3, 5).stream().map(String::valueOf).collect(Collectors.joining(", "));
        System.out.println(text);
    }
}
