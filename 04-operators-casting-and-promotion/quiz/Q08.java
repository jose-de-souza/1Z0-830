// expect: output
// > true true false false true true
public class Q08 {
    public static void main(String[] args) {
        int i = 16_777_217;
        float f = i;
        double d = i;
        System.out.println((i == f) + " " + (i == d) + " " + (f == d) + " " + ((int) f == i)
                + " " + ('a' + 1 == 'b') + " " + ((char) ('a' + 1) == 98));
    }
}
