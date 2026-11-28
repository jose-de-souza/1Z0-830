// expect: output
// > KB-21-BLACK
public class Trap06 {
    public static void main(String[] args) {
        StringBuilder original = new StringBuilder("KB-21");
        StringBuilder backup = original;
        original.append("-BLACK");
        System.out.println(backup);
    }
}
