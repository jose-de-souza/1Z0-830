import static java.lang.Math.PI;
import static java.lang.Math.min;

import java.util.List;

/** Uses a java.base collection to make the implicit platform dependency visible. */
public class ModulesExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        int radius = min(5, 9);
        double circumference = 2 * PI * radius;
        System.out.println(List.of("java.base", "exports common APIs",
            "radius=" + radius, "circumference=" + circumference));
    }
}