// expect: output
// > false
public class Trap04Fixed {
    public static void main(String[] args) {
        Object text = "5";
        System.out.println(text instanceof Integer);
    }
}
