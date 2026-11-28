// expect: output
// > front
public class Trap05Fixed {
    public static void main(String[] args) {
        char aisle = 'A';
        switch (aisle) {
            case 'A' -> System.out.println("front");
            case 66 -> System.out.println("middle");
            default -> System.out.println("back");
        }
    }
}
