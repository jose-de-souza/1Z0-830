// expect: output
// > String
public class Trap07Fixed {
    static String label(String sku) {
        return "String";
    }

    static String label(StringBuilder sku) {
        return "StringBuilder";
    }

    public static void main(String[] args) {
        System.out.println(label((String) null));
    }
}
