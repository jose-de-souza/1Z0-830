// expect: throws java.lang.ClassCastException
// > 2 true
// > 9
import java.util.ArrayList;
import java.util.List;

public class Q09 {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>();
        List raw = numbers;
        raw.add("seven");
        raw.add(8);
        System.out.println(numbers.size() + " " + (numbers.getClass() == new ArrayList<String>().getClass()));
        System.out.println(numbers.get(1) + 1);
        System.out.println(numbers.get(0) + 1);
    }
}
