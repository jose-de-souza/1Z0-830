// expect: does not compile
// message: Invalid SafeVarargs annotation. Instance method count(List<String>...) is neither final nor private.
import java.util.List;

public class Trap08 {
    @SafeVarargs
    int count(List<String>... groups) {
        return groups.length;
    }

    public static void main(String[] args) {
        System.out.println(new Trap08().count(List.of("KB-21"), List.of("MS-10")));
    }
}
