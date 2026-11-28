// expect: output
// > long, int
public class Trap05Fixed {
    static String ship(long units, int boxes) {
        return "long, int";
    }

    static String ship(int units, long boxes) {
        return "int, long";
    }

    public static void main(String[] args) {
        System.out.println(ship(1L, 2));
    }
}
