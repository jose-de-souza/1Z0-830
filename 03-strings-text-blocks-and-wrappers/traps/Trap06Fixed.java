// expect: output
// > true
public class Trap06Fixed {
    public static void main(String[] args) {
        Integer ordered = 500;
        Integer delivered = 500;
        System.out.println(ordered.equals(delivered));
    }
}
