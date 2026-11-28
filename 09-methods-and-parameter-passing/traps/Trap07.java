// expect: does not compile
// message: reference to label is ambiguous
public class Trap07 {
    static String label(String sku) {
        return "String";
    }

    static String label(StringBuilder sku) {
        return "StringBuilder";
    }

    public static void main(String[] args) {
        System.out.println(label(null));
    }
}
