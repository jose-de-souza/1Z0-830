// expect: output
// > [3]
import java.util.ArrayList;
import java.util.List;

public class Trap02Fixed {
    public static void main(String[] args) {
        List<? super Integer> numbers = new ArrayList<Integer>();
        numbers.add(Integer.valueOf(3));
        System.out.println(numbers);
    }
}
