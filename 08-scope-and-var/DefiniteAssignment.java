/** Shows that a local variable has no value until every path has assigned one. */
public class DefiniteAssignment {
    private static int units;
    private static boolean open;
    private static double rate;
    private static char mark;
    private static String name;

    public static void main(String[] args) {
        System.out.println(units + " " + open + " " + rate + " " + (int) mark + " " + name);
        System.out.println(status(0) + " " + status(3) + " " + status(30));
        System.out.println(limit(true) + " " + limit(false));
    }

    static String status(int stock) {
        String status;
        if (stock <= 0) {
            status = "OUT";
        } else if (stock < 10) {
            status = "LOW";
        } else {
            status = "OK";
        }
        return status;
    }

    static int limit(boolean priority) {
        final int limit;
        if (priority) {
            limit = 50;
        } else {
            limit = 10;
        }
        return limit;
    }
}
