// expect: output
// > int int long double Integer Object Object
public class Q02 {
    static String m(int x) { return "int"; }
    static String m(long x) { return "long"; }
    static String m(double x) { return "double"; }
    static String m(Integer x) { return "Integer"; }
    static String m(Object x) { return "Object"; }

    public static void main(String[] args) {
        byte b = 1;
        char c = 'c';
        Long boxedLong = 7L;
        Integer boxedInt = 7;
        System.out.println(m(b) + " " + m(c) + " " + m(5L) + " " + m(5F)
                + " " + m(boxedInt) + " " + m(boxedLong) + " " + m("5"));
    }
}
