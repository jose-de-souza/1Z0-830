// expect: output
// > 16
import java.util.List;

public class Trap03Fixed {
    public static void main(String[] args) {
        System.out.println(List.of(8, 3, 5).stream().mapToInt(Integer::intValue).sum());
    }
}
