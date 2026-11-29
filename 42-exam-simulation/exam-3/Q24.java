// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: E
// expect: output
// > 15 true false [6, 7] false truetrue
import java.util.ArrayList;
import java.util.List;

public class Q24 {
    public static void main(String[] args) {
        int sum = Integer.parseInt("12") + Integer.valueOf("3");
        Integer five = 5;
        Long big = 5L;
        List<Integer> list = new ArrayList<>(List.of(5, 6, 7));
        list.remove(five);
        Double zero = 0.0;
        System.out.println(sum + " " + five.equals(5) + " " + big.equals(5) + " " + list + " " + zero.equals(-0.0) + " "
                + Character.isDigit('7') + Boolean.parseBoolean("TRUE"));
    }
}
