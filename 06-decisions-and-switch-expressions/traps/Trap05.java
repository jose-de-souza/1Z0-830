// expect: does not compile
// message: duplicate case label
public class Trap05 {
    public static void main(String[] args) {
        char aisle = 'A';
        switch (aisle) {
            case 'A' -> System.out.println("front");
            case 65 -> System.out.println("also front");
            default -> System.out.println("back");
        }
    }
}
