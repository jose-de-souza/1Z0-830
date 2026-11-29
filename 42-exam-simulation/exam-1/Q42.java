// objective: Working with Streams and Lambda Expressions
// key: C
// expect: output
// > 8 false -1
import java.util.Optional;

public class Q42 {
    public static void main(String[] args) {
        Optional<String> value = Optional.of("  ")
                .filter(text -> !text.isBlank())
                .or(() -> Optional.of("fallback"));
        Optional<Integer> none = Optional.<String>empty().map(String::length);
        System.out.println(value.map(String::length).orElseThrow() + " " + none.isPresent() + " " + none.orElse(-1));
    }
}
