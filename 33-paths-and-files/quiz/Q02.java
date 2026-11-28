// expect: output
// > shop/exports/2026/a.csv /tmp/a.csv shop/imports shop/exports/../a.csv shop/a.csv /tmp/shop/exports
import java.nio.file.Path;

public class Q02 {
    public static void main(String[] args) {
        Path base = Path.of("shop/exports");
        System.out.println(base.resolve("2026/a.csv") + " " + base.resolve("/tmp/a.csv") + " "
                + base.resolveSibling("imports") + " " + base.resolve("../a.csv") + " "
                + base.resolve("../a.csv").normalize() + " " + Path.of("/tmp").resolve(base));
    }
}
