// expect: output
// > 10 14 14 0
public class Q10 {
    static int cost(int size) {
        return switch (size) {
            case 1:
            case 2:
                yield 5;
            case 3:
                int extra = 2;
            case 4:
                extra = 4;
                yield 10 + extra;
            default:
                yield 0;
        };
    }

    public static void main(String[] args) {
        System.out.println(cost(1) + cost(2) + " " + cost(3) + " " + cost(4) + " " + cost(5));
    }
}
