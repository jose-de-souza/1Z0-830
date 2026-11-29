// expect: output
// > KB
public class Trap04Fixed {
    @SafeVarargs
    static <T> T first(T... items) {
        return items[0];
    }

    public static void main(String[] args) {
        System.out.println(first("KB", "MS"));
    }
}
