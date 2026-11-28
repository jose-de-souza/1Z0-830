// expect: output
// > 2 3 5 6 3 2
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Q03 {
    public static void main(String[] args) {
        List<String> a = Arrays.asList("x", "y");
        List<String> b = List.of("x", "y");
        List<String> c = new ArrayList<>(b);
        List<String> d = Collections.unmodifiableList(c);
        List<String> e = List.copyOf(c);
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                switch (attempt) {
                    case 1 -> a.set(0, "z");
                    case 2 -> a.add("z");
                    case 3 -> b.set(0, "z");
                    case 4 -> c.add("z");
                    case 5 -> d.add("z");
                    default -> e.remove("x");
                }
            } catch (UnsupportedOperationException problem) {
                System.out.print(attempt + " ");
            }
        }
        System.out.println(d.size() + " " + e.size());
    }
}
