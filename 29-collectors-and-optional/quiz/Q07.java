// expect: output
// > 8 short false
import java.util.Optional;

public class Q07 {
    public static void main(String[] args) {
        Optional<String> value = Optional.of("  ")
                .filter(text -> !text.isBlank())
                .or(() -> Optional.of("fallback"));
        int length = value.map(String::length).orElseThrow();
        String other = Optional.of("kb-21")
                .map(text -> text.substring(3))
                .filter(text -> text.length() > 2)
                .map(String::toUpperCase)
                .orElse("short");
        System.out.println(length + " " + other + " " + Optional.empty().isPresent());
    }
}
