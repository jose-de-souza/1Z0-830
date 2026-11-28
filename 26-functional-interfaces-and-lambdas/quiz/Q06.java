// expect: output
// > make-a make-b start run-b run-a run-b bab
import java.util.function.Supplier;

public class Q06 {
    static Supplier<String> make(String label) {
        System.out.print("make-" + label + " ");
        return () -> {
            System.out.print("run-" + label + " ");
            return label;
        };
    }

    public static void main(String[] args) {
        Supplier<String> a = make("a");
        Supplier<String> b = make("b");
        System.out.print("start ");
        String result = b.get() + a.get() + b.get();
        System.out.println(result);
    }
}
