// expect: does not compile
// message: variable first
// message: variable text is already defined
// message: variable third
// message: 3 errors
public class Q05 {
    static void check(Object value) {
        String text = "x";
        if (value instanceof String first || first.isEmpty()) {
            System.out.println("A");
        }
        if (value instanceof String text) {
            System.out.println("B");
        }
        if (value instanceof String third) {
            System.out.println("C");
        }
        System.out.println(third);
        if (!(value instanceof String fourth)) {
            return;
        }
        System.out.println(fourth + text);
    }

    public static void main(String[] args) {
        check("kb");
    }
}
