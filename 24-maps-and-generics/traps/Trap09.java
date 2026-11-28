// expect: throws java.lang.ClassCastException
// > 1
import java.util.ArrayList;
import java.util.List;

public class Trap09 {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        List<String> codes = new ArrayList<>();
        List raw = codes;
        raw.add(21);
        System.out.println(codes.size());
        String first = codes.get(0);
        System.out.println(first);
    }
}
