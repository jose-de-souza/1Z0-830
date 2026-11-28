// expect: output
// > KB-21
public class Trap06Fixed {
    public static void main(String[] args) {
        StringBuilder original = new StringBuilder("KB-21");
        StringBuilder backup = new StringBuilder(original);
        original.append("-BLACK");
        System.out.println(backup);
    }
}
