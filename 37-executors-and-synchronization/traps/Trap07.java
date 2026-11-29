// expect: output
// > 3 of 4
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Trap07 {
    public static void main(String[] args) throws Exception {
        List<String> orders = new CopyOnWriteArrayList<>(List.of("O-1", "O-2", "O-3"));
        int handled = 0;
        for (String order : orders) {
            if (order.equals("O-1")) {
                orders.add("O-4");
            }
            handled++;
        }
        System.out.println(handled + " of " + orders.size());
    }
}
