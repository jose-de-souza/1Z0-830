// expect: does not compile
// message: no suitable method found for add(Integer)
// message: Integer cannot be converted to CAP#1
import java.util.ArrayList;
import java.util.List;

public class Trap02 {
    public static void main(String[] args) {
        List<? extends Number> numbers = new ArrayList<Integer>();
        numbers.add(Integer.valueOf(3));
        System.out.println(numbers);
    }
}
