// expect: output
// > [1]
import java.util.ArrayList;
import java.util.List;

public class Trap07Fixed {
    static void fill(List<? super Integer> target) {
        target.add(1);
    }

    public static void main(String[] args) {
        List<Number> numbers = new ArrayList<>();
        fill(numbers);
        System.out.println(numbers);
    }
}
