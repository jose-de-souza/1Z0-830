// objective: Controlling Program Flow
// key: B, C
// expect: does not compile
// message: the switch expression does not cover all possible input values
// message: variable d might not have been initialized
// message: variable e might already have been assigned
// message: 3 errors
public class Q40 {
    static void a(int n) {
        int a = switch (n) { case 1 -> 10; };
    }

    static void b(int n) {
        int b = switch (n) { case 1 -> 10; default -> 20; };
    }

    static void c(int n) {
        switch (n) { case 1: System.out.println("one"); }
    }

    static void d(int n) {
        int d;
        switch (n) { case 1 -> d = 1; }
        System.out.println(d);
    }

    static void e(int n) {
        final int e;
        e = 1;
        e = n;
    }

    public static void main(String[] args) {
        c(1);
    }
}
