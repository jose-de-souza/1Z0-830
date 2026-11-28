// expect: output
// > 1
public class Trap06Fixed {
    static int count(int limit, String... skus) {
        return Math.min(skus.length, limit);
    }

    public static void main(String[] args) {
        System.out.println(count(1, "KB", "MS"));
    }
}
