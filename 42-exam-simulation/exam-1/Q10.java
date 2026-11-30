// objective: Working with Streams and Lambda Expressions
// key: B, C
// expect: does not compile
// message: local variables referenced from a lambda expression must be final or effectively final
// message: 3 errors
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

public class Q10 {
    static void a() {
        int factor = 2;
        List<Integer> seen = new ArrayList<>();
        IntUnaryOperator op = x -> x * factor++;
    }

    static void b() {
        int factor = 2;
        List<Integer> seen = new ArrayList<>();
        IntUnaryOperator op = x -> { seen.add(x); return x * factor; };
    }

    static void c() {
        int factor = 2;
        List<Integer> seen = new ArrayList<>();
        IntUnaryOperator op = x -> { int f = factor; f++; return x * f; };
    }

    static void d() {
        int factor = 2;
        List<Integer> seen = new ArrayList<>();
        IntUnaryOperator op = x -> x * factor; factor = 3;
    }

    static void e() {
        int factor = 2;
        List<Integer> seen = new ArrayList<>();
        IntUnaryOperator op = x -> { factor = x; return x; };
    }

    public static void main(String[] args) {
        b();
    }
}
