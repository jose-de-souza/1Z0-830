// expect: output
// > true false true false true true true false
import java.nio.file.Path;

public class Q10 {
    public static void main(String[] args) {
        Path path = Path.of("shop/exports/orders.csv");
        System.out.println(path.startsWith("shop") + " " + path.startsWith("sh") + " " + path.endsWith("orders.csv")
                + " " + path.endsWith("csv") + " " + path.endsWith("exports/orders.csv") + " "
                + path.toString().endsWith("csv") + " " + path.equals(Path.of("shop", "exports", "orders.csv")) + " "
                + path.startsWith(Path.of("/shop")));
    }
}
