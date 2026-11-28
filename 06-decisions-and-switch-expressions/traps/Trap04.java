// expect: does not compile
// message: selector type long is not allowed
public class Trap04 {
    public static void main(String[] args) {
        long orderId = 2;
        switch (orderId) {
            case 1 -> System.out.println("first");
            default -> System.out.println("later");
        }
    }
}
