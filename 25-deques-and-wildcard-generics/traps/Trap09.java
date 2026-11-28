// expect: does not compile
// message: method set in interface List<E> cannot be applied to given types
import java.util.ArrayList;
import java.util.List;

public class Trap09 {
    static void swapEnds(List<?> list) {
        Object first = list.get(0);
        list.set(0, list.get(list.size() - 1));
        list.set(list.size() - 1, first);
    }

    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("a", "b", "c"));
        swapEnds(codes);
        System.out.println(codes);
    }
}
