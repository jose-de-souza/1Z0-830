// expect: output
// > truetruetruefalse1
// > truefalsetruefalse0
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

public class Q02 {
    static String run(Collection<Integer> numbers) {
        String result = "" + numbers.add(7) + numbers.add(7) + numbers.remove(7) + numbers.remove(8);
        return result + numbers.size();
    }

    public static void main(String[] args) {
        System.out.println(run(new ArrayList<>()));
        System.out.println(run(new HashSet<>()));
    }
}
