// expect: does not compile
// message: the switch expression does not cover all possible input values
public class Trap07 {
    public static void main(String[] args) {
        int quantity = 2;
        String size = switch (quantity) {
            case 0 -> "none";
            case 1, 2 -> "few";
        };
        System.out.println(size);
    }
}
