// expect: output
// > later
public class Trap04Fixed {
    public static void main(String[] args) {
        int orderId = 2;
        switch (orderId) {
            case 1 -> System.out.println("first");
            default -> System.out.println("later");
        }
    }
}
