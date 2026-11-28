// expect: does not compile
// message: Long b = 10;
// message: Double c = 10;
// message: Long f = a;
// message: 3 errors
public class Q08 {
    public static void main(String[] args) {
        Integer a = 10;
        Long b = 10;
        Double c = 10;
        Double d = 10.0;
        long e = a;
        Long f = a;
        Object g = 10;
        Character h = 'x';
        Byte i = 10;
        System.out.println("" + a + b + c + d + e + f + g + h + i);
    }
}
