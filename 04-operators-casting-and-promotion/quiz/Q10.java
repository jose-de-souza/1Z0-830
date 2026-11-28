// expect: does not compile
// message: a = (byte) a + b;
// message: byte e = +a;
// message: byte g = a + 1;
// message: 3 errors
public class Q10 {
    public static void main(String[] args) {
        byte a = 10;
        byte b = 20;
        final byte step = 1;
        a += b;
        a = (byte) a + b;
        byte c = (byte) (a + b);
        byte d = a++;
        byte e = +a;
        byte f = step + 1;
        byte g = a + 1;
        System.out.println(a + b + c + d + e + f + g);
    }
}
