// objective: Working with Arrays and Collections
// key: B, D
// expect: does not compile
// message: incompatible types: ArrayList<String> cannot be converted to List<Object>
// message: generic array creation
// message: unexpected type
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Q02 {
    public static void main(String[] args) {
        List<Object> a = new ArrayList<String>();
        List<? extends Object> b = new ArrayList<String>();
        List<String>[] c = new List<String>[2];
        Map<String, List<Integer>> d = new HashMap<>();
        List<int> e = new ArrayList<>();
        System.out.println(b.size() + d.size());
    }
}
