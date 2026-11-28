// expect: output
// > 213 [4, 3, 2, 1] 3
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class Q09 {
    public static void main(String[] args) {
        List<String> words = List.of("ab", "c", "def");
        StringBuilder text = words.stream()
                .collect(StringBuilder::new, (builder, word) -> builder.append(word.length()), StringBuilder::append);
        ArrayList<Integer> numbers = IntStream.rangeClosed(1, 4).boxed()
                .collect(ArrayList::new, (list, number) -> list.add(0, number), ArrayList::addAll);
        System.out.println(text + " " + numbers + " " + text.length());
    }
}
