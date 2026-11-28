// expect: throws java.lang.NullPointerException
public class Trap07 {
    public static void main(String[] args) {
        Integer threshold = null;
        int limit = threshold;
        System.out.println(limit);
    }
}
