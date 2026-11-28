// expect: output
// > [  keyboard ]
public class Trap02 {
    public static void main(String[] args) {
        String name = "  keyboard ";
        name.strip();
        name.toUpperCase();
        System.out.println("[" + name + "]");
    }
}
