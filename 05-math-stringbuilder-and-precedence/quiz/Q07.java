// expect: output
// > false false true false true true true
public class Q07 {
    public static void main(String[] args) {
        StringBuilder a = new StringBuilder("kb");
        StringBuilder b = new StringBuilder("kb");
        StringBuilder c = a.append("");
        String s = "kb";
        System.out.println((a == b) + " " + a.equals(b) + " " + (a == c) + " " + s.equals(a)
                + " " + s.equals(a.toString()) + " " + s.contentEquals(a) + " " + (a.compareTo(b) == 0));
    }
}
