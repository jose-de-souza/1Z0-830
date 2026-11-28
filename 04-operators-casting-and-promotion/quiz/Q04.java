// expect: output
// > 1.0
// > x
// > 120
// > 2
// > 2.5
public class Q04 {
    public static void main(String[] args) {
        int n = 0;
        System.out.println(n == 0 ? 1 : 2.5);
        System.out.println(n != 0 ? 'x' : 120);
        System.out.println(n == 0 ? 'x' : n);
        System.out.println((n == 0 ? 10 : 20L) / 4);
        System.out.println((n == 0 ? 10 : 20.0) / 4);
    }
}
