// expect: output
// > true false true true false true
public class Q07 {
    public static void main(String[] args) {
        Integer a = 100;
        Integer b = 100;
        Integer c = 1000;
        Integer d = 1000;
        int e = 1000;
        Long f = 1000L;
        System.out.println((a == b) + " " + (c == d) + " " + (c == e) + " " + c.equals(d)
                + " " + f.equals(1000) + " " + (f == e));
    }
}
