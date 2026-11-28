// expect: output
// > 4 shop orders.csv 2026 exports/2026 / 2
import java.nio.file.Path;

public class Q01 {
    public static void main(String[] args) {
        Path path = Path.of("/shop/exports/2026/orders.csv");
        System.out.println(path.getNameCount() + " " + path.getName(0) + " " + path.getFileName() + " "
                + path.getParent().getFileName() + " " + path.subpath(1, 3) + " " + path.getRoot() + " "
                + path.getParent().getParent().getNameCount());
    }
}
