// expect: output
// > ../../imports/a.csv ../../exports/2026 exports/2026 ../.. true
import java.nio.file.Path;

public class Q03 {
    public static void main(String[] args) {
        Path a = Path.of("shop/exports/2026");
        Path b = Path.of("shop/imports/a.csv");
        Path c = Path.of("shop");
        System.out.println(a.relativize(b) + " " + b.relativize(a) + " " + c.relativize(a) + " " + a.relativize(c)
                + " " + a.resolve(a.relativize(b)).normalize().equals(b));
    }
}
