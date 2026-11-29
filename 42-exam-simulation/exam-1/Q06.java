// objective: Using Object-Oriented Concepts in Java
// key: A, C
// expect: does not compile
// message: cannot find symbol
// message: this case label is dominated by a preceding case label
// message: incompatible types: int cannot be converted to String
public class Q06 {
    sealed interface Result permits Ok, Problem {}
    record Ok(int value) implements Result {}
    static final class Problem implements Result {}

    public static void main(String[] args) {
        Result r = new Ok(5);
        if (r instanceof Ok(int n) && n > 0) System.out.println(n);
        if (r instanceof Ok(int n) || n > 0) System.out.println(n);
        var c = switch (r) { case Ok(int n) -> "" + n; case Problem p -> "bad"; };
        var d = switch (r) { case Result x -> "any"; case Ok o -> "ok"; };
        var e = switch (r) { case Ok(String s) -> s; default -> "none"; };
    }
}
