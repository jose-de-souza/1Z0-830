// expect: does not compile
// message: varargs parameter must be the last parameter
public class Trap06 {
    static int count(String... skus, int limit) {
        return Math.min(skus.length, limit);
    }

    public static void main(String[] args) {
        System.out.println(count("KB", "MS", 1));
    }
}
