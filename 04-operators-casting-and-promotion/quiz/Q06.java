// expect: throws java.lang.NullPointerException
// > 8
// > 7
public class Q06 {
    static Integer limit(int stock, Integer fallback) {
        return stock > 0 ? stock * 2 : fallback;
    }

    public static void main(String[] args) {
        System.out.println(limit(4, null));
        System.out.println(limit(0, 7));
        System.out.println(limit(0, null));
        System.out.println("done");
    }
}
