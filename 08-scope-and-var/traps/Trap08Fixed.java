// expect: output
// > 50
public class Trap08Fixed {
    public static void main(String[] args) {
        boolean priority = true;
        final int limit;
        if (priority) {
            limit = 50;
        } else {
            limit = 10;
        }
        System.out.println(limit);
    }
}
