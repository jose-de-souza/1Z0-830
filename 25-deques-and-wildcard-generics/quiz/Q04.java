// expect: does not compile
// message: List<Number> a = new ArrayList<Integer>();
// message: List<? super Number> d = new ArrayList<Integer>();
// message: List<Object> f = new ArrayList<String>();
// message: 3 errors
import java.util.ArrayList;
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        List<Number> a = new ArrayList<Integer>();
        List<? extends Number> b = new ArrayList<Integer>();
        List<? super Integer> c = new ArrayList<Number>();
        List<? super Number> d = new ArrayList<Integer>();
        List<?> e = new ArrayList<String>();
        List<Object> f = new ArrayList<String>();
        ArrayList<Number> g = new ArrayList<>();
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
