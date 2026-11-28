// expect: output
// > {kb=27, ms=19, cb=4}
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q03 {
    public static void main(String[] args) {
        List<String> codes = List.of("kb-2", "ms-1", "kb-7", "cb-4", "ms-9");
        Map<String, Integer> result = codes.stream().collect(Collectors.toMap(
                code -> code.substring(0, 2),
                code -> Integer.parseInt(code.substring(3)),
                (first, second) -> first * 10 + second,
                LinkedHashMap::new));
        System.out.println(result);
    }
}
