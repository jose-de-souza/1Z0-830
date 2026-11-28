// expect: output
// > few
public class Trap07Fixed {
    public static void main(String[] args) {
        int quantity = 2;
        String size = switch (quantity) {
            case 0 -> "none";
            case 1, 2 -> "few";
            default -> "many";
        };
        System.out.println(size);
    }
}
