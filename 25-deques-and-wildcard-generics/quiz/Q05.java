// expect: does not compile
// message: source.add(3);
// message: Integer i = target.get(0);
// message: target.add(2.5);
// message: 3 errors
import java.util.ArrayList;
import java.util.List;

public class Q05 {
    static void move(List<? extends Number> source, List<? super Integer> target) {
        Number n = source.get(0);
        source.add(3);
        source.add(null);
        target.add(3);
        Integer i = target.get(0);
        Object o = target.get(0);
        target.add(2.5);
        System.out.println("" + n + i + o);
    }

    public static void main(String[] args) {
        move(new ArrayList<>(List.of(1)), new ArrayList<Number>(List.of(2)));
    }
}
