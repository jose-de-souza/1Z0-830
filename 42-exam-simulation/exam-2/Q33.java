// objective: Controlling Program Flow
// key: B, D
// expect: does not compile
// message: unreachable statement
// message: variable k might not have been initialized
// message: 3 errors
public class Q33 {
    static void a(int n) {
        while (false) { n++; }
    }

    static void b(int n) {
        if (false) { n++; }
    }

    static void c(int n) {
        for (;;) { n++; }
        System.out.println(n);
    }

    static void d(int n) {
        do { n++; } while (false);
        System.out.println(n);
    }

    static void e(int n) {
        int k;
        if (n > 0) { k = 1; }
        System.out.println(k);
    }

    public static void main(String[] args) {
        d(0);
    }
}
