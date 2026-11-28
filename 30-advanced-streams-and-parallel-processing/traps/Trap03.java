// expect: does not compile
// message: cannot find symbol
// message: method sum()
import java.util.List;

public class Trap03 {
    public static void main(String[] args) {
        System.out.println(List.of(8, 3, 5).stream().sum());
    }
}
