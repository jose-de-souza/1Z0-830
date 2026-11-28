// expect: output
// > kb-ms-kb-cb <cb|kb|ms> () 2222 3
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        List<String> skus = List.of("kb", "ms", "kb", "cb");
        System.out.println(skus.stream().collect(Collectors.joining("-")) + " "
                + skus.stream().distinct().sorted().collect(Collectors.joining("|", "<", ">")) + " "
                + Stream.<String>empty().collect(Collectors.joining(",", "(", ")")) + " "
                + skus.stream().map(String::length).map(String::valueOf).collect(Collectors.joining()) + " "
                + skus.stream().collect(Collectors.toSet()).size());
    }
}
