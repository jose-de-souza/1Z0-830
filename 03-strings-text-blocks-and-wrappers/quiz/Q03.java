// expect: output
// > true false true true true
public class Q03 {
    public static void main(String[] args) {
        String a = "java";
        String b = "ja" + "va";
        String part = "ja";
        String c = part + "va";
        final String fixedPart = "ja";
        String d = fixedPart + "va";
        String e = new String("java").intern();
        System.out.println((a == b) + " " + (a == c) + " " + (a == d) + " " + (a == e) + " " + a.equals(c));
    }
}
