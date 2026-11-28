// expect: does not compile
// message: numbers.add('a');
// message: numbers.add(2.0);
// message: Long third = numbers.get(0);
// message: 3 errors
import java.util.ArrayList;
import java.util.List;

public class Q08 {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>();
        numbers.add(1);
        numbers.add(null);
        numbers.add('a');
        numbers.add(2.0);
        int first = numbers.get(0);
        long second = numbers.get(0);
        Long third = numbers.get(0);
        Object fourth = numbers.get(0);
        System.out.println(first + second + " " + third + fourth);
    }
}
