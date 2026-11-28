// expect: throws java.lang.IllegalStateException
// > ant bear cat
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q04 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear", "cat");
        Map<Integer, String> byLength = words.stream()
                .peek(word -> System.out.print(word + " "))
                .collect(Collectors.toMap(String::length, word -> word));
        System.out.println(byLength.size());
    }
}
