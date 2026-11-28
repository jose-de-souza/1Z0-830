// expect: throws java.lang.IndexOutOfBoundsException
import java.util.ArrayList;
import java.util.List;

public class Trap02 {
    public static void main(String[] args) {
        List<Integer> quantities = new ArrayList<>(List.of(5, 10, 20));
        quantities.remove(10);
        System.out.println(quantities);
    }
}
