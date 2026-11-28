// expect: output
// > 0
import java.util.ArrayList;
import java.util.List;

public class Trap04Fixed {
    public static void main(String[] args) {
        List<?> anything = new ArrayList<String>();
        System.out.println(anything.size());
    }
}
