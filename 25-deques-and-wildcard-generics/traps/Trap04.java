// expect: does not compile
// message: unexpected type
// message: required: class or interface without bounds
import java.util.ArrayList;
import java.util.List;

public class Trap04 {
    public static void main(String[] args) {
        List<?> anything = new ArrayList<?>();
        System.out.println(anything.size());
    }
}
