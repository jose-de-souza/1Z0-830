// objective: Using Object-Oriented Concepts in Java
// key: B
// expect: output
// > x1 Pair[text=x, number=1] x2 Pair[text=x, number=2]
import java.util.List;
import java.util.function.Supplier;

public class Q37 {
    static List<Supplier<String>> build(String prefix) {
        int[] counter = {0};
        record Pair(String text, int number) {
        }
        class Local {
            String next() {
                return prefix + ++counter[0];
            }
        }
        Local local = new Local();
        return List.of(local::next, () -> new Pair(prefix, counter[0]).toString(), local::next);
    }

    public static void main(String[] args) {
        List<Supplier<String>> suppliers = build("x");
        System.out.println(suppliers.get(0).get() + " " + suppliers.get(1).get() + " " + suppliers.get(2).get() + " "
                + suppliers.get(1).get());
    }
}
