// expect: does not compile
// message: var b = null;
// message: var c = {1, 2};
// message: a = "five";
// message: 3 errors
public class Q05 {
    public static void main(String[] args) {
        var a = 5;
        var b = null;
        var c = {1, 2};
        var d = new int[] {1, 2};
        var e = a > 3 ? "many" : "few";
        var var = "var";
        final var f = 10;
        var g = f + d[0] + var.length();
        a = "five";
        System.out.println(a + e + g);
    }
}
