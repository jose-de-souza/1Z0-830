// expect: output
// > -128 15 B 32 2
public class Q07 {
    public static void main(String[] args) {
        byte b = 127;
        b++;
        short s = 10;
        s += 5.7;
        char c = 'A';
        c += 1;
        int i = 10;
        i /= 4;
        i <<= 3;
        i -= -i;
        long l = 5;
        l %= 3;
        System.out.println(b + " " + s + " " + c + " " + i + " " + l);
    }
}
