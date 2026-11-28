// expect: does not compile
// message: static long size(int b)
// message: static void log(int[] values)
// message: static int half(double amount)
// message: 3 errors
public class Q04 {
    static int size(int a) { return a; }
    static long size(int b) { return b; }
    static void log(int... values) { }
    static void log(int[] values) { }
    static void send(String target, int... values) { }
    static void send(int... values) { }
    static double rate(int percent) { return percent; }
    static int half(double amount) { return amount / 2; }

    public static void main(String[] args) {
        send(1, 2);
    }
}
