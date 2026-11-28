// expect: does not compile
// message: selector type long is not allowed
// message: selector type boolean is not allowed
// message: selector type double is not allowed
// message: 3 errors
public class Q04 {
    enum Zone { LOCAL, DOMESTIC }

    public static void main(String[] args) {
        long id = 1;
        boolean active = true;
        double weight = 1.0;
        Integer boxed = 1;
        Zone zone = Zone.LOCAL;
        String a = switch (id) { default -> "long"; };
        String b = switch (active) { default -> "boolean"; };
        String c = switch (weight) { default -> "double"; };
        String d = switch (boxed) { case 1 -> "one"; default -> "Integer"; };
        String e = switch (zone) { case LOCAL -> "enum"; case DOMESTIC -> "enum"; };
        String f = switch ('x') { case 'x' -> "char"; default -> "char"; };
        System.out.println(a + b + c + d + e + f);
    }
}
