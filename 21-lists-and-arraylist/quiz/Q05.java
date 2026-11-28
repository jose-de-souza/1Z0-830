// expect: output
// > [10, 21, 40, 99, 50] 3 99
import java.util.ArrayList;
import java.util.List;

public class Q05 {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30, 40, 50));
        List<Integer> view = numbers.subList(1, 4);
        view.set(0, 21);
        view.remove(1);
        view.add(99);
        System.out.println(numbers + " " + view.size() + " " + view.get(2));
    }
}
