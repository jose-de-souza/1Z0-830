// objective: Working with Arrays and Collections
// key: A, C, E
// expect: does not compile
// message: no suitable method found for add(int)
// message: incompatible types: CAP#1 cannot be converted to Integer
// message: 2 errors
import java.util.ArrayList;
import java.util.List;

public class Q12 {
    public static void main(String[] args) {
        List<? extends Number> source = List.of(1, 2.0);
        List<? super Integer> target = new ArrayList<Number>();
        Number a = source.get(0);
        source.add(3);
        target.add(3);
        Integer d = target.get(0);
        Object e = target.get(0);
    }
}
