// expect: output
// > var0 one two var3 var2
public class Q03 {
    static String count(int a) { return "one"; }
    static String count(int a, int b) { return "two"; }
    static String count(int... a) { return "var" + a.length; }

    public static void main(String[] args) {
        System.out.println(count() + " " + count(1) + " " + count(1, 2) + " " + count(1, 2, 3)
                + " " + count(new int[] {1, 2}));
    }
}
