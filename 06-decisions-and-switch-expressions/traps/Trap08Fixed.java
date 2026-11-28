// expect: output
// > many
public class Trap08Fixed {
    public static void main(String[] args) {
        int quantity = 2;
        switch (quantity) {
            case 0 -> System.out.println("none");
            case 1 -> System.out.println("one");
            default -> System.out.println("many");
        }
    }
}
