// expect: does not compile
// message: incompatible types: CAP#1 cannot be converted to Integer
import java.util.ArrayList;
import java.util.List;

public class Trap03 {
    public static void main(String[] args) {
        List<? super Integer> numbers = new ArrayList<Number>(List.of(3));
        Integer first = numbers.get(0);
        System.out.println(first);
    }
}
