// expect: does not compile
// message: name clash: count(List<Integer>) and count(List<String>) have the same erasure
import java.util.List;

public class Trap08 {
    static int count(List<String> codes) {
        return codes.size();
    }

    static int count(List<Integer> quantities) {
        return quantities.size();
    }

    public static void main(String[] args) {
        System.out.println(count(List.of("KB-21")));
    }
}
