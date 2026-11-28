/** Shows where a local variable exists, and how a local hides a field. */
public class Scopes {
    private static int count = 100;
    private final String warehouse;

    Scopes(String warehouse) {
        this.warehouse = warehouse;
    }

    String route(String warehouse) {
        return warehouse + "->" + this.warehouse;
    }

    public static void main(String[] args) {
        int total = 0;
        {
            int bonus = 5;
            total += bonus;
        }
        {
            int bonus = 7;
            total += bonus;
        }
        for (int i = 0; i < 2; i++) {
            int step = i * 10;
            total += step;
        }
        for (int i = 0; i < 2; i++) {
            total += i;
        }
        System.out.println(total);

        int count = 1;
        System.out.println(count + " " + Scopes.count);

        System.out.println(new Scopes("WH-EAST").route("WEB"));
    }
}
