// expect: does not compile
// message: float f = 1e3;
// message: boolean h = 1;
// message: 2 errors
public class Q09 {
    public static void main(String[] args) {
        int a = 0b1010_1010;
        int b = 0xCA_FE;
        int c = 1_000__000;
        long d = 1_000L;
        double e = 1e3;
        float f = 1e3;
        char g = 65;
        boolean h = 1;
        int i = 'A' * 2;
        System.out.println(a + b + c + d + e + f + g + i);
        System.out.println(h);
    }
}
