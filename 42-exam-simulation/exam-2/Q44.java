// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > 50 Point[x=5, y=-1] true 50:-1 2
public class Q44 {
    record Point(int x, int y) {
        static int created;

        Point {
            created++;
            if (x < 0) {
                x = 5;
            }
        }

        Point() {
            this(-1, -1);
        }

        public int x() {
            return x * 10;
        }
    }

    public static void main(String[] args) {
        Point point = new Point();
        Object other = new Point(5, -1);
        String text = switch (other) {
            case Point(int x, int y) when x == y -> "same";
            case Point(var x, var y) -> x + ":" + y;
            default -> "?";
        };
        System.out.println(point.x() + " " + point + " " + point.equals(other) + " " + text + " " + Point.created);
    }
}
