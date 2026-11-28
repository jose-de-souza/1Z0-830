// expect: output
// > 123 343
public class Q10 {
    static int n = 0;

    static int next() {
        return ++n;
    }

    static int join(int a, int b, int c) {
        return a * 100 + b * 10 + c;
    }

    public static void main(String[] args) {
        System.out.print(join(next(), next(), next()) + " ");
        System.out.println(join(n++, n, --n));
    }
}
