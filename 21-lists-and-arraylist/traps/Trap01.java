// expect: does not compile
// message: unexpected type
// message: required: reference
import java.util.ArrayList;
import java.util.List;

public class Trap01 {
    public static void main(String[] args) {
        List<int> quantities = new ArrayList<>();
        quantities.add(8);
        System.out.println(quantities);
    }
}
