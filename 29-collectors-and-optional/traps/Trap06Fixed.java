// expect: output
// > 0
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Trap06Fixed {
    public static void main(String[] args) {
        Map<Boolean, List<Integer>> byValue = List.of(400, 700).stream()
                .collect(Collectors.partitioningBy(cents -> cents >= 1000));
        System.out.println(byValue.get(true).size());
    }
}
