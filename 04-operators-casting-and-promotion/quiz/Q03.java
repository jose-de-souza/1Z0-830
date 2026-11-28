// expect: output
// > 2 7 8 4
public class Q03 {
    public static void main(String[] args) {
        int a = 2;
        int b = 3;
        int c = a++ * b-- + --a;
        b += a = 5;
        int d = (a = 1) + a++ + a;
        System.out.println(a + " " + b + " " + c + " " + d);
    }
}
