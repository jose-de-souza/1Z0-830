// expect: does not compile
// message: constant expression required
public class Trap06 {
    public static void main(String[] args) {
        int limit = 5;
        int quantity = 5;
        switch (quantity) {
            case limit -> System.out.println("at the limit");
            default -> System.out.println("fine");
        }
    }
}
