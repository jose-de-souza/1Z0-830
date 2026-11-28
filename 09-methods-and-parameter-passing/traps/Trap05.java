// expect: does not compile
// message: reference to ship is ambiguous
public class Trap05 {
    static String ship(long units, int boxes) {
        return "long, int";
    }

    static String ship(int units, long boxes) {
        return "int, long";
    }

    public static void main(String[] args) {
        System.out.println(ship(1, 2));
    }
}
