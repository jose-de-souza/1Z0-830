// expect: output
// > 10.0 2.5 99.0 0.0
public class Q03 {
    static String price(int tier) {
        var result = switch (tier) {
            case 1 -> 10;
            case 2 -> 2.5;
            case 3 -> 'c';
            default -> 0L;
        };
        return "" + result;
    }

    public static void main(String[] args) {
        System.out.println(price(1) + " " + price(2) + " " + price(3) + " " + price(9));
    }
}
