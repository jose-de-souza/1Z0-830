/** Uses a sealed hierarchy and record patterns to classify every allowed shape. */
public class ModernTypesExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        Shape small = new Circle(new Point(3, 4), 2);
        Shape large = new Circle(new Point(0, 0), 12);
        Shape rectangle = new Rectangle(new Point(1, 1), 4, 5);

        System.out.println(describe(null));
        System.out.println(describe(small));
        System.out.println(describe(large));
        System.out.println(describe(rectangle));
    }

    sealed interface Shape permits Circle, Rectangle {}
    record Point(int x, int y) {}
    record Circle(Point center, int radius) implements Shape {}
    record Rectangle(Point topLeft, int width, int height) implements Shape {}

    /** Deconstructs a permitted shape and returns its description. */
    static String describe(Shape shape) {
        return switch (shape) {
            case null -> "no shape";
            case Circle(Point(int x, int y), int radius) when radius >= 10 ->
                    "large circle at " + x + "," + y + " radius=" + radius;
            case Circle(Point(int x, int y), int radius) ->
                    "circle at " + x + "," + y + " radius=" + radius;
            case Rectangle(Point(int x, int y), int width, int height) ->
                    "rectangle at " + x + "," + y + " area=" + width * height;
        };
    }
}