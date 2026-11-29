// objective: Using Object-Oriented Concepts in Java
// key: B
// expect: output
// > 1 2 fixed
import java.util.ArrayList;
import java.util.List;

public class Q30 {
    record Order(String id, List<String> lines) {
        Order {
            lines = List.copyOf(lines);
        }
    }

    record Basket(String id, List<String> lines) {
    }

    public static void main(String[] args) {
        List<String> lines = new ArrayList<>(List.of("KB"));
        Order order = new Order("O-1", lines);
        Basket basket = new Basket("B-1", lines);
        lines.add("MS");
        String result = order.lines().size() + " " + basket.lines().size();
        try {
            order.lines().add("HD");
        } catch (UnsupportedOperationException e) {
            result += " fixed";
        }
        System.out.println(result);
    }
}
