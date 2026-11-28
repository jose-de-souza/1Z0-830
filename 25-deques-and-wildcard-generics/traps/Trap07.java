// expect: does not compile
// message: > expected
import java.util.List;

public class Trap07 {
    static <T super Integer> void fill(List<T> target) {
        target.add(null);
    }

    public static void main(String[] args) {
        System.out.println("compiled");
    }
}
