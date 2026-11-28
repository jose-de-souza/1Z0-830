// expect: does not compile
// message: no suitable method found for collect(Collector<CharSequence,CAP#1,String>)
import java.util.List;
import java.util.stream.Collectors;

public class Trap08 {
    public static void main(String[] args) {
        String text = List.of(8, 3, 5).stream().collect(Collectors.joining(", "));
        System.out.println(text);
    }
}
