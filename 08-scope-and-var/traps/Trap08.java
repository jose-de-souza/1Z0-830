// expect: does not compile
// message: variable limit might already have been assigned
public class Trap08 {
    public static void main(String[] args) {
        boolean priority = true;
        final int limit;
        if (priority) {
            limit = 50;
        }
        limit = 10;
        System.out.println(limit);
    }
}
