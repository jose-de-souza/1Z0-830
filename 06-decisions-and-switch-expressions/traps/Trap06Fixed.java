// expect: output
// > at the limit
public class Trap06Fixed {
    public static void main(String[] args) {
        final int limit = 5;
        int quantity = 5;
        switch (quantity) {
            case limit -> System.out.println("at the limit");
            default -> System.out.println("fine");
        }
    }
}
