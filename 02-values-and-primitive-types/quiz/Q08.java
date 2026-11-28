// expect: throws java.lang.ArithmeticException
// > Infinity
// > false
public class Q08 {
    public static void main(String[] args) {
        int stock = 0;
        double a = 5.0 / stock;
        double b = 0.0 / stock;
        System.out.println(a);
        System.out.println(b == b);
        System.out.println(5 % stock);
        System.out.println("done");
    }
}
