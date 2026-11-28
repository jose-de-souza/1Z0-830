// expect: output
// > 8 false true false true false
public class Q06 {
    private static int calls;

    public static void main(String[] args) {
        boolean a = check(false) && check(true);
        boolean b = check(true) || check(false);
        boolean c = check(false) & check(true);
        boolean d = check(true) | check(false);
        boolean e = check(true) ^ check(true);
        System.out.println(calls + " " + a + " " + b + " " + c + " " + d + " " + e);
    }

    private static boolean check(boolean result) {
        calls++;
        return result;
    }
}
