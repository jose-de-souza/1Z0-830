// expect: does not compile
// message: byte b = base;
// message: byte d = 128;
// message: char e = -1;
// message: float f = 1.5;
// message: long g = 1.0F;
// message: 5 errors
public class Q05 {
    public static void main(String[] args) {
        final int limit = 100;
        int base = 100;
        byte a = limit;
        byte b = base;
        byte c = 127 + 0;
        byte d = 128;
        char e = -1;
        float f = 1.5;
        long g = 1.0F;
        System.out.println(a + b + c + d + e + f + g);
    }
}
