// expect: output
// > [c, b, a]
import java.util.ArrayList;
import java.util.List;

public class Trap09Fixed {
    static <T> void swapEnds(List<T> list) {
        T first = list.get(0);
        list.set(0, list.get(list.size() - 1));
        list.set(list.size() - 1, first);
    }

    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("a", "b", "c"));
        swapEnds(codes);
        System.out.println(codes);
    }
}
