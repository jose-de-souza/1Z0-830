// expect: output
// > 1
// > 21
import java.util.ArrayList;
import java.util.List;

public class Trap09Fixed {
    public static void main(String[] args) {
        List<String> codes = new ArrayList<>();
        codes.add(String.valueOf(21));
        System.out.println(codes.size());
        String first = codes.get(0);
        System.out.println(first);
    }
}
