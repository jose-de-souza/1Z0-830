/** Shows type patterns, record patterns and the scope of a pattern variable. */
public class PatternBasics {
    record Point(int x, int y) {
    }

    record Line(Point start, Point end) {
    }

    public static void main(String[] args) {
        Object value = new Line(new Point(0, 0), new Point(3, 4));

        if (value instanceof Line line && line.end().x() > 0) {
            System.out.println("type pattern: " + line.end());
        }
        if (value instanceof Line(Point start, Point end)) {
            System.out.println("record pattern: " + start + " to " + end);
        }
        if (value instanceof Line(Point(var x1, var y1), Point(int x2, int y2))) {
            System.out.println("nested pattern: " + (x2 - x1) + " across, " + (y2 - y1) + " up");
        }

        System.out.println(describe(value));
        System.out.println(describe("text"));
        System.out.println(describe(null));

        Object broken = new Line(null, new Point(1, 1));
        System.out.println("null start, Point(var x, var y): " + (broken instanceof Line(Point(var x, var y), var end)));
        System.out.println("null start, var start: " + (broken instanceof Line(var start, var end)));
    }

    static String describe(Object value) {
        if (!(value instanceof Line line)) {
            return "not a line";
        }
        return "a line starting at " + line.start();
    }
}
