// expect: throws java.lang.NullPointerException
public class Trap06 {
    public static void main(String[] args) {
        Integer fallback = null;
        int stock = 0;
        Integer limit = stock > 0 ? 10 : fallback;
        System.out.println(limit);
    }
}
