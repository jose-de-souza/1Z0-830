// expect: throws java.util.NoSuchElementException
import java.util.List;

public class Trap05 {
    public static void main(String[] args) {
        List<Integer> quantities = List.of();
        System.out.println(quantities.stream().mapToInt(Integer::intValue).max().getAsInt());
    }
}
