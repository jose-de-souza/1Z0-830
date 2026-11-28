// expect: does not compile
// message: different case kinds used in the switch
public class Trap08 {
    public static void main(String[] args) {
        int quantity = 2;
        switch (quantity) {
            case 0 -> System.out.println("none");
            case 1:
                System.out.println("one");
            default -> System.out.println("many");
        }
    }
}
