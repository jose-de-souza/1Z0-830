// expect: output
// > null
public class Trap06Fixed {
    public static void main(String[] args) {
        Integer fallback = null;
        int stock = 0;
        Integer limit = stock > 0 ? Integer.valueOf(10) : fallback;
        System.out.println(limit);
    }
}
