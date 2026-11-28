// expect: does not compile
// message: int b = Math.round(2.5);
// message: int c = Math.max(3, 4L);
// message: int f = Math.floor(2.7);
// message: 3 errors
public class Q02 {
    public static void main(String[] args) {
        int a = Math.round(2.5F);
        int b = Math.round(2.5);
        int c = Math.max(3, 4L);
        double d = Math.pow(2, 3);
        int e = Math.abs(-5);
        int f = Math.floor(2.7);
        int g = (int) Math.sqrt(16);
        System.out.println(a + b + c + d + e + f + g);
    }
}
