// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > dot@3 circle2 line rect3
public class Q07 {
    sealed interface Shape permits Circle, Rect {}
    record Point(int x, int y) {}
    record Circle(Point center, int radius) implements Shape {}
    record Rect(Point a, Point b) implements Shape {}

    static String describe(Shape shape) {
        return switch (shape) {
            case Circle(Point(var x, var y), int radius) when radius == 0 -> "dot@" + x;
            case Circle circle -> "circle" + circle.radius();
            case Rect(Point(int x1, int y1), Point p) when x1 == p.x() -> "line";
            case Rect rect -> "rect" + (rect.b().x() - rect.a().x());
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Circle(new Point(3, 4), 0)) + " " + describe(new Circle(new Point(0, 0), 2)) + " "
                + describe(new Rect(new Point(1, 1), new Point(1, 5))) + " " + describe(new Rect(new Point(1, 1), new Point(4, 5))));
    }
}
