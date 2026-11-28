// expect: output
// > [KEYBOARD]
public class Trap02Fixed {
    public static void main(String[] args) {
        String name = "  keyboard ";
        name = name.strip().toUpperCase();
        System.out.println("[" + name + "]");
    }
}
